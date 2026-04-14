package com.tejas.assetreach.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.ClaimRequest
import com.tejas.assetreach.data.model.ClaimStatus
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.model.ItemStatus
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

data class AdminUiState(
    val isLoading: Boolean = true,
    val claims: List<ClaimRequest> = emptyList(),
    val items: List<Item> = emptyList(),
    val selectedTab: Int = 0,
    val error: String? = null,
    val actionSuccess: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var userOrgId: String = ""

    init {
        loadData()
    }

    private fun loadData() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = authRepository.getUserProfile(uid)
            result.fold(
                onSuccess = { user ->
                    userOrgId = user.orgId
                    loadClaims()
                    loadItems()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    private fun loadClaims() {
        if (userOrgId.isBlank()) return
        viewModelScope.launch {
            itemRepository.getAllClaims(userOrgId)
                .catch { e ->
                    // Silently ignore Firestore index errors — they resolve after index is created
                    if (e.message?.contains("FAILED_PRECONDITION") != true) {
                        _uiState.update { it.copy(isLoading = false, error = "Failed to load claims") }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
                .collect { claims ->
                    _uiState.update {
                        it.copy(isLoading = false, claims = claims)
                    }
                }
        }
    }

    private fun loadItems() {
        if (userOrgId.isBlank()) return
        viewModelScope.launch {
            itemRepository.getAllItems(userOrgId)
                .catch { e ->
                    if (e.message?.contains("FAILED_PRECONDITION") != true) {
                        _uiState.update { it.copy(error = "Failed to load reports") }
                    }
                }
                .collect { items ->
                    _uiState.update {
                        it.copy(items = items)
                    }
                }
        }
    }

    fun setTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun approveClaim(claimId: String, adminNotes: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = itemRepository.updateClaimStatus(claimId, ClaimStatus.APPROVED, adminNotes)
            result.fold(
                onSuccess = {
                    // Notify the claimant
                    val claim = _uiState.value.claims.find { it.id == claimId }
                    if (claim != null) {
                        itemRepository.createNotification(
                            userId = claim.claimantId,
                            title = "Claim Approved! ✅",
                            message = "Your claim on \"${claim.itemTitle}\" has been approved. Check the item details for contact info."
                        )
                    }
                    _uiState.update {
                        it.copy(isLoading = false, actionSuccess = "Claim approved successfully")
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun rejectClaim(claimId: String, adminNotes: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = itemRepository.updateClaimStatus(claimId, ClaimStatus.REJECTED, adminNotes)
            result.fold(
                onSuccess = {
                    // Reactivate the item so others can claim it
                    val claim = _uiState.value.claims.find { it.id == claimId }
                    if (claim != null) {
                        itemRepository.updateItemStatus(claim.itemId, ItemStatus.ACTIVE)
                        // Notify the claimant
                        itemRepository.createNotification(
                            userId = claim.claimantId,
                            title = "Claim Rejected ❌",
                            message = "Your claim on \"${claim.itemTitle}\" was not approved.${if (adminNotes.isNotBlank()) " Reason: $adminNotes" else ""}"
                        )
                    }
                    _uiState.update {
                        it.copy(isLoading = false, actionSuccess = "Claim rejected")
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun deleteReport(itemId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = itemRepository.deleteItem(itemId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, actionSuccess = "Report deleted")
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
    fun clearSuccess() { _uiState.update { it.copy(actionSuccess = null) } }
}
