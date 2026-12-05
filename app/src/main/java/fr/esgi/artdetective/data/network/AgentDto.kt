package fr.esgi.artdetective.data.network

import com.google.gson.annotations.SerializedName
import fr.esgi.artdetective.domain.model.Artist

data class AgentResponseDto(
    val data: AgentDto?
)

data class AgentDto(
    val id: Int?,
    val title: String?,
    @SerializedName("birth_date") val birthDate: Int?,
    @SerializedName("death_date") val deathDate: Int?,
    val description: String?,
)

fun AgentDto.toDomainOrNull(origin: String): Artist? {
    val validId = id ?: return null
    val validName = title?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return Artist(
        id = validId,
        fullName = validName,
        birthDeathYears = "${birthDate ?: "?"} - ${deathDate ?: "?"}",
        origin = origin,
        shortBio = description
            ?.substringBefore("</p>")
            ?.replace(Regex("<[^>]*>"), "")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "Biographie non disponible.",
    )
}