package com.tejas.assetreach.feature.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.model.ItemCategory
import com.tejas.assetreach.data.model.ItemType
import com.tejas.assetreach.data.repository.AuthRepository
import com.tejas.assetreach.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null,
    val title: String = "",
    val description: String = "",
    val category: ItemCategory = ItemCategory.OTHER,
    val location: String = "",
    val type: ItemType = ItemType.LOST
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private var userOrgId: String = ""
    private var userPhone: String = ""

    init {
        loadUserOrg()
    }

    private fun loadUserOrg() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = authRepository.getUserProfile(uid)
            result.fold(
                onSuccess = { user ->
                    userOrgId = user.orgId
                    userPhone = user.phone
                },
                onFailure = { /* orgId will remain empty, submit will fail with message */ }
            )
        }
    }

    fun updateTitle(title: String) { _uiState.update { it.copy(title = title) } }
    fun updateDescription(desc: String) { _uiState.update { it.copy(description = desc) } }
    fun updateCategory(cat: ItemCategory) { _uiState.update { it.copy(category = cat) } }
    fun updateLocation(loc: String) { _uiState.update { it.copy(location = loc) } }
    fun updateType(type: ItemType) { _uiState.update { it.copy(type = type) } }

    fun submitReport() {
        val state = _uiState.value
        if (state.title.isBlank() || state.description.isBlank() || state.location.isBlank()) {
            _uiState.update { it.copy(error = "Please fill in all required fields") }
            return
        }

        val user = auth.currentUser ?: run {
            _uiState.update { it.copy(error = "You must be logged in") }
            return
        }

        if (userOrgId.isBlank()) {
            _uiState.update { it.copy(error = "You must belong to an organization to report items") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val item = Item(
                title = state.title.trim(),
                description = state.description.trim(),
                category = state.category,
                location = state.location.trim(),
                type = state.type,
                reportedBy = user.uid,
                reporterName = user.displayName ?: "Anonymous",
                reporterEmail = user.email ?: "",
                reporterPhone = userPhone,
                orgId = userOrgId,
                date = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis()
            )

            val result = itemRepository.reportItem(item)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, success = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to submit report") }
                }
            )
        }
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
    fun resetState() { _uiState.value = ReportUiState() }
}
