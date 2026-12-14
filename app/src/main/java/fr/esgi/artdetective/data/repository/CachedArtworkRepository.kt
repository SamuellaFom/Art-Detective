package fr.esgi.artdetective.data.repository

import fr.esgi.artdetective.data.local.ArtworkDao
import fr.esgi.artdetective.data.local.toDomain
import fr.esgi.artdetective.data.local.toEntity
import fr.esgi.artdetective.domain.model.Artist
import fr.esgi.artdetective.domain.model.Artwork
import kotlinx.coroutines.CancellationException

class CachedArtworkRepository(
    private val remote: ArtworkRepository,
    private val dao: ArtworkDao,
) : ArtworkRepository {

    override suspend fun getArtworks(page: Int, query: String, style: String?): List<Artwork> =
        try {
            remote.getArtworks(page, query, style).also { save(it) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            val cached = dao.getAll().map { it.toDomain() }.filter { it.matches(query, style) }
            cached.ifEmpty { throw e }
        }

    override suspend fun getArtworks(ids: List<Int>): List<Artwork> =
        try {
            remote.getArtworks(ids).also { save(it) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            dao.getByIds(ids).map { it.toDomain() }
        }

    override suspend fun getArtwork(id: Int): Artwork? =
        try {
            remote.getArtwork(id)?.also { save(listOf(it)) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            dao.getById(id)?.toDomain() ?: throw e
        }

    override suspend fun getArtist(id: Int): Artist? = remote.getArtist(id)

    private suspend fun save(artworks: List<Artwork>) =
        dao.upsertAll(artworks.map { it.toEntity() })

    private fun Artwork.matches(query: String, style: String?): Boolean {
        val text = query.trim()
        val matchesQuery = text.isEmpty() ||
                title.contains(text, ignoreCase = true) || artistName.contains(
            text,
            ignoreCase = true
        )
        return matchesQuery && (style == null || this.style == style)
    }
}