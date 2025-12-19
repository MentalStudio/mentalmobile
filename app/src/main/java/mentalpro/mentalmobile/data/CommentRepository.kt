package mentalpro.mentalmobile.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class CommentRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val commentsCollection = firestore.collection("comments")
    private val auth = FirebaseAuth.getInstance()

    suspend fun getComments(practiceId: String): List<Comment> {
        return try {
            val querySnapshot = commentsCollection
                .whereEqualTo("practice_id", practiceId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            println("DEBUG: Found ${querySnapshot.documents.size} documents")
            val comments = querySnapshot.documents.mapNotNull { document ->
                println("DEBUG: Document data: ${document.data}")
                Comment.fromDocument(document)
            }
            println("DEBUG: Successfully parsed ${comments.size} comments")
            comments

            querySnapshot.documents.mapNotNull { document ->
                Comment.fromDocument(document)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun createComment(practiceId: String, text: String): Result<Comment> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser == null) {
                return Result.failure(Exception("Пользователь не авторизован"))
            }

            val commentData = hashMapOf(
                "practice_id" to practiceId,
                "user_id" to currentUser.uid,
                "user_name" to (currentUser.displayName ?: "Анонимный пользователь"),
                "text" to text,
                "createdAt" to com.google.firebase.Timestamp.now()
            )

            val documentReference = commentsCollection.add(commentData).await()
            val document = documentReference.get().await()
            
            val comment = Comment.fromDocument(document)
            if (comment != null) {
                Result.success(comment)
            } else {
                Result.failure(Exception("Не удалось создать комментарий"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete a comment (only if user is the author)
     */
    suspend fun deleteComment(commentId: String): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser == null) {
                return Result.failure(Exception("Пользователь не авторизован"))
            }

            val commentDoc = commentsCollection.document(commentId).get().await()
            val comment = Comment.fromDocument(commentDoc)
            
            if (comment == null) {
                return Result.failure(Exception("Комментарий не найден"))
            }

            if (comment.userId != currentUser.uid) {
                return Result.failure(Exception("Вы можете удалять только свои комментарии"))
            }

            commentsCollection.document(commentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}





