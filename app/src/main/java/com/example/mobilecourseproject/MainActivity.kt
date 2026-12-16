@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.Game
import com.example.mobilecourseproject.data.GameRepository
import com.example.mobilecourseproject.data.GameStatus
import com.example.mobilecourseproject.data.SettingsRepository
import com.example.mobilecourseproject.data.sortedByOrder
import com.example.mobilecourseproject.ui.components.GameCard
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme

/**
 * activity – Home.
 * shows stats, the random game gen, search, status filters and the game list.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileCourseProjectTheme(darkTheme = SettingsRepository.darkMode) {
                HomeScreen(
                    onAddGame = { startActivity(AddGameActivity.newIntent(this)) },
                    onOpenGame = { id -> startActivity(GameDetailActivity.newIntent(this, id)) },
                    onOpenSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                    onOpenHelp = { startActivity(Intent(this, HelpActivity::class.java)) }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onAddGame: () -> Unit,
    onOpenGame: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf<GameStatus?>(null) } // null = All

    val allGames = GameRepository.games
    val visibleGames = allGames
        .filter { statusFilter == null || it.status == statusFilter }
        .filter {
            it.title.contains(searchQuery.trim(), ignoreCase = true) ||
                it.platform.contains(searchQuery.trim(), ignoreCase = true)
        }
        .sortedByOrder(SettingsRepository.sortOrder)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game Progress Tracker") },
                actions = {
                    IconButton(onClick = onOpenHelp) {
                        Icon(painterResource(R.drawable.ic_help), contentDescription = "Help")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(painterResource(R.drawable.ic_settings), contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddGame) { Text("+ Add Game") }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (SettingsRepository.showStats) {
                item { StatsCard(allGames) }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by title or platform") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                StatusFilterRow(
                    games = allGames,
                    selected = statusFilter,
                    onSelect = { statusFilter = it }
                )
            }
            if (visibleGames.isEmpty()) {
                item {
                    Text(
                        text = if (allGames.isEmpty()) "No games yet. Reset the sample games in Settings."
                        else "No games match your search.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            } else {
                items(visibleGames, key = { it.id }) { game ->
                    GameCard(game = game, onClick = { onOpenGame(game.id) })
                }
            }
        }
    }

}

/** sum numbers across all games. */
@Composable
fun StatsCard(games: List<Game>, modifier: Modifier = Modifier) {
    val playing = games.count { it.status == GameStatus.PLAYING }
    val finished = games.count { it.status == GameStatus.FINISHED }
    val totalHours = games.sumOf { it.hoursPlayed }
    val completion = if (games.isEmpty()) 0 else finished * 100 / games.size

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Your progress", style = MaterialTheme.typography.titleMedium)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                StatItem(value = games.size.toString(), label = "Games")
                StatItem(value = playing.toString(), label = "Playing")
                StatItem(value = "$completion%", label = "Completed")
                StatItem(value = totalHours.toString(), label = "Hours")
            }
        }
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/** the "All / Backlog / Playing / Finished" chips w counts. */
@Composable
fun StatusFilterRow(
    games: List<Game>,
    selected: GameStatus?,
    onSelect: (GameStatus?) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("All (${games.size})") }
        )
        GameStatus.entries.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(status) },
                label = { Text("${status.label} (${games.count { it.status == status }})") }
            )
        }
    }
}
