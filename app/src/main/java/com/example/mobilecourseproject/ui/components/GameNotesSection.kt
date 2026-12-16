package com.example.mobilecourseproject.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobilecourseproject.data.Game
import com.example.mobilecourseproject.data.GameNote
import com.example.mobilecourseproject.data.GameRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MAX_NOTE_LENGTH = 500

/** Formats a timestamp like "Dec 14, 2026 · 6:45 PM". */
private fun formatNoteDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(millis))

/**
 * The notes area on the Game Details screen:
 * a box to write a new note, then every note for this game, newest first,
 * each with Edit and Delete.
 */
@Composable
fun GameNotesSection(game: Game, modifier: Modifier = Modifier) {
    var newNoteText by rememberSaveable { mutableStateOf("") }
    var noteBeingEdited by rememberSaveable { mutableStateOf<Long?>(null) }   // note id
    var noteToDelete by rememberSaveable { mutableStateOf<Long?>(null) }      // note id

    val notesNewestFirst = game.noteEntries.sortedByDescending { it.createdAt }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Game Notes (${game.noteEntries.size})",
            style = MaterialTheme.typography.titleMedium
        )

        // Write a new note
        OutlinedTextField(
            value = newNoteText,
            onValueChange = { if (it.length <= MAX_NOTE_LENGTH) newNoteText = it },
            label = { Text("Write a note") },
            placeholder = { Text("e.g. Beat the first boss!") },
            supportingText = { Text("${newNoteText.length} / $MAX_NOTE_LENGTH") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                GameRepository.addNote(game.id, newNoteText)
                newNoteText = ""
            },
            enabled = newNoteText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add Note") }

        // Existing notes
        if (notesNewestFirst.isEmpty()) {
            Text(
                text = "No notes yet. Add one above to keep track of where you are.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            notesNewestFirst.forEach { note ->
                NoteCard(
                    note = note,
                    onEdit = { noteBeingEdited = note.id },
                    onDelete = { noteToDelete = note.id }
                )
            }
        }
    }

    // Edit dialog
    val editing = game.noteEntries.find { it.id == noteBeingEdited }
    if (editing != null) {
        EditNoteDialog(
            note = editing,
            onSave = { text ->
                GameRepository.updateNote(game.id, editing.id, text)
                noteBeingEdited = null
            },
            onDismiss = { noteBeingEdited = null }
        )
    }

    // Delete confirmation
    val deleting = game.noteEntries.find { it.id == noteToDelete }
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Delete this note?") },
            text = { Text(deleting.text, maxLines = 3) },
            confirmButton = {
                TextButton(onClick = {
                    GameRepository.deleteNote(game.id, deleting.id)
                    noteToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

/** One note shown as a card with its date and Edit / Delete buttons. */
@Composable
private fun NoteCard(note: GameNote, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp)) {
            Text(note.text, style = MaterialTheme.typography.bodyLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatNoteDate(note.createdAt) + if (note.editedAt != null) " (edited)" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

/** Dialog for changing a note's text. */
@Composable
private fun EditNoteDialog(note: GameNote, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable(note.id) { mutableStateOf(note.text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit note") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= MAX_NOTE_LENGTH) text = it },
                supportingText = { Text("${text.length} / $MAX_NOTE_LENGTH") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
