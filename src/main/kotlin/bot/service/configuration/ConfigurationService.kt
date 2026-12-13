package bot.service.configuration

import org.slf4j.LoggerFactory

object ConfigurationService {

    private val LOGGER = LoggerFactory.getLogger(ConfigurationService::class.java)

    internal const val DISCORD_BOT_COMMAND_PREFIX_VARIABLE_NAME = "CIABATTA_BOT_COMMAND_PREFIX"
    internal const val DISCORD_BOT_TOKEN_VARIABLE_NAME = "CIABATTA_BOT_DISCORD_BOT_TOKEN"
    internal const val YOUTUBE_OAUTH_REFRESH_TOKEN_VARIABLE_NAME = "CIABATTA_BOT_YOUTUBE_OAUTH_REFRESH_TOKEN"
    internal const val ENABLE_YOUTUBE_OAUTH_VARIABLE_NAME = "CIABATTA_BOT_ENABLE_YOUTUBE_OAUTH"

    internal const val DISCORD_BOT_COMMAND_PREFIX_DEFAULT_VALUE = "!"

    internal val MANDATORY_VARIABLES = setOf(
        DISCORD_BOT_TOKEN_VARIABLE_NAME,
    )

    @Volatile
    private var cachedCommandPrefix: String? = null

    fun validateEnvironmentVariables() {
        val missingMandatoryVariables = MANDATORY_VARIABLES.filter { getEnvironmentVariable(it).isNullOrBlank() }
        if (missingMandatoryVariables.isNotEmpty()) {
            throw IllegalStateException("Missing mandatory environment variables: $missingMandatoryVariables")
        }
    }

    fun getDiscordBotCommandPrefix(): String =
        cachedCommandPrefix ?: (
            getEnvironmentVariable(DISCORD_BOT_COMMAND_PREFIX_VARIABLE_NAME)
                ?.takeIf { it.isNotBlank() }
                ?: DISCORD_BOT_COMMAND_PREFIX_DEFAULT_VALUE
            ).also { cachedCommandPrefix = it }

    internal fun resetCache() {
        cachedCommandPrefix = null
    }

    fun getDiscordBotToken(): String =
        getValueOrThrowException(DISCORD_BOT_TOKEN_VARIABLE_NAME)

    fun getYoutubeOauthRefreshToken(): String? =
        getEnvironmentVariable(YOUTUBE_OAUTH_REFRESH_TOKEN_VARIABLE_NAME)

    fun isYoutubeOauthEnabled(): Boolean =
        getEnvironmentVariable(ENABLE_YOUTUBE_OAUTH_VARIABLE_NAME)?.toBoolean() ?: false

    internal fun getEnvironmentVariable(variableName: String): String? =
        System.getenv(variableName)

    private fun getValueOrThrowException(variableName: String): String =
        getEnvironmentVariable(variableName) ?: throwIllegalStateException(listOf(variableName))

    private fun throwIllegalStateException(missingMandatoryVariables: List<String>): String {
        LOGGER.error("Missing mandatory environment variables: $missingMandatoryVariables")
        throw IllegalStateException("Missing mandatory environment variables: $missingMandatoryVariables")
    }
}
