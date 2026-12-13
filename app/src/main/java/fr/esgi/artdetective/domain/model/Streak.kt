package fr.esgi.artdetective.domain.model

fun nextStreak(currentStreak: Int, lastPlayedDay: Long?, today: Long): Int = when {
    lastPlayedDay == null -> 1
    lastPlayedDay == today -> currentStreak
    lastPlayedDay == today - 1 -> currentStreak + 1
    else -> 1
}