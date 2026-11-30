package io.github.mexikoedi.smdf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import dagger.hilt.android.AndroidEntryPoint
import io.github.mexikoedi.smdf.data.api.TmdbMovieApi.Companion.IMAGE_BASE_URL
import io.github.mexikoedi.smdf.ui.NavGraph
import io.github.mexikoedi.smdf.ui.theme.SMDFTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SMDFTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    NavGraph(baseUrl = IMAGE_BASE_URL)
                }
            }
        }
    }
}
