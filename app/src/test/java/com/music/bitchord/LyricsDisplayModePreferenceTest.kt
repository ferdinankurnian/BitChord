package com.music.bitchord

import com.music.bitchord.data.settings.lyricsDisplayModeFromPreference
import com.music.bitchord.ui.player.LyricsDisplayMode
import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsDisplayModePreferenceTest {

    @Test
    fun `saved romanization mode is restored`() {
        assertEquals(LyricsDisplayMode.Romanized, lyricsDisplayModeFromPreference("Romanized"))
    }

    @Test
    fun `unknown saved mode defaults to original`() {
        assertEquals(LyricsDisplayMode.Original, lyricsDisplayModeFromPreference("unknown"))
        assertEquals(LyricsDisplayMode.Original, lyricsDisplayModeFromPreference(null))
    }
}
