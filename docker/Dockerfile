FROM ghcr.io/cirruslabs/android-sdk:35@sha256:c724009e305b4607157287624033ab97f319af44c244bfc9f73b6293f3bb01b9 AS sdk
FROM eclipse-temurin:17-jdk-jammy@sha256:8fa8154a51eb54bcc7d2579576ed1003beeb81e1efd6b9b2e2bee92d3e42ece3 AS toolchain
ENV ANDROID_HOME=/opt/android-sdk-linux
COPY --from=sdk /opt/android-sdk-linux/ /opt/android-sdk-linux/

FROM toolchain AS build
WORKDIR /project/src/android
COPY src/android/gradle/ gradle/
COPY src/android/*.gradle.kts src/android/gradle.properties ./
COPY src/android/app/build.gradle.kts app/
RUN --mount=type=cache,id=calendar-widget-gradle,target=/root/.gradle,sharing=locked \
    java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain \
    --no-daemon --max-workers=4 :app:help

COPY src/ /project/src/
COPY tests/ /project/tests/
ARG RELEASE_NUMBER
RUN --mount=type=cache,id=calendar-widget-gradle,target=/root/.gradle,sharing=locked \
    --mount=type=cache,id=calendar-widget-maven,target=/root/.m2,sharing=locked \
    java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain \
        --no-daemon --max-workers=4 -Pkotlin.compiler.execution.strategy=in-process \
        -PreleaseNumber="$RELEASE_NUMBER" :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease

FROM scratch AS artifacts
COPY --from=build /project/build/android/app/outputs/apk/release/app-release-unsigned.apk /
