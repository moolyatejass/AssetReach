package com.tejas.assetreach.data.model

/**
 * Represents a lost or found item report.
 * Stored in Firestore under "items/{id}"
 */
data class Item(
    val id: String = "",
    val title: String = "",
    val category: ItemCategory = ItemCategory.OTHER,
    val description: String = "",
    val type: ItemType = ItemType.LOST,
    val location: String = "",
    val date: Long = 0L,
    val imageUrl: String? = null,
    val reportedBy: String = "",
    val reporterName: String = "",
    val reporterEmail: String = "",
    val reporterPhone: String = "",
    val orgId: String = "",
    val status: ItemStatus = ItemStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ItemType {
    LOST,
    FOUND
}

enum class ItemCategory {
    ELECTRONICS,
    DOCUMENTS,
    CLOTHING,
    ACCESSORIES,
    KEYS,
    WALLET,
    BAG,
    BOOKS,
    SPORTS,
    OTHER
}

enum class ItemStatus {
    ACTIVE,
    CLAIMED,
    RESOLVED,
    REMOVED
}
