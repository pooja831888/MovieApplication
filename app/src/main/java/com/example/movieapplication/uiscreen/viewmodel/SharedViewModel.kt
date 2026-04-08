package com.example.movieapplication.uiscreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapplication.data.model.MovieEntity
import com.example.movieapplication.data.model.PartEntity
import com.example.movieapplication.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val movie: MovieEntity? = null,
    val parts: List<PartEntity> = emptyList(),
    val isInWatchlist: Boolean = false,
    val allPartsWatched: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class SharedViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    suspend fun loadMovieDetails(movieId: String) {
        _detailState.update { it.copy(isLoading = true) }

        val movie = repository.getMovieById(movieId)
        val parts = repository.getPartsForMovie(movieId)
        val isInWatchlist = repository.isMovieInWatchlist(movieId)
        val totalParts = parts.size
        val watchedParts = parts.count { it.watched }
        val allPartsWatched = totalParts > 0 && watchedParts == totalParts

        _detailState.update {
            it.copy(
                movie = movie,
                parts = parts,
                isInWatchlist = isInWatchlist,
                allPartsWatched = allPartsWatched,
                isLoading = false
            )
        }
    }

    fun toggleWatchlist(movieId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            if (currentStatus) {
                repository.removeFromWatchlist(movieId)
            } else {
                repository.addToWatchlist(movieId)
            }
            _detailState.update { it.copy(isInWatchlist = !currentStatus) }
        }
    }

    fun togglePartWatched(movieId: String, partId: String, currentWatched: Boolean) {
        viewModelScope.launch {
            repository.togglePartWatched(movieId, partId, !currentWatched)
            loadMovieDetails(movieId)
        }
    }

    fun markMovieAsCompleted(movieId: String) {
        viewModelScope.launch {
            repository.markMovieAsCompleted(movieId)
            _detailState.update { it.copy(allPartsWatched = true) }
        }
    }
}