package fr.esgi.artdetective.data.repository

import fr.esgi.artdetective.data.network.AgentResponseDto
import fr.esgi.artdetective.data.network.ArtInstituteApi
import fr.esgi.artdetective.data.network.ArtworkDto
import fr.esgi.artdetective.data.network.ArtworkResponseDto
import fr.esgi.artdetective.data.network.ArtworksResponseDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private fun artworkDto(id: Int, imageId: String? = "img") = ArtworkDto(
    id = id, title = "Title $id", artistId = 1, artistTitle = "Artist",
    dateDisplay = "1900", styleTitle = "Style", placeOfOrigin = "France", imageId = imageId,
)

private class FakeArtInstituteApi(
    private val artworks: List<ArtworkDto> = emptyList(),
) : ArtInstituteApi {
    var lastQuery: String? = null
    var byIdsCalls = 0

    override suspend fun getArtworks(
        query: String?, page: Int, limit: Int, isPublicDomain: Boolean,
        type: String, requiredField: String, fields: String,
    ): ArtworksResponseDto {
        lastQuery = query
        return ArtworksResponseDto(artworks)
    }

    override suspend fun getArtworksByIds(ids: String, limit: Int, fields: String): ArtworksResponseDto {
        byIdsCalls++
        return ArtworksResponseDto(artworks)
    }

    override suspend fun getAgent(id: Int, fields: String) = AgentResponseDto(null)

    override suspend fun getArtwork(id: Int, fields: String) =
        ArtworkResponseDto(artworks.firstOrNull { it.id == id })
}

class RemoteArtworkRepositoryTest {

    @Test
    fun ignoresArtworksThatCannotBeMapped() = runBlocking {
        val api = FakeArtInstituteApi(listOf(artworkDto(1), artworkDto(2, imageId = null)))

        val result = RemoteArtworkRepository(api).getArtworks()

        assertEquals(listOf(1), result.map { it.id })
    }

    @Test
    fun emptyIdsDoNotCallTheApi() = runBlocking {
        val api = FakeArtInstituteApi()

        RemoteArtworkRepository(api).getArtworks(ids = emptyList())

        assertEquals(0, api.byIdsCalls)
    }

    @Test
    fun combinesQueryAndStyle() = runBlocking {
        val api = FakeArtInstituteApi()

        RemoteArtworkRepository(api).getArtworks(query = " monet ", style = "Impressionism")

        assertEquals("monet Impressionism", api.lastQuery)
    }

    @Test
    fun blankQueryAndNoStyleSendsNull() = runBlocking {
        val api = FakeArtInstituteApi()

        RemoteArtworkRepository(api).getArtworks(query = "  ")

        assertNull(api.lastQuery)
    }
}