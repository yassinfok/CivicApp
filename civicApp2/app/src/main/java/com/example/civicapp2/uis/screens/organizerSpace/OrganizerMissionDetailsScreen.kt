package com.example.civicapp2.uis.screens.organizerSpace

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.civicapp2.data.models.Mission
import com.example.civicapp2.data.models.MissionStatus
import com.example.civicapp2.data.models.User
import com.example.civicapp2.uis.views.viewModels.MessagingViewModel
import com.example.civicapp2.uis.views.viewModels.MissionViewModel
import com.example.civicapp2.uis.views.viewModels.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizerMissionDetailsScreen(
    profileViewModel: ProfileViewModel,
    missionViewModel: MissionViewModel,
    messagingViewModel: MessagingViewModel,
    onBack: () -> Unit,
    onEditClickNavigate: () -> Unit,
    onMessageUser: (String, String) -> Unit
) {
    val state by missionViewModel.uiState.collectAsState()
    val mission: Mission? = state.selectedMission

    val participants = state.participants
    val participantsLoading = state.participantsIsLoading
    val participantsError = state.participantsError

    var showParticipants by remember { mutableStateOf(false) }

    if (mission == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    LaunchedEffect(mission.id) {
        missionViewModel.loadParticipantsForMission(mission.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        mission.title,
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = mission.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                color = Color(0xFF43A047).copy(alpha = 0.1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Location ${mission.location}", style = MaterialTheme.typography.bodyMedium)
                    Text("Status: ${mission.status}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text(
                text = "About this mission",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(text = mission.description, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Organizer actions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onEditClickNavigate() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    )
                ) {
                    Text("Edit")
                }
                OutlinedButton(
                    onClick = {
                        missionViewModel.deleteSelectedMission { onBack() }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Change status", style = MaterialTheme.typography.titleMedium)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    "OPEN" to MissionStatus.OPEN,
                    "CLOSED" to MissionStatus.CLOSED,
                    "CANCELED" to MissionStatus.CANCELED
                ).forEach { (label, status) ->
                    StatusChip(
                        label = label,
                        targetStatus = status,
                        currentStatus = mission.status,
                        onChangeStatusClick = { newStatus ->
                            val current = missionViewModel.uiState.value.selectedMission ?: return@StatusChip
                            missionViewModel.updateMissionFromOrganizer(
                                current.id,
                                current.copy(status = newStatus)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Participants", style = MaterialTheme.typography.titleMedium)

            OutlinedButton(
                onClick = { showParticipants = !showParticipants },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (showParticipants) "Hide participants" else "Show participants (${participants.size})")
            }

            if (showParticipants) {
                when {
                    participantsLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    participantsError != null -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = participantsError,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    participants.isEmpty() -> {
                        Text("No participants yet.", style = MaterialTheme.typography.bodyMedium)
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            participants.forEach { participation ->
                                ParticipantRow(
                                    userId = participation.userId,
                                    profileViewModel = profileViewModel,
                                    messagingViewModel = messagingViewModel,
                                    missionId = mission.id,
                                    onMessageUser = onMessageUser,
                                    onKickParticipant = { participantId ->
                                        missionViewModel.kickParticipantFromMission(
                                            mission.id,
                                            participantId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParticipantRow(
    userId: String,
    profileViewModel: ProfileViewModel,
    messagingViewModel: MessagingViewModel,
    missionId: String,
    onMessageUser: (String, String) -> Unit,
    onKickParticipant: (String) -> Unit
) {
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(userId) {
        profileViewModel.getUserById(userId) { result ->
            result.onSuccess { u -> user = u }
            result.onFailure { }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = user?.name ?: "Loading...", style = MaterialTheme.typography.bodyMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { user?.let { onMessageUser(userId, it.name) } },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Message", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onKickParticipant(userId) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Remove", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    targetStatus: MissionStatus,
    currentStatus: MissionStatus,
    onChangeStatusClick: (MissionStatus) -> Unit
) {
    val isSelected = currentStatus == targetStatus
    FilterChip(
        selected = isSelected,
        onClick = { if (!isSelected) onChangeStatusClick(targetStatus) },
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF2E7D32),
            selectedLabelColor = Color.White
        )
    )
}