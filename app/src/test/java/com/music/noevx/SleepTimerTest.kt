package com.music.noevx

import com.music.noevx.playback.SleepTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The custom sleep timer's testable seam: duration normalization and the
 * preset/custom distinction the picker ticks on. Arming the timer itself
 * needs a real clock, so it is covered by hand, not here.
 */
class SleepTimerTest {

    @Test
    fun `custom durations clamp to one minute through twelve hours`() {
        assertEquals(SleepTimer.MIN_CUSTOM_MINUTES, SleepTimer.normalizeCustomMinutes(0))
        assertEquals(SleepTimer.MIN_CUSTOM_MINUTES, SleepTimer.normalizeCustomMinutes(-30))
        assertEquals(1, SleepTimer.normalizeCustomMinutes(1))
        assertEquals(720, SleepTimer.normalizeCustomMinutes(720))
        assertEquals(SleepTimer.MAX_CUSTOM_MINUTES, SleepTimer.normalizeCustomMinutes(721))
        assertEquals(SleepTimer.MAX_CUSTOM_MINUTES, SleepTimer.normalizeCustomMinutes(10_000))
    }

    @Test
    fun `custom durations inside the range pass through untouched`() {
        assertEquals(7, SleepTimer.normalizeCustomMinutes(7))
        assertEquals(90, SleepTimer.normalizeCustomMinutes(90))
        assertEquals(719, SleepTimer.normalizeCustomMinutes(719))
    }

    @Test
    fun `custom range spans one minute to twelve hours`() {
        assertEquals(1, SleepTimer.MIN_CUSTOM_MINUTES)
        assertEquals(12 * 60, SleepTimer.MAX_CUSTOM_MINUTES)
    }

    @Test
    fun `presets are not custom and other durations are`() {
        assertFalse(SleepTimer.isCustom(null))
        SleepTimer.PRESETS.forEach { assertFalse(SleepTimer.isCustom(it)) }
        assertTrue(SleepTimer.isCustom(20))
        assertTrue(SleepTimer.isCustom(90))
        assertTrue(SleepTimer.isCustom(720))
    }
}
