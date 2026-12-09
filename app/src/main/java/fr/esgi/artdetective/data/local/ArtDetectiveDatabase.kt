package fr.esgi.artdetective.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerStatsEntity::class, UnlockedArtworkEntity::class, FavoriteArtworkEntity::class],
    version = 1,
)
abstract class ArtDetectiveDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}