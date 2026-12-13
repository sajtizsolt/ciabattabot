package bot.service.audio

import bot.provider.audio.GuildAudioPlayerProvider
import bot.provider.audio.lavaPlayer.AudioPlayerManagerProvider
import bot.service.eventHandler.lavaPlayer.AudioLoadResultHandler
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

object GuildAudioPlayerService {

    private val LOGGER = LoggerFactory.getLogger(GuildAudioPlayerService::class.java)
    private val sessionGenerations = ConcurrentHashMap<Long, AtomicLong>()

    private fun getSessionGeneration(guildId: Long): AtomicLong =
        sessionGenerations.computeIfAbsent(guildId) { AtomicLong(0L) }

    internal fun currentSessionGeneration(guildId: Long): Long =
        getSessionGeneration(guildId).get()

    internal fun isSessionActive(guildId: Long, expectedGeneration: Long): Boolean =
        getSessionGeneration(guildId).get() == expectedGeneration

    fun loadAndPlayAudioTrack(guildId: Long, identifier: String) {
        val sessionGeneration = currentSessionGeneration(guildId)
        val audioPlayerManager = AudioPlayerManagerProvider.getOrCreateInstance()
        audioPlayerManager.loadItemOrdered(
            guildId,
            identifier,
            AudioLoadResultHandler(guildId, sessionGeneration),
        )
    }

    fun queueOrPlayTrack(guildId: Long, track: AudioTrack): Boolean {
        val guildAudioPlayer = GuildAudioPlayerProvider.getOrCreateInstance(guildId)
        if (guildAudioPlayer.startTrack(track, noInterrupt = true)) {
            return true
        }
        if (!AudioTrackQueue.offer(guildId, track)) {
            LOGGER.warn("Audio track queue is full for guild {}, dropping track: {}", guildId, track.identifier)
            return false
        }
        LOGGER.info("Queued audio track {} for guild {}", track.identifier, guildId)
        if (!guildAudioPlayer.isPlayingTrack()) {
            playNextAudioTrack(guildId)
        }
        return true
    }

    fun pauseAudioTrack(guildId: Long) {
        GuildAudioPlayerProvider.getInstanceOrNull(guildId)?.pauseAudioTrack()
    }

    fun playNextAudioTrack(guildId: Long) {
        val nextTrack = AudioTrackQueue.poll(guildId) ?: return
        val guildAudioPlayer = GuildAudioPlayerProvider.getOrCreateInstance(guildId)
        if (!guildAudioPlayer.startTrack(nextTrack, noInterrupt = true)) {
            AudioTrackQueue.offerFirst(guildId, nextTrack)
        }
    }

    fun resumeAudioTrack(guildId: Long) {
        GuildAudioPlayerProvider.getInstanceOrNull(guildId)?.resumeAudioTrack()
    }

    fun skipAudioTrack(guildId: Long) {
        val guildAudioPlayer = GuildAudioPlayerProvider.getInstanceOrNull(guildId) ?: return
        val nextTrack = AudioTrackQueue.poll(guildId)
        if (nextTrack != null) {
            guildAudioPlayer.startTrack(nextTrack, noInterrupt = false)
        } else {
            guildAudioPlayer.stopAudioTrack()
        }
    }

    fun stopAndClearAudioTracks(guildId: Long) {
        getSessionGeneration(guildId).incrementAndGet()
        AudioTrackQueue.clear(guildId)
        GuildAudioPlayerProvider.getInstanceOrNull(guildId)?.stopAudioTrack()
    }
}
