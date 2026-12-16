package com.example.mobilecourseproject.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

/**
 * The single source of truth for the game list, shared by every activity
 * Games are saved to SharedPreferences as JSON so they survive closing app
 * since [games] is a Compose state list, every screen updates automatically
 * when a game is added, edited or deleted
 */
object GameRepository {
    private const val PREFS_NAME = "game_tracker_prefs"
    private const val KEY_GAMES = "games_v2"

    private lateinit var prefs: SharedPreferences

    val games = mutableStateListOf<Game>()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GAMES, null)
        if (saved == null) {
            games.addAll(sampleGames())   // first launch: start with demo data
            save()
        } else {
            games.addAll(fromJson(saved))
        }
    }

    fun getGame(id: Long): Game? = games.find { it.id == id }

    fun addGame(
        title: String,
        platform: String,
        status: GameStatus,
        progress: Int,
        hoursPlayed: Int,
        rating: Int,
        notes: String
    ) {
        val newId = (games.maxOfOrNull { it.id } ?: 0L) + 1
        val game = Game(
            id = newId,
            title = title,
            platform = platform,
            status = status,
            progress = progress,
            hoursPlayed = hoursPlayed,
            rating = rating,
            notes = notes,
            dateAdded = System.currentTimeMillis()
        ).normalized()
        games.add(game)
        save()
    }

    fun updateGame(game: Game) {
        val index = games.indexOfFirst { it.id == game.id }
        if (index >= 0) {
            games[index] = game.normalized()
            save()
        }
    }

    fun deleteGame(id: Long) {
        games.removeAll { it.id == id }
        save()
    }

    // ---------- Notes ----------

    /** Adds a new note to a game. Blank notes are ignored. */
    fun addNote(gameId: Long, text: String) {
        val game = getGame(gameId) ?: return
        if (text.isBlank()) return
        val newId = (game.noteEntries.maxOfOrNull { it.id } ?: 0L) + 1
        val note = GameNote(id = newId, text = text.trim(), createdAt = System.currentTimeMillis())
        updateGame(game.copy(noteEntries = game.noteEntries + note))
    }

    /** Changes the text of one note and records when it was edited. */
    fun updateNote(gameId: Long, noteId: Long, text: String) {
        val game = getGame(gameId) ?: return
        if (text.isBlank()) return
        val updated = game.noteEntries.map { note ->
            if (note.id == noteId) note.copy(text = text.trim(), editedAt = System.currentTimeMillis())
            else note
        }
        updateGame(game.copy(noteEntries = updated))
    }

    fun deleteNote(gameId: Long, noteId: Long) {
        val game = getGame(gameId) ?: return
        updateGame(game.copy(noteEntries = game.noteEntries.filter { it.id != noteId }))
    }

    /** removes every finished game and returns how many were removed */
    fun clearFinished(): Int {
        val count = games.count { it.status == GameStatus.FINISHED }
        games.removeAll { it.status == GameStatus.FINISHED }
        save()
        return count
    }

    fun resetToSampleData() {
        games.clear()
        games.addAll(sampleGames())
        save()
    }

    // ---------- Saving and loading ----------

    private fun save() {
        prefs.edit { putString(KEY_GAMES, toJson(games)) }
    }

    private fun toJson(list: List<Game>): String {
        val array = JSONArray()
        list.forEach { game ->
            array.put(
                JSONObject()
                    .put("id", game.id)
                    .put("title", game.title)
                    .put("platform", game.platform)
                    .put("status", game.status.name)
                    .put("progress", game.progress)
                    .put("hoursPlayed", game.hoursPlayed)
                    .put("rating", game.rating)
                    .put("notes", game.notes)
                    .put("dateAdded", game.dateAdded)
                    .put("noteEntries", notesToJson(game.noteEntries))
            )
        }
        return array.toString()
    }

    private fun fromJson(json: String): List<Game> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            Game(
                id = obj.getLong("id"),
                title = obj.getString("title"),
                platform = obj.optString("platform"),
                status = GameStatus.entries.find { it.name == obj.optString("status") }
                    ?: GameStatus.BACKLOG,
                progress = obj.optInt("progress"),
                hoursPlayed = obj.optInt("hoursPlayed"),
                rating = obj.optInt("rating"),
                notes = obj.optString("notes"),
                dateAdded = obj.optLong("dateAdded"),
                noteEntries = notesFromJson(obj.optJSONArray("noteEntries"))
            )
        }
    }

    private fun notesToJson(notes: List<GameNote>): JSONArray {
        val array = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject()
                .put("id", note.id)
                .put("text", note.text)
                .put("createdAt", note.createdAt)
            if (note.editedAt != null) obj.put("editedAt", note.editedAt)
            array.put(obj)
        }
        return array
    }

    /** Older saved games have no notes array, so null just means "no notes". */
    private fun notesFromJson(array: JSONArray?): List<GameNote> {
        if (array == null) return emptyList()
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            GameNote(
                id = obj.getLong("id"),
                text = obj.getString("text"),
                createdAt = obj.optLong("createdAt"),
                editedAt = if (obj.has("editedAt")) obj.getLong("editedAt") else null
            )
        }
    }

    private fun sampleGames(): List<Game> {
        val day = 24L * 60 * 60 * 1000
        val now = System.currentTimeMillis()
        return listOf(
            Game(1, "Celeste", "Xbox One", GameStatus.BACKLOG, 0, 0, 0, "", now - 6 * day),
            Game(2, "Elden Ring", "PC", GameStatus.BACKLOG, 0, 0, 0, "", now - 5 * day),
            Game(3, "Hades", "Switch", GameStatus.BACKLOG, 0, 0, 0, "", now - 4 * day),
            Game(4, "Stardew Valley", "Steam Machine", GameStatus.BACKLOG, 0, 0, 0, "", now - 3 * day),
            Game(5, "GTA 6", "PS5", GameStatus.BACKLOG, 0, 0, 0, "", now - 2 * day),
            Game(6, "Minecraft", "Mobile", GameStatus.BACKLOG, 0, 0, 0, "", now - 1 * day)
        )
    }
}
