package bot.service.eventHandler

import bot.service.command.CommandManagerService
import bot.service.configuration.ConfigurationService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DiscordEventHandlerServiceTest {

    @BeforeEach
    fun setUp() {
        mockkObject(ConfigurationService)
        mockkObject(CommandManagerService)
        every { ConfigurationService.getDiscordBotCommandPrefix() } returns "!"
        every { CommandManagerService.handleCommand(any()) } returns Unit
    }

    @AfterEach
    fun tearDown() {
        ConfigurationService.resetCache()
        unmockkAll()
    }

    @Test
    fun `ignores messages starting with unicode zero-width space`() {
        val event = mockk<MessageReceivedEvent>(relaxed = true) {
            every { isFromGuild } returns true
            every { author.isBot } returns false
            every { message.contentRaw } returns "\u200B!play https://example.com"
        }

        DiscordEventHandlerService.handleMessageReceivedEvent(event)

        verify(exactly = 0) { CommandManagerService.handleCommand(any()) }
    }
}
