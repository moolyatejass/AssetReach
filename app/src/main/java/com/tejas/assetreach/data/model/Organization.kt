package com.tejas.assetreach.data.model

/**
 * Represents an organization (college, office, etc.) in AssetReach.
 * Stored in Firestore under "organizations/{id}"
 */
data class Organization(
    val id: String = "",
    val name: String = "",
    val orgCode: String = "",
    val description: String = "",
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val memberCount: Int = 0
)
