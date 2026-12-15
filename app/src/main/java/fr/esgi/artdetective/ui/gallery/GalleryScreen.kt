package fr.esgi.artdetective.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GalleryScreen(viewModel: GalleryViewModel, onOpenInvestigation: (Int) -> Unit) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    GalleryContent(
        state = state,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStyleSelected = viewModel::onStyleSelected,
        onOpenInvestigation = onOpenInvestigation
    )
}

@Composable
internal fun GalleryContent(
    state: ArtworkUiState,
    onSearchQueryChange: (String) -> Unit,
    onStyleSelected: (String?) -> Unit,
    onOpenInvestigation: (Int) -> Unit
){
    val visibleArtworks = state.visibleArtworks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Œuvre, artiste…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedStyle == null,
                    onClick = { onStyleSelected(null) },
                    label = { Text("Tous") }
                )
            }

            items(state.styles) { style ->
                FilterChip(
                    selected = state.selectedStyle == style,
                    onClick = { onStyleSelected(style) },
                    label = { Text(style) }
                )
            }
        }

        if (visibleArtworks.isEmpty() && !state.isLoading) {
            Text(
                text = state.error ?: "Aucune œuvre trouvée",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            ArtworkListScreen(
                artworks = visibleArtworks,
                unlockedArtworkIds = state.unlockedArtworkIds,
                onOpenInvestigation = onOpenInvestigation
            )
        }
    }
}