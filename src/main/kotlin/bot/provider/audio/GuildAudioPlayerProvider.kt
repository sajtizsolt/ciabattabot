package bot.provider.audio

import bot.extension.setAudioSendHandler
import bot.provider.audio.lavaPlayer.AudioEventListenerProvider
import bot.provider.audio.lavaPlayer.AudioPlayerProvider
import bot.provider.audio.lavaPlayer.AudioSendHandlerProvider
import bot.service.audio.GuildAudioPlayer
import bot.service.discord.GuildService
import java.util.concurrent.ConcurrentHashMap

object GuildAudioPlayerProvider {

    private val audioPlayers = ConcurrentHashMap<Long, GuildAudioPlayer>()

    fun getInstanceOrNull(guildId: Long): GuildAudioPlayer? =
        audioPlayers[guildId]

    fun getOrCreateInstance(guildId: Long): GuildAudioPlayer {
        return audioPlayers.computeIfAbsent(guildId) {
            val audioPlayer = AudioPlayerProvider.getOrCreateInstance(guildId)
            val lavaPlayerAudioEventListener = AudioEventListenerProvider.getOrCreateInstance(guildId)
            audioPlayer.addListener(lavaPlayerAudioEventListener)
            val audioSendHandler = AudioSendHandlerProvider.getOrCreateInstance(guildId)
            GuildService.getGuildById(guildId).setAudioSendHandler(audioSendHandler)
            GuildAudioPlayer(
                audioPlayer = audioPlayer,
            )
        }
    }
}
