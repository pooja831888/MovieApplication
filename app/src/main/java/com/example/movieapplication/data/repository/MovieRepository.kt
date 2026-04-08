package com.example.movieapplication.data.repository

import android.content.Context
import com.example.movieapplication.data.local.MovieDatabase
import com.example.movieapplication.data.model.MovieEntity
import com.example.movieapplication.data.model.PartEntity
import com.example.movieapplication.data.model.WatchlistEntity
import com.example.movieapplication.data.remote.JsonMovieLoader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val context: Context
) {
    private val database = MovieDatabase.getDatabase(context)
    private val dao = database.movieDao()
    private val jsonLoader = JsonMovieLoader(context)

    suspend fun initializeDatabase() {
        if (dao.getAllMovies().firstOrNull().isNullOrEmpty()) {
            val movies = jsonLoader.loadMoviesFromJson()
            val movieEntities = movies.map { movie ->
                MovieEntity(
                    id = movie.id,
                    title = movie.title,
                    year = movie.year,
                    genre = movie.genre,
                    rating = movie.rating,
                    director = movie.director,
                    duration = movie.duration,
                    poster = movie.poster,
                    description = movie.description,
                    language = movie.language,
                    trending = movie.trending,
                    isCompleted = false
                )
            }
            dao.insertMovies(movieEntities)

            val partEntities = movies.flatMap { movie ->
                movie.parts.map { part ->
                    PartEntity(
                        movieId = movie.id,
                        partId = part.partId,
                        title = part.title,
                        watched = part.watched,
                        duration = part.duration
                    )
                }
            }
            dao.insertParts(partEntities)
        }
    }

    fun getAllMovies(): Flow<List<MovieEntity>> {
        return dao.getAllMovies()
    }

    suspend fun addToWatchlist(movieId: String) {
        dao.addToWatchlist(WatchlistEntity(movieId))
    }

    suspend fun removeFromWatchlist(movieId: String) {
        dao.removeFromWatchlist(WatchlistEntity(movieId))
    }

    fun getWatchlist(): Flow<List<WatchlistEntity>> {
        return dao.getWatchlist()
    }

    suspend fun isMovieInWatchlist(movieId: String): Boolean {
        return dao.isMovieInWatchlist(movieId)
    }

    suspend fun togglePartWatched(movieId: String, partId: String, watched: Boolean) {
        val part = dao.getPartsForMovie(movieId).find { it.partId == partId }
        part?.let {
            it.watched = watched
            dao.updatePart(it)
        }

        val totalParts = dao.getTotalPartsCount(movieId)
        if (totalParts > 0) {
            val watchedParts = dao.getWatchedPartsCount(movieId)
            val movie = dao.getMovieById(movieId)
            movie?.let {
                it.isCompleted = watchedParts == totalParts
                dao.updateMovie(it)
            }
        }
    }

    suspend fun markMovieAsCompleted(movieId: String) {
        val movie = dao.getMovieById(movieId)
        movie?.let {
            it.isCompleted = true
            dao.updateMovie(it)
        }
    }

    suspend fun getPartsForMovie(movieId: String): List<PartEntity> {
        return dao.getPartsForMovie(movieId)
    }

    suspend fun getMovieById(movieId: String): MovieEntity? {
        return dao.getMovieById(movieId)
    }

}