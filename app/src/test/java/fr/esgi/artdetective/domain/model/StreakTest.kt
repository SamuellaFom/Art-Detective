package fr.esgi.artdetective.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    private val today = 100L

    @Test
    fun firstGameStartsStreakAtOne() {
        assertEquals(1, nextStreak(currentStreak = 0, lastPlayedDay = null, today = today))
    }

    @Test
    fun playingTwiceTheSameDayKeepsStreak() {
        assertEquals(3, nextStreak(currentStreak = 3, lastPlayedDay = today, today = today))
    }

    @Test
    fun playingTheNextDayIncreasesStreak() {
        assertEquals(4, nextStreak(currentStreak = 3, lastPlayedDay = today - 1, today = today))
    }

    @Test
    fun missingADayResetsStreakToOne() {
        assertEquals(1, nextStreak(currentStreak = 3, lastPlayedDay = today - 5, today = today))
    }
}