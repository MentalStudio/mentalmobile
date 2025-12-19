package mentalpro.mentalmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mentalpro.mentalmobile.data.MoodEntry
import mentalpro.mentalmobile.ui.components.AnimatedEmotion
import mentalpro.mentalmobile.ui.components.getEmotionType
import mentalpro.mentalmobile.ui.theme.EmotionAngryDark
import mentalpro.mentalmobile.ui.theme.EmotionAngryLight
import mentalpro.mentalmobile.ui.theme.EmotionAnxiousDark
import mentalpro.mentalmobile.ui.theme.EmotionAnxiousLight
import mentalpro.mentalmobile.ui.theme.EmotionHappyDark
import mentalpro.mentalmobile.ui.theme.EmotionHappyLight
import mentalpro.mentalmobile.ui.theme.EmotionNeutralDark
import mentalpro.mentalmobile.ui.theme.EmotionNeutralLight
import mentalpro.mentalmobile.ui.theme.EmotionSadDark
import mentalpro.mentalmobile.ui.theme.EmotionSadLight
import kotlin.Boolean

@Composable
fun SentimentHistoryHeader(
    hasEntries: Boolean,
    modifier: Modifier = Modifier,
) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(
                text = "История настроений",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

}

/**
 * Получает цвет для эмоции в зависимости от темы
 */
@Composable
fun getEmotionColor(emotion: String, isDarkTheme: Boolean): Color {
    val isDark = isDarkTheme
    return when (emotion) {
        "Нейтрально" -> if (isDark) EmotionNeutralDark else EmotionNeutralLight
        "Счастлив" -> if (isDark) EmotionHappyDark else EmotionHappyLight
        "Грустно" -> if (isDark) EmotionSadDark else EmotionSadLight
        "Тревожно" -> if (isDark) EmotionAnxiousDark else EmotionAnxiousLight
        "Злой" -> if (isDark) EmotionAngryDark else EmotionAngryLight
        else -> if (isDark) EmotionNeutralDark else EmotionNeutralLight
    }
}

@Composable
fun MoodHistoryItem(
    mood: MoodEntry,
    onEdit: (MoodEntry) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val emotionColor = getEmotionColor(mood.emotion, isDarkTheme)

    if (showEditDialog) {
        MoodEditDialog(
            mood = mood,
            onDismiss = { showEditDialog = false },
            onSave = onEdit
        )
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(
                width = 2.dp,
                color = emotionColor.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AnimatedEmotion(
                        emotionType = getEmotionType(mood.emotion),
                        emoji = mood.emoji,
                        modifier = Modifier,
                        size = 36f
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mood.emotion,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${mood.date} в ${mood.time}",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        if (mood.description.isNotEmpty()) {
                            Text(
                                text = mood.description,
                                fontSize = 14.sp,
                                color = Color(0xFF616161),
                                modifier = Modifier.padding(top = 6.dp),
                                maxLines = 2,
                                lineHeight = 20.sp
                            )
                        } else {
                            Text(
                                text = "Нажмите ✏️ чтобы добавить описание",
                                fontSize = 12.sp,
                                color = Color(0xFF9E9E9E),
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.material3.IconButton(
                        onClick = { showEditDialog = true }
                    ) {
                        Text(
                            text = "✏️",
                            fontSize = 16.sp
                        )
                    }
                    androidx.compose.material3.IconButton(
                        onClick = { showDeleteDialog = true }
                    ) {
                        Text(
                            text = "🗑️",
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Удалить запись?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text("Вы уверены, что хотите удалить эту запись? Это действие нельзя отменить.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFFE74C3C)
                )
            ) {
                Text("Удалить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

