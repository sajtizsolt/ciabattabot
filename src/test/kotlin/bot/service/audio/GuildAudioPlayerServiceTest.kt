package bot.service.audio

import bot.provider.audio.GuildAudioPlayerProvider
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GuildAudioPlayerServiceTest {

    private val guildId = 999L
    private lateinit var guildAudioPlayer: GuildAudioPlayer

    @BeforeEach
    fun setUp() {
        AudioTrackQueue.clear(guildId)
        guildAudioPlayer = mockk(relaxed = true)
        mockkObject(GuildAudioPlayerProvider)
        every { GuildAudioPlayerProvider.getOrCreateInstance(guildId) } returns guildAudioPlayer
        every { GuildAudioPlayerProvider.getInstanceOrNull(guildId) } returns guildAudioPlayer
    }

    @AfterEach
    fun tearDown() {
        AudioTrackQueue.clear(guildId)
        unmockkAll()
    }

    @Test
    fun `when player is idle, then queueOrPlayTrack starts track immediately without queueing`() {
        val track = mockTrack("track-1")
        every { guildAudioPlayer.startTrack(track, noInterrupt = true) } returns true

        GuildAudioPlayerService.queueOrPlayTrack(guildId, track)

        verify(exactly = 1) { guildAudioPlayer.startTrack(track, noInterrupt = true) }
        assertNull(AudioTrackQueue.poll(guildId))
    }

    @Test
    fun `when player is busy, then queueOrPlayTrack queues track for later playback`() {
        val track = mockTrack("track-2")
        every { guildAudioPlayer.startTrack(track, noInterrupt = true) } returns false
        every { guildAudioPlayer.isPlayingTrack() } returns true

        GuildAudioPlayerService.queueOrPlayTrack(guildId, track)

        assertEquals(track, AudioTrackQueue.poll(guildId))
    }

    @Test
    fun `when player becomes idle right after startTrack returns false, then queueOrPlayTrack starts queued track`() {
        val track = mockTrack("track-2")
        every { guildAudioPlayer.startTrack(track, noInterrupt = true) } returnsMany listOf(false, true)
        every { guildAudioPlayer.isPlayingTrack() } returns false

        GuildAudioPlayerService.queueOrPlayTrack(guildId, track)

        verify(exactly = 2) { guildAudioPlayer.startTrack(track, noInterrupt = true) }
        assertNull(AudioTrackQueue.poll(guildId))
    }

    @Test
    fun `when skipAudioTrack is called with queued track, then it interrupts with next track`() {
        val nextTrack = mockTrack("track-next")
        AudioTrackQueue.offer(guildId, nextTrack)
        every { guildAudioPlayer.startTrack(nextTrack, noInterrupt = false) } returns true

        GuildAudioPlayerService.skipAudioTrack(guildId)

        verify(exactly = 1) { guildAudioPlayer.startTrack(nextTrack, noInterrupt = false) }
        verify(exactly = 0) { guildAudioPlayer.stopAudioTrack() }
    }

    @Test
    fun `when stopAndClearAudioTracks is called, then queue is cleared, player is stopped, and session is invalidated`() {
        val generationBeforeLeave = GuildAudioPlayerService.currentSessionGeneration(guildId)
        AudioTrackQueue.offer(guildId, mockTrack("track-1"))
        AudioTrackQueue.offer(guildId, mockTrack("track-2"))

        GuildAudioPlayerService.stopAndClearAudioTracks(guildId)

        assertNull(AudioTrackQueue.poll(guildId))
        verify(exactly = 1) { guildAudioPlayer.stopAudioTrack() }
        assertEquals(false, GuildAudioPlayerService.isSessionActive(guildId, generationBeforeLeave))
        assertEquals(true, GuildAudioPlayerService.isSessionActive(guildId, generationBeforeLeave + 1))
    }

    private fun mockTrack(id: String): AudioTrack = mockk {
        every { identifier } returns id
    }
}
