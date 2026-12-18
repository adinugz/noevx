// Layar Pola dengar — statistik penuh ala PixelMusic: rentang waktu bisa
// diganti, total dengar, lagu/artis/album/genre teratas, jam paling aktif.
// Datanya ListeningStats yang sama dengan Wrapped; bedanya ini halaman
// angka yang bisa dibaca, Wrapped poster yang bisa dibagikan.
package com.music.noevx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.R
import com.music.noevx.data.stats.ListeningStats
import com.music.noevx.data.stats.RankedEntry
import com.music.noevx.data.stats.ReplayPeriod
import com.music.noevx.data.stats.ReplaySummary
import com.music.noevx.ui.theme.AccentPastel

@Composable
fun PolaDengarScreen(
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var period by remember { mutableStateOf(ReplayPeriod.THIS_WEEK) }
    var summary by remember { mutableStateOf<ReplaySummary?>(null) }
    LaunchedEffect(period) {
        summary = runCatching { ListeningStats.summary(period) }.getOrNull()
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(contentPadding)) {
            Text(
                text = stringResource(R.string.listening_pattern),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp),
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PeriodChip(stringResource(R.string.pattern_period_week), period == ReplayPeriod.THIS_WEEK) {
                    period = ReplayPeriod.THIS_WEEK
                }
                PeriodChip(stringResource(R.string.pattern_period_month), period == ReplayPeriod.THIS_MONTH) {
                    period = ReplayPeriod.THIS_MONTH
                }
                PeriodChip(stringResource(R.string.pattern_period_year), period == ReplayPeriod.THIS_YEAR) {
                    period = ReplayPeriod.THIS_YEAR
                }
                PeriodChip(stringResource(R.string.pattern_period_all), period == ReplayPeriod.ALL_TIME) {
                    period = ReplayPeriod.ALL_TIME
                }
            }
            val data = summary
            if (data == null || data.isEmpty) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.pattern_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
                return@Column
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item {
                    SettingsGroup(topSpacing = 10.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                        ) {
                            StatBlock(
                                value = formatPatternMinutes(data.minutes),
                                label = stringResource(R.string.pattern_total),
                                modifier = Modifier.weight(1f),
                            )
                            StatBlock(
                                value = data.totalPlays.toString(),
                                label = stringResource(R.string.pattern_plays),
                                modifier = Modifier.weight(1f),
                            )
                            StatBlock(
                                value = data.distinctSongs.toString(),
                                label = stringResource(R.string.pattern_distinct_songs),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                item {
                    SettingsGroup(topSpacing = 14.dp) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                            Text(
                                text = stringResource(R.string.pattern_peak_hour_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            data.peakHour?.let { hour ->
                                Text(
                                    text = stringResource(
                                        R.string.pattern_peak_hour,
                                        "%02d.00".format(hour),
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            HourBars(data.hourOfDay)
                        }
                    }
                }
                if (data.songs.isNotEmpty()) {
                    item {
                        RankedGroup(
                            title = stringResource(R.string.pattern_top_songs),
                            entries = data.songs.take(10).map {
                                RankedEntry(
                                    title = it.song.title,
                                    subtitle = it.song.artist,
                                    artworkUrl = it.song.thumbnailUrl,
                                    browseId = null,
                                    ms = it.ms,
                                    plays = it.plays,
                                )
                            },
                        )
                    }
                }
                if (data.artists.isNotEmpty()) {
                    item {
                        RankedGroup(
                            title = stringResource(R.string.pattern_top_artists),
                            entries = data.artists.take(10),
                        )
                    }
                }
                if (data.albums.isNotEmpty()) {
                    item {
                        RankedGroup(
                            title = stringResource(R.string.pattern_top_albums),
                            entries = data.albums.take(10),
                        )
                    }
                }
                if (data.genres.isNotEmpty()) {
                    item {
                        RankedGroup(
                            title = stringResource(R.string.pattern_top_genres),
                            entries = data.genres.take(10),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    )
}

@Composable
private fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HourBars(hourOfDay: List<Long>) {
    val max = (hourOfDay.maxOrNull() ?: 0L).coerceAtLeast(1L)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        hourOfDay.forEachIndexed { hour, ms ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((72f * ms / max).dp.coerceAtLeast(3.dp))
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (ms == max && ms > 0) {
                                AccentPastel
                            } else if (ms > 0) {
                                AccentPastel.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        ),
                )
                if (hour % 6 == 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = hour.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RankedGroup(title: String, entries: List<RankedEntry>) {
    SettingsGroup(topSpacing = 14.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(12.dp))
            entries.forEachIndexed { index, entry ->
                if (index > 0) Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = (index + 1).toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (index == 0) {
                            AccentPastel
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.width(28.dp),
                    )
                    if (entry.artworkUrl != null) {
                        AsyncImage(
                            model = entry.artworkUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface),
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!entry.subtitle.isNullOrBlank()) {
                            Text(
                                text = entry.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.pattern_plays_count, entry.plays),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun formatPatternMinutes(minutes: Long): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours > 0) "$hours j $rest mnt" else "$rest mnt"
}
