package fr.esgi.artdetective.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.ui.components.ErrorContent
import fr.esgi.artdetective.ui.components.LoadingContent
import java.text.NumberFormat
import java.util.Locale

private fun formatNumber(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.FRANCE).format(value)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartInvestigation: (Int) -> Unit,
    onSearchClick: () -> Unit
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    HomeContent(
        state = state,
        onRetry = viewModel::load,
        onStartInvestigation = onStartInvestigation,
        onSearchClick = onSearchClick
    )
}

@Composable
internal fun HomeContent(
    state: HomeUiState,
    onRetry: () -> Unit,
    onStartInvestigation: (Int) -> Unit,
    onSearchClick: () -> Unit
) {
    val error = state.error

    if (state.isLoading) {
        LoadingContent(modifier = Modifier.fillMaxSize())
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomeHeader(onSearchClick)

        RankCard(state)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("${state.progress.solvedCount}", "Résolues", Modifier.weight(1f))
            StatCard("${state.progress.successRate} %", "Réussite", Modifier.weight(1f))
            StatCard("${state.progress.streakDays} j", "Série", Modifier.weight(1f))
        }

        if (error != null) {
            ErrorContent(
                message = error,
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            DailyInvestigationCard(state.dailyInvestigation, onStartInvestigation)
        }
    }
}

@Composable
private fun HomeHeader(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ART DETECTIVE",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Bonjour, détective",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        FilledTonalIconButton(onClick = onSearchClick) {
            Icon(Icons.Default.Search, contentDescription = "Rechercher une œuvre")
        }
    }
}

@Composable
private fun RankCard(state: HomeUiState) {
    val nextRank = state.nextRank
    val xpToNextRank = state.xpToNextRank

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Niveau ${state.progress.rank.level}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = state.progress.rank.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (nextRank != null) {
                        "${formatNumber(state.progress.xp)} / ${formatNumber(nextRank.minXp)} XP"
                    } else {
                        "${formatNumber(state.progress.xp)} XP"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { state.rankProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Text(
                text = if (nextRank != null && xpToNextRank != null) {
                    "Encore ${formatNumber(xpToNextRank)} XP pour devenir ${nextRank.title}"
                } else {
                    "Niveau maximum"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyInvestigationCard(
    artwork: Artwork?,
    onStartInvestigation: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        if (artwork == null) {
            Text(
                text = "Toutes les enquêtes sont résolues. Bravo, détective !",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Column {
                AsyncImage(
                    model = artwork.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clipToBounds()
                        .blur(20.dp, BlurredEdgeTreatment.Unbounded),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Enquête du jour",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Qui a peint ce tableau ?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = { onStartInvestigation(artwork.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Commencer l'enquête")
                    }
                }
            }
        }
    }
}