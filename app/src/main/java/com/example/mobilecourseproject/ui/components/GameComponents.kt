@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobilecourseproject.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobilecourseproject.data.Game
import com.example.mobilecourseproject.data.GameStatus
import com.example.mobilecourseproject.ui.theme.MobileCourseProjectTheme

/** Background color for each status, taken from the app theme. */
@Composable
fun statusColor(status: GameStatus): Color = when (status) {
    GameStatus.BACKLOG -> MaterialTheme.colorScheme.secondaryContainer
    GameStatus.PLAYING -> MaterialTheme.colorScheme.primaryContainer
    GameStatus.FINISHED -> MaterialTheme.colorScheme.tertiaryContainer
}

/** Small rounded label showing a game's status. */
@Composable
fun StatusBadge(status: GameStatus, modifier: Modifier = Modifier) {
    Surface(
        color = statusColor(status),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** A progress bar with the percentage next to it. */
@Composable
fun GameProgressBar(progress: Int, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        LinearProgressIndicator(
            progress = { progress / 100f },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(text = "$progress%", style = MaterialTheme.typography.labelLarge)
    }
}

/** Turns a 0–5 rating into stars, e.g. 3 -> "★★★☆☆". */
fun starsText(rating: Int): String = "★".repeat(rating) + "☆".repeat(5 - rating)

/** Tappable stars for picking a rating. Tapping the current rating clears it. */
@Composable
fun RatingSelector(rating: Int, onRatingChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        for (star in 1..5) {
            Text(
                text = if (star <= rating) "★" else "☆",
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { onRatingChange(if (star == rating) 0 else star) }
                    .padding(4.dp)
            )
        }
    }
}

/** A row of chips for choosing a status. */
@Composable
fun StatusSelector(
    selected: GameStatus,
    onSelect: (GameStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.horizontalScroll(rememberScrollState())
    ) {
        GameStatus.entries.forEach { status ->
            FilterChip(
                selected = status == selected,
                onClick = { onSelect(status) },
                label = { Text(status.label) }
            )
        }
    }
}

/** The card shown for each game in the Home list. */
@Composable
fun GameCard(game: Game, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = game.platform.ifBlank { "No platform" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(game.status)
            }
            GameProgressBar(game.progress)
            Row {
                Text(
                    text = "${game.hoursPlayed} hrs played",
                    style = MaterialTheme.typography.bodySmall
                )
                if (game.noteEntries.isNotEmpty()) {
                    Text(
                        text = "  •  📝 ${game.noteEntries.size} " +
                            if (game.noteEntries.size == 1) "note" else "notes",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.weight(1f))
                if (game.rating > 0) {
                    Text(
                        text = starsText(game.rating),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameCardPreview() {
    MobileCourseProjectTheme(dynamicColor = false) {
        GameCard(
            game = Game(1, "Hollow Knight", "PC", GameStatus.PLAYING, 70, 31, 4, "", 0L),
            modifier = Modifier.padding(16.dp)
        )
    }
}
