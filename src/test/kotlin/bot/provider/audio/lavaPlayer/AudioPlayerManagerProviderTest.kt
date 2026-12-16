package bot.provider.audio.lavaPlayer

import bot.service.configuration.ConfigurationService
import com.sedmelluq.discord.lavaplayer.source.soundcloud.SoundCloudAudioSourceManager
import dev.lavalink.youtube.YoutubeAudioSourceManager
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AudioPlayerManagerProviderTest {

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `when getOrCreateInstance is called, then only allowlisted audio sources are registered`() {
        mockkObject(ConfigurationService)
        every { ConfigurationService.getYoutubeOauthRefreshToken() } returns null
        every { ConfigurationService.isYoutubeOauthEnabled() } returns false

        val manager = AudioPlayerManagerProvider.getOrCreateInstance()

        assertEquals(
            setOf(YoutubeAudioSourceManager::class.java, SoundCloudAudioSourceManager::class.java),
            manager.sourceManagers.map { it::class.java }.toSet(),
        )
    }
}
