package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.sharedui.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.music.noevx.data.model.MoodGenre
import com.music.noevx.data.model.MoodGenreSection
import com.music.noevx.data.model.UiState
import com.music.noevx.ui.components.PAGE_GUTTER
import com.music.noevx.ui.components.PullToRefresh

/**
 * The Search tab after the merge: one discovery page, Spotify-style.
 *
 * Top to bottom: a fake search bar (the SearchField pill without a field
 * in it — any tap opens the real search screen), then the mood and genre
 * grid (the old Explore tab's page, reused through [exploreGridItems]).
 *
 * The real search screen is not rebuilt here: the fake bar opens it over
 * this page, and it keeps its own field in the top bar exactly as before.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchDiscoveryScreen(
    exploreState: UiState<List<MoodGenreSection>>,
    onCategoryClick: (MoodGenre) -> Unit,
    onExploreRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    listState: LazyListState,
    onOpenSearch: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = moodColumns(maxWidth)
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "discovery:title") {
                    // The big page heading, the old Explore tab's pattern:
                    // the heading names the page — the top bar's own
                    // title stays hidden.
                    Text(
                        text = stringResource(Res.string.search),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(
                            start = PAGE_GUTTER,
                            end = PAGE_GUTTER,
                            top = 8.dp,
                            bottom = 14.dp,
                        ),
                    )
                }
                item(key = "discovery:search-field") {
                    // The fake search bar: the SearchField pill without a
                    // field in it. Any tap opens the real search screen;
                    // nothing here takes focus or raises the keyboard.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = PAGE_GUTTER, end = PAGE_GUTTER, top = 8.dp, bottom = 16.dp)
                            .height(46.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(11.dp))
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(onClick = onOpenSearch)
                            .padding(start = 8.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            SfIcons.Search,
                            contentDescription = stringResource(Res.string.search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp).padding(6.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(Res.string.search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                exploreGridItems(
                    state = exploreState,
                    columns = columns,
                    onCategoryClick = onCategoryClick,
                    onRetry = onExploreRetry,
                )
            }
        }
    }
}
