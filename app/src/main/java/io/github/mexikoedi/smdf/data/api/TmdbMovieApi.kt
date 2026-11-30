package io.github.mexikoedi.smdf.data.api

import io.github.mexikoedi.smdf.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter

class TmdbMovieApi(private val client: HttpClient) {
    companion object {
        const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
    }

    suspend fun searchMovies(query: String, page: Int): MovieResultDto =
        client.get("https://api.themoviedb.org/3/search/movie") {
            parameter("query", query)
            parameter("page", page)
            parameter("include_adult", false)
            parameter("language", "en-US")
            header("accept", "application/json")
            header("Authorization", "Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}")
        }.body()

    suspend fun getMovieDetails(movieId: Long): Movie =
        client.get("https://api.themoviedb.org/3/movie/$movieId") {
            header("accept", "application/json")
            header("Authorization", "Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}")
        }.body()
}
