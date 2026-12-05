package fr.esgi.artdetective

import fr.esgi.artdetective.data.network.ArtInstituteClient
import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.data.repository.RemoteArtworkRepository

class AppContainer {
    val artworkRepository: ArtworkRepository = RemoteArtworkRepository(ArtInstituteClient.create())
    val progressRepository: ProgressRepository = InMemoryProgressRepository()
}