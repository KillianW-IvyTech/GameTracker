package com.example.mobilecourseproject

import com.example.mobilecourseproject.data.Game
import com.example.mobilecourseproject.data.GameStatus
import com.example.mobilecourseproject.data.SortOrder
import com.example.mobilecourseproject.data.normalized
import com.example.mobilecourseproject.data.sortedByOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class GameRulesTest {

    private fun game(id: Long = 1, title: String = "Test", status: GameStatus = GameStatus.BACKLOG, progress: Int = 0, dateAdded: Long = 0) =
        Game(id, title, "PC", status, progress, 0, 0, "", dateAdded)

    @Test
    fun finishedGame_isAlwaysOneHundredPercent() {
        assertEquals(100, game(status = GameStatus.FINISHED, progress = 40).normalized().progress)
    }

    @Test
    fun reachingOneHundredPercent_marksFinished() {
        assertEquals(GameStatus.FINISHED, game(status = GameStatus.PLAYING, progress = 100).normalized().status)
    }

    @Test
    fun progressOnBacklogGame_movesToPlaying() {
        assertEquals(GameStatus.PLAYING, game(progress = 10).normalized().status)
    }

    @Test
    fun sortByTitle_isAlphabetical() {
        val sorted = listOf(game(1, "zelda"), game(2, "Celeste"), game(3, "hades")).sortedByOrder(SortOrder.TITLE)
        assertEquals(listOf("Celeste", "hades", "zelda"), sorted.map { it.title })
    }

    @Test
    fun sortByProgress_isHighestFirst() {
        val sorted = listOf(game(1, progress = 20), game(2, progress = 80), game(3, progress = 50)).sortedByOrder(SortOrder.PROGRESS)
        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id })
    }
}
