# Android quality checks

Use this guide when planning a feature, writing its tests and reviewing a release. Pick the rows that apply to the change. The checks below adapt Android Developers guidance to this starter.

## Start with one observable outcome

Write one sentence in [PROJECT.md](../PROJECT.md) describing what the user does, what they see and what must survive leaving the app. Add a failure case.

For an existing product, record what should stay unchanged for people still running an earlier release and for people who update. Apply the [backward compatibility skill](../.agents/skills/android-backward-compatibility/SKILL.md) when a change crosses either boundary.

## Match the test to the change

| When changing | Implementation and evidence |
| --- | --- |
| Screen logic | Pass immutable state down and actions up. Inject a repository through a [ViewModel factory](https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories). Keep Activity and Context references out of the model. Collect with lifecycle awareness. Exercise success, failure and retry with a fake. See [architecture recommendations](https://developer.android.com/topic/architecture/recommendations) and [coroutine testing](https://developer.android.com/kotlin/coroutines/test). |
| Forms and navigation | Save small inputs or identifiers with `rememberSaveable` or `SavedStateHandle`. Reload durable records from storage. Recreate the screen during an edit, test Back and verify results after a system-initiated process restart. See [saving UI state](https://developer.android.com/develop/ui/compose/state-saving). |
| Sync or offline use | For an offline-first feature, read from local storage and define when queued writes retry and how conflicts resolve. Repeat an action in airplane mode, reconnect twice and check for duplicates or lost edits. See [offline-first data](https://developer.android.com/topic/architecture/data-layer/offline-first). |
| Layout | Base layout decisions on [available window space](https://developer.android.com/develop/ui/compose/layouts/adaptive/support-different-screen-sizes). Resize while editing. Verify that controls remain reachable with enlarged text, RTL, the keyboard, display cutouts and both navigation modes. Apply [insets](https://developer.android.com/develop/ui/compose/system/insets) once. |
| Interaction | Give controls a meaningful name, role and state. Keep touch targets at least 48 dp. Complete the task with TalkBack and a hardware keyboard. Check focus order, contrast and feedback without color or motion. See [accessibility testing](https://developer.android.com/develop/ui/compose/accessibility/testing). |
| A dependency or permission | Prefer a system picker or intent if it covers the task. Request access in context. Test denial and revocation. Check the [merged manifest](https://developer.android.com/build/manage-manifests) for new permissions and exported components. See [minimizing requests](https://developer.android.com/privacy-and-security/minimize-permission-requests). |

## Coverage of the starter workflow

- The Node tests cover project naming and APK permission review on Windows, macOS and Linux. This upstream template also smoke-tests project generation.
- JUnit tests cover business rules and storage failures with a fake repository. Keep coverage for first launch, failed reads, recovery and failed writes as you replace the sample.
- An API 35 emulator runs Compose tests for the guide, settings restoration, localized digits and actions at 320, 610 and 900 dp with 1.5× text. [StateRestorationTester and DeviceConfigurationOverride](https://developer.android.com/develop/ui/compose/testing/common-patterns) exercise specific UI states. Test actual process death, resizing and device behavior separately.
- Review the four English and Persian light and dark captures in `build/screens` or the `device-tests` artifact. They are visual evidence. CI does not compare pixels against approved images.

When replacing the sample, replace its assertions and keep a regression test for each failure you fix. Use [Android's testing strategy](https://developer.android.com/training/testing/fundamentals/strategies) to decide which cases need a device.

### Run locally

Follow [setup](DEVELOPMENT.md) first. Use `./gradlew.bat` on Windows. The commands below assume an unsigned release build with no signing credentials in the environment. Substitute your disposable emulator's serial.

```sh
node --test tools/init.test.mjs tools/permissions.test.mjs
./gradlew lintDebug lintRelease testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
node tools/permissions.mjs
node tools/screens.mjs emulator-5554 --test
```

The check reads [AAPT2](https://developer.android.com/tools/aapt2) output from the built release APK, including requests from dependencies. Remove unnecessary requests. For each new request that serves a feature, record its full name and reason in [permissions.json](../release/permissions.json). Use `${applicationId}` for app-scoped names. Remove obsolete entries when dropping a feature. For a different APK, pass its path to `node tools/permissions.mjs`. Signed packaging repeats this check. Review privacy disclosures, grant behavior and SDK data flows separately.

## Before and after rollout

1. Install the [signed candidate](RELEASE.md) over the previous version with synthetic data. Check cold start, saved records, upgrades and the main flow on the oldest supported and current Android versions. Keep a rollback or corrective release plan.
2. Measure startup and scrolling on a representative physical device with a release build. Evaluate [R8 and resource shrinking](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization) together. This starter leaves minification off. When enabling it, test the optimized build and retain the matching mapping privately. Consider [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview) for measured hot paths.
3. If any dependency ships native libraries, verify both ELF segment alignment and APK ZIP alignment. Test [16 KB page size support](https://developer.android.com/guide/practices/page-sizes) on a matching device or emulator.
4. For a Play rollout, compare user-perceived crashes and ANRs in [Android vitals](https://developer.android.com/google/play/vitals) by version and device. Investigate regressions before expanding the rollout. Record the affected flow, mitigation and regression test.
