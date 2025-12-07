package mentalpro.mentalmobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mentalpro.mentalmobile.data.AuthResult
import mentalpro.mentalmobile.data.FirebaseAuthRepository
import mentalpro.mentalmobile.data.UserRepository

@Composable
fun SettingsScreen(
    authRepository: FirebaseAuthRepository,
    isDarkTheme: Boolean,
    isDynamicColor: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentUser by remember { mutableStateOf(authRepository.currentUser) }
    var isLoggedIn by remember { mutableStateOf(authRepository.isUserLoggedIn) }
    var currentDarkTheme by remember { mutableStateOf(isDarkTheme) }
    var currentDynamicColor by remember { mutableStateOf(isDynamicColor) }
    
    val userRepository = remember { UserRepository() }
    var username by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var isUpdatingUsername by remember { mutableStateOf(false) }
    var usernameError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authRepository.addAuthStateListener { auth ->
            currentUser = auth.currentUser
            isLoggedIn = auth.currentUser != null
            if (auth.currentUser == null) {
                username = ""
                usernameInput = ""
            }
        }
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            val profile = userRepository.getCurrentUserProfile()
            username = profile?.username ?: currentUser?.displayName ?: ""
            usernameInput = username
        } else {
            username = ""
            usernameInput = ""
        }
    }

    LaunchedEffect(isDarkTheme) {
        currentDarkTheme = isDarkTheme
    }
    LaunchedEffect(isDynamicColor) {
        currentDynamicColor = isDynamicColor
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Аккаунт",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                if (isLoggedIn && currentUser != null) {
                    Column {
                        Text(
                            text = "Email:",
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = currentUser!!.email ?: "Не указан",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        Text(
                            text = "Имя пользователя:",
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray,
                        )

                        TextField(
                            value = usernameInput,
                            onValueChange = { 
                                usernameInput = it
                                usernameError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            placeholder = { Text("Имя пользователя") },
                            enabled = !isUpdatingUsername,
                            isError = usernameError != null,
                            supportingText = if (usernameError != null) {
                                { Text(usernameError!!) }
                            } else null,
                            singleLine = true
                        )
                        
                        Button(
                            onClick = {
                                if (usernameInput.isBlank()) {
                                    usernameError = "Имя пользователя не может быть пустым"
                                    return@Button
                                }
                                if (usernameInput == username) {
                                    return@Button
                                }
                                
                                isUpdatingUsername = true
                                usernameError = null
                                
                                CoroutineScope(Dispatchers.Main).launch {
                                    val result = userRepository.updateUsername(usernameInput)
                                    isUpdatingUsername = false
                                    
                                    when {
                                        result.isSuccess -> {
                                            username = usernameInput
                                        }
                                        result.isFailure -> {
                                            usernameError = result.exceptionOrNull()?.message ?: "Ошибка при обновлении имени"
                                            usernameInput = username
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            enabled = !isUpdatingUsername && usernameInput.isNotBlank() && usernameInput != username
                        ) {
                            if (isUpdatingUsername) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Сохранить имя пользователя")
                            }
                        }
                        
                        androidx.compose.material3.Button(
                            onClick = {
                                CoroutineScope(Dispatchers.Main).launch {
                                    authRepository.logout()
                                    isLoggedIn = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFFE74C3C)
                            )
                        ) {
                            Text("Выйти из аккаунта")
                        }
                    }
                } else {
                    androidx.compose.material3.Button(
                        onClick = onNavigateToAuth,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Войти в аккаунт")
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Настройки приложения",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Theme Toggle
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Тёмная тема",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Использовать тёмную цветовую схему",
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray
                        )
                    }
                    Switch(
                        checked = currentDarkTheme,
                        onCheckedChange = { checked ->
                            currentDarkTheme = checked
                            onThemeChanged(checked)
                        }
                    )
                }

                androidx.compose.material3.Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Dynamic Color Toggle
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Динамические цвета",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Использовать цвета системы (Android 12+)",
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray
                        )
                    }
                    Switch(
                        checked = currentDynamicColor,
                        onCheckedChange = { checked ->
                            currentDynamicColor = checked
                            onDynamicColorChanged(checked)
                        }
                    )
                }
            }
        }
    }
}

