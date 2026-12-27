package com.music.bitchord.data.lyrics

import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Per-track lyrics the listener chose over the copy embedded in a download.
 *
 * Kept in app-private files rather than rewriting the audio: the override is
 * available offline, survives track changes, and leaves the downloaded file
 * untouched.
 */
internal class LyricsOverrideStore(private val directory: File) {

    private val json = Json { ignoreUnknownKeys = true }

    fun load(videoId: String): LyricsRepository.Result? {
        require(videoId.isNotBlank())
        val file = fileFor(videoId)
        if (!file.isFile) return null
        if (file.length() > MAX_STORED_BYTES) throw IOException("Lyrics override is too large")

        val stored = try {
            json.decodeFromString(StoredLyricsOverride.serializer(), file.readText())
        } catch (error: SerializationException) {
            throw IOException("Lyrics override is not valid JSON", error)
        }
        val source = LyricsSource.entries.firstOrNull { it.name == stored.source }
            ?: throw IOException("Lyrics override has an unknown provider")
        val lines = try {
            EmbeddedLyrics.linesOf(stored.lyrics)?.withBackgroundVocals()
        } catch (error: IllegalArgumentException) {
            throw IOException("Lyrics override has malformed lyrics", error)
        } ?: throw IOException("Lyrics override has no readable lyrics")
        return LyricsRepository.Result(source, lines)
    }

    fun save(videoId: String, result: LyricsRepository.Result) {
        require(videoId.isNotBlank())
        if (result.lines.none { it.text.isNotBlank() }) throw IOException("There are no lyrics to save")
        val enhanced = result.lines.toEnhancedLrc()
        val lyrics = enhanced.takeIf { it.isNotBlank() && it.length <= MAX_LYRICS_CHARS }
            ?: result.lines.toLrc()
        if (lyrics.isBlank()) throw IOException("There are no lyrics to save")
        if (lyrics.length > MAX_LYRICS_CHARS) throw IOException("Lyrics are too large to save")

        val content = try {
            json.encodeToString(
                StoredLyricsOverride.serializer(),
                StoredLyricsOverride(source = result.source.name, lyrics = lyrics),
            )
        } catch (error: SerializationException) {
            throw IOException("Lyrics override could not be encoded", error)
        }
        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IOException("Could not create lyrics override directory")
        }

        val target = fileFor(videoId)
        val temporary = File(directory, "${target.name}.tmp")
        try {
            temporary.writeText(content)
            if (!temporary.renameTo(target)) {
                if (target.exists() && !target.delete()) {
                    throw IOException("Could not replace saved lyrics")
                }
                if (!temporary.renameTo(target)) {
                    throw IOException("Could not finish saving lyrics")
                }
            }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun fileFor(videoId: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(videoId.toByteArray(Charsets.UTF_8))
        val key = digest.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
        return File(directory, "$key.json")
    }

    @Serializable
    private data class StoredLyricsOverride(
        val source: String,
        val lyrics: String,
    )

    private companion object {
        const val MAX_LYRICS_CHARS = 64_000
        const val MAX_STORED_BYTES = 512 * 1024L
    }
}
