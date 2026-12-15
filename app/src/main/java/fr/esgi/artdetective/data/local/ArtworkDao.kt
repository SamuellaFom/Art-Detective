package fr.esgi.artdetective.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ArtworkDao {
    @Upsert
    suspend fun upsertAll(artworks: List<ArtworkEntity>)

    @Query("SELECT * FROM artworks")
    suspend fun getAll(): List<ArtworkEntity>

    @Query("SELECT * FROM artworks WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<ArtworkEntity>

    @Query("SELECT * FROM artworks WHERE id = :id")
    suspend fun getById(id: Int): ArtworkEntity?
}