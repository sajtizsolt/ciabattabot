package bot.service.command

import bot.extension.closeAudioConnection
import bot.extension.openAudioConnection
import bot.service.audio.GuildAudioPlayerService
import bot.service.discord.ChannelService
import bot.service.discord.GuildService
import org.slf4j.LoggerFactory

object CommandExecutorService {

    private val LOGGER = LoggerFactory.getLogger(CommandExecutorService::class.java)

    fun joinVoiceChannel(guildId: Long, userId: Long) {
        val voiceChannel = ChannelService.getVoiceChannelByGuildAndActiveUser(
            guildId = guildId,
            userId = userId,
        )
        LOGGER.info("Joining voice channel with ID {}", voiceChannel.id)
        voiceChannel.openAudioConnection()
    }

    fun leaveVoiceChannel(guildId: Long) {
        val guild = GuildService.getGuildById(guildId)
        LOGGER.info("Leaving voice channel in guild with ID {}", guildId)
        GuildAudioPlayerService.stopAndClearAudioTracks(guildId)
        guild.closeAudioConnection()
    }

    fun pauseAudioTrack(guildId: Long) {
        LOGGER.info("Pausing audio track for guild with ID {}", guildId)
        GuildAudioPlayerService.pauseAudioTrack(
            guildId = guildId,
        )
    }

    fun playAudioTrack(
        guildId: Long,
        audioTrackUri: String,
    ) {
        LOGGER.info("Playing audio track {} for guild with ID {}", audioTrackUri, guildId)
        GuildAudioPlayerService.loadAndPlayAudioTrack(
            guildId = guildId,
            identifier = audioTrackUri,
        )
    }

    fun resumeAudioTrack(guildId: Long) {
        LOGGER.info("Resuming audio track for guild with ID {}", guildId)
        GuildAudioPlayerService.resumeAudioTrack(
            guildId = guildId,
        )
    }

    fun skipAudioTrack(guildId: Long) {
        LOGGER.info("Skipping audio track for guild with ID {}", guildId)
        GuildAudioPlayerService.skipAudioTrack(
            guildId = guildId,
        )
    }
}
