package com.example.movieapplication.uiscreen.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.movieapplication.uiscreen.components.GenreChips
import com.example.movieapplication.uiscreen.components.MovieCard
import com.example.movieapplication.uiscreen.components.SearchBar
import com.example.movieapplication.uiscreen.components.SortOptions
import com.example.movieapplication.uiscreen.viewmodel.BrowseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    onMovieClick: (String) -> Unit,
    viewModel: BrowseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()

    ) {
        // Search Bar - Top
        SearchBar(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            SortOptions(
                currentSort = uiState.sortOption,
                onSortSelected = { viewModel.updateSortOption(it) }
            )

            GenreChips(
                selectedGenre = uiState.selectedGenre,
                onGenreSelected = { viewModel.updateSelectedGenre(it) },
                modifier = Modifier.weight(1f)
            )


        }
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.filteredMovies.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "No movies found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredMovies) { movie ->
                    MovieCard(
                        movie = movie,
                        isInWatchlist = movie.id in uiState.watchlistIds,
                        onClick = { onMovieClick(movie.id) },
                        onWatchlistToggle = {
                            viewModel.toggleWatchlist(movie.id, movie.id in uiState.watchlistIds)
                        }
                    )
                }
            }
        }
    }
}