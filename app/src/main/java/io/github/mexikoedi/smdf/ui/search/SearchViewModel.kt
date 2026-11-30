package io.github.mexikoedi.smdf.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mexikoedi.smdf.R
import io.github.mexikoedi.smdf.data.repository.MovieRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {
    private var page = 1
    private var searchJob: Job? = null
    private var loadMoreJob: Job? = null
    private val _uiState = MutableStateFlow(SearchState())
    val uiState: StateFlow<SearchState> = _uiState.asStateFlow()

    fun searchMovies(query: String) {
        searchJob?.cancel()
        loadMoreJob?.cancel()
        page = 1

        if (query.isBlank()) {
            _uiState.value = SearchState(query = query)

            return
        }

        _uiState.value = SearchState(query = query, isLoading = true)

        searchJob = viewModelScope.launch {
            try {
                repository.searchMovies(query, page).collect { movies ->
                    _uiState.update {
                        it.copy(
                            movies = movies, canLoadMore = movies.isNotEmpty(), isLoading = false
                        )
                    }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

                _uiState.update {
                    it.copy(
                        isLoading = false, errorMessage = R.string.search_error
                    )
                }
            }
        }
    }

    fun loadNextPage() {
        val currentState = _uiState.value

        if (currentState.isLoading || !currentState.canLoadMore || currentState.query.isBlank()) {
            return
        }

        val nextPage = page + 1

        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        loadMoreJob = viewModelScope.launch {
            try {
                repository.searchMovies(currentState.query, nextPage).collect { newMovies ->
                    page = nextPage

                    _uiState.update {
                        it.copy(
                            movies = it.movies + newMovies,
                            canLoadMore = newMovies.isNotEmpty(),
                            isLoading = false
                        )
                    }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

                _uiState.update {
                    it.copy(
                        isLoading = false, errorMessage = R.string.load_more_error
                    )
                }
            }
        }
    }
}
