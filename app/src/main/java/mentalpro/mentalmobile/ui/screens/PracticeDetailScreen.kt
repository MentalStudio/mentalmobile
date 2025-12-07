package mentalpro.mentalmobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mentalpro.mentalmobile.data.Comment
import mentalpro.mentalmobile.data.CommentRepository
import mentalpro.mentalmobile.data.FirebaseAuthRepository
import mentalpro.mentalmobile.data.Practice
import mentalpro.mentalmobile.data.PracticeRepository
import mentalpro.mentalmobile.ui.components.CommentForm
import mentalpro.mentalmobile.ui.components.CommentItem
import mentalpro.mentalmobile.ui.components.FormattedTextContent
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Экран детальной информации о практике с комментариями
 */
@Composable
fun PracticeDetailScreen(
    practiceId: String,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val practiceRepository = remember { PracticeRepository() }
    val commentRepository = remember { CommentRepository() }
    val authRepository = remember { FirebaseAuthRepository() }
    
    var practice by remember { mutableStateOf<Practice?>(null) }
    var comments by remember { mutableStateOf<List<Comment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingComments by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(practiceId) {
        withContext(Dispatchers.IO) {
            practice = practiceRepository.getPracticeById(practiceId)
            isLoading = false
        }
    }

    LaunchedEffect(practiceId) {
        isLoadingComments = true
        withContext(Dispatchers.IO) {
            comments = commentRepository.getComments(practiceId)
            isLoadingComments = false
        }
    }

    if (isLoading) {
        mentalpro.mentalmobile.ui.components.LoadingScreen(
            modifier = modifier
        )
    } else if (practice == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Практика не найдена")
        }
    } else {
        PracticeDetailContent(
            practice = practice!!,
            comments = comments,
            isLoadingComments = isLoadingComments,
            commentRepository = commentRepository,
            authRepository = authRepository,
            onCommentAdded = {
                coroutineScope.launch(Dispatchers.IO) {
                    val updatedComments = commentRepository.getComments(practiceId)
                    withContext(Dispatchers.Main) {
                        comments = updatedComments
                        isLoadingComments = false
                    }
                }
            },
            onCommentDeleted = {
                coroutineScope.launch(Dispatchers.IO) {
                    val updatedComments = commentRepository.getComments(practiceId)
                    withContext(Dispatchers.Main) {
                        comments = updatedComments
                    }
                }
            },
            modifier = modifier
        )
    }
}

/**
 * Контент детальной страницы практики
 */
@Composable
fun PracticeDetailContent(
    practice: Practice,
    comments: List<Comment>,
    isLoadingComments: Boolean,
    commentRepository: CommentRepository,
    authRepository: FirebaseAuthRepository,
    onCommentAdded: () -> Unit,
    onCommentDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = formatDate(practice.createdAt) + " • " + practice.createdBy,
                    fontSize = 12.sp,
                    color = Color(0xFF9E9E9E),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = practice.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = practice.desc,
                    fontSize = 16.sp,
                    color = Color(0xFF616161),
                    modifier = Modifier.padding(bottom = 16.dp),
                    lineHeight = 24.sp
                )

                if (practice.cover.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(LocalContext.current)
                                    .data(practice.cover)
                                    .build()
                            ),
                            contentDescription = "Обложка",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                FormattedTextContent(
                    htmlContent = practice.content,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Комментарии",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            CommentForm(
                practiceId = practice.id,
                commentRepository = commentRepository,
                authRepository = authRepository,
                onCommentAdded = onCommentAdded
            )
        }

        if (isLoadingComments) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    mentalpro.mentalmobile.ui.components.LoadingIndicator()
                }
            }
        } else if (comments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = "Пока нет комментариев. Будьте первым!",
                        modifier = Modifier.padding(24.dp),
                        fontSize = 14.sp,
                        color = Color(0xFF9E9E9E),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(comments) { comment ->
                CommentItem(
                    comment = comment,
                    commentRepository = commentRepository,
                    authRepository = authRepository,
                    onCommentDeleted = onCommentDeleted
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Форматирует Firestore Timestamp в читаемую строку даты
 */
fun formatDate(timestamp: Timestamp): String {
    val date = timestamp.toDate()
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("ru", "RU"))
    return dateFormat.format(date)
}
