package com.example.movieapplication.uiscreen.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapplication.data.model.MovieEntity
import com.example.movieapplication.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject


data class WatchlistUiState(
    val watchlistMovies: List<MovieEntity> = emptyList(),
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false
)

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchlistUiState())
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    init {
        loadWatchlist()
    }

    private fun loadWatchlist() {
        viewModelScope.launch {
            repository.getWatchlist().collectLatest { watchlistItems ->
                val movies = watchlistItems.mapNotNull { item ->
                    repository.getMovieById(item.movieId)
                }
                _uiState.update { state ->
                    state.copy(
                        watchlistMovies = movies,
                        isLoading = false,
                        isEmpty = movies.isEmpty()
                    )
                }
            }
        }
    }
}