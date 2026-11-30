package io.github.mexikoedi.smdf.ui.detail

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
class DetailViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {
    private var detailJob: Job? = null
    private val _uiState = MutableStateFlow(DetailState())
    val uiState: StateFlow<DetailState> = _uiState.asStateFlow()

    fun fetchMovieDetails(movieId: Long) {
        detailJob?.cancel()
        _uiState.value = DetailState(isLoading = true)

        detailJob = viewModelScope.launch {
            try {
                repository.getMovieDetails(movieId).collect { movie ->
                    _uiState.update { it.copy(movie = movie, isLoading = false) }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

                _uiState.update {
                    it.copy(
                        isLoading = false, errorMessage = R.string.detail_error
                    )
                }
            }
        }
    }
}
