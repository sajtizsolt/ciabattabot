plugins {
    application
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.gradleup.shadow)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(libs.discord.api) {
        exclude(module = "opus-java")
    }
    implementation(libs.lavalink.youtube.v2)
    implementation(libs.lavaplayer)
    implementation(libs.libdave.adapter.jda)
    implementation(libs.libdave.impl.jni)
    runtimeOnly(libs.libdave.natives.linux.amd64)
    runtimeOnly(libs.libdave.natives.linux.arm64)
    runtimeOnly(libs.libdave.natives.win)
    runtimeOnly(libs.libdave.natives.darwin)
    implementation(libs.slf4j.api)
    runtimeOnly(libs.logback.classic)
    runtimeOnly(libs.logstash.logback.encoder)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.mockk)

    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

application {
    mainClass.set("bot.MainKt")
}

tasks {
    test {
        useJUnitPlatform()
    }

    shadowJar {
        filesMatching("META-INF/*.kotlin_module") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
    }

    register<Exec>("dockerComposeUp") {
        group = "docker"
        description = "Starts the docker-compose.yml file"
        val envOverrides = mapOf(
            "CIABATTA_BOT_COMMAND_PREFIX" to project.findProperty("ciabattaBotCommandPrefix")?.toString(),
            "CIABATTA_BOT_DISCORD_BOT_TOKEN" to project.findProperty("ciabattaBotDiscordBotToken")?.toString(),
            "CIABATTA_BOT_YOUTUBE_OAUTH_REFRESH_TOKEN" to project.findProperty("ciabattaBotYoutubeOauthRefreshToken")?.toString(),
            "CIABATTA_BOT_ENABLE_YOUTUBE_OAUTH" to project.findProperty("ciabattaBotEnableYoutubeOauth")?.toString(),
        ).filterValues { it != null }
        environment(envOverrides)
        commandLine("docker", "compose", "-f", "${project.rootDir}/docker-compose.yml", "up", "-d", "--build")
    }
}
