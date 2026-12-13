package bot.service.command

import bot.domain.TextMessage
import bot.service.configuration.ConfigurationService
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.slf4j.MDC

class CommandManagerServiceTest {

    @BeforeEach
    fun setUp() {
        mockkObject(ConfigurationService)
        mockkObject(CommandExecutorService)
        every { ConfigurationService.getDiscordBotCommandPrefix() } returns "!"
    }

    @AfterEach
    fun tearDown() {
        MDC.clear()
        ConfigurationService.resetCache()
        unmockkAll()
    }

    @Test
    fun `trims play arguments and clears MDC`() {
        every { CommandExecutorService.joinVoiceChannel(10L, 30L) } returns Unit
        every { CommandExecutorService.playAudioTrack(10L, "https://example.com/v=1") } returns Unit

        CommandManagerService.handleCommand(textMessage("!play   https://example.com/v=1  "))

        verify(exactly = 1) { CommandExecutorService.joinVoiceChannel(10L, 30L) }
        verify(exactly = 1) { CommandExecutorService.playAudioTrack(10L, "https://example.com/v=1") }
        assertNull(MDC.get("guildId"))
    }

    @Test
    fun `ignores blank play command`() {
        CommandManagerService.handleCommand(textMessage("!play   "))

        verify(exactly = 0) { CommandExecutorService.joinVoiceChannel(any(), any()) }
        verify(exactly = 0) { CommandExecutorService.playAudioTrack(any(), any()) }
    }

    @Test
    fun `clears MDC when command execution throws`() {
        every { CommandExecutorService.joinVoiceChannel(10L, 30L) } throws IllegalArgumentException("Not in voice")

        assertThrows<IllegalArgumentException> {
            CommandManagerService.handleCommand(textMessage("!join"))
        }

        assertNull(MDC.get("guildId"))
        assertNull(MDC.get("messageId"))
    }

    private fun textMessage(content: String) =
        TextMessage(guildId = 10L, channelId = 20L, authorId = 30L, messageId = 40L, rawContent = content)
}
