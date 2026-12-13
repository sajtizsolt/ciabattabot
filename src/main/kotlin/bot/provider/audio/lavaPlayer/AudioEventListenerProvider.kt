package bot.provider.audio.lavaPlayer

import bot.eventListener.LavaPlayerAudioEventListener
import java.util.concurrent.ConcurrentHashMap

object AudioEventListenerProvider {

    private val eventListeners = ConcurrentHashMap<Long, LavaPlayerAudioEventListener>()

    fun getOrCreateInstance(guildId: Long): LavaPlayerAudioEventListener =
        eventListeners.computeIfAbsent(guildId) { LavaPlayerAudioEventListener(guildId) }
}
