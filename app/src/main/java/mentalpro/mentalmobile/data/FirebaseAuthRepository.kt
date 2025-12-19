package mentalpro.mentalmobile.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

sealed class AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class FirebaseAuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isUserLoggedIn: Boolean
        get() = currentUser != null

    suspend fun register(email: String, password: String, name: String): AuthResult {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            
            // Update user profile with name
            user?.let {
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                it.updateProfile(profileUpdates).await()
            }
            
            AuthResult.Success(user ?: throw Exception("User creation failed"))
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Ошибка регистрации")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            AuthResult.Success(user ?: throw Exception("Login failed"))
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("password") == true -> "Неверный пароль"
                e.message?.contains("user") == true -> "Пользователь не найден"
                e.message?.contains("network") == true -> "Ошибка сети"
                else -> e.message ?: "Ошибка входа"
            }
            AuthResult.Error(errorMessage)
        }
    }

    suspend fun logout(): AuthResult {
        return try {
            auth.signOut()
            AuthResult.Success(auth.currentUser ?: throw Exception("Already logged out"))
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Ошибка выхода")
        }
    }

    suspend fun resetPassword(email: String): AuthResult {
        return try {
            auth.sendPasswordResetEmail(email).await()
            AuthResult.Success(auth.currentUser ?: throw Exception("Password reset email sent"))
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Ошибка сброса пароля")
        }
    }

    fun addAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.addAuthStateListener(listener)
    }

    fun removeAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }
}










