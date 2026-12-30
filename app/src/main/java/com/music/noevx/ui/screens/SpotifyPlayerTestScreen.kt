package com.music.noevx.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.noevx.data.spotify.SpotifyWebPlayer
import kotlinx.coroutines.launch

@Composable
fun SpotifyPlayerTestScreen(
    signedIn: Boolean,
    onSignIn: () -> Unit,
    onBeforePlay: () -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val state by SpotifyWebPlayer.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var uri by remember { mutableStateOf("spotify:track:") }
    var busy by remember { mutableStateOf("") }

    fun run(label: String, block: suspend () -> Unit) {
        scope.launch {
            busy = label
            runCatching { block() }
            busy = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text("Spotify", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Sumber Spotify aktif. Lagu diputar player resmi Spotify, riwayat sinkron ke akun. " +
                "Pakai akun cadangan, jangan akun utama. Iklan akun Free tetap bunyi.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))
        if (!signedIn || state.loginRequired) {
            Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
                Text("Masuk Spotify")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { SpotifyWebPlayer.reload() }, modifier = Modifier.fillMaxWidth()) {
                Text("Muat ulang player")
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                state.ready -> "Player siap"
                state.loginRequired -> "Perlu masuk Spotify"
                else -> "Player memuat…"
            },
            style = MaterialTheme.typography.labelLarge,
        )
        if (state.trackName.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(state.trackName, style = MaterialTheme.typography.titleMedium)
            if (state.artistName.isNotBlank()) Text(state.artistName)
            Text(
                "${state.positionMs / 1000}s / ${state.durationMs / 1000}s" +
                    if (state.isBuffering) " · buffering" else if (state.isPaused) " · pause" else " · play",
            )
        }
        if (state.error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = uri,
            onValueChange = { uri = it },
            label = { Text("URI / link lagu Spotify") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                onBeforePlay()
                run("play") { SpotifyWebPlayer.playUri(uri) }
            },
            enabled = state.ready && uri.length > 14,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (busy == "play") "Memutar…" else "Putar lagu") }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { run("pause") { if (state.isPaused) SpotifyWebPlayer.resume() else SpotifyWebPlayer.pause() } },
                enabled = state.ready,
                modifier = Modifier.weight(1f),
            ) { Text(if (state.isPaused) "Play" else "Pause") }
            OutlinedButton(
                onClick = { run("next") { SpotifyWebPlayer.next() } },
                enabled = state.ready,
                modifier = Modifier.weight(1f),
            ) { Text("Next") }
            OutlinedButton(
                onClick = { run("seek") { SpotifyWebPlayer.seekTo(state.positionMs + 30_000) } },
                enabled = state.ready,
                modifier = Modifier.weight(1f),
            ) { Text("+30s") }
        }
        // Hidden official Web Player host (1dp, kept in hierarchy for media).
        AndroidView(
            factory = { SpotifyWebPlayer.attach(context) },
            modifier = Modifier.size(1.dp),
        )
    }
}
