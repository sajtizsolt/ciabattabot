package bot.provider.audio.lavaPlayer

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer
import java.util.concurrent.ConcurrentHashMap

object AudioPlayerProvider {

    private val audioPlayers = ConcurrentHashMap<Long, AudioPlayer>()

    fun getOrCreateInstance(guildId: Long): AudioPlayer {
        return audioPlayers.computeIfAbsent(guildId) {
            AudioPlayerManagerProvider.getOrCreateInstance().createPlayer()
        }
    }
}
