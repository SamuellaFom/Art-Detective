package fr.esgi.artdetective.domain.usecase

import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.domain.model.Artwork

class ToggleFavoriteUseCase(private val progressRepository: ProgressRepository) {
    suspend operator fun invoke(artworkId: Int) = progressRepository.toggleFavorite(artworkId)
}

class GetArtworksByIdsUseCase(private val artworkRepository: ArtworkRepository) {
    suspend operator fun invoke(ids: Set<Int>): List<Artwork> {
        val byId = artworkRepository.getArtworks(ids.toList()).associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }
}