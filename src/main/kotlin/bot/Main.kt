package bot

import bot.provider.audio.lavaPlayer.AudioPlayerManagerProvider
import bot.provider.jda.JdaProvider
import bot.service.configuration.ConfigurationService
import org.slf4j.LoggerFactory
import kotlin.system.exitProcess

private val LOGGER = LoggerFactory.getLogger("bot.Main")

fun main() {
    try {
        ConfigurationService.validateEnvironmentVariables()
        AudioPlayerManagerProvider.getOrCreateInstance()
        JdaProvider.getOrCreateInstance()
    } catch (e: Exception) {
        LOGGER.error("Failed to start CiabattaBot", e)
        exitProcess(1)
    }
}
