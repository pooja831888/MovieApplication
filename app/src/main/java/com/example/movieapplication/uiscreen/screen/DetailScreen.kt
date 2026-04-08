package com.example.movieapplication.uiscreen.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.movieapplication.uiscreen.viewmodel.SharedViewModel
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(
    movieId: String,
    viewModel: SharedViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailState.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(movieId) {
        viewModel.loadMovieDetails(movieId)
    }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
    } else if (uiState.movie == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text("Movie not found", modifier = Modifier.padding(16.dp))
        }
    } else {
        val movie = uiState.movie!!

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Poster
                AsyncImage(
                    model = movie.poster ?: "",
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(600.dp),
                    contentScale = ContentScale.FillWidth,
                    error = painterResource(id = android.R.drawable.ic_menu_gallery)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "${movie.year} • ${movie.genre ?: "Unknown genre"} • ${movie.duration ?: "Duration unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Rating: ${movie.rating?.toString() ?: "Not rated"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Director: ${movie.director ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Language: ${movie.language ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Description
                movie.description?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.toggleWatchlist(movie.id, uiState.isInWatchlist)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isInWatchlist)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.isInWatchlist)
                                Icons.Default.Remove else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (uiState.isInWatchlist) "Remove from Watchlist" else "Add to Watchlist",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Parts & Episodes",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (uiState.parts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = "No parts listed",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(uiState.parts) { part ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = part.watched,
                            onCheckedChange = {
                                if (uiState.isInWatchlist) {
                                    viewModel.togglePartWatched(movie.id, part.partId, part.watched)
                                }
                            },
                            enabled = uiState.isInWatchlist
                        )
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = part.title,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = part.duration,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (uiState.isInWatchlist && uiState.allPartsWatched && !movie.isCompleted) {
                    item {
                        Button(
                            onClick = {
                                scope.launch {
                                    viewModel.markMovieAsCompleted(movie.id)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text("Mark Movie as Completed")
                        }
                    }
                }

                if (movie.isCompleted) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Text(
                                text = "✓ Completed",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
