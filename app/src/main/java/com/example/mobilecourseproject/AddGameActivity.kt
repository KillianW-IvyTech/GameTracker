@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.GameRepository
import com.example.mobilecourseproject.data.GameStatus
import com.example.mobilecourseproject.data.SettingsRepository
import com.example.mobilecourseproject.ui.components.RatingSelector
import com.example.mobilecourseproject.ui.components.StatusSelector
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme
import kotlin.math.roundToInt

/**
 * activity – add / edit game.
 * Opened with no extra to add a new game, or with a game ID to edit one.
 */
class AddGameActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_GAME_ID = "extra_game_id"

        /** Pass a [gameId] to edit that game; leave it null to add a new one. */
        fun newIntent(context: Context, gameId: Long? = null): Intent =
            Intent(context, AddGameActivity::class.java).apply {
                if (gameId != null) putExtra(EXTRA_GAME_ID, gameId)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val gameId = intent.getLongExtra(EXTRA_GAME_ID, -1L).takeIf { it != -1L }

        setContent {
            MobileCourseProjectTheme(darkTheme = SettingsRepository.darkMode) {
                AddGameScreen(
                    gameId = gameId,
                    onDone = { finish() }
                )
            }
        }
    }
}

private val commonPlatforms = listOf("PC", "PS5", "Xbox", "Switch", "Mobile")

@Composable
fun AddGameScreen(gameId: Long?, onDone: () -> Unit) {
    val existing = gameId?.let { GameRepository.getGame(it) }
    val isEditing = existing != null

    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var platform by rememberSaveable { mutableStateOf(existing?.platform ?: "") }
    var status by rememberSaveable { mutableStateOf(existing?.status ?: GameStatus.BACKLOG) }
    var progress by rememberSaveable { mutableStateOf(existing?.progress?.toFloat() ?: 0f) }
    var hoursText by rememberSaveable { mutableStateOf(existing?.hoursPlayed?.toString() ?: "") }
    var rating by rememberSaveable { mutableStateOf(existing?.rating ?: 0) }
    var notes by rememberSaveable { mutableStateOf(existing?.notes ?: "") }
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    fun save() {
        if (title.isBlank()) {
            showTitleError = true
            return
        }
        val hours = hoursText.toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (existing != null) {
            GameRepository.updateGame(
                existing.copy(
                    title = title.trim(),
                    platform = platform.trim(),
                    status = status,
                    progress = progress.roundToInt(),
                    hoursPlayed = hours,
                    rating = rating,
                    notes = notes.trim()
                )
            )
        } else {
            GameRepository.addGame(
                title = title.trim(),
                platform = platform.trim(),
                status = status,
                progress = progress.roundToInt(),
                hoursPlayed = hours,
                rating = rating,
                notes = notes.trim()
            )
        }
        onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Game" else "Add Game") },
                navigationIcon = { TextButton(onClick = onDone) { Text("← Back") } }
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
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    showTitleError = false
                },
                label = { Text("Game title *") },
                isError = showTitleError,
                supportingText = { if (showTitleError) Text("Please enter a title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = platform,
                onValueChange = { platform = it },
                label = { Text("Platform") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                commonPlatforms.forEach { option ->
                    FilterChip(
                        selected = platform == option,
                        onClick = { platform = option },
                        label = { Text(option) }
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.titleSmall)
            StatusSelector(
                selected = status,
                onSelect = {
                    status = it
                    if (it == GameStatus.FINISHED) progress = 100f
                }
            )

            Text("Progress: ${progress.roundToInt()}%", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = progress,
                onValueChange = { progress = it },
                valueRange = 0f..100f,
                steps = 19 // snaps to every 5%
            )

            OutlinedTextField(
                value = hoursText,
                onValueChange = { new -> hoursText = new.filter { it.isDigit() }.take(5) },
                label = { Text("Hours played") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Rating", style = MaterialTheme.typography.titleSmall)
            RatingSelector(rating = rating, onRatingChange = { rating = it })

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
                Text(if (isEditing) "Save Changes" else "Add Game")
            }
        }
    }
}
