package com.samtv.app.ui.series

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items as tvItems
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.samtv.app.data.DirEntry
import com.samtv.app.data.MediaRepository
import com.samtv.app.ui.common.AdaptiveClickable
import com.samtv.app.ui.common.ErrorBox
import com.samtv.app.ui.common.LoadingBox
import com.samtv.app.ui.common.ScreenHeader
import com.samtv.app.ui.common.UiState
import com.samtv.app.ui.common.rememberDeviceLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun EpisodeScreen(
    seasonTitle: String,
    seasonUrl: String,
    onEpisodeClick: (DirEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = rememberDeviceLayout()
    var state by remember(seasonUrl) { mutableStateOf<UiState<List<DirEntry>>>(UiState.Loading) }

    LaunchedEffect(seasonUrl) {
        state = UiState.Loading
        state = withContext(Dispatchers.IO) {
            runCatching { MediaRepository.listEpisodes(seasonUrl) }
                .fold(
                    onSuccess = { UiState.Ready(it) },
                    onFailure = { UiState.Error(it.message ?: "Failed to load episodes") },
                )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = layout.screenPaddingH, vertical = layout.screenPaddingV),
    ) {
        ScreenHeader(title = seasonTitle, subtitle = "Episodes")

        when (val current = state) {
            UiState.Loading -> LoadingBox()
            is UiState.Error -> ErrorBox(current.message)
            is UiState.Ready -> {
                if (current.data.isEmpty()) {
                    ErrorBox("No episodes found")
                } else if (layout.isTelevision) {
                    TvLazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        tvItems(current.data, key = { it.url }) { episode ->
                            EpisodeRow(
                                title = episode.name,
                                onClick = { onEpisodeClick(episode) },
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        lazyItems(current.data, key = { it.url }) { episode ->
                            EpisodeRow(
                                title = episode.name,
                                onClick = { onEpisodeClick(episode) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EpisodeRow(
    title: String,
    onClick: () -> Unit,
) {
    AdaptiveClickable(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        focusedScale = 1.02f,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}
