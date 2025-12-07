package mentalpro.mentalmobile.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mentalpro.mentalmobile.data.MoodEntry
import mentalpro.mentalmobile.data.MoodRepository
import mentalpro.mentalmobile.ui.components.MoodFilterBar
import mentalpro.mentalmobile.ui.components.MoodHistoryItem
import mentalpro.mentalmobile.ui.components.MoodPagination
import mentalpro.mentalmobile.ui.components.MoodSelector
import mentalpro.mentalmobile.ui.components.SentimentHistoryHeader
import mentalpro.mentalmobile.ui.components.SortType

/**
 * Размер страницы для пагинации
 */
private const val ITEMS_PER_PAGE = 10

@Composable
fun HomeScreen(
    moodRepository: MoodRepository,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean,
) {
    var allMoods by remember { mutableStateOf(moodRepository.getAllMoods()) }
    var selectedEmotion by remember { mutableStateOf<String?>(null) }
    var sortType by remember { mutableStateOf(SortType.DATE_DESC) }
    var currentPage by remember { mutableStateOf(0) }


    // Фильтрация и сортировка
    val filteredAndSortedMoods = remember(allMoods, selectedEmotion, sortType) {
        var result = allMoods

        // Фильтрация по эмоции
        if (selectedEmotion != null) {
            result = result.filter { it.emotion == selectedEmotion }
        }

        // Сортировка
        result = when (sortType) {
            SortType.DATE_DESC -> result.sortedByDescending { it.timestamp }
            SortType.DATE_ASC -> result.sortedBy { it.timestamp }
            SortType.EMOTION -> result.sortedBy { it.emotion }
        }

        result
    }

    // Пагинация
    val totalPages = (filteredAndSortedMoods.size + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE
    val paginatedMoods = remember(filteredAndSortedMoods, currentPage) {
        val startIndex = currentPage * ITEMS_PER_PAGE
        val endIndex = minOf(startIndex + ITEMS_PER_PAGE, filteredAndSortedMoods.size)
        filteredAndSortedMoods.subList(startIndex, endIndex)
    }

    // Сброс страницы при изменении фильтров
    if (currentPage >= totalPages && totalPages > 0) {
        currentPage = totalPages - 1
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        item {
            MoodSelector(
                onMoodSelected = { moodEntry ->
                    try {
                        moodRepository.saveMood(moodEntry)
                        allMoods = moodRepository.getAllMoods()
                        currentPage = 0
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            SentimentHistoryHeader(
                hasEntries = allMoods.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (allMoods.isNotEmpty()) {
            item {
                MoodFilterBar(
                    selectedEmotion = selectedEmotion,
                    sortType = sortType,
                    onEmotionFilterChanged = { emotion ->
                        selectedEmotion = emotion
                        currentPage = 0
                    },
                    onSortTypeChanged = { sort ->
                        sortType = sort
                        currentPage = 0
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }

        if (filteredAndSortedMoods.isEmpty() && allMoods.isNotEmpty()) {
            item {
                Text(
                    text = "Нет записей с выбранной эмоцией",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Color.Gray
                )
            }
        } else if (allMoods.isEmpty()) {
            item {
                Text(
                    text = "Записей пока нет. Выберите настроение, чтобы начать!",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Color.Gray
                )
            }
        } else {
            items(
                items = paginatedMoods,
                key = { it.id }
            ) { mood ->
                MoodHistoryItem(
                    mood = mood,
                    onEdit = { updatedMood ->
                        moodRepository.updateMood(updatedMood)
                        allMoods = moodRepository.getAllMoods()
                    },
                    isDarkTheme = isDarkTheme,
                    onDelete = {
                        moodRepository.deleteMood(mood.id)
                        allMoods = moodRepository.getAllMoods()
                        if (currentPage >= totalPages && totalPages > 0) {
                            currentPage = totalPages - 1
                        }
                    }
                )
            }

            if (totalPages > 1) {
                item {
                    MoodPagination(
                        currentPage = currentPage,
                        totalPages = totalPages,
                        onPageChanged = { page ->
                            currentPage = page
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
