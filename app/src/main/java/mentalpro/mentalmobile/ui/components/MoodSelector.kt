package mentalpro.mentalmobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import mentalpro.mentalmobile.data.MoodEntry
import mentalpro.mentalmobile.ui.components.getEmotionType
import mentalpro.mentalmobile.ui.components.AnimatedEmotion

data class EmotionOption(
    val emotion: String,
    val emoji: String
)

@Composable
fun MoodSelector(
    onMoodSelected: (MoodEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDescriptionDialog by remember { mutableStateOf<EmotionOption?>(null) }
    
    val emotions = listOf(
        EmotionOption("Нейтрально", "😐"),
        EmotionOption("Счастлив", "😊"),
        EmotionOption("Грустно", "😢"),
        EmotionOption("Тревожно", "😰"),
        EmotionOption("Злой", "😠")
    )

    if (showDescriptionDialog != null) {
        AddMoodDescriptionDialog(
            emotion = showDescriptionDialog!!.emotion,
            emoji = showDescriptionDialog!!.emoji,
            onDismiss = { showDescriptionDialog = null },
            onSave = { description ->
                val moodEntry = MoodEntry.create(
                    emotion = showDescriptionDialog!!.emotion,
                    emoji = showDescriptionDialog!!.emoji,
                    description = description
                )
                onMoodSelected(moodEntry)
                showDescriptionDialog = null
            }
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Какое сейчас ваше настроение?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                emotions.forEach { emotionOption ->
                    EmotionButton(
                        emotion = emotionOption.emotion,
                        emoji = emotionOption.emoji,
                        onClick = {
                            showDescriptionDialog = emotionOption
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun EmotionButton(
    emotion: String,
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 2.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedEmotion(
                emotionType = getEmotionType(emotion),
                emoji = emoji,
                modifier = Modifier.padding(bottom = 4.dp),
                size = 32f
            )
            Text(
                text = emotion,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AddMoodDescriptionDialog(
    emotion: String,
    emoji: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var description by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedEmotion(
                    emotionType = getEmotionType(emotion),
                    emoji = emoji,
                    size = 24f
                )
                Text(
                    text = emotion,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (необязательно)") },
                    placeholder = { Text("Добавьте заметку о своём настроении...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(description) }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Пропустить")
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    )
}

