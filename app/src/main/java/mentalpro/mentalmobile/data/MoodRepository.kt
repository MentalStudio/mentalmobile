package mentalpro.mentalmobile.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MoodRepository(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "mood_preferences"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
    }

    fun saveMood(moodEntry: MoodEntry) {
        val entries = getAllMoods().toMutableList()
        entries.add(0, moodEntry) // Add to beginning for newest first
        val json = gson.toJson(entries)
        sharedPreferences.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }

    fun getAllMoods(): List<MoodEntry> {
        val json = sharedPreferences.getString(KEY_MOOD_ENTRIES, null) ?: return emptyList()
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        return try {
            val moods = gson.fromJson<List<MoodEntry>>(json, type) ?: emptyList()
            // Migrate old entries without IDs (check if id field exists and is empty)
            val migratedMoods = moods.map { mood ->
                try {
                    if (mood.id.isEmpty()) {
                        mood.copy(id = java.util.UUID.randomUUID().toString())
                    } else {
                        mood
                    }
                } catch (e: Exception) {
                    // If id field doesn't exist, create new entry with ID
                    mood.copy(id = java.util.UUID.randomUUID().toString())
                }
            }
            // Save migrated moods if any were updated
            if (migratedMoods != moods) {
                val migratedJson = gson.toJson(migratedMoods)
                sharedPreferences.edit().putString(KEY_MOOD_ENTRIES, migratedJson).apply()
            }
            migratedMoods
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun clearAllMoods() {
        sharedPreferences.edit().remove(KEY_MOOD_ENTRIES).apply()
    }

    fun updateMood(updatedMood: MoodEntry) {
        val entries = getAllMoods().toMutableList()
        val index = entries.indexOfFirst { it.id == updatedMood.id }
        if (index != -1) {
            entries[index] = updatedMood
            val json = gson.toJson(entries)
            sharedPreferences.edit().putString(KEY_MOOD_ENTRIES, json).apply()
        }
    }

    fun deleteMood(moodId: String) {
        val entries = getAllMoods().toMutableList()
        entries.removeAll { it.id == moodId }
        val json = gson.toJson(entries)
        sharedPreferences.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }
}

