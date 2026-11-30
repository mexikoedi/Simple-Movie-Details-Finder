package io.github.mexikoedi.smdf.data.database

import io.github.mexikoedi.smdf.data.api.Movie
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalMovieRepository @Inject constructor(
    private val localMovieDao: LocalMovieDao
) {
    suspend fun addMovies(movies: List<Movie>) {
        localMovieDao.addMovies(movies.map { movie ->
            LocalMovie(
                id = movie.id,
                title = movie.title,
                overview = movie.overview,
                posterPath = movie.posterPath,
                voteAverage = movie.voteAverage,
                genres = movie.genres,
                releaseDate = movie.releaseDate,
                runtime = movie.runtime
            )
        })
    }

    fun getMovieDetails(id: Long): Flow<Movie?> {
        return localMovieDao.getMovieDetails(id).map { localMovie ->
            localMovie?.let {
                Movie(
                    id = it.id,
                    title = it.title,
                    overview = it.overview,
                    posterPath = it.posterPath,
                    voteAverage = it.voteAverage,
                    genres = it.genres,
                    releaseDate = it.releaseDate,
                    runtime = it.runtime
                )
            }
        }
    }
}
