package com.music.bitchord

import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.lyrics.LyricWord
import com.music.bitchord.data.lyrics.LyricsOverrideStore
import com.music.bitchord.data.lyrics.LyricsRepository
import com.music.bitchord.data.lyrics.LyricsSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class LyricsOverrideStoreTest {

    @Test
    fun `saved lyrics are restored with their provider and are scoped to one track`() {
        val directory = createTempDirectory("lyrics-overrides").toFile().also(File::deleteOnExit)
        val store = LyricsOverrideStore(directory)
        val result = LyricsRepository.Result(
            source = LyricsSource.UNISON,
            lines = listOf(LyricLine(timeMs = 1_000, text = "Saved words")),
        )

        store.save("track-one", result)

        assertEquals(result, store.load("track-one"))
        assertNull(store.load("track-two"))
    }

    @Test
    fun `saved word timings are restored`() {
        val directory = createTempDirectory("lyrics-overrides").toFile().also(File::deleteOnExit)
        val store = LyricsOverrideStore(directory)
        val lines = listOf(
            LyricLine(
                timeMs = 1_000,
                text = "two words",
                words = listOf(
                    LyricWord(startMs = 1_000, endMs = 1_400, text = "two"),
                    LyricWord(startMs = 1_400, endMs = 2_000, text = "words"),
                ),
            ),
        )

        store.save("track-one", LyricsRepository.Result(LyricsSource.UNISON, lines))

        assertEquals(lines, store.load("track-one")?.lines)
    }

    @Test
    fun `saving a different result replaces the override for that track`() {
        val directory = createTempDirectory("lyrics-overrides").toFile().also(File::deleteOnExit)
        val store = LyricsOverrideStore(directory)
        store.save(
            "track-one",
            LyricsRepository.Result(LyricsSource.LRCLIB, listOf(LyricLine(1_000, "Old words"))),
        )
        val replacement = LyricsRepository.Result(
            LyricsSource.UNISON,
            listOf(LyricLine(1_000, "Correct words")),
        )

        store.save("track-one", replacement)

        assertEquals(replacement, store.load("track-one"))
    }
}
