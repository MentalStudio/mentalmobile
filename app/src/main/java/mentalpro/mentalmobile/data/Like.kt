package mentalpro.mentalmobile.data

/**
 * Like entity - placeholder for future implementation
 * This entity will be used to track user likes for practices
 */
data class Like(
    val id: String = "",
    val practiceId: String = "",
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)





