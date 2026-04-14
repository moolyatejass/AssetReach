package com.tejas.assetreach.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.tejas.assetreach.data.model.ClaimRequest
import com.tejas.assetreach.data.model.ClaimStatus
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.model.ItemStatus
import com.tejas.assetreach.data.model.ItemType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItemRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val itemsCollection = firestore.collection("items")
    private val claimsCollection = firestore.collection("claims")

    /**
     * Get all active items as a real-time Flow
     */
    fun getAllItems(orgId: String): Flow<List<Item>> = callbackFlow {
        val listener = itemsCollection
            .whereEqualTo("orgId", orgId)
            .whereEqualTo("status", ItemStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Item::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Get items by type (LOST or FOUND)
     */
    fun getItemsByType(orgId: String, type: ItemType): Flow<List<Item>> = callbackFlow {
        val listener = itemsCollection
            .whereEqualTo("orgId", orgId)
            .whereEqualTo("type", type.name)
            .whereEqualTo("status", ItemStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Item::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Get items reported by a specific user
     */
    fun getItemsByUser(userId: String): Flow<List<Item>> = callbackFlow {
        val listener = itemsCollection
            .whereEqualTo("reportedBy", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Item::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Get a single item by ID
     */
    suspend fun getItemById(itemId: String): Result<Item> {
        return try {
            val doc = itemsCollection.document(itemId).get().await()
            val item = doc.toObject(Item::class.java)?.copy(id = doc.id)
            if (item != null) Result.success(item)
            else Result.failure(Exception("Item not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Report a new item (lost or found)
     */
    suspend fun reportItem(item: Item): Result<String> {
        return try {
            val docRef = itemsCollection.add(item).await()
            // Update the document with its own ID
            itemsCollection.document(docRef.id).update("id", docRef.id).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete an item
     */
    suspend fun deleteItem(itemId: String): Result<Unit> {
        return try {
            itemsCollection.document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update item status
     */
    suspend fun updateItemStatus(itemId: String, status: ItemStatus): Result<Unit> {
        return try {
            itemsCollection.document(itemId).update("status", status.name).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Search items by title or description
     */
    fun searchItems(orgId: String, query: String): Flow<List<Item>> = callbackFlow {
        val listener = itemsCollection
            .whereEqualTo("orgId", orgId)
            .whereEqualTo("status", ItemStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Item::class.java)?.copy(id = doc.id)
                }?.filter {
                    it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true) ||
                    it.category.name.contains(query, ignoreCase = true)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    // --- CLAIMS ---

    /**
     * Submit a claim request
     */
    suspend fun submitClaim(claim: ClaimRequest): Result<String> {
        return try {
            val docRef = claimsCollection.add(claim).await()
            claimsCollection.document(docRef.id).update("id", docRef.id).await()
            // Update item status
            itemsCollection.document(claim.itemId).update("status", ItemStatus.CLAIMED.name).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get claims by user
     */
    fun getClaimsByUser(userId: String): Flow<List<ClaimRequest>> = callbackFlow {
        val listener = claimsCollection
            .whereEqualTo("claimantId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val claims = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ClaimRequest::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(claims)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Get all claims (for admin)
     */
    fun getAllClaims(orgId: String): Flow<List<ClaimRequest>> = callbackFlow {
        val listener = claimsCollection
            .whereEqualTo("orgId", orgId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val claims = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ClaimRequest::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(claims)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Update claim status (admin)
     */
    suspend fun updateClaimStatus(claimId: String, status: ClaimStatus, adminNotes: String = ""): Result<Unit> {
        return try {
            claimsCollection.document(claimId).update(
                mapOf(
                    "status" to status.name,
                    "adminNotes" to adminNotes,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Create a notification document in Firestore.
     * The recipient's app will pick this up via real-time listener.
     */
    suspend fun createNotification(
        userId: String,
        title: String,
        message: String
    ): Result<Unit> {
        return try {
            val notification = mapOf(
                "userId" to userId,
                "title" to title,
                "message" to message,
                "read" to false,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("notifications").add(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
