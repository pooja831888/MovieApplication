package com.example.movieapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey


data class MovieResponse(
    val result: Boolean,
    val msg: String,
    val data: List<Movie>
)

data class Movie(
    val id: String,
    val title: String,
    val year: Int,
    val genre: String?,
    val rating: Double?,
    val director: String?,
    val duration: String?,
    val poster: String?,
    val description: String?,
    val language: String?,
    val trending: Boolean,
    val parts: List<Part>
)

data class Part(
    val partId: String,
    val title: String,
    val watched: Boolean = false,
    val duration: String
)

// Room Entities
@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val year: Int,
    val genre: String?,
    val rating: Double?,
    val director: String?,
    val duration: String?,
    val poster: String?,
    val description: String?,
    val language: String?,
    val trending: Boolean,
    var isCompleted: Boolean = false
)

@Entity(tableName = "parts", primaryKeys = ["movieId", "partId"])
data class PartEntity(
    val movieId: String,
    val partId: String,
    val title: String,
    var watched: Boolean,
    val duration: String
)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey
    val movieId: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)