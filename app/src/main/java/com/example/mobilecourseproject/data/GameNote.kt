package com.example.mobilecourseproject.data

/**
 * One note attached to a game, e.g. "Beat the first boss" or "Stuck on chapter 3".
 *
 * @param createdAt when the note was written (milliseconds since 1970)
 * @param editedAt when the note was last changed, or null if it was never edited
 */
data class GameNote(
    val id: Long,
    val text: String,
    val createdAt: Long,
    val editedAt: Long? = null
)
