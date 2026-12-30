# Start a project

Use JDK 21, Node 22+, Git and the Android SDK with platform 37.1, build tools 36.0.0 and platform tools. Set JAVA_HOME and ANDROID_HOME in your shell.

Choose **Use this template** or use an authenticated GitHub CLI. Substitute your own project name, app ID and localized labels.

```sh
gh repo create my-app --template ohmydevops/android-agent-starter --private --clone
cd my-app
node tools/init.mjs io.example.notes "Notes" "Notes"
./gradlew testDebugUnitTest lintDebug assembleDebug
```

On Windows use PowerShell and `./gradlew.bat`. On Linux and macOS use `./gradlew`. Run init once on a clean copy. Inspect the diff, update PROJECT.md and replace the example. Find app-debug.apk in app/build/outputs/apk/debug.

## Optional GitHub CLI

Git handles local work. [GitHub CLI](https://cli.github.com/) also lets a coding agent create a repository from this template, open pull requests and follow CI runs from your terminal. Check `gh --version` before installing.

- On Windows with [WinGet](https://github.com/cli/cli/blob/trunk/docs/install_windows.md#winget), run `winget install --id GitHub.cli --exact`.
- On macOS with [Homebrew](https://formulae.brew.sh/formula/gh), run `brew install gh`.
- On Linux, follow the [instructions for your distribution](https://github.com/cli/cli/blob/trunk/docs/install_linux.md).

Reopen the terminal if needed. [Check the active account](https://cli.github.com/manual/gh_auth_status) with `gh auth status --active --hostname github.com`. If signed out, run `gh auth login --hostname github.com --web` and finish [sign-in](https://cli.github.com/manual/gh_auth_login) in the browser. Check the account and remote again before pushing.

## Test safely

Choose [quality checks for the feature](ANDROID-QUALITY.md) before implementing it. The [local commands](ANDROID-QUALITY.md#run-locally) cover CI, release permissions and the disposable emulator.

Run `adb devices -l`. With only a disposable emulator attached, run `./gradlew assembleDebug assembleDebugAndroidTest`, then `node tools/screens.mjs emulator-5554 --test` using its actual serial. Inspect build/screens. Connected tests can remove test packages. Disconnect personal devices first.

For an authorized upgrade use `adb -s SERIAL install -r PATH.apk`. On a signature mismatch stop and locate the matching signer. Never uninstall or clear storage as a workaround. Upgrade a previous release with sample data and verify settings, navigation and offline behavior.

## Build troubleshooting

Check `./gradlew --version`, installed SDK packages and license acceptance. Use the wrapper with the pinned checksum. For restricted networks review tools/mirror.init.gradle before opting in with `-I tools/mirror.init.gradle`. Offline mode requires a populated cache. Keep credentials and local paths out of commits.

The [website](https://github.com/ohmydevops/android-agent-starter-site) lives separately so generated apps only inherit Android files and tooling.
