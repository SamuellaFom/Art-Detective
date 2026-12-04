package fr.esgi.artdetective.domain.usecase

import fr.esgi.artdetective.domain.model.Artwork
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class GetDailyInvestigationUseCaseTest {

    private val useCase = GetDailyInvestigationUseCase()

    private val first = artwork(1)
    private val second = artwork(2)
    private val third = artwork(3)
    private val artworks = listOf(first, second, third)
    private fun artwork(id: Int) = Artwork(
        id = id,
        title = "Titre $id",
        year = "1900",
        country = "France",
        artistId = id,
        artistName = "Artiste $id",
        style = "Style",
        imageUrl = ""
    )

    @Test
    fun returnFirstArtworkWhenNoneIsUnlocked() {
        assertEquals(first, useCase(artworks, emptySet()))
    }

    @Test
    fun skipFirstArtworkWhenItIsUnlocked() {
        assertEquals(second, useCase(artworks, setOf(1)))
    }

    @Test
    fun skipAllUnlockedArtworksAtTheStart() {
        assertEquals(third, useCase(artworks, setOf(1, 2)))
    }

    @Test
    fun ignoreUnlockedArtworkInTheMiddle() {
        assertEquals(first, useCase(artworks, setOf(2)))
    }

    @Test
    fun returnNullWhenAllArtworksAreUnlocked() {
        assertNull(useCase(artworks, setOf(1, 2, 3)))
    }

    @Test
    fun returnNullWhenThereAreNoArtworks() {
        assertNull(useCase(emptyList(), emptySet()))
    }

    @Test
    fun ignoreUnlockedIdThatIsNotInTheList() {
        assertEquals(first, useCase(artworks, setOf(99)))
    }
}