package mentalpro.mentalmobile.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MoodEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val emotion: String,
    val emoji: String,
    val timestamp: Long,
    val date: String,
    val time: String,
    val description: String = ""
) {
    companion object {
        fun create(emotion: String, emoji: String, description: String = ""): MoodEntry {
            val now = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("ru", "RU"))
            val timeFormat = SimpleDateFormat("HH:mm", Locale("ru", "RU"))
            return MoodEntry(
                id = java.util.UUID.randomUUID().toString(),
                emotion = emotion,
                emoji = emoji,
                timestamp = now,
                date = dateFormat.format(Date(now)),
                time = timeFormat.format(Date(now)),
                description = description
            )
        }
    }
}

