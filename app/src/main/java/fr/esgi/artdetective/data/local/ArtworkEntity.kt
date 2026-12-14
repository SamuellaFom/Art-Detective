package fr.esgi.artdetective.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.esgi.artdetective.domain.model.Artwork

@Entity(tableName = "artworks")
data class ArtworkEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val artistId: Int,
    val artistName: String,
    val year: String,
    val style: String,
    val country: String,
    val imageUrl: String,
)

fun ArtworkEntity.toDomain() =
    Artwork(id, title, artistId, artistName, year, style, country, imageUrl)

fun Artwork.toEntity() =
    ArtworkEntity(id, title, artistId, artistName, year, style, country, imageUrl)
