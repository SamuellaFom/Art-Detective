package fr.esgi.artdetective.domain.usecase

import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.domain.model.Artwork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetAllArtworksUseCase(private val repository: ArtworkRepository) {
        suspend operator fun invoke(
            page: Int = 1,
            query: String = "",
            style: String? = null
        ): List<Artwork> = repository.getArtworks(page = page, query = query, style = style)
}

class ObserveUnlockedArtworksUseCase(
    private val progressRepository: ProgressRepository
) {
    operator fun invoke(): Flow<Set<Int>> =
        progressRepository.progress.map { it.unlockedArtworkIds }
}