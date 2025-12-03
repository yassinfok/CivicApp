package com.example.civicapp2.uis.screens.organizerSpace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.civicapp2.uis.screens.components.MissionCard
import com.example.civicapp2.uis.views.viewModels.MissionViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizerMissionsScreen(
    missionViewModel: MissionViewModel,
    organizerName: String?,
    onBack: () -> Unit,
    onCreateMissionClick: () -> Unit,
    onOpenMissionDetails: () -> Unit
) {
    val state by missionViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { missionViewModel.loadOrganizerMissions() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = organizerName?.let { "My missions" } ?: "My missions",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onCreateMissionClick) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Create mission",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateMissionClick,
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create mission")
            }
        }
    ) { innerPadding ->
        if (state.missions.isEmpty()) {
            OrganizerMissionsEmptyState(Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${state.missions.size} mission${if (state.missions.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF2E7D32)
                    )
                }

                items(state.missions) { mission ->
                    MissionCard(
                        mission = mission,
                        onClick = {
                            missionViewModel.selectMission(mission)
                            onOpenMissionDetails()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrganizerMissionsEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(16.dp)),
            color = Color(0xFF43A047).copy(alpha = 0.2f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text("Create First Mission", fontSize = 40.sp)            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No missions created yet",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap the + button to create your first environmental mission!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}