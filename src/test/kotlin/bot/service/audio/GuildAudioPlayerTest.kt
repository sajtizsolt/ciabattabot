package bot.service.audio

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GuildAudioPlayerTest {

    @Test
    fun `when startTrack succeeds, then player is unpaused`() {
        val audioPlayer = mockk<AudioPlayer>(relaxed = true)
        val track = mockk<AudioTrack> { every { identifier } returns "t1" }
        every { audioPlayer.startTrack(track, true) } returns true

        val started = GuildAudioPlayer(audioPlayer).startTrack(track, noInterrupt = true)

        assertTrue(started)
        verify(exactly = 1) { audioPlayer.isPaused = false }
    }

    @Test
    fun `when startTrack does not interrupt active track, then paused state is not changed`() {
        val audioPlayer = mockk<AudioPlayer>(relaxed = true)
        val track = mockk<AudioTrack> { every { identifier } returns "t2" }
        every { audioPlayer.startTrack(track, true) } returns false

        val started = GuildAudioPlayer(audioPlayer).startTrack(track, noInterrupt = true)

        assertFalse(started)
        verify(exactly = 0) { audioPlayer.isPaused = false }
    }

    @Test
    fun `when stopAudioTrack is called, then player is unpaused and stopped`() {
        val audioPlayer = mockk<AudioPlayer>(relaxed = true)

        GuildAudioPlayer(audioPlayer).stopAudioTrack()

        verify(exactly = 1) { audioPlayer.isPaused = false }
        verify(exactly = 1) { audioPlayer.stopTrack() }
    }
}
