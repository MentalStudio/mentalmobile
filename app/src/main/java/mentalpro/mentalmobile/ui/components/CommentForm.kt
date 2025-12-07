package mentalpro.mentalmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mentalpro.mentalmobile.data.CommentRepository
import mentalpro.mentalmobile.data.FirebaseAuthRepository

/**
 * Форма для добавления нового комментария к практике
 */
@Composable
fun CommentForm(
    practiceId: String,
    commentRepository: CommentRepository,
    authRepository: FirebaseAuthRepository,
    onCommentAdded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commentText by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val currentUser = authRepository.currentUser
    val coroutineScope = rememberCoroutineScope()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (currentUser == null) {
                Text(
                    text = "Войдите, чтобы оставить комментарий",
                    fontSize = 14.sp,
                    color = Color(0xFF9E9E9E),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser.displayName?.firstOrNull()?.uppercaseChar() ?: 'U').toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = commentText,
                        onValueChange = {
                            commentText = it
                            errorMessage = null
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Напишите комментарий...", fontSize = 14.sp) },
                        maxLines = 4,
                        singleLine = false,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (commentText.isNotBlank() && !isSubmitting) {
                                    isSubmitting = true
                                    errorMessage = null
                                    coroutineScope.launch(Dispatchers.IO) {
                                        val result = commentRepository.createComment(practiceId, commentText.trim())
                                        withContext(Dispatchers.Main) {
                                            isSubmitting = false
                                            if (result.isSuccess) {
                                                commentText = ""
                                                onCommentAdded()
                                            } else {
                                                errorMessage = result.exceptionOrNull()?.message ?: "Ошибка при добавлении комментария"
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    )

                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank() && !isSubmitting) {
                                isSubmitting = true
                                errorMessage = null
                                coroutineScope.launch(Dispatchers.IO) {
                                    val result = commentRepository.createComment(practiceId, commentText.trim())
                                    withContext(Dispatchers.Main) {
                                        isSubmitting = false
                                        if (result.isSuccess) {
                                            commentText = ""
                                            onCommentAdded()
                                        } else {
                                            errorMessage = result.exceptionOrNull()?.message ?: "Ошибка при добавлении комментария"
                                        }
                                    }
                                }
                            }
                        },
                        enabled = commentText.isNotBlank() && !isSubmitting,
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Отправить",
                                tint = if (commentText.isNotBlank()) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Gray
                                }
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp, start = 52.dp)
                    )
                }
            }
        }
    }
}

