package com.example.civicapp2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import com.example.civicapp2.data.models.NotificationType
import com.example.civicapp2.uis.screens.auth.LoginScreen
import com.example.civicapp2.uis.screens.auth.SignupScreen
import com.example.civicapp2.uis.screens.home.HomeScreen
import com.example.civicapp2.uis.screens.home.MissionDetailsScreen
import com.example.civicapp2.uis.screens.home.MissionListScreen
import com.example.civicapp2.uis.screens.messaging.ChatScreen
import com.example.civicapp2.uis.screens.messaging.ChatbotScreen
import com.example.civicapp2.uis.screens.messaging.MessagingScreen
import com.example.civicapp2.uis.screens.notifications.NotificationsScreen
import com.example.civicapp2.uis.screens.organizerSpace.MissionFormScreen
import com.example.civicapp2.uis.screens.organizerSpace.OrganizerMissionDetailsScreen
import com.example.civicapp2.uis.screens.organizerSpace.OrganizerMissionsScreen
import com.example.civicapp2.uis.screens.participation.ParticipationScreen
import com.example.civicapp2.uis.screens.profile.ProfileScreen
import com.example.civicapp2.uis.views.viewModels.*

/**
 * Composable that sets up the main navigation graph for the app.
 *
 * This includes routes for:
 * - Authentication (Login / Signup)
 * - Home screen
 * - Missions (list, details, organizer management)
 * - Messaging (user-to-user and chatbot)
 * - Notifications
 * - Participation
 * - Profile
 *
 * @param navController Optional [NavHostController]; if not provided, a new one is created.
 * @param authViewModel [AuthViewModel] used for authentication state and actions.
 * @param missionViewModel [MissionViewModel] used for mission data and operations.
 * @param participationViewModel [ParticipationViewModel] used for managing user's participations.
 * @param messagingViewModel [MessagingViewModel] used for chat functionality.
 * @param notificationsViewModel [NotificationsViewModel] used for notifications data and actions.
 * @param profileViewModel [ProfileViewModel] used for profile management.
 * @param chatViewModel [ChatViewModel] used for chatbot interactions.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    missionViewModel: MissionViewModel,
    participationViewModel: ParticipationViewModel,
    messagingViewModel: MessagingViewModel,
    notificationsViewModel: NotificationsViewModel,
    profileViewModel: ProfileViewModel,
    chatViewModel: ChatViewModel,
) {
    // Observe authentication state to determine start destination
    val authState by authViewModel.uiState.collectAsState()
    val startDest = if (authState.currentUser != null) Routes.HOME else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDest
    ) {
        // ----------------- AUTH -----------------
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate(Routes.SIGNUP) }
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                authViewModel = authViewModel,
                onSignupSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ----------------- HOME -----------------
        composable(Routes.HOME) {
            HomeScreen(
                authViewModel = authViewModel,
                missionViewModel = missionViewModel,
                onMissionClick = { mission -> navController.navigate("${Routes.MISSION_DETAILS}/${mission.id}") },
                onSeeAllMissions = { navController.navigate(Routes.MISSIONS) },
                onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // ----------------- MISSIONS -----------------
        composable(Routes.MISSIONS) {
            MissionListScreen(
                missionViewModel = missionViewModel,
                onBack = { navController.popBackStack() },
                onMissionClick = { mission -> navController.navigate("${Routes.MISSION_DETAILS}/${mission.id}") }
            )
        }

        composable(
            route = "${Routes.MISSION_DETAILS}/{missionId}",
            arguments = listOf(navArgument("missionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val missionId = backStackEntry.arguments?.getString("missionId") ?: return@composable
            val participationState by participationViewModel.uiState.collectAsState()

            LaunchedEffect(Unit) { participationViewModel.loadMyMissions() }

            val isJoined = participationState.missions.any { it.id == missionId }
            LaunchedEffect(missionId, isJoined) { missionViewModel.setInitialParticipation(isJoined) }

            MissionDetailsScreen(
                messagingViewModel = messagingViewModel,
                missionId = missionId,
                missionViewModel = missionViewModel,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onJoinClick = { participationViewModel.loadMyMissions() },
                onLeaveClick = { participationViewModel.loadMyMissions() },
                onMessageUser = { userId, userName -> navController.navigate("${Routes.CHAT}/$userId/$userName") }
            )
        }

        composable(Routes.PARTICIPATION) {
            ParticipationScreen(
                participationViewModel = participationViewModel,
                onBack = { navController.popBackStack() },
                onMissionClick = { mission -> navController.navigate("${Routes.MISSION_DETAILS}/${mission.id}") }
            )
        }

        // ----------------- MESSAGING -----------------
        composable(Routes.MESSAGING) {
            MessagingScreen(
                messagingViewModel = messagingViewModel,
                onBack = { navController.popBackStack() },
                onOpenChat = { user -> navController.navigate("${Routes.CHAT}/${user.id}/${user.name}") }
            )
        }

        composable(
            route = "${Routes.CHAT}/{otherUserId}/{otherUserName}",
            arguments = listOf(
                navArgument("otherUserId") { type = NavType.StringType },
                navArgument("otherUserName") { type = NavType.StringType }
            )
        ) { entry ->
            val otherUserId = entry.arguments?.getString("otherUserId") ?: ""
            val otherUserName = entry.arguments?.getString("otherUserName") ?: ""
            val currentUserId = authState.currentUser?.id ?: ""

            LaunchedEffect(otherUserId) { messagingViewModel.initUserChat(otherUserId) }

            ChatScreen(
                otherUserName = otherUserName,
                currentUserId = currentUserId,
                messagingViewModel = messagingViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CHATBOT) {
            val currentUserId = authState.currentUser?.id ?: ""
            ChatbotScreen(
                chatViewModel = chatViewModel,
                currentUserId = currentUserId,
                onBack = { navController.popBackStack() }
            )
        }

        // ----------------- NOTIFICATIONS -----------------
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                notificationsViewModel = notificationsViewModel,
                onBack = { navController.popBackStack() },
                onOpenNotification = { notif ->
                    when (notif.type) {
                        NotificationType.MISSION_UPDATED,
                        NotificationType.PARTICIPANT_JOINED,
                        NotificationType.PARTICIPANT_LEFT -> {
                            notif.missionId?.let { missionId ->
                                navController.navigate("${Routes.NOTIFICATION_MISSION}/$missionId")
                            }
                        }
                        NotificationType.MESSAGE_RECEIVED -> {
                            notif.conversationId?.let { conversationId ->
                                val currentUserId = authState.currentUser?.id ?: return@let
                                messagingViewModel.resolveConversationAndNavigate(
                                    conversationId = conversationId,
                                    currentUserId = currentUserId,
                                    notificationId = notif.id,
                                    onNavigate = { otherUserId, otherUserName ->
                                        navController.navigate("${Routes.CHAT}/$otherUserId/$otherUserName")
                                    },
                                    onNotificationDeleted = {
                                        notificationsViewModel.deleteNotification(notif.id)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }

        composable(
            route = "${Routes.NOTIFICATION_MISSION}/{missionId}",
            arguments = listOf(navArgument("missionId") { type = NavType.StringType })
        ) { entry ->
            val missionId = entry.arguments?.getString("missionId") ?: return@composable
            val participationState by participationViewModel.uiState.collectAsState()

            LaunchedEffect(missionId) {
                participationViewModel.loadMyMissions()
                missionViewModel.setInitialParticipation(
                    participationState.missions.any { it.id == missionId }
                )
            }

            MissionDetailsScreen(
                missionId = missionId,
                messagingViewModel = messagingViewModel,
                missionViewModel = missionViewModel,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onJoinClick = { participationViewModel.loadMyMissions() },
                onLeaveClick = { participationViewModel.loadMyMissions() },
                onMessageUser = { userId, userName -> navController.navigate("${Routes.CHAT}/$userId/$userName") }
            )
        }

        // ----------------- PROFILE -----------------
        composable(Routes.PROFILE) {
            ProfileScreen(
                profileViewModel = profileViewModel,
                onBack = { navController.popBackStack() },
                onAccountDeleted = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // ----------------- ORGANIZER -----------------
        composable(Routes.ORGANIZER_MISSIONS) {
            val organizerName = authState.currentUser?.name
            OrganizerMissionsScreen(
                missionViewModel = missionViewModel,
                organizerName = organizerName,
                onBack = { navController.popBackStack() },
                onCreateMissionClick = { navController.navigate(Routes.ORGANIZER_MISSION_FORM_CREATE) },
                onOpenMissionDetails = { navController.navigate("${Routes.ORGANIZER_MISSION_DETAILS}/{missionId}".replace("{missionId}", "placeholder")) }
            )
        }

        composable(
            route = "${Routes.ORGANIZER_MISSION_DETAILS}/{missionId}",
            arguments = listOf(navArgument("missionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val missionId = backStackEntry.arguments?.getString("missionId") ?: return@composable
            LaunchedEffect(missionId) { missionViewModel.loadMissionDetails(missionId) }

            OrganizerMissionDetailsScreen(
                profileViewModel = profileViewModel,
                missionViewModel = missionViewModel,
                messagingViewModel = messagingViewModel,
                onBack = { navController.popBackStack() },
                onEditClickNavigate = { navController.navigate("${Routes.ORGANIZER_MISSION_FORM_EDIT}/$missionId") },
                onMessageUser = { userId, userName -> navController.navigate("${Routes.CHAT}/$userId/$userName") }
            )
        }

        composable(Routes.ORGANIZER_MISSION_FORM_CREATE) {
            val organizerId = authState.currentUser?.id ?: ""
            MissionFormScreen(
                organizerId = organizerId,
                initialMission = null,
                isLoading = false,
                error = null,
                isEdit = false,
                onBack = { navController.popBackStack() },
                onSave = { mission -> missionViewModel.createMissionAsOrganizer(mission) { navController.popBackStack() } },
                onDelete = null
            )
        }

        composable(
            route = "${Routes.ORGANIZER_MISSION_FORM_EDIT}/{missionId}",
            arguments = listOf(navArgument("missionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val missionId = backStackEntry.arguments?.getString("missionId") ?: return@composable
            val organizerId = authState.currentUser?.id ?: ""
            val selectedMission = missionViewModel.uiState.collectAsState().value.selectedMission

            MissionFormScreen(
                organizerId = organizerId,
                initialMission = selectedMission,
                isLoading = false,
                error = null,
                isEdit = true,
                onBack = { navController.popBackStack() },
                onSave = { mission -> missionViewModel.updateMissionFromOrganizer(missionId, mission) { navController.popBackStack() } },
                onDelete = { missionViewModel.deleteSelectedMission { navController.popBackStack() } }
            )
        }
    }
}
