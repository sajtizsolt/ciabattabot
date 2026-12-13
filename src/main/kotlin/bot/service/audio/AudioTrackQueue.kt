package bot.service.audio

import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import java.util.concurrent.BlockingDeque
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.LinkedBlockingDeque

object AudioTrackQueue {

    private const val DEFAULT_QUEUE_CAPACITY = 32

    private val queues = ConcurrentHashMap<Long, BlockingDeque<AudioTrack>>()

    private fun getOrCreateInstance(guildId: Long): BlockingDeque<AudioTrack> =
        queues.computeIfAbsent(guildId) { LinkedBlockingDeque(DEFAULT_QUEUE_CAPACITY) }

    fun offer(guildId: Long, track: AudioTrack): Boolean =
        getOrCreateInstance(guildId).offerLast(track)

    fun offerFirst(guildId: Long, track: AudioTrack): Boolean =
        getOrCreateInstance(guildId).offerFirst(track)

    fun poll(guildId: Long): AudioTrack? =
        queues[guildId]?.pollFirst()

    fun clear(guildId: Long) {
        queues[guildId]?.clear()
    }
}
