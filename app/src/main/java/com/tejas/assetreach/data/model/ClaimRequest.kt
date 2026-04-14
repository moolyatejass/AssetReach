package com.tejas.assetreach.data.model

/**
 * Represents a claim request on a found item.
 * Stored in Firestore under "claims/{id}"
 */
data class ClaimRequest(
    val id: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val claimantId: String = "",
    val claimantName: String = "",
    val claimantEmail: String = "",
    val claimantPhone: String = "",
    val description: String = "",
    val proofOfOwnership: String = "",
    val orgId: String = "",
    val status: ClaimStatus = ClaimStatus.PENDING,
    val adminNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ClaimStatus {
    PENDING,
    APPROVED,
    REJECTED
}
