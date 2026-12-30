![Android Agent Starter](docs/cover.png)

```text
Hey agent, build [APP IDEA] for [AUDIENCE].
Create a new repo from https://github.com/ohmydevops/android-agent-starter
and clone the new repo. Read AGENTS.md and PROJECT.md first.
Use [PACKAGE ID] and [APP NAME]. Replace the counter with one working flow.
Keep data local by default. Check English and RTL layouts in both themes.
Run lint, tests and a debug build. Show screenshots and the APK.
Ask before publishing, uploading files or changing signing credentials.
```

[Use this template](https://github.com/ohmydevops/android-agent-starter/generate) · [Interactive demo](https://ohmydevops.github.io/android-agent-starter-site/) · [Agent guide](AGENTS.md) · [Signed releases](docs/RELEASE.md) · [Play Protect](docs/PLAY-PROTECT.md)

Kotlin · Jetpack Compose · Material 3 · DataStore · Android 8+ · English & Persian

**Start locally** with JDK 21, Node 22+ and Android SDK 37 on Windows, macOS or Linux.

```sh
node tools/init.mjs io.example.notes "Notes" "Notes"
./gradlew testDebugUnitTest lintDebug assembleDebug
```

On Windows use `./gradlew.bat`. [Setup and troubleshooting](docs/DEVELOPMENT.md)
