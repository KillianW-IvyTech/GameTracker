package com.example.mobilecourseproject.data

/**
 * One game being tracked.
 *
 * @param progress how far through the game you are, from 0 to 100 in %
 * @param rating 1 to 5 stars, or 0 if not rated yet
 */
data class Game(
    val id: Long,
    val title: String,
    val platform: String,
    val status: GameStatus,
    val progress: Int,
    val hoursPlayed: Int,
    val rating: Int,
    val notes: String,
    val dateAdded: Long,
    val noteEntries: List<GameNote> = emptyList()   // notes added from the Game Details screen
)

/**
 * Keeps status and progress consistent with each other:
 * Finished games are 100%
 * Reaching 100% is what marks the game as finished
 * Making progress on a Backlog game moves it to Playing
 */
fun Game.normalized(): Game = when {
    status == GameStatus.FINISHED -> copy(progress = 100)
    progress >= 100 -> copy(progress = 100, status = GameStatus.FINISHED)
    progress > 0 && status == GameStatus.BACKLOG -> copy(status = GameStatus.PLAYING)
    else -> this
}

/** sorts a list of games using the order picked in settings. */
fun List<Game>.sortedByOrder(order: SortOrder): List<Game> = when (order) {
    SortOrder.RECENT -> sortedByDescending { it.dateAdded }
    SortOrder.TITLE -> sortedBy { it.title.lowercase() }
    SortOrder.PROGRESS -> sortedByDescending { it.progress }
}
