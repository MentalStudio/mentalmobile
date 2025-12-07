package mentalpro.mentalmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mentalpro.mentalmobile.data.FirebaseAuthRepository
import mentalpro.mentalmobile.data.MoodRepository
import mentalpro.mentalmobile.data.ThemePreferences
import mentalpro.mentalmobile.data.UserRepository
import mentalpro.mentalmobile.ui.navigation.BottomNavigationBar
import mentalpro.mentalmobile.ui.screens.HomeScreen
import mentalpro.mentalmobile.ui.screens.LoginScreen
import mentalpro.mentalmobile.ui.screens.RegisterScreen
import mentalpro.mentalmobile.ui.screens.SettingsScreen
import mentalpro.mentalmobile.ui.theme.MentalMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themePreferences = remember { ThemePreferences(this) }
            val isDarkTheme = remember { mutableStateOf(themePreferences.isDarkTheme()) }
            val isDynamicColor = remember { mutableStateOf(themePreferences.isDynamicColor()) }

            MentalMobileTheme(
                darkTheme = isDarkTheme.value,
                dynamicColor = isDynamicColor.value
            ) {
                MainApp(
                    isDarkTheme = isDarkTheme.value,
                    isDynamicColor = isDynamicColor.value,
                    onThemeChanged = { dark ->
                        isDarkTheme.value = dark
                        themePreferences.setDarkTheme(dark)
                    },
                    onDynamicColorChanged = { enabled ->
                        isDynamicColor.value = enabled
                        themePreferences.setDynamicColor(enabled)
                    }
                )
            }
        }
    }
}

@Composable
fun MainApp(
    isDarkTheme: Boolean,
    isDynamicColor: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val moodRepository = remember { MoodRepository(context) }
    val authRepository = remember { FirebaseAuthRepository() }
    
    var isLoggedIn by remember { mutableStateOf(authRepository.isUserLoggedIn) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSplash by remember { mutableStateOf(true) }

    // Check auth state
    LaunchedEffect(Unit) {
        authRepository.addAuthStateListener { auth ->
            isLoggedIn = auth.currentUser != null
        }
        
        // Show splash screen for 2 seconds
        kotlinx.coroutines.delay(2000)
        showSplash = false
    }
    
    if (showSplash) {
        mentalpro.mentalmobile.ui.components.SplashScreen(
            modifier = modifier.fillMaxSize()
        )
        return
    }

    // Main app flow
    Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                mentalpro.mentalmobile.ui.components.AppHeader(
                    onAuthClick = {
                        navController.navigate("auth")
                    }
                )
            },
            bottomBar = {
                BottomNavigationBar(navController = navController)
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(moodRepository = moodRepository, isDarkTheme = isDarkTheme)
                }
                composable("practices") {
                    mentalpro.mentalmobile.ui.screens.PracticesScreen(navController = navController)
                }
                composable(
                    route = "practice/{practiceId}",
                    arguments = listOf(
                        navArgument("practiceId") { type = androidx.navigation.NavType.StringType }
                    )
                ) { backStackEntry ->
                    val practiceId = backStackEntry.arguments?.getString("practiceId") ?: ""
                    mentalpro.mentalmobile.ui.screens.PracticeDetailScreen(
                        practiceId = practiceId,
                        navController = navController
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        authRepository = authRepository,
                        isDarkTheme = isDarkTheme,
                        isDynamicColor = isDynamicColor,
                        onThemeChanged = onThemeChanged,
                        onDynamicColorChanged = onDynamicColorChanged,
                        onNavigateToAuth = {
                            navController.navigate("auth")
                        }
                    )
                }
                composable("auth") {
                    mentalpro.mentalmobile.ui.screens.AuthScreen(
                        authRepository = authRepository,
                        onAuthSuccess = {
                            navController.popBackStack()
                        },
                        onNavigateToRegister = {
                            navController.navigate("register")
                        }
                    )
                }
                composable("register") {
                    RegisterScreen(
                        onRegisterClick = { name, email, password ->
                            isLoading = true
                            errorMessage = null
                            CoroutineScope(Dispatchers.Main).launch {
                                val result = authRepository.register(email, password, name)
                                isLoading = false
                                when (result) {
                                    is mentalpro.mentalmobile.data.AuthResult.Success -> {
                                        // Initialize user profile in Firestore
                                        result.user?.let { user ->
                                            val userRepository = UserRepository()
                                            userRepository.initializeUserProfileIfNeeded(user)
                                        }
                                        navController.popBackStack("auth", inclusive = false)
                                    }
                                    is mentalpro.mentalmobile.data.AuthResult.Error -> {
                                        errorMessage = result.message
                                    }
                                }
                            }
                        },
                        onNavigateToLogin = {
                            navController.navigate("auth") {
                                popUpTo("auth") { inclusive = true }
                            }
                        },
                        isLoading = isLoading,
                        errorMessage = errorMessage
                    )
                }
            }
        }
    }

