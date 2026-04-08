package com.example.movieapplication.uiscreen.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapplication.data.model.MovieEntity
import com.example.movieapplication.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.map

data class BrowseUiState(
    val movies: List<MovieEntity> = emptyList(),
    val filteredMovies: List<MovieEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val isLoading: Boolean = true,
    val sortOption: SortOption = SortOption.TITLE,
    val watchlistIds: Set<String> = emptySet()
)

enum class SortOption {
    TITLE, YEAR, RATING
}

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init {
        loadMovies()
        loadWatchlist()
    }

    private fun loadMovies() {
        viewModelScope.launch {
            repository.initializeDatabase()
            repository.getAllMovies().collect { movies ->
                _uiState.update { state ->
                    state.copy(
                        movies = movies,
                        isLoading = false
                    )
                }
                applyFilters()
            }
        }
    }

    private fun loadWatchlist() {
        viewModelScope.launch {
            repository.getWatchlist().collect { watchlist ->
                _uiState.update { state ->
                    state.copy(
                        watchlistIds = watchlist.map { it.movieId }.toSet()
                    )
                }
                applyFilters()
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(searchQuery = query)
        }
        applyFilters()
    }

    fun updateSelectedGenre(genre: String) {
        _uiState.update { state ->
            state.copy(selectedGenre = genre)
        }
        applyFilters()
    }

    fun updateSortOption(option: SortOption) {
        _uiState.update { state ->
            state.copy(sortOption = option)
        }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.movies

        // Apply genre filter
        if (state.selectedGenre != "All") {
            filtered = filtered.filter { it.genre == state.selectedGenre }
        }

        // Apply search filter
        if (state.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(state.searchQuery, ignoreCase = true)
            }
        }

        // Apply sorting
        filtered = when (state.sortOption) {
            SortOption.TITLE -> filtered.sortedBy { it.title }
            SortOption.YEAR -> filtered.sortedByDescending { it.year }
            SortOption.RATING -> filtered.sortedByDescending { it.rating ?: 0.0 }
        }

        _uiState.update { state ->
            state.copy(filteredMovies = filtered)
        }
    }

    fun toggleWatchlist(movieId: String, isInWatchlist: Boolean) {
        viewModelScope.launch {
            if (isInWatchlist) {
                repository.removeFromWatchlist(movieId)
            } else {
                repository.addToWatchlist(movieId)
            }
        }
    }
}