package com.example.civicapp2

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.civicapp2.data.models.UserRole
import com.example.civicapp2.data.repositories.*
import com.example.civicapp2.navigation.AppNavGraph
import com.example.civicapp2.navigation.Routes
import com.example.civicapp2.uis.theme.CivicAppTheme
import com.example.civicapp2.uis.views.viewFactory.*
import com.example.civicapp2.uis.views.viewModels.*

/**
 * Main activity hosting the Compose application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Enable edge-to-edge display
        setContent {
            CivicAppTheme {
                AppRoot()
            }
        }
    }
}

/**
 * Root Composable of the application.
 * Sets up the NavController, ViewModels, and Scaffold with bottom navigation.
 */
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun AppRoot() {
    Surface(color = MaterialTheme.colorScheme.background) {
        val navController = rememberNavController()

        // Repositories
        val userRepo = UserRepository()
        val missionRepo = MissionRepository()
        val missionParticipantRepo = MissionParticipantRepository()
        val conversationRepo = ConversationRepository()
        val messageRepo = MessageRepository()
        val notificationRepo = NotificationRepository()
        val chatbotRepo = ChatbotRepository()

        // ViewModels
        val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(userRepo))
        val missionViewModel: MissionViewModel = viewModel(
            factory = MissionViewModelFactory(missionRepo, missionParticipantRepo, userRepo)
        )
        val participationViewModel: ParticipationViewModel = viewModel(
            factory = ParticipationViewModelFactory(userRepo, missionRepo, missionParticipantRepo)
        )
        val messagingViewModel: MessagingViewModel = viewModel(
            factory = MessagingViewModelFactory(userRepo, conversationRepo, messageRepo, notificationRepo)
        )
        val notificationsViewModel: NotificationsViewModel = viewModel(
            factory = NotificationsViewModelFactory(userRepo, notificationRepo)
        )
        val profileViewModel: ProfileViewModel = viewModel(
            factory = ProfileViewModelFactory(userRepo))

        val chatViewModel: ChatViewModel = viewModel(
            factory = ChatViewModelFactory(userRepo, conversationRepo, messageRepo, chatbotRepo)
        )

        val authState by authViewModel.uiState.collectAsState()
        val isLoggedIn = authState.currentUser != null
        val user = authState.currentUser
        val isOrganizer = user?.role == UserRole.ORGANIZER

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                // Show bottom navigation only if logged in and not in chat/chatbot screens
                if (isLoggedIn && currentRoute != Routes.CHATBOT && currentRoute?.startsWith(Routes.CHAT) == false) {
                    BottomNavigationBar(
                        currentRoute = currentRoute,
                        isOrganizer = isOrganizer,
                        onHomeClick = { navController.navigate(Routes.HOME) },
                        onParticipationClick = { navController.navigate(Routes.PARTICIPATION) },
                        onMessagingClick = { navController.navigate(Routes.MESSAGING) },
                        onChatbotClick = { navController.navigate(Routes.CHATBOT) },
                        onProfileClick = { navController.navigate(Routes.PROFILE) },
                        onOrganizerClick = { navController.navigate(Routes.ORGANIZER_MISSIONS) }
                    )
                }
            }
        ) {
            AppNavGraph(
                navController = navController,
                authViewModel = authViewModel,
                missionViewModel = missionViewModel,
                participationViewModel = participationViewModel,
                messagingViewModel = messagingViewModel,
                notificationsViewModel = notificationsViewModel,
                profileViewModel = profileViewModel,
                chatViewModel = chatViewModel,
            )
        }
    }
}

/**
 * Bottom navigation bar for the app.
 */
@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    isOrganizer: Boolean,
    onHomeClick: () -> Unit,
    onParticipationClick: () -> Unit,
    onMessagingClick: () -> Unit,
    onChatbotClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOrganizerClick: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = onHomeClick,
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.PARTICIPATION,
            onClick = onParticipationClick,
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Missions") },
            label = { Text("Missions") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CHATBOT,
            onClick = onChatbotClick,
            icon = { Icon(Icons.Default.Face, contentDescription = "Assistant") },
            label = { Text("Assistant") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.MESSAGING,
            onClick = onMessagingClick,
            icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Messages") },
            label = { Text("Messages") }
        )

        if (isOrganizer) {
            NavigationBarItem(
                selected = currentRoute == Routes.ORGANIZER_MISSIONS,
                onClick = onOrganizerClick,
                icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Organizer") },
                label = { Text("Organizer") }
            )
        }

        NavigationBarItem(
            selected = currentRoute == Routes.PROFILE,
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

/**
 * Simple greeting composable used for previews.
 */
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

/**
 * Preview of the Greeting composable.
 */
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CivicAppTheme {
        Greeting("Android")
    }
}
