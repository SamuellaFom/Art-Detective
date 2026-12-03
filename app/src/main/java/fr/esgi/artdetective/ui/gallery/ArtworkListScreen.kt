package fr.esgi.artdetective.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import fr.esgi.artdetective.domain.model.Artwork


@Composable
fun ArtworkListScreen(
    artworks: List<Artwork>,
    unlockedArtworkIds: Set<Int>,
    onOpenInvestigation: (Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        items(
            items = artworks,
            key = { it.id }
        ) { artwork ->
            ArtworkCard(
                artwork = artwork,
                isLocked = artwork.id !in unlockedArtworkIds,
                onClick = { onOpenInvestigation(artwork.id) }
            )
        }

    }
}