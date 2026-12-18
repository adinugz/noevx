package com.music.noevx.data.sources

import com.music.noevx.data.TrackLog
import com.music.noevx.data.model.Song
import com.music.noevx.data.monochrome.MonochromeService

private const val TAG = "Noevx"

class MonochromeSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.MONOCHROME
    override val displayName: String get() = config.label.ifBlank { SourceKind.MONOCHROME.label }

    /** Durations seen by [search], so [stream] can enforce the preview guard without another lookup. */
    private val knownDurations = mutableMapOf<String, Int>()

    /** Always Ok: the official API needs no authentication to search or stream. */
    override suspend fun health(): SourceHealth = SourceHealth.Ok()

    /** The official API is a single host; [waitForAll] and [request] are moot. */
    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
    ): List<Song> {
        if (query.isBlank()) return emptyList()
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
        // The official API serves the 16-bit FLAC directly at /track/{id} —
        // no auth, no second lookup. See [MonochromeService].
        val url = MonochromeService.streamUrl(trackId)
        TrackLog.d(TAG, "  ✓ Monochrome 16-bit $url")
        return SourceStream(
            url = url,
            format = StreamFormat(codec = "flac", bitDepth = 16),
            durationSec = known,
        )
    }
}
