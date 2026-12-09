package fr.esgi.artdetective.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM player_stats WHERE id = 0")
    fun observeStats(): Flow<PlayerStatsEntity?>

    @Query("SELECT * FROM player_stats WHERE id = 0")
    suspend fun getStats(): PlayerStatsEntity?

    @Upsert
    suspend fun upsertStats(stats: PlayerStatsEntity)

    @Query("SELECT artworkId FROM unlocked_artworks")
    fun observeUnlockedIds(): Flow<List<Int>>

    @Upsert
    suspend fun unlock(artwork: UnlockedArtworkEntity)

    @Query("SELECT artworkId FROM favorite_artworks")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_artworks WHERE artworkId = :artworkId)")
    suspend fun isFavorite(artworkId: Int): Boolean

    @Upsert
    suspend fun addFavorite(favorite: FavoriteArtworkEntity)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteArtworkEntity)
}