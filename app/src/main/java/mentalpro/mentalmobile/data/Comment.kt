package mentalpro.mentalmobile.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Comment(
    val id: String,
    val practiceId: String,
    val userId: String,
    val userName: String? = null,
    val text: String,
    val createdAt: Timestamp
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Comment? {
            return try {
                Comment(
                    id = document.id,
                    practiceId = document.getString("practice_id") ?: "",
                    userId = document.getString("user_id") ?: "",
                    userName = document.getString("user_name"),
                    text = document.getString("text") ?: "",
                    createdAt = document.getTimestamp("createdAt") ?: Timestamp.now()
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}





