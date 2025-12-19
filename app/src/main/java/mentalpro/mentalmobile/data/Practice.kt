package mentalpro.mentalmobile.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Practice(
    val id: String,
    val name: String,
    val desc: String,
    val content: String,
    val cover: String,
    val createdAt: Timestamp,
    val createdBy: String
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Practice? {
            return try {
                Practice(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    desc = document.getString("desc") ?: "",
                    content = document.getString("content") ?: "",
                    cover = document.getString("cover") ?: "",
                    createdAt = document.getTimestamp("createdAt") ?: Timestamp.now(),
                    createdBy = document.getString("createdBy") ?: ""
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}





