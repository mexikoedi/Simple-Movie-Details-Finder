package io.github.mexikoedi.smdf

import io.github.mexikoedi.smdf.data.api.Movie
import io.github.mexikoedi.smdf.data.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeMovieRepository(
    var searchHandler: (String, Int) -> Flow<List<Movie>> = { _, _ -> flowOf(emptyList()) },
    var detailHandler: (Long) -> Flow<Movie?> = { flowOf(null) }
) : MovieRepository {
    override fun searchMovies(query: String, page: Int): Flow<List<Movie>> =
        searchHandler(query, page)

    override fun getMovieDetails(movieId: Long): Flow<Movie?> = detailHandler(movieId)
}
