@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.GameRepository
import com.example.mobilecourseproject.data.GameStatus
import com.example.mobilecourseproject.data.SettingsRepository
import com.example.mobilecourseproject.data.SortOrder
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme

/**
 * activity – Settings.
 * dark mode, sort order, and data management.
 */
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileCourseProjectTheme(darkTheme = SettingsRepository.darkMode) {
                SettingsScreen(
                    onBack = { finish() },
                    onOpenHelp = { startActivity(Intent(this, HelpActivity::class.java)) }
                )
            }
        }
    }
}

/** which conf dialog is open, if any. */
private enum class PendingAction { CLEAR_FINISHED, RESET }

@Composable
fun SettingsScreen(onBack: () -> Unit, onOpenHelp: () -> Unit) {
    val context = LocalContext.current
    var pendingAction by remember { mutableStateOf<PendingAction?>(null) }
    val finishedCount = GameRepository.games.count { it.status == GameStatus.FINISHED }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Preferences") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Back") } },
                actions = {
                    IconButton(onClick = onOpenHelp) {
                        Icon(painterResource(R.drawable.ic_help), contentDescription = "Help")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // look
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark mode", style = MaterialTheme.typography.titleMedium)
                        Text("Use a dark theme on every screen", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = SettingsRepository.darkMode,
                        onCheckedChange = { SettingsRepository.updateDarkMode(it) }
                    )
                }
            }

            // sort
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sort games by", style = MaterialTheme.typography.titleMedium)
                    SortOrder.entries.forEach { order ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = SettingsRepository.sortOrder == order,
                                    onClick = { SettingsRepository.updateSortOrder(order) },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = SettingsRepository.sortOrder == order,
                                onClick = null // the whole row handles the click
                            )
                            Text(order.label, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }

            // prefs
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium)

                    PreferenceSwitch(
                        title = "Show stats on Home",
                        description = "Show the progress summary card at the top of the list",
                        checked = SettingsRepository.showStats,
                        onCheckedChange = { SettingsRepository.updateShowStats(it) }
                    )
                }
            }

            // data
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Data", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${GameRepository.games.size} games tracked, $finishedCount finished",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = { pendingAction = PendingAction.CLEAR_FINISHED },
                        enabled = finishedCount > 0,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Clear finished games") }
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = { pendingAction = PendingAction.RESET },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Reset to sample games") }
                }
            }

            OutlinedButton(onClick = onOpenHelp, modifier = Modifier.fillMaxWidth()) {
                Text("Help & how to use this app")
            }

            Text(
                "Game Progress Tracker v1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    when (pendingAction) {
        PendingAction.CLEAR_FINISHED -> ConfirmDialog(
            title = "Clear finished games?",
            message = "This removes $finishedCount finished game(s).",
            onConfirm = {
                val removed = GameRepository.clearFinished()
                Toast.makeText(context, "Removed $removed game(s)", Toast.LENGTH_SHORT).show()
                pendingAction = null
            },
            onDismiss = { pendingAction = null }
        )
        PendingAction.RESET -> ConfirmDialog(
            title = "Reset all games?",
            message = "Your list will be replaced with the sample games.",
            onConfirm = {
                GameRepository.resetToSampleData()
                Toast.makeText(context, "Sample games restored", Toast.LENGTH_SHORT).show()
                pendingAction = null
            },
            onDismiss = { pendingAction = null }
        )
        null -> Unit
    }
}

/** row with a title, a short description and an on/off switch. */
@Composable
private fun PreferenceSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
