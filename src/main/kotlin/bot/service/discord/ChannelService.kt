package bot.service.discord

import net.dv8tion.jda.api.entities.channel.ChannelType
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel

object ChannelService {

    fun getVoiceChannelByGuildAndActiveUser(guildId: Long, userId: Long): VoiceChannel =
        GuildService.getGuildById(guildId)
            .getMemberById(userId)
            ?.voiceState
            ?.channel
            ?.takeIf { it.type == ChannelType.VOICE }
            ?.asVoiceChannel()
            ?: throw IllegalArgumentException("Voice channel with active user $userId not found")
}
