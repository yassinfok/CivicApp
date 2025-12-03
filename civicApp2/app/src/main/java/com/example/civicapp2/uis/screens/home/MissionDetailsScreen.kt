package com.example.civicapp2.uis.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.civicapp2.uis.views.viewModels.AuthViewModel
import com.example.civicapp2.uis.views.viewModels.MessagingViewModel
import com.example.civicapp2.uis.views.viewModels.MissionViewModel
import com.example.civicapp2.utils.TimestampUtils
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionDetailsScreen(
    messagingViewModel: MessagingViewModel,
    missionId: String,
    missionViewModel: MissionViewModel,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onJoinClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onMessageUser: (String, String) -> Unit
) {
    val state by missionViewModel.uiState.collectAsState()
    val authState by authViewModel.uiState.collectAsState()
    val mission = state.selectedMission
    val isJoined = state.isUserParticipating ?: false

    LaunchedEffect(missionId) {
        missionViewModel.loadMissionDetails(missionId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = mission?.title ?: "Mission details",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when {
                state.isLoading && mission == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                mission == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.error ?: "Mission not found.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Column {
                                Text(
                                    text = mission.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                AssistChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            mission.status.name
                                                .lowercase()
                                                .replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = Color(0xFF43A047).copy(alpha = 0.2f),
                                        labelColor = Color(0xFF2E7D32)
                                    )
                                )
                            }
                        }

                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (mission.location.isNotBlank()) {
                                    InfoCard(
                                        icon = Icons.Default.LocationOn,
                                        title = "Location",
                                        value = mission.location
                                    )
                                }

                                if (mission.beginDate > 0) {
                                    val startTime = TimestampUtils.formatTimestamp(mission.beginDate, "MMM dd, yyyy HH:mm")
                                    InfoCard(
                                        icon = Icons.Default.Info,
                                        title = "Start time",
                                        value = startTime
                                    )

                                    val now = System.currentTimeMillis()
                                    if (mission.beginDate > now) {
                                        val diff = mission.beginDate - now
                                        val hours = TimeUnit.MILLISECONDS.toHours(diff)
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp)),
                                            color = Color(0xFF43A047).copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = " Starts in: ${hours}h ${minutes}m",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF2E7D32),
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }

                                if (mission.endDate > 0) {
                                    val endTime = TimestampUtils.formatTimestamp(mission.endDate, "MMM dd, yyyy HH:mm")
                                    InfoCard(
                                        icon = Icons.Default.Info,
                                        title = "End time",
                                        value = endTime
                                    )
                                }

                                val participantText = if (mission.maxParticipants != null)
                                    "${mission.currentParticipantsCount}/${mission.maxParticipants}"
                                else
                                    "${mission.currentParticipantsCount}"

                                InfoCard(
                                    icon = Icons.Default.Favorite,
                                    title = "Volunteers",
                                    value = participantText
                                )
                            }
                        }

                        item {
                            Column {
                                Text(
                                    text = "About this mission",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp)),
                                    color = Color(0xFF2E7D32).copy(alpha = 0.05f)
                                ) {
                                    Text(
                                        text = mission.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        missionViewModel.getUserByMissionId(missionId) { owner ->
                                            if (owner != null && owner.id != authState.currentUser?.id) {
                                                messagingViewModel.loadUserById(owner.id) { user ->
                                                    if (user != null) {
                                                        if (isJoined) {
                                                            missionViewModel.leaveSelectedMission()
                                                            onLeaveClick()
                                                            missionViewModel.loadMissionDetails(missionId)
                                                        } else {
                                                            missionViewModel.joinSelectedMission()
                                                            onJoinClick()
                                                            missionViewModel.loadMissionDetails(missionId)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2E7D32)
                                    )
                                ) {
                                    if (state.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text(
                                            if (isJoined) "Leave mission" else "Join mission",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        missionViewModel.getUserByMissionId(missionId) { owner ->
                                            if (owner != null && owner.id != authState.currentUser?.id) {
                                                messagingViewModel.loadUserById(owner.id) { user ->
                                                    if (user != null) {
                                                        onMessageUser(user.id, user.name)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF2E7D32)
                                    )
                                ) {
                                    Text(
                                        "Message organizer",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                tint = Color(0xFF2E7D32)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}