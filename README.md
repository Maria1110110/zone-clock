# Open Timezone

Independent world timezone clock for Android: see the time in any timezone you choose, live in the status bar and on the home screen, without changing your device timezone.

## Features

- **Status bar clock** — a persistent live clock in the notification bar showing your selected timezone, independent of the device timezone
- **World time** — browse timezones and cities around the world
- **Home screen widget** — live widget, including a tall layout with the Pomodoro timer
- **Time converter** — convert a time between two timezones
- **Shamsi calendar** — Persian calendar support
- **Pomodoro study timer** — focus timer with notification when the session ends
- **Persian & English** — bilingual interface

## Run Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open Android Studio
2. Select **Open** and choose this project directory
3. Allow Android Studio to fix any incompatibilities as it imports the project
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in it (see `.env.example`)
5. Build and run on a device or emulator (minSdk 24, Android 7.0+)

## Tech Stack

- Kotlin with Jetpack Compose (Material 3)
- Foreground service for the live status bar clock
- DataStore Preferences for settings
- Gradle (Kotlin DSL), version catalog

## Publishing

The app is published as a free app. The release signing config in `app/build.gradle.kts` expects an upload keystore (`my-upload-key.jks` or `KEYSTORE_PATH`); keep that keystore and its passwords safe, as every update must be signed with the same key.
