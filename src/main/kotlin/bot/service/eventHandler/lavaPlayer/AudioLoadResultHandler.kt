package bot.service.eventHandler.lavaPlayer

import bot.service.audio.GuildAudioPlayerService
import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler as LavaPlayerAudioLoadResultHandler
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist
import com.sedmelluq.discord.lavaplayer.track.AudioTrack
import org.slf4j.LoggerFactory

class AudioLoadResultHandler(
    private val guildId: Long,
    private val sessionGeneration: Long = 0L,
) : LavaPlayerAudioLoadResultHandler {

    override fun trackLoaded(track: AudioTrack?) {
        if (track == null) {
            return
        }
        if (!GuildAudioPlayerService.isSessionActive(guildId, sessionGeneration)) {
            LOGGER.info("Ignoring stale loaded track {} for guild {}", track.identifier, guildId)
            return
        }
        LOGGER.info("Loaded audio track {} for guild {}", track.identifier, guildId)
        GuildAudioPlayerService.queueOrPlayTrack(guildId, track)
    }

    override fun playlistLoaded(playlist: AudioPlaylist?) {
        if (playlist == null || playlist.tracks.isEmpty()) {
            LOGGER.info("Loaded empty playlist for guild {}", guildId)
            return
        }
        if (!GuildAudioPlayerService.isSessionActive(guildId, sessionGeneration)) {
            LOGGER.info("Ignoring stale loaded playlist '{}' for guild {}", playlist.name, guildId)
            return
        }
        val tracksToQueue = if (playlist.isSearchResult) {
            listOf(playlist.selectedTrack ?: playlist.tracks.first())
        } else {
            val selected = playlist.selectedTrack
            if (selected != null) listOf(selected) + playlist.tracks.filter { it != selected } else playlist.tracks
        }
        LOGGER.info("Loaded playlist '{}' ({} tracks) for guild {}", playlist.name, tracksToQueue.size, guildId)
        for (track in tracksToQueue) {
            if (!GuildAudioPlayerService.queueOrPlayTrack(guildId, track)) {
                break
            }
        }
    }

    override fun noMatches() {
        LOGGER.info("No audio matches found for guild {}", guildId)
    }

    override fun loadFailed(exception: FriendlyException?) {
        LOGGER.error("Failed to load audio track for guild {}", guildId, exception)
    }

    companion object {
        private val LOGGER = LoggerFactory.getLogger(AudioLoadResultHandler::class.java)
    }
}
