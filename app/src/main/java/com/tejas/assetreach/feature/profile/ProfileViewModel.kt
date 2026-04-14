package com.tejas.assetreach.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.ItemType
import com.tejas.assetreach.data.repository.AuthRepository
import com.tejas.assetreach.data.repository.ItemRepository
import com.tejas.assetreach.data.repository.OrgRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val orgName: String = "",
    val orgId: String = "",
    val memberSince: Long = 0L,
    val lostCount: Int = 0,
    val foundCount: Int = 0,
    val claimCount: Int = 0,
    val leftOrg: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val authRepository: AuthRepository,
    private val itemRepository: ItemRepository,
    private val orgRepository: OrgRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val user = auth.currentUser ?: return
        _uiState.update {
            it.copy(
                name = user.displayName ?: "User",
                email = user.email ?: "",
                memberSince = user.metadata?.creationTimestamp ?: System.currentTimeMillis()
            )
        }

        // Load org info from Firestore
        viewModelScope.launch {
            val result = authRepository.getUserProfile(user.uid)
            result.fold(
                onSuccess = { userProfile ->
                    _uiState.update {
                        it.copy(
                            orgName = userProfile.orgName,
                            orgId = userProfile.orgId
                        )
                    }
                },
                onFailure = { /* ignore */ }
            )
        }

        // Load stats
        viewModelScope.launch {
            itemRepository.getItemsByUser(user.uid)
                .catch { /* ignore */ }
                .collect { items ->
                    _uiState.update {
                        it.copy(
                            lostCount = items.count { item -> item.type == ItemType.LOST },
                            foundCount = items.count { item -> item.type == ItemType.FOUND }
                        )
                    }
                }
        }

        viewModelScope.launch {
            itemRepository.getClaimsByUser(user.uid)
                .catch { /* ignore */ }
                .collect { claims ->
                    _uiState.update { it.copy(claimCount = claims.size) }
                }
        }
    }

    fun leaveOrganization() {
        val uid = auth.currentUser?.uid ?: return
        val orgId = _uiState.value.orgId
        if (orgId.isBlank()) return

        viewModelScope.launch {
            val result = orgRepository.leaveOrganization(uid, orgId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(orgName = "", orgId = "", leftOrg = true)
                    }
                },
                onFailure = { /* ignore */ }
            )
        }
    }
}
