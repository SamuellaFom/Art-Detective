package fr.esgi.artdetective.domain.usecase

import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.domain.model.Artwork

class GetArtworkUseCase(private val artworkRepository: ArtworkRepository) {
    suspend operator fun invoke(id: Int): Artwork? = artworkRepository.getArtwork(id)
}

class ToggleFavoriteUseCase(private val progressRepository: ProgressRepository) {
    suspend operator fun invoke(artworkId: Int) = progressRepository.toggleFavorite(artworkId)
}