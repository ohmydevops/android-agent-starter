---
name: android-backward-compatibility
description: Protect people still using a released Android app and people installing an update. Use for changes to existing behavior, persisted data, shared services, integrations, SDK requirements, dependencies or release identity.
---

# Preserve existing installations

Start with the user's requested change. Identify what an existing user relies on that the request leaves unchanged. Scale the review to the affected surfaces. A local text change can need just a UI check. A shared service change can break users before anyone installs an update.

## Establish the baseline

Read the project's AGENTS.md and PROJECT.md. Compare the proposed change against the releases users actually have, including supported older versions that can skip updates. Look for published tags, channel-specific artifacts, version history, public contracts and sanitized fixtures. Distinguish a draft or current branch from a shipped build. If the baseline is unclear, record the uncertainty and proceed with reversible work. Ask only when the missing decision affects compatibility.

Keep two questions separate.

1. Can an unchanged older client still complete the affected flow after shared systems change?
2. Can someone update in place, keep their data and keep using the feature?

## Check only the affected boundaries

| Boundary | Preserve and verify |
| --- | --- |
| Shared services, sync and remote settings | Keep existing request shapes, defaults, response meanings and authorization behavior compatible. Test older requests against the candidate service and the new client against the previous service when deployments can overlap. Include pending offline writes. An old client saving a record must preserve newer fields. |
| Local records, settings, backups and exports | Keep stable IDs, keys, value types and units. Version format changes. Read old data before writing a new format, handle missing or unknown values and avoid destructive resets. Test direct upgrades from supported older formats, interrupted migrations and repeated opens. Compare actual content, relationships and unsynced edits. For Room, retain schemas and [test migration paths](https://developer.android.com/training/data-storage/room/migrating-db-versions). |
| External entry points | Check existing links, intents, shortcuts, scheduled actions and content URIs that callers or the OS may have retained. Exercise a previously issued entry against the candidate. Keep authorization checks intact. |
| Platform and dependencies | Compare the effective minimum API, required hardware, native ABIs and permissions with the previous release. Guard newer platform calls or use compatible alternatives. Review target SDK behavior changes separately. Exercise the affected flow on the oldest supported and a current Android version. See [device compatibility](https://developer.android.com/guide/practices/compatibility) and [compatibility testing](https://developer.android.com/guide/app-compatibility/test-debug). |
| Distribution | Keep the installed application ID, a compatible signing identity or valid signing lineage, and a higher release version code per channel. Match the distribution signer when testing a store build. See [Android update rules](https://developer.android.com/google/play/app-updates). |

## Sequence changes safely

For a shared format, introduce compatible readers and services first. Preserve existing behavior for omitted fields. Activate new writes only when affected readers can handle them. Version an incompatible contract or retain an adapter for supported older clients. Remove the old path only under the project's agreed support policy. [Google's API compatibility guidance](https://google.aip.dev/180) covers changes in names, types, defaults and semantics.

When two versions represent the same value differently, define how each direction maps and which write takes precedence. Distinguish an intentional edit from an older client resending stale data. Test a delayed retry after another device edits the record. If intent is ambiguous, preserve the newer information and handle the conflict explicitly.

For an unavoidable break, explain who is affected, what they would lose, and the migration or transition options before committing to a support change. Never preserve a security flaw merely for compatibility. Where necessary, choose a safe fallback and describe how affected users can recover.

## Demonstrate the result

- Reproduce the old behavior with synthetic data or a sanitized contract fixture. Add a focused regression check when practical.
- For an in-place test, seed the previous build on an isolated emulator or test device. Update through the same distribution channel or use a compatible signed APK with `adb -s SERIAL install -r PATH.apk`. Reopen, edit and restart. A fresh install is a separate check. On a signature mismatch, find a compatible build. Do not clear storage or uninstall to make an upgrade appear successful.
- Plan recovery for both versions. Halting a [staged rollout](https://support.google.com/googleplay/android-developer/answer/6346149?hl=en) leaves existing recipients on the new version. Prefer a compatible service fallback or a corrective build that can read already-migrated data.
- Report the baseline, the exact old-client and upgrade paths exercised, results and any gaps. Record durable support decisions in PROJECT.md. Keep test results in the change or PR. If an old binary is unavailable, state which checks used fixtures and which remain unverified.
