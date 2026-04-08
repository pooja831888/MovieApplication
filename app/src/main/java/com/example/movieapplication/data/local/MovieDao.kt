package com.example.movieapplication.data.local
import androidx.room.*
import com.example.movieapplication.data.model.MovieEntity
import com.example.movieapplication.data.model.PartEntity
import com.example.movieapplication.data.model.WatchlistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParts(parts: List<PartEntity>)

    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: String): MovieEntity?

    @Update
    suspend fun updateMovie(movie: MovieEntity)

    @Query("SELECT * FROM watchlist")
    fun getWatchlist(): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(watchlistItem: WatchlistEntity)

    @Delete
    suspend fun removeFromWatchlist(watchlistItem: WatchlistEntity)

    @Query("SELECT * FROM parts WHERE movieId = :movieId")
    suspend fun getPartsForMovie(movieId: String): List<PartEntity>

    @Update
    suspend fun updatePart(part: PartEntity)

    @Query("SELECT COUNT(*) FROM parts WHERE movieId = :movieId AND watched = 1")
    suspend fun getWatchedPartsCount(movieId: String): Int

    @Query("SELECT COUNT(*) FROM parts WHERE movieId = :movieId")
    suspend fun getTotalPartsCount(movieId: String): Int

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE movieId = :movieId)")
    suspend fun isMovieInWatchlist(movieId: String): Boolean
}