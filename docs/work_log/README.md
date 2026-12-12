# Paths in earlier project records

The briefs and reports describe specific commits. Their commands, hashes, and installation paths refer to those revisions.
For a current build, use the [Docker instructions](../../README.md#build-and-install).

| Earlier path or command | Current location or command |
|---|---|
| `app/src/main/java/info/zhuoyin/calendarwidget/core/` | `src/shared/java/info/zhuoyin/calendarwidget/core/` |
| Other files in `app/src/main/` | `src/android/app/` |
| `app/src/test/java/info/zhuoyin/calendarwidget/core/` | `tests/shared/java/info/zhuoyin/calendarwidget/core/` |
| Other files in `app/src/test/java/` | `tests/android/app/java/` |
| `app/build.gradle.kts` | `src/android/app/build.gradle.kts` |
| Root Gradle files, `gradle/`, and `local.properties` | `src/android/` |
| `./gradlew testDebugUnitTest assembleDebug lintDebug` | Docker build in the README or local `./work/build_android.sh` |
| `.work/` | `work/` |
| `app/build/` | `build/android/app/` inside Docker |
| `app/build/outputs/apk/debug/app-debug.apk` | `dist/android/app-debug.apk` |
| `app/build/reports/` | `dist/android/reports/` |
| `build/test-results/` or `app/build/test-results/` | `dist/android/test-results/` |

Keep local scripts and signing keys in `work/`. Exclude `work/`, `build/`, and `dist/` from source transfers.
Keep project notes and tracking documents in Markdown under `docs/`.
