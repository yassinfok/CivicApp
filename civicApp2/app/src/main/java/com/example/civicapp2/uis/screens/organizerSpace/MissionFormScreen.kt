package com.example.civicapp2.uis.screens.organizerSpace

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.civicapp2.data.models.Mission
import com.example.civicapp2.uis.screens.components.MissionFormDateTimeFields

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionFormScreen(
    organizerId: String,
    initialMission: Mission? = null,
    isLoading: Boolean,
    error: String?,
    isEdit: Boolean,
    onBack: () -> Unit,
    onSave: (Mission) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialMission?.title ?: "") }
    var description by remember { mutableStateOf(initialMission?.description ?: "") }
    var location by remember { mutableStateOf(initialMission?.location ?: "") }

    var beginTimestamp by remember { mutableStateOf(initialMission?.beginDate ?: System.currentTimeMillis()) }
    var endTimestamp by remember { mutableStateOf(initialMission?.endDate ?: System.currentTimeMillis()) }
    var maxParticipantsText by remember { mutableStateOf(initialMission?.maxParticipants?.toString() ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Edit mission" else "Create mission",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Back",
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
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            if (error != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                ) {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                title,
                onValueChange = { title = it },
                label = { Text("Mission title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                enabled = !isLoading
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Mission dates",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            MissionFormDateTimeFields(
                "Begin date",
                "Begin time",
                beginTimestamp
            ) { beginTimestamp = it }
            MissionFormDateTimeFields(
                "End date",
                "End time",
                endTimestamp
            ) { endTimestamp = it }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                maxParticipantsText,
                onValueChange = { maxParticipantsText = it },
                label = { Text("Max participants (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val max = maxParticipantsText.toIntOrNull()
                        val mission = (initialMission ?: Mission()).copy(
                            title = title.trim(),
                            description = description.trim(),
                            organizerId = organizerId,
                            location = location.trim(),
                            beginDate = beginTimestamp,
                            endDate = endTimestamp,
                            maxParticipants = max
                        )
                        onSave(mission)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading && title.isNotBlank() && description.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(if (isEdit) "Save changes" else "Create mission")
                    }
                }
            }

            if (isEdit && onDelete != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete mission")
                }
            }
        }
    }
}
