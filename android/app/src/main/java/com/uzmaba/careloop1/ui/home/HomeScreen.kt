package com.uzmaba.careloop1.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.uzmaba.careloop1.data.DemoHomeRepository
import com.uzmaba.careloop1.data.DoseStatus
import com.uzmaba.careloop1.data.HomeData
import com.uzmaba.careloop1.data.ScheduledDose
import com.uzmaba.careloop1.data.Wellbeing
import com.uzmaba.careloop1.ui.theme.CARELOOP1Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    data: HomeData,
    onTaken: (String) -> Unit,
    onSkipped: (String) -> Unit,
    onUndo: (String) -> Unit,
    onSaveCheckIn: (Wellbeing) -> Unit,
    onLogSymptom: () -> Unit,
    modifier: Modifier = Modifier
) {
    // java.time needs API 26, and this app supports API 24.
    val today = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                "Hello",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(today)
            Text("Demo data only", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        CheckInCard(data.savedCheckIn, onSaveCheckIn)

        SectionCard("Today\u2019s medication schedule") {
            if (data.doses.isEmpty()) {
                Text("No medications scheduled for today.")
            }
            data.doses.forEach { dose ->
                DoseRow(dose, onTaken, onSkipped, onUndo)
            }
        }

        Button(
            onClick = onLogSymptom,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text("Open symptom journal")
        }

        SectionCard("Upcoming appointment") {
            val appointment = data.appointment
            if (appointment == null) {
                Text("No upcoming appointment recorded.")
            } else {
                Text(appointment.title)
                Text(appointment.whenText, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Composable
private fun CheckInCard(saved: Wellbeing?, onSave: (Wellbeing) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(saved) }
    var editing by rememberSaveable { mutableStateOf(false) }

    SectionCard("Daily check-in") {
        if (saved != null && !editing) {
            Text("Saved for this demo: ${saved.label}")
            TextButton(onClick = { selected = saved; editing = true }) {
                Text("Edit check-in")
            }
        } else {
            Text("How are you feeling today?")
            Column(Modifier.selectableGroup()) {
                Wellbeing.values().forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = selected == option,
                                onClick = { selected = option },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == option, onClick = null)
                        Text(option.label, Modifier.padding(start = 12.dp))
                    }
                }
            }
            Button(
                enabled = selected != null,
                onClick = {
                    selected?.let(onSave)
                    editing = false
                }
            ) {
                Text("Save check-in")
            }
        }
    }
}

@Composable
private fun DoseRow(
    dose: ScheduledDose,
    onTaken: (String) -> Unit,
    onSkipped: (String) -> Unit,
    onUndo: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(dose.medicationName, style = MaterialTheme.typography.titleMedium)
        Text("${dose.timeText}, ${dose.doseText}")
        Text("Status: ${dose.status.label}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (dose.status == DoseStatus.NOT_RECORDED) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onTaken(dose.id) }) { Text("Taken") }
                OutlinedButton(onClick = { onSkipped(dose.id) }) { Text("Skipped") }
            }
        } else {
            TextButton(onClick = { onUndo(dose.id) }) { Text("Undo") }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F5EF)
@Composable
private fun HomeScreenPreview() {
    CARELOOP1Theme {
        HomeScreen(DemoHomeRepository().homeData.value, {}, {}, {}, {}, {})
    }
}
