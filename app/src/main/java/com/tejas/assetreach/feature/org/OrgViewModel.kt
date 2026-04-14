package com.tejas.assetreach.feature.org

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.Organization
import com.tejas.assetreach.data.repository.AuthRepository
import com.tejas.assetreach.data.repository.OrgRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrgUiState(
    val isLoading: Boolean = false,
    val hasOrg: Boolean? = null,
    val orgName: String = "",
    val orgPreview: Organization? = null,
    val isOrgCodeAvailable: Boolean? = null,
    val success: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class OrgViewModel @Inject constructor(
    private val orgRepository: OrgRepository,
    private val authRepository: AuthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrgUiState())
    val uiState: StateFlow<OrgUiState> = _uiState.asStateFlow()

    init {
        checkUserOrgStatus()
    }

    /**
     * Check if the current user already belongs to an organization.
     */
    private fun checkUserOrgStatus() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = authRepository.getUserProfile(uid)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            hasOrg = user.orgId.isNotBlank(),
                            orgName = user.orgName
                        )
                    }
                },
                onFailure = {
                    _uiState.update { it.copy(hasOrg = false) }
                }
            )
        }
    }

    /**
     * Create a new organization. Makes the current user the admin.
     */
    fun createOrganization(name: String, description: String, orgCode: String) {
        val uid = auth.currentUser?.uid ?: return
        val userName = auth.currentUser?.displayName ?: ""

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "Organization name is required") }
            return
        }
        if (orgCode.isBlank()) {
            _uiState.update { it.copy(error = "Organization code is required") }
            return
        }
        if (orgCode.length < 4) {
            _uiState.update { it.copy(error = "Organization code must be at least 4 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = orgRepository.createOrganization(
                name = name.trim(),
                description = description.trim(),
                orgCode = orgCode.trim().uppercase(),
                userId = uid,
                userName = userName
            )
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, success = true, error = null)
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Failed to create organization")
                    }
                }
            )
        }
    }

    /**
     * Join an existing organization by code.
     */
    fun joinOrganization(orgCode: String) {
        val uid = auth.currentUser?.uid ?: return

        if (orgCode.isBlank()) {
            _uiState.update { it.copy(error = "Please enter an organization code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = orgRepository.joinOrganization(
                orgCode = orgCode.trim().uppercase(),
                userId = uid
            )
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, success = true, error = null)
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Failed to join organization")
                    }
                }
            )
        }
    }

    /**
     * Preview an organization by its code (before joining).
     */
    fun lookupOrgByCode(orgCode: String) {
        if (orgCode.isBlank()) {
            _uiState.update { it.copy(orgPreview = null) }
            return
        }

        viewModelScope.launch {
            val result = orgRepository.getOrganizationByCode(orgCode.trim().uppercase())
            result.fold(
                onSuccess = { org ->
                    _uiState.update { it.copy(orgPreview = org) }
                },
                onFailure = {
                    _uiState.update { it.copy(orgPreview = null) }
                }
            )
        }
    }

    /**
     * Check if an org code is available (for creation).
     */
    fun checkOrgCodeAvailability(orgCode: String) {
        if (orgCode.length < 4) {
            _uiState.update { it.copy(isOrgCodeAvailable = null) }
            return
        }

        viewModelScope.launch {
            val result = orgRepository.isOrgCodeAvailable(orgCode.trim().uppercase())
            result.fold(
                onSuccess = { available ->
                    _uiState.update { it.copy(isOrgCodeAvailable = available) }
                },
                onFailure = { 
                    // Set to null on exception so UI doesn't incorrectly state it's taken
                    _uiState.update { it.copy(isOrgCodeAvailable = null) }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetState() {
        _uiState.update { it.copy(success = false, error = null, orgPreview = null, isOrgCodeAvailable = null) }
    }
}
