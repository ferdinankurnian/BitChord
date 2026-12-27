package com.music.bitchord.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsDisplayModeTest {

    @Test
    fun `turning on a mode keeps it selected until toggled off`() {
        val selected = LyricsDisplayMode.Original.toggled(LyricsDisplayMode.Romanized)

        assertEquals(LyricsDisplayMode.Romanized, selected)
        assertEquals(LyricsDisplayMode.Original, selected.toggled(LyricsDisplayMode.Romanized))
    }

    @Test
    fun `choosing another mode replaces the active preference`() {
        assertEquals(
            LyricsDisplayMode.Translated,
            LyricsDisplayMode.Romanized.toggled(LyricsDisplayMode.Translated),
        )
    }
}
