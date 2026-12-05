package fr.esgi.artdetective.data.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AgentDtoTest {

    private val dto = AgentDto(
        id = 40810,
        title = "Georges Seurat",
        birthDate = 1859,
        deathDate = 1891,
        description = "<p>Premier <em>paragraphe</em>.</p><p>Second.</p>",
    )

    @Test
    fun mapsAgentToArtist() {
        val artist = dto.toDomainOrNull(origin = "France")
        assertEquals("Georges Seurat", artist?.fullName)
        assertEquals("1859 - 1891", artist?.birthDeathYears)
        assertEquals("France", artist?.origin)
    }

    @Test
    fun keepsOnlyFirstParagraphWithoutTags() {
        assertEquals("Premier paragraphe.", dto.toDomainOrNull("France")?.shortBio)
    }

    @Test
    fun usesFallbackWhenDescriptionIsMissing() {
        assertEquals("Biographie non disponible.", dto.copy(description = null).toDomainOrNull("France")?.shortBio)
    }

    @Test
    fun usesQuestionMarkWhenDatesAreMissing() {
        assertEquals("? - ?", dto.copy(birthDate = null, deathDate = null).toDomainOrNull("France")?.birthDeathYears)
    }

    @Test
    fun ignoresAgentWithoutName() {
        assertNull(dto.copy(title = null).toDomainOrNull("France"))
    }
}