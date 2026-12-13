package fr.esgi.artdetective.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val xp: Int = 0,
    val solvedCount: Int = 0,
    val attempts: Int = 0,
    val streakDays: Int = 0,
    val lastPlayedDay: Long? = null,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

@Entity(tableName = "unlocked_artworks")
data class UnlockedArtworkEntity(
    @PrimaryKey val artworkId: Int,
)

@Entity(tableName = "favorite_artworks")
data class FavoriteArtworkEntity(
    @PrimaryKey val artworkId: Int,
)