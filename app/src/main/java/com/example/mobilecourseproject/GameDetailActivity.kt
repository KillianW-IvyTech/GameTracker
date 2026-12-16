@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.Game
import com.example.mobilecourseproject.data.GameRepository
import com.example.mobilecourseproject.data.SettingsRepository
import com.example.mobilecourseproject.ui.components.GameNotesSection
import com.example.mobilecourseproject.ui.components.GameProgressBar
import com.example.mobilecourseproject.ui.components.RatingSelector
import com.example.mobilecourseproject.ui.components.StatusBadge
import com.example.mobilecourseproject.ui.components.StatusSelector
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * activity – game detailss.
 * Update progress, hours, status and rating; edit or delete the game.
 */
class GameDetailActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_GAME_ID = "extra_game_id"

        fun newIntent(context: Context, gameId: Long): Intent =
            Intent(context, GameDetailActivity::class.java).putExtra(EXTRA_GAME_ID, gameId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val gameId = intent.getLongExtra(EXTRA_GAME_ID, -1L)

        setContent {
            MobileCourseProjectTheme(darkTheme = SettingsRepository.darkMode) {
                GameDetailScreen(
                    gameId = gameId,
                    onBack = { finish() },
                    onEdit = { startActivity(AddGameActivity.newIntent(this, gameId)) }
                )
            }
        }
    }
}

@Composable
fun GameDetailScreen(gameId: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val game = GameRepository.getGame(gameId)
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game Details") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Back") } }
            )
        }
    ) { innerPadding ->
        if (game == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { Text("This game no longer exists.") }
        } else {
            GameDetailContent(
                game = game,
                onEdit = onEdit,
                onDeleteClick = { showDeleteDialog = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showDeleteDialog && game != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete ${game.title}?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    GameRepository.deleteGame(game.id)
                    onBack()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun GameDetailContent(
    game: Game,
    onEdit: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Slider position while dragging; saved to the repository when the drag ends.
    var sliderValue by remember(game.progress) { mutableFloatStateOf(game.progress.toFloat()) }
    val dateAdded = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(game.dateAdded))

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Column {
            Text(game.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${game.platform.ifBlank { "No platform" }} • Added $dateAdded",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        StatusBadge(game.status)

        // Progress
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Progress", style = MaterialTheme.typography.titleMedium)
                GameProgressBar(sliderValue.roundToInt())
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = {
                        GameRepository.updateGame(game.copy(progress = sliderValue.roundToInt()))
                    },
                    valueRange = 0f..100f,
                    steps = 19
                )
                Button(
                    onClick = {
                        GameRepository.updateGame(game.copy(progress = (game.progress + 10).coerceAtMost(100)))
                    },
                    enabled = game.progress < 100,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("+10% progress") }
            }
        }

        // Hours played
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hours played", style = MaterialTheme.typography.titleMedium)
                    Text("${game.hoursPlayed} hrs", style = MaterialTheme.typography.headlineSmall)
                }
                OutlinedButton(
                    onClick = { GameRepository.updateGame(game.copy(hoursPlayed = (game.hoursPlayed - 1).coerceAtLeast(0))) },
                    enabled = game.hoursPlayed > 0
                ) { Text("−1") }
                Button(
                    onClick = { GameRepository.updateGame(game.copy(hoursPlayed = game.hoursPlayed + 1)) },
                    modifier = Modifier.padding(start = 8.dp)
                ) { Text("+1") }
            }
        }

        // Status and rating
        Text("Status", style = MaterialTheme.typography.titleMedium)
        StatusSelector(
            selected = game.status,
            onSelect = { GameRepository.updateGame(game.copy(status = it)) }
        )
        Text("Rating", style = MaterialTheme.typography.titleMedium)
        RatingSelector(
            rating = game.rating,
            onRatingChange = { GameRepository.updateGame(game.copy(rating = it)) }
        )

        if (game.notes.isNotBlank()) {
            Text("Notes", style = MaterialTheme.typography.titleMedium)
            Text(game.notes, style = MaterialTheme.typography.bodyLarge)
        }

        // Game notes: add, edit and delete notes for this game
        GameNotesSection(game = game)

        // Actions
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Edit") }
            Button(
                onClick = onDeleteClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.weight(1f)
            ) { Text("Delete") }
        }
    }
}
