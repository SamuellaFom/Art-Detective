package fr.esgi.artdetective.data.repository

import fr.esgi.artdetective.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>
    suspend fun recordAnswer(artworkId: Int, correct: Boolean, xpEarned: Int)
    suspend fun toggleFavorite(artworkId: Int)
}