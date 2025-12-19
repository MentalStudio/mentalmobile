package mentalpro.mentalmobile.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val userId: String,
    val email: String,
    val username: String? = null,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

class UserRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")
    private val auth = FirebaseAuth.getInstance()

    /**
     * Get user profile from Firestore
     */
    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val document = usersCollection.document(userId).get().await()
            if (document.exists()) {
                UserProfile(
                    userId = document.id,
                    email = document.getString("email") ?: "",
                    username = document.getString("username"),
                    displayName = document.getString("displayName"),
                    avatarUrl = document.getString("avatarUrl"),
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get current user profile
     */
    suspend fun getCurrentUserProfile(): UserProfile? {
        val currentUser = auth.currentUser ?: return null
        return getUserProfile(currentUser.uid)
    }

    /**
     * Create or update user profile
     */
    suspend fun createOrUpdateUserProfile(user: com.google.firebase.auth.FirebaseUser): Result<UserProfile> {
        return try {
            val userData = hashMapOf<String, Any>(
                "email" to (user.email ?: ""),
                "displayName" to (user.displayName ?: ""),
                "updatedAt" to System.currentTimeMillis()
            )

            // If profile doesn't exist, set createdAt
            val existingDoc = usersCollection.document(user.uid).get().await()
            if (!existingDoc.exists()) {
                userData["createdAt"] = System.currentTimeMillis()
            }

            usersCollection.document(user.uid).set(userData, com.google.firebase.firestore.SetOptions.merge()).await()

            // Fetch updated profile
            val profile = getUserProfile(user.uid)
            if (profile != null) {
                Result.success(profile)
            } else {
                Result.failure(Exception("Не удалось получить профиль пользователя"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Update username
     */
    suspend fun updateUsername(username: String): Result<UserProfile> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser == null) {
                return Result.failure(Exception("Пользователь не авторизован"))
            }

            // Update Firestore
            usersCollection.document(currentUser.uid).update(
                mapOf(
                    "username" to username,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()

            // Update Firebase Auth displayName as well
            val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(username)
                .build()
            currentUser.updateProfile(profileUpdates).await()

            // Fetch updated profile
            val profile = getUserProfile(currentUser.uid)
            if (profile != null) {
                Result.success(profile)
            } else {
                Result.failure(Exception("Не удалось обновить имя пользователя"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Initialize user profile if it doesn't exist
     */
    suspend fun initializeUserProfileIfNeeded(user: com.google.firebase.auth.FirebaseUser): Result<UserProfile> {
        return try {
            val existingProfile = getUserProfile(user.uid)
            if (existingProfile != null) {
                Result.success(existingProfile)
            } else {
                createOrUpdateUserProfile(user)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}




