FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS builder

ENV GRADLE_USER_HOME="/app/.gradle"
ENV GRADLE_OPTS="-Dorg.gradle.jvmargs=-Xmx2g"

WORKDIR /app

COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY src ./src

RUN --mount=type=cache,target=/app/.gradle \
    ./gradlew shadowJar --no-daemon \
    -Pkotlin.compiler.execution.strategy=in-process

FROM eclipse-temurin:25-jre

COPY --chmod=0444 --from=builder /app/build/libs/CiabattaBot-all.jar /CiabattaBot-all.jar

USER 65534:65534

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS} --enable-native-access=ALL-UNNAMED -jar /CiabattaBot-all.jar"]
