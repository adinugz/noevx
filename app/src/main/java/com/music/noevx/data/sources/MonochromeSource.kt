package com.music.noevx.data.sources

import com.music.noevx.data.TrackLog
import com.music.noevx.data.model.Song
import com.music.noevx.data.monochrome.MonochromeService
import com.music.noevx.data.monochrome.MonochromeSession

private const val TAG = "Noevx"

class MonochromeSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.MONOCHROME
    override val displayName: String get() = config.label.ifBlank { SourceKind.MONOCHROME.label }

    /** Durations seen by [search], so [stream] can enforce the preview guard without another lookup. */
    private val knownDurations = mutableMapOf<String, Int>()

    /**
     * Honest about the session: search answers without one, but the audio
     * backends refuse, so a source with no fresh session is not Ok — it
     * needs the browser check on its row.
     */
    override suspend fun health(): SourceHealth = when {
        MonochromeSession.hasFreshSession() -> SourceHealth.Ok("Session active")
        MonochromeSession.breakerOpen() ->
            SourceHealth.Rejected("Session rejected — browser check needed")
        else -> SourceHealth.Rejected("Needs a browser check")
    }

    /** The official API is a single host; [waitForAll] and [request] are moot. */
    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
    ): List<Song> {
        if (query.isBlank()) return emptyList()
        // No session, no stream: answering the search anyway would only let
        // a dead URL win the resolver race. The row's browser check is the
        // way back in.
        if (!MonochromeSession.hasFreshSession()) return emptyList()
        TrackLog.d(TAG, "▶ Monochrome search() query=\"$query\" limit=$limit")
        val results = MonochromeService.search(query, limit)
        TrackLog.d(TAG, "  ✓ Monochrome returned ${results.size} tracks" + results.take(5)
            .joinToString(prefix = ": ", separator = "; ") { "'${it.title}' by '${it.artist}' ${it.durationSec}s id=${it.id}" }
            .takeIf { results.isNotEmpty() }.orEmpty())
        return results.map { hit ->
            hit.durationSec?.let { knownDurations[hit.id] = it }
            Song(
                videoId = SourceRegistry.trackKey(config.id, hit.id),
                title = hit.title,
                artist = hit.artist,
                thumbnailUrl = hit.artwork,
                durationText = hit.durationSec?.let { seconds ->
                    String.format("%d:%02d", seconds / 60, seconds % 60)
                },
                sourceQuality = "LOSSLESS",
                isExplicit = hit.isExplicit,
            )
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        TrackLog.d(TAG, "▶ Monochrome stream() trackId=$trackId request=$request")
        // A stated duration under 45s is a 30s preview, not the track — a miss,
        // so the resolver steps over to the next source. Unknown duration is
        // not evidence and is played.
        val known = knownDurations[trackId]
        if (known != null && known < MonochromeService.MIN_REAL_DURATION_SEC) {
            TrackLog.w(TAG, "  ✗ Monochrome track $trackId is a ${known}s preview; refusing")
            return null
        }
        val session = MonochromeSession.freshSession() ?: run {
            TrackLog.w(TAG, "  ✗ Monochrome has no fresh session; needs a browser check")
            return null
        }
        val url = MonochromeService.streamUrl(trackId, session)
        // Probe before believing: a refused session is a miss here, where
        // the resolver can still step over to the next source, not a dead
        // stream in the player. The URL carries the session, so it is
        // never logged.
        when (MonochromeService.probe(url)) {
            MonochromeService.Probe.Ok -> Unit
            MonochromeService.Probe.SessionRejected -> {
                TrackLog.w(TAG, "  ✗ Monochrome session rejected; breaker open")
                MonochromeSession.reject()
                return null
            }
            MonochromeService.Probe.Unreachable -> {
                TrackLog.w(TAG, "  ✗ Monochrome stream probe failed")
                return null
            }
        }
        TrackLog.d(TAG, "  ✓ Monochrome 16-bit stream verified")
        return SourceStream(
            url = url,
            format = StreamFormat(codec = "flac", bitDepth = 16),
            durationSec = known,
        )
    }
}
