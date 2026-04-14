package com.tejas.assetreach.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.model.ItemType
import com.tejas.assetreach.data.model.UserRole
import com.tejas.assetreach.data.repository.AuthRepository
import com.tejas.assetreach.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val items: List<Item> = emptyList(),
    val filteredItems: List<Item> = emptyList(),
    val selectedFilter: ItemFilter = ItemFilter.ALL,
    val orgName: String = "",
    val isAdmin: Boolean = false,
    val error: String? = null
)

enum class ItemFilter { ALL, LOST, FOUND }

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val currentUserId: String? get() = auth.currentUser?.uid

    private var userOrgId: String = ""

    init {
        loadUserOrgAndItems()
    }

    private fun loadUserOrgAndItems() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = authRepository.getUserProfile(uid)
            result.fold(
                onSuccess = { user ->
                    userOrgId = user.orgId
                    _uiState.update {
                        it.copy(
                            orgName = user.orgName,
                            isAdmin = user.role == UserRole.ADMIN
                        )
                    }
                    loadItems()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    private fun loadItems() {
        if (userOrgId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "No organization found") }
            return
        }
        viewModelScope.launch {
            itemRepository.getAllItems(userOrgId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = items,
                            filteredItems = applyFilter(items, it.selectedFilter)
                        )
                    }
                }
        }
    }

    fun setFilter(filter: ItemFilter) {
        _uiState.update {
            it.copy(
                selectedFilter = filter,
                filteredItems = applyFilter(it.items, filter)
            )
        }
    }

    private fun applyFilter(items: List<Item>, filter: ItemFilter): List<Item> {
        return when (filter) {
            ItemFilter.ALL -> items
            ItemFilter.LOST -> items.filter { it.type == ItemType.LOST }
            ItemFilter.FOUND -> items.filter { it.type == ItemType.FOUND }
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadUserOrgAndItems()
    }
}
