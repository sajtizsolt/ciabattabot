package bot.provider.jda

import bot.eventListener.DiscordEventListener
import bot.service.configuration.ConfigurationService
import moe.kyokobot.libdave.NativeDaveFactory
import moe.kyokobot.libdave.jda.LDJDADaveSessionFactory
import net.dv8tion.jda.api.JDA
import net.dv8tion.jda.api.JDABuilder
import net.dv8tion.jda.api.audio.AudioModuleConfig
import net.dv8tion.jda.api.entities.Activity
import net.dv8tion.jda.api.requests.GatewayIntent
import net.dv8tion.jda.api.utils.MemberCachePolicy
import net.dv8tion.jda.api.utils.cache.CacheFlag

object JdaProvider {

    @Volatile
    private var jda: JDA? = null

    private val REQUIRED_INTENTS = setOf(
        GatewayIntent.GUILD_MESSAGES,
        GatewayIntent.MESSAGE_CONTENT,
        GatewayIntent.GUILD_VOICE_STATES,
    )

    fun getOrCreateInstance(): JDA =
        jda ?: synchronized(this) {
            jda ?: buildJda().also { jda = it }
        }

    private fun buildJda(): JDA {
        val jda = JDABuilder
            .createLight(ConfigurationService.getDiscordBotToken(), REQUIRED_INTENTS)
            .setMemberCachePolicy(MemberCachePolicy.VOICE)
            .enableCache(CacheFlag.VOICE_STATE)
            .setAudioModuleConfig(
                AudioModuleConfig().withDaveSessionFactory(
                    LDJDADaveSessionFactory(NativeDaveFactory())
                )
            )
            .addEventListeners(DiscordEventListener())
            .build()
            .awaitReady()
        jda.presence.activity = Activity.listening("your commands")
        return jda
    }
}
