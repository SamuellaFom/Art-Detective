package fr.esgi.artdetective

import android.content.Context
import androidx.room.Room
import fr.esgi.artdetective.data.local.ArtDetectiveDatabase
import fr.esgi.artdetective.data.network.ArtInstituteClient
import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.CachedArtworkRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.data.repository.RemoteArtworkRepository
import fr.esgi.artdetective.data.repository.RoomProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val database = Room.databaseBuilder(
        context,
        ArtDetectiveDatabase::class.java,
        "art_detective.db",
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    val artworkRepository: ArtworkRepository = CachedArtworkRepository(
        RemoteArtworkRepository(ArtInstituteClient.create()),
        database.artworkDao(),
    )
    val progressRepository: ProgressRepository =
        RoomProgressRepository(database.progressDao(), applicationScope)
}