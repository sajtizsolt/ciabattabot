package bot.provider.audio.lavaPlayer

import bot.service.configuration.ConfigurationService
import com.sedmelluq.discord.lavaplayer.player.AudioConfiguration
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager
import com.sedmelluq.discord.lavaplayer.source.soundcloud.SoundCloudAudioSourceManager
import dev.lavalink.youtube.YoutubeAudioSourceManager
import dev.lavalink.youtube.clients.AndroidVr
import dev.lavalink.youtube.clients.Ios
import dev.lavalink.youtube.clients.Music
import dev.lavalink.youtube.clients.Tv
import dev.lavalink.youtube.clients.Web
import dev.lavalink.youtube.clients.WebEmbedded
import dev.lavalink.youtube.clients.skeleton.Client
import org.slf4j.LoggerFactory

object AudioPlayerManagerProvider {

    private val LOGGER = LoggerFactory.getLogger(AudioPlayerManagerProvider::class.java)
    @Volatile
    private var audioPlayerManager: AudioPlayerManager? = null

    private class IosClient : Ios() {
        override fun getPlayerParams(): String = WEB_PLAYER_PARAMS
    }

    fun getOrCreateInstance(): AudioPlayerManager =
        audioPlayerManager ?: synchronized(this) {
            audioPlayerManager ?: initializeAudioPlayerManager().also { audioPlayerManager = it }
        }

    private fun initializeAudioPlayerManager(): AudioPlayerManager {
        val manager = DefaultAudioPlayerManager()

        // TODO: Move this to configuration
        manager.configuration.opusEncodingQuality = 10
        // TODO: Move this to configuration
        manager.configuration.resamplingQuality = AudioConfiguration.ResamplingQuality.MEDIUM

        configureYouTubeSourceManager(manager)
        manager.registerSourceManager(SoundCloudAudioSourceManager.createDefault())
        return manager
    }

    private fun configureYouTubeSourceManager(playerManager: AudioPlayerManager) {
        val oauthRefreshToken = ConfigurationService.getYoutubeOauthRefreshToken()
        val oauthEnabled = ConfigurationService.isYoutubeOauthEnabled() || !oauthRefreshToken.isNullOrBlank()

        val androidVrVersion = "1.64.34"
        AndroidVr.BASE_CONFIG
            .withUserAgent("com.google.android.apps.youtube.vr.pico/$androidVrVersion (Linux; U; Android 10; en_US; A8110 Build/5.13.7) gzip")
            .withClientField("clientVersion", androidVrVersion)
            .withClientField("androidSdkVersion", 29)
            .withClientField("deviceMake", "Pico")
            .withClientField("deviceModel", "A8110")
            .withClientField("osName", "Android")
            .withClientField("osVersion", "10")

        val iosVersion = "21.32.4"
        Ios.BASE_CONFIG
            .withUserAgent("com.google.ios.youtube/$iosVersion (iPhone16,2; U; CPU iOS 18_1_0 like Mac OS X;)")
            .withClientField("clientVersion", iosVersion)

        Tv.BASE_CONFIG.withUserAgent("Mozilla/5.0 (PlayStation; PlayStation 4/12.00) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.0 Safari/605.1.15")

        val clients = if (oauthEnabled) {
            arrayOf<Client>(Music(), AndroidVr(), IosClient(), Tv(), WebEmbedded(), Web())
        } else {
            arrayOf<Client>(Music(), AndroidVr(), IosClient(), WebEmbedded(), Web())
        }

        val youtubeAudioSourceManager = YoutubeAudioSourceManager(*clients)

        if (oauthEnabled) {
            if (!oauthRefreshToken.isNullOrBlank()) {
                LOGGER.info("Initializing YouTube OAuth with existing refresh token")
                youtubeAudioSourceManager.useOauth2(oauthRefreshToken, true)
            } else {
                LOGGER.info("Initializing YouTube OAuth device flow. Check logs for authentication code.")
                youtubeAudioSourceManager.useOauth2(null, false)
            }
        }

        playerManager.registerSourceManager(youtubeAudioSourceManager)
    }
}
