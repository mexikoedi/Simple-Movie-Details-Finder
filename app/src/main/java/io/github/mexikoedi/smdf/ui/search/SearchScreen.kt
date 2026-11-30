package io.github.mexikoedi.smdf.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import io.github.mexikoedi.smdf.R
import io.github.mexikoedi.smdf.data.api.Movie
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

@Composable
fun SearchScreen(
    baseUrl: String,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val queryState = rememberTextFieldState(initialText = uiState.query)

    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.movie_search_title), style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Text(
                            stringResource(R.string.copyright, java.time.Year.now().toString()),
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SearchBar(
                queryState = queryState, onQueryChange = viewModel::searchMovies
            )
            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading && uiState.movies.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.errorMessage != null && uiState.movies.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(uiState.errorMessage ?: R.string.search_error))

                        Button(onClick = { viewModel.searchMovies(uiState.query) }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                uiState.query.isNotBlank() && uiState.movies.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.no_search_results), style = TextStyle(
                            fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground
                        ), modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                uiState.movies.isNotEmpty() -> {
                    SearchResultsListWithLoadMore(
                        searchResults = uiState.movies,
                        isLoading = uiState.isLoading,
                        canLoadMore = uiState.canLoadMore,
                        errorMessage = uiState.errorMessage,
                        baseUrl = baseUrl,
                        onLoadMoreClick = viewModel::loadNextPage,
                        onRetryClick = viewModel::loadNextPage,
                        onItemClick = { movie -> onNavigateToDetail(movie.id) })
                }
            }
        }
    }
}

@OptIn(FlowPreview::class)
@Composable
fun SearchBar(queryState: TextFieldState, onQueryChange: (String) -> Unit) {
    val borderColor =
        if (MaterialTheme.colorScheme.surface == Color.White) Color.Gray else Color.LightGray

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(BorderStroke(1.dp, borderColor), shape = MaterialTheme.shapes.medium)
            .padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            state = queryState,
            onKeyboardAction = { onQueryChange(queryState.text.toString()) },
            textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.fillMaxWidth()
        )

        if (queryState.text.isEmpty()) {
            Text(
                text = stringResource(R.string.search_hint),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                style = TextStyle(fontSize = 16.sp)
            )
        }
    }

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }.drop(1).debounce(300.milliseconds)
            .distinctUntilChanged().collect(onQueryChange)
    }
}

@Composable
fun MovieListItem(movie: Movie, baseUrl: String, onClick: () -> Unit) {
    val borderColor =
        if (MaterialTheme.colorScheme.surface == Color.White) Color.Gray else Color.LightGray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(BorderStroke(1.dp, borderColor), shape = MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = "$baseUrl${movie.posterPath}"),
            contentDescription = movie.title,
            modifier = Modifier
                .size(60.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    MaterialTheme.shapes.small
                ),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = movie.title, style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            ), modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SearchResultsListWithLoadMore(
    searchResults: List<Movie>,
    isLoading: Boolean,
    canLoadMore: Boolean,
    errorMessage: Int?,
    baseUrl: String,
    onLoadMoreClick: () -> Unit,
    onRetryClick: () -> Unit,
    onItemClick: (Movie) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(searchResults, key = { it.id }) { movie ->
                MovieListItem(
                    movie = movie, baseUrl = baseUrl, onClick = { onItemClick(movie) })
            }
        }

        when {
            errorMessage != null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(errorMessage))

                    Button(onClick = onRetryClick) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            canLoadMore && searchResults.size >= 20 -> {
                Button(
                    onClick = onLoadMoreClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(stringResource(R.string.load_more))
                    }
                }
            }
        }
    }
}
