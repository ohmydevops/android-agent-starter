# Working on this Android project

Read [PROJECT.md](PROJECT.md) at the start of each task. Check the worktree, remotes and relevant code. Keep decisions that affect later work in PROJECT.md so the next session can recover them from the repository. Keep secrets, machine-specific paths and real user data out of project notes.

## Protect existing users on every change

First identify the requested change and what must keep working. Check both people who stay on an older version and people who update in place. If there is no published version, preserve existing behavior and record any assumptions about release status.

- For changes affecting users, stored data, shared services, integrations, platform support or release identity, apply the [backward compatibility skill](.agents/skills/android-backward-compatibility/SKILL.md) to the affected surfaces.
- Preserve existing contracts, application identity, user data and supported devices. Keep shared systems compatible with older clients while versions coexist. Plan a migration for persisted formats. Explain any unavoidable loss of support or data and agree on a transition before introducing it.
- Verify the relevant previous behavior and the new behavior. Report exactly what was tested and what remains uncertain. A clean installation alone cannot establish upgrade safety.

## Starting a new app

If the user has not shared an idea yet, ask **What would you like to build?** Wait for the answer. Record the goal and first acceptance check in PROJECT.md. Avoid repeating this question on later changes to an existing app.

Follow [setup](docs/DEVELOPMENT.md) in a fresh copy. Keep the starter upstream separate from the new app. Replace sample content and its tests with one complete flow. Keep the user's app out of the upstream template.

## Establish the design system before building screens

Before designing a screen, check [PROJECT.md](PROJECT.md#design-system), the app theme and shared components. Reuse the existing system. If none exists, start with a small one for the first user flow.

- Define shared color roles, typography, spacing and shapes. Set common interaction states for controls that the flow needs.
- Build screens from those styles and components. When a pattern repeats, extend the shared component or add a named variant instead of copying styles into each screen.
- Check other screens that use a shared component before changing its defaults. Record where the system lives and any intentional exceptions in PROJECT.md.

## Implement and verify

- Choose checks from the [Android quality guide](docs/ANDROID-QUALITY.md) for the change. Include the main action and a meaningful failure case. Keep architecture proportional to the feature.
- Separate UI state, business rules and storage. Handle loading, empty, error and recovery states where relevant. Preserve work across navigation, resizing and recreation.
- Check accessibility, supported locales, layout directions and themes. Update help and onboarding when behavior changes. Use synthetic data for screenshots.
- Minimize permissions and data collection. Review new APK requests and document necessary ones in [permissions.json](release/permissions.json). Keep secrets outside the app.
- Run the [relevant checks](docs/ANDROID-QUALITY.md#run-locally). Prefer isolated emulators. Respect the scope of any device access. Include test results, gaps and artifact paths in the handoff.

## GitHub and delivery

For GitHub work, check `gh --version`. If missing, recommend [GitHub CLI for the user's OS](docs/DEVELOPMENT.md#optional-github-cli) so the agent can automate repository setup, PRs and CI from their machine. Continue local work without it. Use the [GitHub CLI skill](.agents/skills/github-cli-setup/SKILL.md) for account, host and destination checks.

Follow [signing](docs/RELEASE.md) and [Play Protect](docs/PLAY-PROTECT.md) when relevant. Keep keys outside Git and PR jobs. Respect existing authorization for remote writes, publishing, appeals and key changes.
