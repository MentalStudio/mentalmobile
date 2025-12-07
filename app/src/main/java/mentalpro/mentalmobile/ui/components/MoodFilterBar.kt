package mentalpro.mentalmobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Тип сортировки для списка эмоций
 */
enum class SortType {
    DATE_DESC, // По дате (новые сначала)
    DATE_ASC,  // По дате (старые сначала)
    EMOTION    // По эмоции
}

/**
 * Панель фильтрации и сортировки для списка эмоций
 */
@Composable
fun MoodFilterBar(
    selectedEmotion: String?,
    sortType: SortType,
    onEmotionFilterChanged: (String?) -> Unit,
    onSortTypeChanged: (SortType) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEmotionMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val emotions = listOf(
        "Нейтрально",
        "Счастлив",
        "Грустно",
        "Тревожно",
        "Злой"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Фильтр по эмоции
        Box {
            FilledTonalButton(
                onClick = { showEmotionMenu = true },
                modifier = Modifier,
                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (selectedEmotion != null) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Фильтр",
                        modifier = Modifier.padding(end = 2.dp),
                        tint = if (selectedEmotion != null) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = selectedEmotion ?: "Все эмоции",
                        fontSize = 14.sp,
                        fontWeight = if (selectedEmotion != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedEmotion != null) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            DropdownMenu(
                expanded = showEmotionMenu,
                onDismissRequest = { showEmotionMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Все эмоции") },
                    onClick = {
                        onEmotionFilterChanged(null)
                        showEmotionMenu = false
                    }
                )
                emotions.forEach { emotion ->
                    DropdownMenuItem(
                        text = { Text(emotion) },
                        onClick = {
                            onEmotionFilterChanged(emotion)
                            showEmotionMenu = false
                        }
                    )
                }
            }
        }

        // Сортировка
        Box {
            FilledTonalButton(
                onClick = { showSortMenu = true },
                modifier = Modifier,
                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Сортировка",
                        modifier = Modifier.padding(end = 2.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when (sortType) {
                            SortType.DATE_DESC -> "Новые"
                            SortType.DATE_ASC -> "Старые"
                            SortType.EMOTION -> "По эмоции"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 2.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Новые сначала") },
                    onClick = {
                        onSortTypeChanged(SortType.DATE_DESC)
                        showSortMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Старые сначала") },
                    onClick = {
                        onSortTypeChanged(SortType.DATE_ASC)
                        showSortMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("По эмоции") },
                    onClick = {
                        onSortTypeChanged(SortType.EMOTION)
                        showSortMenu = false
                    }
                )
            }
        }
    }
}


