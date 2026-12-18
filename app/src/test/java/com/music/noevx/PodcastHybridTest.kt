package com.music.noevx

import com.music.noevx.data.LocaleTags
import com.music.noevx.data.YtMusicRepository
import com.music.noevx.data.innertube.InnertubeParser
import com.music.noevx.data.model.BrowseType
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastShelf
import com.music.noevx.data.model.PodcastShow
import com.music.noevx.data.model.PodcastSource
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.isPodcastEpisode
import com.music.noevx.data.model.podcastYouTubeVideoId
import com.music.noevx.data.podcast.PodcastStore
import com.music.noevx.playback.DirectSourceGate
import com.music.noevx.ui.MainViewModel
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PodcastHybridTest {

    @Test
    fun `episode marker rides in the id`() {
        val episode = Song(
            videoId = "pod:yt:abc123XYZ-_",
            title = "Episode",
            artist = "Show",
            thumbnailUrl = null,
        )
        assertTrue(episode.isPodcastEpisode)
        assertEquals("abc123XYZ-_", episode.podcastYouTubeVideoId)
        val song = episode.copy(videoId = "abc123XYZ-_")
        assertFalse(song.isPodcastEpisode)
    }

    @Test
    fun `MPSP and rss ids resolve as podcast`() {
        assertEquals(BrowseType.PODCAST, MainViewModel.browseTypeOf("MPSPPLabc"))
        assertEquals(
            BrowseType.PODCAST,
            MainViewModel.browseTypeOf("rss:https://example.com/feed.xml"),
        )
    }

    @Test
    fun `sleeping RSS show is labelled by feed age`() {
        val show = PodcastShow(
            id = "rss:https://example.com/feed.xml",
            title = "Old Show",
            artist = "Someone",
            artworkUrl = null,
            source = PodcastSource.RSS,
            feedUrl = "https://example.com/feed.xml",
            lastEpisodeAtMs = 1_590_000_000_000L, // May 2020
        )
        assertTrue(show.isSleeping(1_765_000_000_000L))
        assertFalse(show.copy(lastEpisodeAtMs = 1_764_000_000_000L).isSleeping(1_765_000_000_000L))
    }

    @Test
    fun `landing shelves map to typed shows and episodes`() {
        val response = Json.parseToJsonElement(
            """
            {"contents":{"sectionListRenderer":{"contents":[
              {"musicCarouselShelfRenderer":{
                "header":{"musicCarouselShelfBasicHeaderRenderer":{
                  "title":{"runs":[{"text":"Acara populer"}]}}},
                "contents":[
                  {"musicTwoRowItemRenderer":{
                    "navigationEndpoint":{"browseEndpoint":{"browseId":"MPSPPLabc"}},
                    "title":{"runs":[{"text":"PWK"}]},
                    "subtitle":{"runs":[{"text":"HAS Creative"}]},
                    "thumbnailRenderer":{"musicThumbnailRenderer":{"thumbnail":{
                      "thumbnails":[{"url":"https://example.com/pwk.jpg"}]}}}
                  }}
                ]}},
              {"musicCarouselShelfRenderer":{
                "header":{"musicCarouselShelfBasicHeaderRenderer":{
                  "title":{"runs":[{"text":"Episode populer"}]}}},
                "contents":[
                  {"musicMultiRowListItemRenderer":{
                    "onTap":{"watchEndpoint":{"videoId":"vid12345678"}},
                    "title":{"runs":[{"text":"Episode Satu"}]},
                    "secondTitle":{"runs":[{"text":"1 jt x ditonton • PWK"}]},
                    "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{
                      "thumbnails":[{"url":"https://example.com/ep.jpg"}]}}},
                    "playbackProgress":{"musicPlaybackProgressRenderer":{
                      "durationText":{"runs":[{"text":"1:02:03"}]}}}
                  }}
                ]}}
            ]}}}
            """.trimIndent(),
        ).jsonObject
        val shelves = InnertubeParser.parsePodcastLanding(response)
        assertEquals(2, shelves.size)
        assertEquals("PWK", shelves[0].shows.single().title)
        assertEquals(PodcastSource.YOUTUBE, shelves[0].shows.single().source)
        val episode = shelves[1].episodes.single()
        assertEquals("pod:yt:vid12345678", episode.id)
        assertEquals("1:02:03", episode.durationText)
        assertTrue(episode.toSong().isPodcastEpisode)
    }

    @Test
    fun `search episode rows parse through MPED browse ids`() {
        val response = Json.parseToJsonElement(
            """
            {"contents":{"sectionListRenderer":{"contents":[
              {"musicShelfRenderer":{"contents":[
                {"musicResponsiveListItemRenderer":{
                  "navigationEndpoint":{"browseEndpoint":{"browseId":"MPEDvid12345678"}},
                  "flexColumns":[
                    {"musicResponsiveListItemFlexColumnRenderer":{"text":{
                      "runs":[{"text":"Episode Dua"}]}}},
                    {"musicResponsiveListItemFlexColumnRenderer":{"text":{
                      "runs":[
                        {"text":"3 hari lalu"},
                        {"text":" • "},
                        {"text":"PWK","navigationEndpoint":{"browseEndpoint":{
                          "browseId":"MPSPPLabc"}}}
                      ]}}}
                  ],
                  "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{
                    "thumbnails":[{"url":"https://example.com/ep2.jpg"}]}}}
                }}
              ]}}
            ]}}}
            """.trimIndent(),
        ).jsonObject
        val episodes = InnertubeParser.parsePodcastSearchEpisodes(response)
        assertEquals(1, episodes.size)
        assertEquals("pod:yt:vid12345678", episodes.single().id)
        assertEquals("PWK", episodes.single().showTitle)
        assertEquals("MPSPPLabc", episodes.single().showId)
    }

    @Test
    fun `search show rows require MPSP`() {
        val response = Json.parseToJsonElement(
            """
            {"contents":{"sectionListRenderer":{"contents":[
              {"musicShelfRenderer":{"contents":[
                {"musicResponsiveListItemRenderer":{
                  "navigationEndpoint":{"browseEndpoint":{"browseId":"MPSPPLabc"}},
                  "flexColumns":[
                    {"musicResponsiveListItemFlexColumnRenderer":{"text":{
                      "runs":[{"text":"PWK"}]}}},
                    {"musicResponsiveListItemFlexColumnRenderer":{"text":{
                      "runs":[{"text":"Podcast"},{"text":" • "},{"text":"HAS Creative"}]}}}
                  ]
                }},
                {"musicResponsiveListItemRenderer":{
                  "navigationEndpoint":{"browseEndpoint":{"browseId":"MPREb_album"}},
                  "flexColumns":[
                    {"musicResponsiveListItemFlexColumnRenderer":{"text":{
                      "runs":[{"text":"Album"}]}}}
                  ]
                }}
              ]}}
            ]}}}
            """.trimIndent(),
        ).jsonObject
        val shows = InnertubeParser.parsePodcastSearchShows(response)
        assertEquals(listOf("PWK"), shows.map { it.title })
    }

    @Test
    fun `podcast region derives from listener locale`() {
        assertEquals("ID", LocaleTags.ytPodcastGl("id"))
        assertEquals("ID", LocaleTags.ytPodcastGl("id-ID"))
        assertEquals("ID", LocaleTags.ytPodcastGl("in_ID"))
        assertEquals("GB", LocaleTags.ytPodcastGl("en-GB"))
        assertEquals("TW", LocaleTags.ytPodcastGl("zh-Hant"))
        assertEquals("US", LocaleTags.ytPodcastGl("en"))
        // App-wide geo is untouched.
        assertEquals("US", LocaleTags.ytGl("id"))
    }

    @Test
    fun `quick stage paints popular first and categories honestly`() {
        fun shelf(title: String, shows: Int) = PodcastShelf(
            title = title,
            shows = (1..shows).map { i ->
                PodcastShow(
                    id = "MPSP$title$i",
                    title = "Show $i",
                    artist = "Artist",
                    artworkUrl = null,
                    source = PodcastSource.YOUTUBE,
                    browseId = "MPSP$title$i",
                )
            },
        )
        val rotated = listOf(shelf("Buku", 20), shelf("Sejarah", 20))
        assertEquals(
            listOf("Buku", "Sejarah"),
            YtMusicRepository.filterQuickPodcastShelves(rotated).map { it.title },
        )
        val popular = listOf(shelf("Buku", 20), shelf("Acara populer", 30))
        val filtered = YtMusicRepository.filterQuickPodcastShelves(popular)
        assertEquals(listOf("Acara populer"), filtered.map { it.title })
        assertEquals(24, filtered.single().shows.size)
    }

    @Test
    fun `youtube episode is a video and rss episode is not`() {
        fun episode(source: PodcastSource) = PodcastEpisode(
            id = if (source == PodcastSource.YOUTUBE) "pod:yt:vid12345678"
                else "pod:rss:guid1",
            title = "Episode",
            showId = "show1",
            showTitle = "Show",
            source = source,
            artworkUrl = null,
            videoId = "vid12345678".takeIf { source == PodcastSource.YOUTUBE },
            audioUrl = "https://example.com/ep.mp3"
                .takeIf { source == PodcastSource.RSS },
        )
        assertTrue(episode(PodcastSource.YOUTUBE).toSong().isVideo)
        assertFalse(episode(PodcastSource.RSS).toSong().isVideo)
    }

    @Test
    fun `gate key unwraps episode marker and leaves songs alone`() {
        assertEquals("vid12345678", DirectSourceGate.gateKey("pod:yt:vid12345678"))
        assertEquals("vid12345678", DirectSourceGate.gateKey("vid12345678"))
        assertEquals("pod:rss:guid1", DirectSourceGate.gateKey("pod:rss:guid1"))
    }

    @Test
    fun `apple seed accepts only strong name matches`() {
        assertTrue(YtMusicRepository.isStrongPodcastNameMatch(
            "Lentera Malam", "Lentera Malam (Podcast Horor)"))
        assertTrue(YtMusicRepository.isStrongPodcastNameMatch(
            "Podcast Seminggu", "Podcast Seminggu"))
        assertFalse(YtMusicRepository.isStrongPodcastNameMatch(
            "Rapot", "Rapot Podcast Indonesia Terbaru Full Episode"))
        assertFalse(YtMusicRepository.isStrongPodcastNameMatch(
            "BKR Brothers", "BKR"))
        assertFalse(YtMusicRepository.isStrongPodcastNameMatch(
            "Hanan Attaki", "Kajian Ustadz Hanan Attaki Terbaru"))
    }

    @Test
    fun `worker catalogue contract maps to shows and episodes`() {
        val body = """
            {"region":"ID","fetchedAt":"2026-12-17T04:18:32.664Z",
             "source":"youtube-music-anonymous","shelves":[
              {"title":"Acara populer","shows":[
                {"id":"MPSPPLCsruubTaQNr7tL5fzx3HbBaSKU3B1lDA",
                 "title":"PWK (Podcast Warung Kopi)","channel":"HAS Creative",
                 "artworkUrl":"https://example.com/pwk.jpg"},
                {"id":"UCnotapodcast","title":"Bukan podcast",
                 "channel":"X","artworkUrl":null}],
               "episodes":[]},
              {"title":"Episode populer","shows":[],"episodes":[
                {"id":"pod:yt:vid12345678","videoId":"vid12345678",
                 "title":"PWK - Episode","showTitle":"PWK",
                 "subtitle":"142 rb x ditonton","artworkUrl":null}]},
              {"title":"Kosong","shows":[],"episodes":[]}]}
        """.trimIndent()
        val shelves = YtMusicRepository.parsePodcastWorkerCatalogue(body)
        assertEquals(listOf("Acara populer", "Episode populer"),
            shelves.map { it.title })
        val show = shelves[0].shows.single()
        assertEquals("MPSPPLCsruubTaQNr7tL5fzx3HbBaSKU3B1lDA", show.browseId)
        assertEquals(PodcastSource.YOUTUBE, show.source)
        assertEquals("HAS Creative", show.artist)
        val episode = shelves[1].episodes.single()
        assertEquals("pod:yt:vid12345678", episode.id)
        assertEquals("vid12345678", episode.videoId)
        assertTrue(episode.toSong().isPodcastEpisode)
        assertTrue(episode.toSong().isVideo)
    }

    @Test
    fun `worker catalogue is fresh for one jakarta day`() {
        fun jakartaMs(iso: String) =
            java.time.OffsetDateTime.parse(iso).toInstant().toEpochMilli()
        val morning = jakartaMs("2026-12-17T01:00:00+07:00")
        val evening = jakartaMs("2026-12-17T23:59:00+07:00")
        val nextDay = jakartaMs("2026-12-18T00:01:00+07:00")
        // Same calendar day stays fresh well past the old 3 h TTL.
        assertTrue(PodcastStore.isSameJakartaDay(morning, evening))
        assertFalse(PodcastStore.isSameJakartaDay(evening, nextDay))
        assertFalse(PodcastStore.isSameJakartaDay(0L, evening))
    }
}
