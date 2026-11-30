package io.github.mexikoedi.smdf.ui.search

import io.github.mexikoedi.smdf.FakeMovieRepository
import io.github.mexikoedi.smdf.MainDispatcherRule
import io.github.mexikoedi.smdf.data.api.Movie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun searchSuccessPublishesMoviesAndStopsLoading() = runTest(mainDispatcherRule.testDispatcher) {
        val movie = movie(1)
        val repository = FakeMovieRepository(searchHandler = { _, _ -> flowOf(listOf(movie)) })
        val viewModel = SearchViewModel(repository)
        viewModel.searchMovies("Alien")
        advanceUntilIdle()
        assertEquals(listOf(movie), viewModel.uiState.value.movies)
        assertEquals("Alien", viewModel.uiState.value.query)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun failedNextPageKeepsResultsAndRetryRepeatsThatPage() =
        runTest(mainDispatcherRule.testDispatcher) {
            val requestedPages = mutableListOf<Int>()
            var failNextPage = true
            val first = movie(1)
            val second = movie(2)

            val repository = FakeMovieRepository(searchHandler = { _, page ->
                requestedPages += page

                when (page) {
                    1 -> flowOf(listOf(first))

                    2 -> if (failNextPage) {
                        flow { throw IllegalStateException("offline") }
                    } else {
                        flowOf(listOf(second))
                    }

                    else -> flowOf(emptyList())
                }
            })

            val viewModel = SearchViewModel(repository)
            viewModel.searchMovies("Alien")
            advanceUntilIdle()
            viewModel.loadNextPage()
            advanceUntilIdle()
            assertEquals(listOf(first), viewModel.uiState.value.movies)
            assertNotNull(viewModel.uiState.value.errorMessage)
            assertFalse(viewModel.uiState.value.isLoading)
            failNextPage = false
            viewModel.loadNextPage()
            advanceUntilIdle()
            assertEquals(listOf(1, 2, 2), requestedPages)
            assertEquals(listOf(first, second), viewModel.uiState.value.movies)
            assertEquals(null, viewModel.uiState.value.errorMessage)
        }

    private fun movie(id: Long) = Movie(
        id = id, title = "Movie $id", overview = "", posterPath = null, voteAverage = 0f
    )
}
