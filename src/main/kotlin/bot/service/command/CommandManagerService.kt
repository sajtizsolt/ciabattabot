package bot.service.command

import bot.command.Command
import bot.command.audio.*
import bot.domain.TextMessage
import bot.service.configuration.ConfigurationService
import org.slf4j.MDC

object CommandManagerService {

    private val commandsByAlias: Map<String, Command> = listOf(
        JoinCommand(),
        LeaveCommand(),
        PauseCommand(),
        PlayCommand(),
        ResumeCommand(),
        SkipCommand(),
    ).flatMap { command -> command.aliases.map { alias -> alias to command } }.toMap()

    fun handleCommand(textMessage: TextMessage) {
        MDC.put("guildId", textMessage.guildId.toString())
        MDC.put("channelId", textMessage.channelId.toString())
        MDC.put("authorId", textMessage.authorId.toString())
        MDC.put("messageId", textMessage.messageId.toString())

        try {
            val commandPrefix = ConfigurationService.getDiscordBotCommandPrefix()
            val commandToken = textMessage.rawContent.substringBefore(' ')
            if (!commandToken.startsWith(commandPrefix)) {
                return
            }
            val commandWithoutPrefix = commandToken.removePrefix(commandPrefix)
            commandsByAlias[commandWithoutPrefix]?.execute(textMessage)
        } finally {
            MDC.clear()
        }
    }
}
