// Tab "Anda" noevx — halaman diri. Kepala halamannya nama dari onboarding,
// gede dan polos tanpa kartu (pola YouTube Music); di bawahnya Pengaturan,
// pill Pesan dan Dengar Bareng, Streak, Wrapped, Pola dengar ala kartu
// statistik PixelMusic, lalu Riwayat, Ekualiser, Tentang. Satu fitur satu
// rumah: pintu-pintu ini tidak ada lagi di dalam Pengaturan.
package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.R
import com.music.noevx.ui.theme.AccentPastel

/** Satu batang hari di grafik Pola dengar: huruf hari, menit dengar, hari ini. */
data class AndaDay(
    val label: String,
    val minutes: Long,
    val isToday: Boolean,
)

@Composable
fun AndaScreen(
    signedIn: Boolean,
    /** Nama onboarding; kepala halaman. Kosong = tampil "Anda". */
    holderName: String,
    accountEmail: String?,
    accountThumbnailUrl: String?,
    /** Hari berturut-turut ada dengar; 0 = belum ada streak. */
    streakDays: Int,
    todayMinutes: Long,
    /** Tujuh hari terakhir, lama ke baru, hari ini paling kanan. */
    week: List<AndaDay>,
    /** Total dengar pekan ini dalam menit, rata-rata per hari, lagu teratas. */
    weekTotalMinutes: Long,
    weekAverageMinutes: Long,
    topSongTitle: String?,
    topSongArtist: String?,
    /** Percakapan dengan pesan belum dibaca; penanda di pill Pesan. */
    unreadChats: Int,
    onSignIn: () -> Unit,
    onOpenChatList: () -> Unit,
    onOpenListenTogether: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenPattern: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    /** Null bila tree ini tidak punya halaman Tentang (MAIN): barisnya disembunyikan. */
    onOpenAbout: (() -> Unit)?,
    /** Tombol Nyalakan saat hari ini belum ada dengar: antar ke Beranda. */
    onLightStreak: () -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            // Profil polos tanpa kartu: avatar lingkaran + nama gede.
            // Pencet masuk Akun & integrasi; tamu pencet Masuk.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAccount)
                    .padding(horizontal = GROUP_INSET + 4.dp)
                    .padding(top = 18.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (accountThumbnailUrl != null) {
                    AsyncImage(
                        model = accountThumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                } else {
                    Icon(
                        imageVector = SfIcons.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(18.dp),
                    )
                }
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = holderName.ifBlank { stringResource(R.string.anda) },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (signedIn) {
                            accountEmail.orEmpty()
                        } else {
                            stringResource(R.string.sign_in) + "  ›"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                androidx.compose.material3.IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = SfIcons.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        item {
            // Dua pill: Pesan dan Dengar Bareng, dua pintu sosialnya.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = GROUP_INSET)
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AndaPill(
                    icon = SfIcons.Message,
                    label = stringResource(R.string.chat_title),
                    badgeCount = unreadChats,
                    onClick = onOpenChatList,
                    modifier = Modifier.weight(1f),
                )
                AndaPill(
                    icon = SfIcons.Groups,
                    label = stringResource(R.string.listen_together),
                    badgeCount = 0,
                    onClick = onOpenListenTogether,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            SettingsGroup(topSpacing = 14.dp) {
                PatternCard(
                    week = week,
                    weekTotalMinutes = weekTotalMinutes,
                    weekAverageMinutes = weekAverageMinutes,
                    topSongTitle = topSongTitle,
                    topSongArtist = topSongArtist,
                    onClick = onOpenPattern,
                )
            }
        }
        item {
            SettingsGroup(topSpacing = 14.dp) {
                SettingsRow(
                    icon = SfIcons.BarChart,
                    title = stringResource(R.string.replay),
                    subtitle = stringResource(R.string.replay_subtitle),
                    onClick = onOpenReplay,
                )
            }
        }
        item {
            SettingsGroup(topSpacing = 14.dp) {
                SettingsRow(
                    icon = SfIcons.History,
                    title = stringResource(R.string.history),
                    onClick = onOpenHistory,
                )
                RowDivider()
                SettingsRow(
                    icon = SfIcons.Tune,
                    title = stringResource(R.string.equalizer),
                    subtitle = stringResource(R.string.equalizer_subtitle),
                    onClick = onOpenEqualizer,
                )
                if (onOpenAbout != null) {
                    RowDivider()
                    SettingsRow(
                        icon = SfIcons.Info,
                        title = stringResource(R.string.about),
                        onClick = onOpenAbout,
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AndaPill(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp),
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(AccentPastel),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StreakCard(
    streakDays: Int,
    todayMinutes: Long,
    onLightStreak: () -> Unit,
) {
    val lit = todayMinutes > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SfIcons.Flame,
            contentDescription = null,
            tint = if (lit) AccentPastel else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(12.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = if (streakDays > 0) {
                    pluralStringResource(R.plurals.streak_days, streakDays, streakDays)
                } else {
                    stringResource(R.string.streak_start)
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.streak_today_minutes, todayMinutes.toInt()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!lit) {
            Button(onClick = onLightStreak) {
                Text(text = stringResource(R.string.streak_light))
            }
        }
    }
}

/**
 * Pola dengar ala kartu statistik PixelMusic: total pekan ini angka besar,
 * rata-rata per hari, lagu teratas, grafik batang tujuh hari. Pencet masuk
 * Wrapped, tempat angka-angka ini dibedah penuh.
 */
@Composable
private fun PatternCard(
    week: List<AndaDay>,
    weekTotalMinutes: Long,
    weekAverageMinutes: Long,
    topSongTitle: String?,
    topSongArtist: String?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = SfIcons.ShowChart,
                contentDescription = null,
                tint = AccentPastel,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.listening_pattern),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.this_week),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = formatMinutes(weekTotalMinutes),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.pattern_total_week),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = formatMinutes(weekAverageMinutes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.pattern_average_day),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (!topSongTitle.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.pattern_top_song),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (topSongArtist.isNullOrBlank()) {
                    topSongTitle
                } else {
                    "$topSongTitle · $topSongArtist"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(16.dp))
        WeekBars(week = week)
    }
}

@Composable
private fun WeekBars(week: List<AndaDay>) {
    val maxMinutes = (week.maxOfOrNull { it.minutes } ?: 0L).coerceAtLeast(1L)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEach { day ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (day.minutes > 0) day.minutes.toString() else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((64f * day.minutes / maxMinutes).dp.coerceAtLeast(4.dp))
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (day.isToday) {
                                AccentPastel
                            } else if (day.minutes > 0) {
                                AccentPastel.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (day.isToday) {
                        AccentPastel
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

/** 232 -> "3 j 52 mnt", 45 -> "45 mnt", 0 -> "0 mnt". */
private fun formatMinutes(minutes: Long): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours > 0) "$hours j $rest mnt" else "$rest mnt"
}
