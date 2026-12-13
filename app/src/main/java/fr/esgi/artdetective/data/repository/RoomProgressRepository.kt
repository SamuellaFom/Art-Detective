package fr.esgi.artdetective.data.repository

import fr.esgi.artdetective.data.local.FavoriteArtworkEntity
import fr.esgi.artdetective.data.local.PlayerStatsEntity
import fr.esgi.artdetective.data.local.ProgressDao
import fr.esgi.artdetective.data.local.UnlockedArtworkEntity
import fr.esgi.artdetective.domain.model.PlayerProgress
import fr.esgi.artdetective.domain.model.nextStreak
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class RoomProgressRepository(
    private val dao: ProgressDao,
    scope: CoroutineScope,
) : ProgressRepository {

    override val progress: StateFlow<PlayerProgress> = combine(
        dao.observeStats(),
        dao.observeUnlockedIds(),
        dao.observeFavoriteIds(),
    ) { stats, unlockedIds, favoriteIds ->
        PlayerProgress(
            xp = stats?.xp ?: 0,
            solvedCount = stats?.solvedCount ?: 0,
            attempts = stats?.attempts ?: 0,
            streakDays = stats?.streakDays ?: 0,
            unlockedArtworkIds = unlockedIds.toSet(),
            favoriteArtworkIds = favoriteIds.toSet(),
        )
    }.stateIn(scope, SharingStarted.Eagerly, PlayerProgress())

    override suspend fun recordAnswer(artworkId: Int, correct: Boolean, xpEarned: Int) {
        val current = dao.getStats() ?: PlayerStatsEntity()
        val today = LocalDate.now().toEpochDay()
        dao.upsertStats(
            current.copy(
                attempts = current.attempts + 1,
                xp = if (correct) current.xp + xpEarned else current.xp,
                solvedCount = if (correct) current.solvedCount + 1 else current.solvedCount,
                streakDays = nextStreak(current.streakDays, current.lastPlayedDay, today),
                lastPlayedDay = today
            )
        )
        if (correct) dao.unlock(UnlockedArtworkEntity(artworkId))
    }

    override suspend fun toggleFavorite(artworkId: Int) {
        val favorite = FavoriteArtworkEntity(artworkId)
        if (dao.isFavorite(artworkId)) dao.removeFavorite(favorite) else dao.addFavorite(favorite)
    }
}