package bot.command.audio

import bot.command.Command
import bot.domain.TextMessage
import bot.service.command.CommandExecutorService

class PlayCommand : Command() {

    override val aliases = setOf(
        "play",
        "p",
    )

    override fun execute(textMessage: TextMessage) {
        val audioTrackUri = textMessage.rawContent.substringAfter(' ', "").trim()
        if (audioTrackUri.isEmpty()) {
            return
        }
        CommandExecutorService.joinVoiceChannel(
            guildId = textMessage.guildId,
            userId = textMessage.authorId,
        )
        CommandExecutorService.playAudioTrack(
            guildId = textMessage.guildId,
            audioTrackUri = audioTrackUri,
        )
    }
}
