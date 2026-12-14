package fr.esgi.artdetective.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.esgi.artdetective.data.local.ArtDetectiveDatabase
import fr.esgi.artdetective.domain.model.Artist
import fr.esgi.artdetective.domain.model.Artwork
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

private class SwitchableRemote(
    private val delegate: ArtworkRepository = FakeArtworkRepository(),
) : ArtworkRepository {
    var online = true

    private fun checkNetwork() {
        if (!online) throw IOException("No network")
    }

    override suspend fun getArtworks(page: Int, query: String, style: String?): List<Artwork> {
        checkNetwork()
        return delegate.getArtworks(page, query, style)
    }

    override suspend fun getArtworks(ids: List<Int>): List<Artwork> {
        checkNetwork()
        return delegate.getArtworks(ids)
    }

    override suspend fun getArtwork(id: Int): Artwork? {
        checkNetwork()
        return delegate.getArtwork(id)
    }

    override suspend fun getArtist(id: Int): Artist? {
        checkNetwork()
        return delegate.getArtist(id)
    }
}

@RunWith(RobolectricTestRunner::class)
class CachedArtworkRepositoryTest {
    private lateinit var database: ArtDetectiveDatabase
    private lateinit var remote: SwitchableRemote
    private lateinit var repository: CachedArtworkRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ArtDetectiveDatabase::class.java,
        ).allowMainThreadQueries().build()
        remote = SwitchableRemote()
        repository = CachedArtworkRepository(remote, database.artworkDao())
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun onlineResultIsSavedInCache() = runBlocking {
        val artworks = repository.getArtworks()

        assertEquals(artworks.size, database.artworkDao().getAll().size)
    }

    @Test
    fun offlineReturnsCachedArtworks() = runBlocking {
        val online = repository.getArtworks()
        remote.online = false

        val offline = repository.getArtworks()

        assertEquals(online.map { it.id }.toSet(), offline.map { it.id }.toSet())
    }

    @Test
    fun offlineSearchFiltersTheCache() = runBlocking {
        repository.getArtworks()
        remote.online = false

        val result = repository.getArtworks(query = "seurat")

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.artistName == "Georges Seurat" })
    }

    @Test
    fun offlineGetArtworkReadsTheCache() = runBlocking {
        repository.getArtworks()
        remote.online = false

        assertEquals(27992, repository.getArtwork(27992)?.id)
    }

    @Test
    fun offlineWithEmptyCacheThrowsTheNetworkError() {
        remote.online = false

        assertThrows(IOException::class.java) {
            runBlocking { repository.getArtworks() }
        }
    }
}