package com.music.noevx

import com.music.noevx.data.lyrics.LyricsLookupCache
import com.music.noevx.data.lyrics.lyricsResultIsCurrent

import java.util.concurrent.atomic.AtomicInteger
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class LyricsLookupCacheTest {

    private fun cache(
        clock: () -> Long = System::currentTimeMillis,
    ) = LyricsLookupCache<String>(
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        clock = clock,
        positiveTtlMs = 60_000,
        networkMissTtlMs = 1_000,
        notFoundMissTtlMs = 10_000,
    )

    @Test
    fun stampedeRunsOneFetchForEveryCaller() = runBlocking {
        val cache = cache()
        val fetches = AtomicInteger(0)
        val gate = CompletableDeferred<Unit>()
        val callers = (1..16).map {
            async(Dispatchers.Default) {
                cache.get("track") {
                    fetches.incrementAndGet()
                    gate.await()
                    LyricsLookupCache.Outcome("words")
                }
            }
        }
        delay(100)
        gate.complete(Unit)
        val results = withTimeout(5_000) { callers.map { it.await() } }
        assertEquals(List(16) { "words" }, results)
        assertEquals("sixteen callers, one shared lookup", 1, fetches.get())

        // And the answer is cached: asking again fetches nothing.
        assertEquals("words", cache.get("track") {
            fetches.incrementAndGet()
            LyricsLookupCache.Outcome("other")
        })
        assertEquals(1, fetches.get())
    }

    @Test
    fun cancellingOneCallerDoesNotCancelTheSharedFetch() = runBlocking {
        val cache = cache()
        val fetches = AtomicInteger(0)
        val gate = CompletableDeferred<Unit>()
        val fetch: suspend () -> LyricsLookupCache.Outcome<String> = {
            fetches.incrementAndGet()
            gate.await()
            LyricsLookupCache.Outcome("words")
        }
        val leaving = async(Dispatchers.Default) { cache.get("track", fetch = fetch) }
        val staying = async(Dispatchers.Default) { cache.get("track", fetch = fetch) }
        delay(100)
        leaving.cancelAndJoin()
        gate.complete(Unit)
        assertEquals("words", withTimeout(5_000) { staying.await() })
        assertEquals(1, fetches.get())
    }

    @Test
    fun uiDeadlineReturnsNullButTheResultStillLandsInCache() = runBlocking {
        val cache = cache()
        val fetches = AtomicInteger(0)
        val gate = CompletableDeferred<Unit>()
        val fetch: suspend () -> LyricsLookupCache.Outcome<String> = {
            fetches.incrementAndGet()
            gate.await()
            LyricsLookupCache.Outcome("words")
        }
        // The UI gives up at its deadline, quietly.
        assertNull(cache.get("track", deadlineMs = 50, fetch = fetch))
        // The shared lookup was not cancelled with it.
        gate.complete(Unit)
        delay(100)
        assertEquals("words", cache.get("track", fetch = fetch))
        assertEquals("the late result was cached, not refetched", 1, fetches.get())
    }

    @Test
    fun networkMissIsRetriedSoonerThanNotFoundMiss() = runBlocking {
        var now = 0L
        val cache = cache(clock = { now })
        val networkFetches = AtomicInteger(0)
        val notFoundFetches = AtomicInteger(0)

        assertNull(cache.get("flaky") {
            networkFetches.incrementAndGet()
            LyricsLookupCache.Outcome(null, LyricsLookupCache.MissKind.NETWORK)
        })
        assertNull(cache.get("absent") {
            notFoundFetches.incrementAndGet()
            LyricsLookupCache.Outcome(null, LyricsLookupCache.MissKind.NOT_FOUND)
        })

        // Inside both TTLs: neither is re-asked.
        now = 500
        assertNull(cache.get("flaky") {
            networkFetches.incrementAndGet()
            LyricsLookupCache.Outcome("words")
        })
        assertNull(cache.get("absent") {
            notFoundFetches.incrementAndGet()
            LyricsLookupCache.Outcome("words")
        })
        assertEquals(1, networkFetches.get())
        assertEquals(1, notFoundFetches.get())

        // Past the network TTL only: the flaky track is retried, the
        // absent one is still left alone.
        now = 1_500
        assertEquals("words", cache.get("flaky") {
            networkFetches.incrementAndGet()
            LyricsLookupCache.Outcome("words")
        })
        assertNull(cache.get("absent") {
            notFoundFetches.incrementAndGet()
            LyricsLookupCache.Outcome("words")
        })
        assertEquals(2, networkFetches.get())
        assertEquals(1, notFoundFetches.get())
    }

    @Test
    fun forceRefreshBypassesACachedAnswer() = runBlocking {
        val cache = cache()
        val fetches = AtomicInteger(0)
        val fetch: suspend () -> LyricsLookupCache.Outcome<String> = {
            LyricsLookupCache.Outcome("take-${fetches.incrementAndGet()}")
        }
        assertEquals("take-1", cache.get("track", fetch = fetch))
        assertEquals("take-1", cache.get("track", fetch = fetch))
        assertEquals("take-2", cache.get("track", forceRefresh = true, fetch = fetch))
    }

    @Test
    fun staleGenerationResultIsNotRendered() {
        var generation = 1L
        val resultForGeneration = generation
        // The track changes while the shared lookup is still running.
        generation += 1
        assertFalse(
            "the previous song's lyrics must not render over the new one",
            lyricsResultIsCurrent(resultForGeneration, generation),
        )
        assertTrue(lyricsResultIsCurrent(generation, generation))
    }
}
