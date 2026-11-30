package io.github.mexikoedi.smdf.ui.detail

import io.github.mexikoedi.smdf.FakeMovieRepository
import io.github.mexikoedi.smdf.MainDispatcherRule
import io.github.mexikoedi.smdf.data.api.Movie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun repositoryFailureBecomesRetryableErrorState() = runTest(mainDispatcherRule.testDispatcher) {
        var shouldFail = true
        val movie = Movie(
            id = 42, title = "Movie 42", overview = "Overview", posterPath = null, voteAverage = 7f
        )

        val repository = FakeMovieRepository(detailHandler = {
            if (shouldFail) {
                flow { throw IllegalStateException("offline") }
            } else {
                flow { emit(movie) }
            }
        })

        val viewModel = DetailViewModel(repository)
        viewModel.fetchMovieDetails(42)
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
        shouldFail = false
        viewModel.fetchMovieDetails(42)
        advanceUntilIdle()
        assertEquals(movie, viewModel.uiState.value.movie)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun successfulFetchPublishesMovie() = runTest(mainDispatcherRule.testDispatcher) {
        val movie = Movie(
            id = 42, title = "Movie 42", overview = "Overview", posterPath = null, voteAverage = 7f
        )
        val repository = FakeMovieRepository(detailHandler = { flow { emit(movie) } })
        val viewModel = DetailViewModel(repository)
        viewModel.fetchMovieDetails(42)
        advanceUntilIdle()
        assertEquals(movie, viewModel.uiState.value.movie)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }
}
