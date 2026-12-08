package fr.esgi.artdetective.domain.usecase

import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.model.PlayerProgress
import kotlinx.coroutines.flow.Flow

class GetDailyInvestigationUseCase {
    operator fun invoke(
        artworks: List<Artwork>,
        unlockedArtworkIds: Set<Int>
    ): Artwork? = artworks.firstOrNull { it.id !in unlockedArtworkIds }
}

class ObserveProgressUseCase(
    private val progressRepository: ProgressRepository
) {
    operator fun invoke(): Flow<PlayerProgress> = progressRepository.progress
}