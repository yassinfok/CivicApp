package com.example.civicapp2.uis.screens.components


import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.civicapp2.utils.TimestampUtils
import java.util.Calendar

@Composable
fun MissionFormDateTimeFields(
    labelDate: String = "Begin date",
    labelTime: String = "Begin time",
    timestamp: Long,
    onTimestampChange: (Long) -> Unit
) {
    val context = LocalContext.current

    val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }

    var displayDate by remember { mutableStateOf(TimestampUtils.formatTimestamp(timestamp, "yyyy-MM-dd")) }
    var displayTime by remember { mutableStateOf(TimestampUtils.formatTimestamp(timestamp, "HH:mm")) }

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            onTimestampChange(calendar.timeInMillis)
            displayDate = TimestampUtils.formatTimestamp(calendar.timeInMillis, "yyyy-MM-dd")
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePicker = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            onTimestampChange(calendar.timeInMillis)
            displayTime = TimestampUtils.formatTimestamp(calendar.timeInMillis, "HH:mm")
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = displayDate,
                onValueChange = {},
                modifier = Modifier.weight(1f),
                label = { Text(labelDate) },
                readOnly = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { datePicker.show() }) {
                        Icon(
                            Icons.Filled.DateRange,
                            contentDescription = "Select date",
                            tint = Color(0xFF2E7D32)
                        )
                    }
                }
            )
            OutlinedTextField(
                value = displayTime,
                onValueChange = {},
                modifier = Modifier.weight(1f),
                label = { Text(labelTime) },
                readOnly = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { timePicker.show() }) {
                        Icon(
                            Icons.Filled.DateRange,
                            contentDescription = "Select time",
                            tint = Color(0xFF2E7D32)
                        )
                    }
                }
            )
        }
    }
}