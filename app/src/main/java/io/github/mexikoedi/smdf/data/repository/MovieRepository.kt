package io.github.mexikoedi.smdf.data.repository

import io.github.mexikoedi.smdf.data.api.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun searchMovies(query: String, page: Int): Flow<List<Movie>>

    fun getMovieDetails(movieId: Long): Flow<Movie?>
}
