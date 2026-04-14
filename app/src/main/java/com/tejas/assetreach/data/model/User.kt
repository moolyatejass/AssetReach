package com.tejas.assetreach.data.model

/**
 * Represents a user in the AssetReach system.
 * Stored in Firestore under "users/{uid}"
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val role: UserRole = UserRole.USER,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    USER,
    ADMIN
}
