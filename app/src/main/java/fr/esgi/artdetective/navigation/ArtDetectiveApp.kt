package fr.esgi.artdetective.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import fr.esgi.artdetective.ArtDetectiveApplication
import fr.esgi.artdetective.ui.artist.ArtistScreen
import fr.esgi.artdetective.ui.favorites.FavoritesScreen
import fr.esgi.artdetective.ui.favorites.FavoritesViewModel
import fr.esgi.artdetective.ui.favorites.FavoritesViewModelFactory
import fr.esgi.artdetective.ui.gallery.GalleryScreen
import fr.esgi.artdetective.ui.gallery.GalleryViewModel
import fr.esgi.artdetective.ui.gallery.GalleryViewModelFactory
import fr.esgi.artdetective.ui.home.HomeScreen
import fr.esgi.artdetective.ui.home.HomeViewModel
import fr.esgi.artdetective.ui.home.HomeViewModelFactory
import fr.esgi.artdetective.ui.investigation.InvestigationScreen

@Composable
fun ArtDetectiveApp() {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as ArtDetectiveApplication).container }

    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    val galleryViewModel: GalleryViewModel = viewModel(
        factory = remember(container) { GalleryViewModelFactory(container) }
    )

    val homeViewModel: HomeViewModel = viewModel(
        factory = remember(container) { HomeViewModelFactory(container) }
    )

    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = remember(container) { FavoritesViewModelFactory(container) }
    )

    val selectTab: (BottomTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(Destinations.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { selectTab(tab) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destinations.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onStartInvestigation = { id -> navController.navigate(Destinations.investigation(id))},
                    onSearchClick = { selectTab(BottomTab.GALLERY) }
                )
            }
            composable(Destinations.GALLERY) {
                GalleryScreen(galleryViewModel, onOpenInvestigation = { id -> navController.navigate(Destinations.investigation(id)) })
            }
            composable(Destinations.FAVORITES) { FavoritesScreen(favoritesViewModel) }
            composable(
                route = Destinations.INVESTIGATION,
                arguments = listOf(navArgument("artworkId") { type = NavType.IntType }),
            ) { entry ->
                InvestigationScreen(
                    artworkId = entry.arguments?.getInt("artworkId") ?: 0,
                    onSolved = { artistId ->
                        navController.navigate(Destinations.artist(artistId)) {
                            popUpTo(Destinations.INVESTIGATION) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Destinations.ARTIST,
                arguments = listOf(navArgument("artistId") { type = NavType.IntType }),
            ) { entry ->
                ArtistScreen(
                    artistId = entry.arguments?.getInt("artistId") ?: 0,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
