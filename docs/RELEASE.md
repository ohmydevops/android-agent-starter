# Signed builds

Generated repositories do not inherit secrets. Give new apps independent keys. Recover the original signing setup for existing apps. Keep encrypted backups and recovery credentials separate from GitHub.

Check the remote and GitHub CLI account. Run `node tools/environment.mjs OWNER/REPO` and verify that the release environment accepts only main. Restrict changes to main, review workflows and configure reviewers where available.

## Windows with PowerShell 7.2+

```powershell
pwsh -File tools/signing.ps1 -Mode create -Repo OWNER/REPO
pwsh -File tools/signing.ps1 -Mode sync -Repo OWNER/REPO
pwsh -File tools/signing.ps1 -Mode build -Repo OWNER/REPO
```

Create once for a new ID. Sync sends four credentials to the release environment. The AndroidSigning folder under LOCALAPPDATA uses Windows account protection for the password. Back up the keystore and recoverable password separately before changing machines.

## Linux and macOS with Bash

Set ANDROID_HOME and JAVA_HOME. Choose a private path outside the checkout. For a new app only, generate a unique key interactively.

```bash
umask 077
export ANDROID_KEYSTORE="$HOME/my-app-release.p12"
export ANDROID_KEY_ALIAS=release
test ! -e "$ANDROID_KEYSTORE" && keytool -genkeypair -storetype PKCS12 -keystore "$ANDROID_KEYSTORE" -alias "$ANDROID_KEY_ALIAS" -keyalg RSA -keysize 3072 -validity 10000
```

Load ANDROID_STORE_PASSWORD and ANDROID_KEY_PASSWORD from a password manager into the shell environment. Use the same password for this PKCS12 file. Disable tracing. Build with `bash tools/release.sh`.

For first-time sync verify the target with `gh secret list --env release -R OWNER/REPO`. Stop if any of the four names already exist.

```bash
set -eo pipefail
repo=OWNER/REPO
base64 < "$ANDROID_KEYSTORE" | tr -d '\r\n' | gh secret set ANDROID_KEYSTORE_BASE64 --env release -R "$repo"
for name in ANDROID_STORE_PASSWORD ANDROID_KEY_PASSWORD ANDROID_KEY_ALIAS; do
  printf '%s' "${!name}" | gh secret set "$name" --env release -R "$repo"
done
unset ANDROID_STORE_PASSWORD ANDROID_KEY_PASSWORD
```

## Ship a version

Use the [rollout checklist](ANDROID-QUALITY.md#before-and-after-rollout). Verify each affected [compatibility path](../.agents/skills/android-backward-compatibility/SKILL.md) against the shipped baseline. Record the version and channel in [PROJECT.md](../PROJECT.md) once the release reaches users. Packaging checks the signed APK against [documented permissions](../release/permissions.json).

1. Increase versionCode and versionName in app/build.gradle.kts. Update release/notes.en.md and release/notes.fa.md with user-visible changes. Archive any prior dist output for that version.
2. For local packaging set PREVIOUS_APK to compare the previous signer. For optional Bazaar BIN generation set BAZAAR_SIGNER_JAR to the verified [vendor jar](https://github.com/cafebazaar/bundle-signer/releases/tag/v0.1.13). Inspect dist/VERSION and checksums. Test the signed upgrade on an isolated device.
3. Wait for Android CI on the exact main commit. Run `gh workflow run release.yml --ref main -f version=1.0.0` with the actual version. Inspect the draft, signatures, checksums and notes before publishing. Store submission is separate. Retain the matching R8 mapping privately when minification is enabled.
