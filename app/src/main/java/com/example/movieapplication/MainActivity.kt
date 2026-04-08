package com.example.movieapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.movieapplication.uiscreen.screen.BrowseScreen
import com.example.movieapplication.uiscreen.screen.DetailScreen
import com.example.movieapplication.uiscreen.screen.WatchlistScreen
import com.example.movieapplication.uiscreen.theme.MovieWatchlistTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MovieWatchlistTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieWatchlistApp()
                }
            }
        }
    }
}

@Composable
fun MovieWatchlistApp() {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    if (isTablet) {
        TabletLayout()
    } else {
        PhoneLayout()
    }
}

@Composable
fun PhoneLayout() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf("Browse", "Watchlist")
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = navController.currentDestination?.route == screen,
                        onClick = { navController.navigate(screen) },
                        icon = {
                            Icon(
                                imageVector = when (screen) {
                                    "Browse" -> Icons.Default.Search
                                    "Watchlist" -> Icons.Default.MailOutline
                                    else -> Icons.Default.Home
                                },
                                contentDescription = screen
                            )
                        },
                        label = { Text(screen) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "Browse",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("Browse") {
                BrowseScreen(onMovieClick = { movieId ->
                    navController.navigate("detail/$movieId")
                })
            }
            composable("Watchlist") {
                WatchlistScreen(onMovieClick = { movieId ->
                    navController.navigate("detail/$movieId")
                })
            }
            composable("detail/{movieId}") { backStackEntry ->
                val movieId = backStackEntry.arguments?.getString("movieId") ?: return@composable
                DetailScreen(movieId = movieId)
            }
        }
    }
}

@Composable
fun TabletLayout() {
    var selectedMovieId by remember { mutableStateOf<String?>(null) }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left pane - 40%
        Box(modifier = Modifier.weight(0.4f)) {
            BrowseScreen(onMovieClick = { movieId ->
                selectedMovieId = movieId
            })
        }

        // Divider
        VerticalDivider(modifier = Modifier.fillMaxHeight())

        // Right pane - 60%
        Box(modifier = Modifier.weight(0.6f)) {
            if (selectedMovieId != null) {
                DetailScreen(movieId = selectedMovieId!!)
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select a movie to view details",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }
    }
}
