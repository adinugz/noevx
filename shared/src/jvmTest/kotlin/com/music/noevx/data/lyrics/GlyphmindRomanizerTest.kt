package com.music.noevx.data.lyrics

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class GlyphmindRomanizerTest {

    private lateinit var tempDir: java.io.File

    @BeforeTest
    fun setUp() {
        tempDir = Files.createTempDirectory("glyphmind-test").toFile()
        LyricsTranslation.cacheDir = tempDir
    }

    @AfterTest
    fun tearDown() {
        LyricsTranslation.cacheDir = null
        tempDir.deleteRecursively()
    }

    @Test
    fun koreanRomanizesOfflineWithoutAnyDictionaryPack() = runBlocking {
        val (romanized, language) = assertNotNull(
            GlyphmindRomanizer.romanizeLines("사랑해", listOf("사랑해")),
            "Korean is rule-based in Glyphmind and needs no downloaded pack",
        )
        assertEquals(listOf("saranghae"), romanized)
        assertEquals("ko", language)
    }

    @Test
    fun latinTextComesBackUnchanged() = runBlocking {
        val (romanized, _) = assertNotNull(
            GlyphmindRomanizer.romanizeLines("hello world", listOf("hello world")),
        )
        assertEquals(listOf("hello world"), romanized)
    }

    @Test
    fun noCacheDirectoryMeansNoEngine() = runBlocking {
        LyricsTranslation.cacheDir = null
        assertNull(GlyphmindRomanizer.romanizeLines("사랑해", listOf("사랑해")))
    }
}
