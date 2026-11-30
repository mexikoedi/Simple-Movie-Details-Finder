package io.github.mexikoedi.smdf.data.repository

import io.github.mexikoedi.smdf.data.api.Movie
import io.github.mexikoedi.smdf.data.api.TmdbMovieApi
import io.github.mexikoedi.smdf.data.database.LocalMovieRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow

class DefaultMovieRepository @Inject constructor(
    private val api: TmdbMovieApi, private val localMovieRepository: LocalMovieRepository
) : MovieRepository {
    override fun searchMovies(query: String, page: Int): Flow<List<Movie>> = flow {
        val movies = api.searchMovies(query, page).results
        localMovieRepository.addMovies(movies)
        emit(movies)
    }

    override fun getMovieDetails(movieId: Long): Flow<Movie?> = flow {
        val localMovie = localMovieRepository.getMovieDetails(movieId).firstOrNull()

        if (localMovie != null && localMovie.genres.isNotEmpty() && localMovie.runtime != null) {
            emit(localMovie)

            return@flow
        }

        try {
            val remoteMovie = api.getMovieDetails(movieId)
            localMovieRepository.addMovies(listOf(remoteMovie))
            emit(remoteMovie)
        } catch (exception: Exception) {
            if (exception is CancellationException) throw exception

            if (localMovie != null) {
                emit(localMovie)
            } else {
                throw exception
            }
        }
    }
}
