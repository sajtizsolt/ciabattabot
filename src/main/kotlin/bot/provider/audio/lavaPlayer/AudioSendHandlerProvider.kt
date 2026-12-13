package bot.provider.audio.lavaPlayer

import java.util.concurrent.ConcurrentHashMap

object AudioSendHandlerProvider {

    private val audioSendHandlers = ConcurrentHashMap<Long, net.dv8tion.jda.api.audio.AudioSendHandler>()

    fun getOrCreateInstance(guildId: Long): net.dv8tion.jda.api.audio.AudioSendHandler {
        return audioSendHandlers.computeIfAbsent(guildId) {
            bot.service.audio.lavaPlayer.AudioSendHandler(
                audioPlayer = AudioPlayerProvider.getOrCreateInstance(guildId),
            )
        }
    }
}
