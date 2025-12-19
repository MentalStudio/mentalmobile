package mentalpro.mentalmobile.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStream

class ArticleRepository(context: Context) {
    private val gson = Gson()
    private val articles: List<Article> by lazy {
        loadArticlesFromJson(context)
    }

    fun getAllArticles(): List<Article> = articles

    fun getPopularArticles(): List<Article> = articles.filter { it.isPopular }

    fun getArticleById(id: String): Article? = articles.find { it.id == id }

    private fun loadArticlesFromJson(context: Context): List<Article> {
        return try {
            val inputStream: InputStream = context.assets.open("articles.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<Article>>() {}.type
            gson.fromJson<List<Article>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}










