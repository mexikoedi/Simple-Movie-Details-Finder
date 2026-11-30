package io.github.mexikoedi.smdf.data.api

import io.github.mexikoedi.smdf.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TmdbMovieApiTest {
    @Test
    fun searchUsesConfiguredReadAccessTokenAsBearerAuthorization() = runTest {
        var authorization: String? = null
        var requestUrl: String? = null

        val client = HttpClient(MockEngine { request ->
            authorization = request.headers[HttpHeaders.Authorization]
            requestUrl = request.url.toString()
            respond(
                content = """{"results":[]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        client.use { client ->
            TmdbMovieApi(client).searchMovies("star wars", 1)
            assertEquals("Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}", authorization)
            assertFalse(requestUrl.orEmpty().contains("api_key="))
        }
    }
}
