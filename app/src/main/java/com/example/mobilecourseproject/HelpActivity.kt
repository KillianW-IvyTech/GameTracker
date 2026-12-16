@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject

import android.os.Bundle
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.SettingsRepository
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme

/**
 * help screen – opened from the ?
 * what the app is for and how to use each screen.
 */
class HelpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileCourseProjectTheme(darkTheme = SettingsRepository.darkMode) {
                HelpScreen(onBack = { finish() })
            }
        }
    }
}

/** section of the help page, heading and list of points. */
private data class HelpSection(val title: String, val points: List<String>)

private val helpSections = listOf(
    HelpSection(
        title = "Home screen",
        points = listOf(
            "See every game you're tracking, with its status and a progress bar.",
            "The stats card shows how many games you have, how many you're playing, your completion rate and total hours.",
            "Type in the search bar to find a game by title or platform.",
            "Tap a filter chip (All, Backlog, Playing, Finished) to show only those games."
        )
    ),
    HelpSection(
        title = "Adding a game",
        points = listOf(
            "Tap \"+ Add Game\" in the bottom corner.",
            "Enter a title (required), then pick a platform, status, progress, hours played and rating.",
            "Tap \"Add Game\" to save it. It appears on the Home screen right away."
        )
    ),
    HelpSection(
        title = "Updating your progress",
        points = listOf(
            "Tap a game card on Home to open its details.",
            "Drag the slider, or tap \"+10% progress\".",
            "Use +1 / −1 to log hours played.",
            "Tap the stars to rate the game. Tap the same star again to clear the rating.",
            "Tap Edit to change any detail, or Delete to remove the game."
        )
    ),
    HelpSection(
        title = "Game notes",
        points = listOf(
            "Open a game and scroll to \"Game Notes\".",
            "Type a note and tap \"Add Note\". Each note is saved with the date and time.",
            "Tap Edit to change a note, or Delete to remove it.",
            "Games with notes show a 📝 count on the Home screen."
        )
    ),
    HelpSection(
        title = "How status works",
        points = listOf(
            "Backlog: games you want to play but haven't started.",
            "Playing: games you're currently playing through.",
            "Finished: games you've completed."
        )
    ),
    HelpSection(
        title = "Settings & Preferences",
        points = listOf(
            "Tap the gear icon on Home to open Settings.",
            "Turn on dark mode, change how games are sorted, and hide or show the stats.",
            "Clear all finished games, or reset the list.",
            "Your games and settings are saved automatically, even after closing the app."
        )
    )
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Back") } }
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
            // Purpose
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "What is this app for?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "This Video Game Progress Tracker helps you keep track of the video games you want " +
                            "to play, are playing, and have finished. Log your progress and hours, " +
                            "rate games, and let the app pick what to play next, all so your catalog " +
                            "never gets out of control.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Text("How to use it", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            helpSections.forEach { section ->
                HelpSectionCard(section)
            }

            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Got it!")
            }
        }
    }
}

@Composable
private fun HelpSectionCard(section: HelpSection) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            section.points.forEach { point ->
                Row {
                    Text("•", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HelpScreenPreview() {
    MobileCourseProjectTheme(dynamicColor = false) {
        HelpScreen(onBack = {})
    }
}
