package com.music.bitchord.data.lyrics

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class LyricsRomanizationTest {

    @Test
    fun `latin lyrics are already romanized`() = runBlocking {
        assertEquals(
            LyricsTranslation.RomanizationResult.AlreadyRomanized,
            LyricsTranslation.romanize(
                trackId = "latin-track",
                lines = listOf(LyricLine(timeMs = 0, text = "Already in Latin script")),
                targetLanguageTag = "id",
            ),
        )
    }
}
