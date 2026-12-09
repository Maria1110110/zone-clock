# Zone Clock

An Android world clock app that shows the real time from global time zones — not the phone's clock.

## Features

- **True world time** — time and date are calculated from the selected time zone, fully independent of the phone's clock and time zone settings
- **Status bar clock** — a live clock in the notification bar, always visible
- **Time zone explorer** — browse and search time zones around the world
- **Time converter** — convert times between any two zones
- **Shamsi calendar** — Jalali date support alongside the Gregorian calendar
- **Pomodoro timer** — focus sessions with sound and notifications
- **Home screen widget** — the world clock on your home screen

## Run Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device

## Tech

- Kotlin with Jetpack Compose
- Material 3
- Android Studio / Gradle (Kotlin DSL)
