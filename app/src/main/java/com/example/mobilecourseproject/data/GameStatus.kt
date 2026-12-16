package com.example.mobilecourseproject.data

/** where a game is in your backlog. */
enum class GameStatus(val label: String) {
    BACKLOG("Backlog"),
    PLAYING("Playing"),
    FINISHED("Finished")
}

/** how the Home-list is sorted (chosen on the Settings screen). */
enum class SortOrder(val label: String) {
    RECENT("Recently added"),
    TITLE("Title (A–Z)"),
    PROGRESS("Most progress")
}
