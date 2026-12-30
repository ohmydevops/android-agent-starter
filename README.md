![Android Agent Starter](docs/cover.png)

```text
Hey agent, clone https://github.com/ohmydevops/android-agent-starter and ask me what I want to build.
Then use this starter to turn my idea into an Android app.
```

[Use this template](https://github.com/ohmydevops/android-agent-starter/generate) · [Interactive demo](https://ohmydevops.github.io/android-agent-starter-site/) · [Agent guide](AGENTS.md) · [Signed releases](docs/RELEASE.md) · [Play Protect](docs/PLAY-PROTECT.md)

Kotlin · Jetpack Compose · Material 3 · DataStore · Android 8+ · English & Persian

**Start locally** with JDK 21, Node 22+ and Android SDK 37 on Windows, macOS or Linux.

```sh
node tools/init.mjs io.example.notes "Notes" "Notes"
./gradlew testDebugUnitTest lintDebug assembleDebug
```

On Windows use `./gradlew.bat`. [Setup and troubleshooting](docs/DEVELOPMENT.md)
