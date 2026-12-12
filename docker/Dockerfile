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
# BuildKit excludes secret contents from its cache key.
ARG SIGNING_FINGERPRINT
RUN --mount=type=secret,id=debug_key,target=/root/.android/debug.keystore,required=true \
    --mount=type=cache,id=calendar-widget-gradle,target=/root/.gradle,sharing=locked \
    --mount=type=cache,id=calendar-widget-maven,target=/root/.m2,sharing=locked \
    set -eu; \
    echo "$SIGNING_FINGERPRINT  /root/.android/debug.keystore" | sha256sum -c -; \
    java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain \
        --no-daemon --max-workers=4 -Pkotlin.compiler.execution.strategy=in-process \
        :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease \
        :app:assembleDebug :app:assembleRelease; \
    cd /project/build/android/app; \
    "$ANDROID_HOME/build-tools/35.0.0/aapt" dump badging outputs/apk/release/app-release-unsigned.apk > badging.txt; \
    if grep -q '^application-debuggable' badging.txt; then exit 1; fi; \
    "$ANDROID_HOME/build-tools/35.0.0/apksigner" verify outputs/apk/debug/app-debug.apk; \
    mkdir /export; \
    cp outputs/apk/debug/app-debug.apk outputs/apk/release/app-release-unsigned.apk /export/; \
    cp -r reports /export/; \
    cp --parents test-results/testDebugUnitTest/TEST-*.xml test-results/testReleaseUnitTest/TEST-*.xml /export/; \
    rm -rf /project/build/android

FROM scratch AS artifacts
COPY --from=build /export/ /
