package io.github.mexikoedi.smdf.ui.detail

import androidx.annotation.StringRes
import io.github.mexikoedi.smdf.data.api.Movie

data class DetailState(
    val movie: Movie? = null,
    val isLoading: Boolean = false,
    @StringRes val errorMessage: Int? = null
)
