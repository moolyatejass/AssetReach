package com.tejas.assetreach.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.ClaimRequest
import com.tejas.assetreach.data.model.ClaimStatus
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.repository.AuthRepository
import com.tejas.assetreach.data.repository.ItemRepository
import com.tejas.assetreach.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val item: Item? = null,
    val claimSubmitted: Boolean = false,
    val error: String? = null,
    val isOwnItem: Boolean = false,
    // Contact details — only shown when claim is approved
    val userClaimStatus: ClaimStatus? = null,
    val reporterEmail: String = "",
    val reporterPhone: String = "",
    val userPhone: String = ""
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val auth: FirebaseAuth,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val itemId: String = try {
        savedStateHandle.toRoute<Screen.ItemDetail>().itemId
    } catch (e: Exception) {
        savedStateHandle.get<String>("itemId") ?: ""
    }

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var userPhone: String = ""

    init {
        if (itemId.isNotBlank()) {
            loadItem()
            loadUserPhone()
        } else {
            _uiState.update { it.copy(isLoading = false, error = "Item not found") }
        }
    }

    private fun loadItem() {
        viewModelScope.launch {
            try {
                val result = itemRepository.getItemById(itemId)
                result.fold(
                    onSuccess = { item ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                item = item,
                                isOwnItem = item.reportedBy == auth.currentUser?.uid,
                                reporterEmail = item.reporterEmail,
                                reporterPhone = item.reporterPhone
                            )
                        }
                        // Check if current user has a claim on this item
                        checkUserClaimStatus(item)
                    },
                    onFailure = { e ->
                        _uiState.update { it.copy(isLoading = false, error = e.message) }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to load item") }
            }
        }
    }

    private fun loadUserPhone() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val result = authRepository.getUserProfile(uid)
                result.fold(
                    onSuccess = { user -> userPhone = user.phone },
                    onFailure = { /* ignore */ }
                )
            } catch (e: Exception) {
                // ignore — phone is optional
            }
        }
    }

    /**
     * Check if the current user has submitted a claim on this item,
     * and if so, what its status is.
     */
    private fun checkUserClaimStatus(item: Item) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                itemRepository.getClaimsByUser(uid)
                    .catch { /* Firestore index may not exist yet — silently ignore */ }
                    .collect { claims ->
                        val matchingClaim = claims.find { it.itemId == item.id }
                        if (matchingClaim != null) {
                            _uiState.update {
                                it.copy(userClaimStatus = matchingClaim.status)
                            }
                        }
                    }
            } catch (e: Exception) {
                // Silently ignore — claim status is non-critical
            }
        }
    }

    fun submitClaim(description: String, proofOfOwnership: String) {
        val user = auth.currentUser ?: return
        val item = _uiState.value.item ?: return

        if (description.isBlank()) {
            _uiState.update { it.copy(error = "Please describe why this item is yours") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val claim = ClaimRequest(
                itemId = item.id,
                itemTitle = item.title,
                claimantId = user.uid,
                claimantName = user.displayName ?: "Anonymous",
                claimantEmail = user.email ?: "",
                claimantPhone = userPhone,
                description = description.trim(),
                proofOfOwnership = proofOfOwnership.trim(),
                orgId = item.orgId,
                createdAt = System.currentTimeMillis()
            )
            val result = itemRepository.submitClaim(claim)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, claimSubmitted = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun deleteItem() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            itemRepository.deleteItem(itemId)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
}
