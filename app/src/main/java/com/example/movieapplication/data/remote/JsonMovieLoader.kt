package com.example.movieapplication.data.remote

import android.content.Context
import com.example.movieapplication.data.model.Movie
import com.example.movieapplication.data.model.MovieResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class JsonMovieLoader(private val context: Context) {

    suspend fun loadMoviesFromJson(): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.assets.open("movies.json")
                .bufferedReader().use { it.readText() }

            val response = Gson().fromJson(jsonString, MovieResponse::class.java)
            response.data
        } catch (e: IOException) {
            e.printStackTrace()
            emptyList()
        }
    }
}

