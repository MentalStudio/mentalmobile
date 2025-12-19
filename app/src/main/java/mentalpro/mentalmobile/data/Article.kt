package mentalpro.mentalmobile.data

data class Article(
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val creationDate: String,
    val likes: Int,
    val isPopular: Boolean = false
)










