package fr.esgi.artdetective.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.esgi.artdetective.data.local.ArtDetectiveDatabase
import fr.esgi.artdetective.domain.model.PlayerProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Duration.Companion.milliseconds

@RunWith(RobolectricTestRunner::class)
class RoomProgressRepositoryTest {
    private lateinit var database: ArtDetectiveDatabase
    private lateinit var scope: CoroutineScope
    private lateinit var repository: RoomProgressRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ArtDetectiveDatabase::class.java,
        ).allowMainThreadQueries().build()
        scope = CoroutineScope(Dispatchers.Default)
        repository = RoomProgressRepository(database.progressDao(), scope)
    }

    @After
    fun tearDown() {
        scope.cancel()
        database.close()
    }

    private suspend fun awaitProgress(condition: (PlayerProgress) -> Boolean) =
        withTimeout(2_000.milliseconds) { repository.progress.first(condition) }

    @Test
    fun correctAnswerSavesXpUnlocksArtworkAndStartsStreak() = runBlocking {
        repository.recordAnswer(artworkId = 1, correct = true, xpEarned = 120)

        val progress = awaitProgress { it.xp == 120 && 1 in it.unlockedArtworkIds }

        assertEquals(1, progress.solvedCount)
        assertEquals(1, progress.streakDays)
        assertTrue(1 in progress.unlockedArtworkIds)
    }

    @Test
    fun wrongAnswerOnlyCountsAnAttempt() = runBlocking {
        repository.recordAnswer(artworkId = 1, correct = false, xpEarned = 0)

        val progress = awaitProgress { it.attempts == 1 }

        assertEquals(0, progress.xp)
        assertTrue(progress.unlockedArtworkIds.isEmpty())
    }

    @Test
    fun toggleFavoriteAddsThenRemoves() = runBlocking {
        repository.toggleFavorite(1)
        awaitProgress { 1 in it.favoriteArtworkIds }

        repository.toggleFavorite(1)
        awaitProgress { 1 !in it.favoriteArtworkIds }

        Unit
    }

    @Test
    fun answersAddUpAcrossCalls() = runBlocking {
        repository.recordAnswer(artworkId = 1, correct = true, xpEarned = 120)
        repository.recordAnswer(artworkId = 2, correct = false, xpEarned = 0)
        repository.recordAnswer(artworkId = 3, correct = true, xpEarned = 80)

        val progress = awaitProgress { it.attempts == 3 && 3 in it.unlockedArtworkIds }

        assertEquals(200, progress.xp)
        assertEquals(2, progress.solvedCount)
        assertEquals(setOf(1, 3), progress.unlockedArtworkIds)
        assertEquals(1, progress.streakDays)
    }
}