package com.tejas.assetreach.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.tejas.assetreach.data.model.Organization
import com.tejas.assetreach.data.model.User
import com.tejas.assetreach.data.model.UserRole
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrgRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val orgsCollection = firestore.collection("organizations")
    private val usersCollection = firestore.collection("users")

    /**
     * Create a new organization.
     * The creating user becomes the org's admin.
     */
    suspend fun createOrganization(
        name: String,
        description: String,
        orgCode: String,
        userId: String,
        userName: String
    ): Result<Organization> {
        return try {
            // Check if org code is already taken
            val existing = orgsCollection
                .whereEqualTo("orgCode", orgCode)
                .get()
                .await()

            if (!existing.isEmpty) {
                return Result.failure(Exception("Organization code '$orgCode' is already taken"))
            }

            // Create the organization document
            val org = Organization(
                name = name,
                description = description,
                orgCode = orgCode,
                createdBy = userId,
                memberCount = 1
            )

            val docRef = orgsCollection.add(org).await()
            val orgId = docRef.id
            orgsCollection.document(orgId).update("id", orgId).await()

            // Update the creating user: set orgId, orgName, and promote to ADMIN
            usersCollection.document(userId).update(
                mapOf(
                    "orgId" to orgId,
                    "orgName" to name,
                    "role" to UserRole.ADMIN.name
                )
            ).await()

            Result.success(org.copy(id = orgId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Join an existing organization by its org code.
     */
    suspend fun joinOrganization(orgCode: String, userId: String): Result<Organization> {
        return try {
            // Find the organization by code
            val querySnapshot = orgsCollection
                .whereEqualTo("orgCode", orgCode)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                return Result.failure(Exception("No organization found with code '$orgCode'"))
            }

            val orgDoc = querySnapshot.documents.first()
            val org = orgDoc.toObject(Organization::class.java)?.copy(id = orgDoc.id)
                ?: return Result.failure(Exception("Failed to parse organization data"))

            // Update user's orgId and orgName
            usersCollection.document(userId).update(
                mapOf(
                    "orgId" to org.id,
                    "orgName" to org.name,
                    "role" to UserRole.USER.name
                )
            ).await()

            // Increment member count
            orgsCollection.document(org.id)
                .update("memberCount", FieldValue.increment(1))
                .await()

            Result.success(org)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Look up an organization by its join code (for preview before joining).
     */
    suspend fun getOrganizationByCode(orgCode: String): Result<Organization> {
        return try {
            val querySnapshot = orgsCollection
                .whereEqualTo("orgCode", orgCode)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                return Result.failure(Exception("No organization found with code '$orgCode'"))
            }

            val doc = querySnapshot.documents.first()
            val org = doc.toObject(Organization::class.java)?.copy(id = doc.id)
                ?: return Result.failure(Exception("Failed to parse organization data"))

            Result.success(org)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get an organization by its ID.
     */
    suspend fun getOrganizationById(orgId: String): Result<Organization> {
        return try {
            val doc = orgsCollection.document(orgId).get().await()
            val org = doc.toObject(Organization::class.java)?.copy(id = doc.id)
            if (org != null) Result.success(org)
            else Result.failure(Exception("Organization not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Check if an org code is available.
     */
    suspend fun isOrgCodeAvailable(orgCode: String): Result<Boolean> {
        return try {
            val result = orgsCollection
                .whereEqualTo("orgCode", orgCode)
                .get()
                .await()
            Result.success(result.isEmpty)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Leave the current organization.
     */
    suspend fun leaveOrganization(userId: String, orgId: String): Result<Unit> {
        return try {
            // Clear user's org fields
            usersCollection.document(userId).update(
                mapOf(
                    "orgId" to "",
                    "orgName" to "",
                    "role" to UserRole.USER.name
                )
            ).await()

            // Decrement member count
            orgsCollection.document(orgId)
                .update("memberCount", FieldValue.increment(-1))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
