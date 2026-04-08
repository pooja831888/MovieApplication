package com.example.movieapplication.uiscreen.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.movieapplication.uiscreen.components.MovieCard
import com.example.movieapplication.uiscreen.viewmodel.WatchlistViewModel

@Composable
fun WatchlistScreen(
    onMovieClick: (String) -> Unit,
    viewModel: WatchlistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
    } else if (uiState.isEmpty) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "📭",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "Your watchlist is empty",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Add movies from the browse screen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.watchlistMovies) { movie ->
                MovieCard(
                    movie = movie,
                    isInWatchlist = true,
                    onClick = { onMovieClick(movie.id) },
                    onWatchlistToggle = { /* Handled in detail screen */ }
                )
            }
        }
    }
}