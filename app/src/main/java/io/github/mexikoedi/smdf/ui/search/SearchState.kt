package io.github.mexikoedi.smdf.ui.search

import androidx.annotation.StringRes
import io.github.mexikoedi.smdf.data.api.Movie

data class SearchState(
    val query: String = "",
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val canLoadMore: Boolean = true,
    @StringRes val errorMessage: Int? = null
)
