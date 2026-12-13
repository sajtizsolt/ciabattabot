package bot.service.eventHandler.lavaPlayer

import bot.service.audio.GuildAudioPlayerService
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import io.mockk.verifyOrder
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AudioLoadResultHandlerTest {

    private val guildId = 42L
    private val handler = AudioLoadResultHandler(guildId)

    @BeforeEach
    fun setUp() {
        mockkObject(GuildAudioPlayerService)
        every { GuildAudioPlayerService.isSessionActive(guildId, any()) } returns true
        every { GuildAudioPlayerService.queueOrPlayTrack(any(), any()) } returns true
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `search result queues only the first track`() {
        val t1 = mockTrack("t1")
        val t2 = mockTrack("t2")

        handler.playlistLoaded(mockPlaylist(tracks = listOf(t1, t2), isSearchResult = true))

        verify(exactly = 1) { GuildAudioPlayerService.queueOrPlayTrack(guildId, t1) }
        verify(exactly = 0) { GuildAudioPlayerService.queueOrPlayTrack(guildId, t2) }
    }

    @Test
    fun `playlist queues selected track first then remaining tracks until queue fills`() {
        val t1 = mockTrack("t1")
        val t2 = mockTrack("t2")
        val t3 = mockTrack("t3")
        every { GuildAudioPlayerService.queueOrPlayTrack(guildId, t1) } returns false

        handler.playlistLoaded(mockPlaylist(tracks = listOf(t1, t2, t3), selectedTrack = t2))

        verifyOrder {
            GuildAudioPlayerService.queueOrPlayTrack(guildId, t2)
            GuildAudioPlayerService.queueOrPlayTrack(guildId, t1)
        }
        verify(exactly = 0) { GuildAudioPlayerService.queueOrPlayTrack(guildId, t3) }
    }

    @Test
    fun `ignores stale loaded track and playlist after session ends`() {
        val staleHandler = AudioLoadResultHandler(guildId, sessionGeneration = 1L)
        every { GuildAudioPlayerService.isSessionActive(guildId, 1L) } returns false
        val t1 = mockTrack("t1")

        staleHandler.trackLoaded(t1)
        staleHandler.playlistLoaded(mockPlaylist(tracks = listOf(t1)))

        verify(exactly = 0) { GuildAudioPlayerService.queueOrPlayTrack(any(), any()) }
    }

    private fun mockTrack(id: String): AudioTrack = mockk { every { identifier } returns id }

    private fun mockPlaylist(
        tracks: List<AudioTrack>,
        selectedTrack: AudioTrack? = null,
        isSearchResult: Boolean = false,
    ): AudioPlaylist = mockk {
        every { name } returns "Playlist"
        every { this@mockk.tracks } returns tracks
        every { this@mockk.selectedTrack } returns selectedTrack
        every { this@mockk.isSearchResult } returns isSearchResult
    }
}
