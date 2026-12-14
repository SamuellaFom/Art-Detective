package fr.esgi.artdetective.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerStatsEntity::class, UnlockedArtworkEntity::class, FavoriteArtworkEntity::class, ArtworkEntity::class],
    version = 3,
)
abstract class ArtDetectiveDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun artworkDao(): ArtworkDao
}
