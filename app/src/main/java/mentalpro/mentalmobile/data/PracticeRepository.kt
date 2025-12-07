package mentalpro.mentalmobile.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PracticeRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val practicesCollection = firestore.collection("practices")

    /**
     * Get all practices ordered by creation date (newest first)
     */
    suspend fun getAllPractices(): List<Practice> {
        return try {
            val querySnapshot = practicesCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            querySnapshot.documents.mapNotNull { document ->
                Practice.fromDocument(document)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get all practices as a Flow for reactive updates
     */
    fun getAllPracticesFlow(): Flow<List<Practice>> = callbackFlow {
        val listenerRegistration: ListenerRegistration = practicesCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    close(error)
                    return@addSnapshotListener
                }
                
                val practices = snapshot?.documents?.mapNotNull { document ->
                    Practice.fromDocument(document)
                } ?: emptyList()
                
                trySend(practices)
            }
        
        awaitClose { listenerRegistration.remove() }
    }

    /**
     * Get a single practice by ID
     */
    suspend fun getPracticeById(id: String): Practice? {
        return try {
            val document = practicesCollection.document(id).get().await()
            Practice.fromDocument(document)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get a single practice by ID as a Flow for reactive updates
     */
    fun getPracticeByIdFlow(id: String): Flow<Practice?> = callbackFlow {
        val listenerRegistration: ListenerRegistration = practicesCollection.document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    close(error)
                    return@addSnapshotListener
                }
                
                val practice = snapshot?.let { Practice.fromDocument(it) }
                trySend(practice)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
}

