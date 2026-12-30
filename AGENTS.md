# Build with this starter

If the user hasn't shared an idea yet, ask **What would you like to build?** Wait for the answer. Capture the goal and first acceptance check in [PROJECT.md](PROJECT.md). Avoid a long setup interview.

Read [Android quality checks](docs/ANDROID-QUALITY.md) when planning the first flow. Choose the relevant checks for each change and record one failure case alongside the happy path.

## First working version

- Inspect the worktree and remotes. Keep the starter upstream separate from the new app. Never push a user's app to the template. Work locally until a destination is authorized.
- Follow [setup](docs/DEVELOPMENT.md) in a fresh copy. Keep published IDs, signatures and storage keys stable on existing projects.
- Replace the counter, onboarding, icon and tests with one complete flow. Handle empty, pending, failure and retry states. Preserve input on back and rotation.
- Keep business rules in Kotlin. Inject repositories into ViewModels, expose immutable state and collect with lifecycle awareness. Use DataStore for small preferences. Keep file access off the main thread. Test failures with a fake repository.
- Minimize permissions and dependencies. Add networking or analytics only for a product need. Never put secrets in the client or log personal data.

## UI checks

- Keep navigation mounted across tab changes. Wait for persisted state before showing onboarding. Dismiss on user action and offer replay. Avoid ambiguous callback names inside drawing scopes.
- Use theme shapes (10 dp buttons), 48 dp touch targets, accessible labels and appropriate contrast. Check insets, keyboard, small screens and enlarged text. Keep transient feedback dismissible.
- Use resources, localized digits, start/end alignment and directional back icons. Check English and Persian in both themes. Verify timeline direction separately from layout direction.
- Update tutorials alongside the workflow. Use synthetic data for screenshots.

## When adding features

- Version migrations and test old backups including compressed exports if supported. Validate imports before replacing data. Preserve edits, reminders and entitlements on upgrade.
- Test overnight events, time zones, clock changes, reboot and permission denial. Provide a fallback for unavailable exact alarms. Keep notification channels stable. Refresh widgets after changes.
- Read prices from the store. Test cancelled purchases, offline recovery and restore. Verify entitlements before granting access.

## Before handoff

Run the [local checks](docs/ANDROID-QUALITY.md#run-locally) for the affected code. Review new APK permissions and document necessary ones in [permissions.json](release/permissions.json). Use a disposable emulator for UI tests and screenshots. Target a specific device for authorized installs and respect install-only requests. Report what passed, what remains unverified, screenshots and artifact paths.

Review [signing](docs/RELEASE.md) and [Play Protect](docs/PLAY-PROTECT.md) when relevant. Keep keys outside Git and PR jobs. Require authorization for uploads, publishing, appeals or key changes.
