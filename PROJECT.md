# Starter

Use this file for decisions that future contributors and agents need. Keep it current when the product, supported versions or public contracts change. Confirm the baseline against release evidence. Keep unknowns explicit.

## Product

- Record the audience, intended outcome, primary user action and scope.
- Describe success and recovery from a likely failure.
- Specify supported languages, devices, offline behavior and data retention where relevant.

## Design system

Link to the theme, shared styles, reusable components and any design reference. Record decisions that future screens should follow and explain intentional exceptions. Keep the actual values in one place.

## Compatibility baseline

Application ID `dev.starter.app` with a separate `.debug` suffix. Confirm the build settings for each distribution channel.

- **Installed versions.** Record the last shipped build per channel, the oldest supported client, minimum Android version and where to verify them. Distinguish published releases from drafts.
- **Existing behavior.** Describe user actions and external interfaces that must keep working while old and new clients coexist.
- **Data.** Identify persistent formats, stable identifiers and any outstanding migrations. Include sync and conflict rules when devices share data.
- **Support decisions.** Record agreed changes to compatibility, transition windows and recovery options. Keep a link to the decision or release evidence.

## Verification

Record reproducible checks for critical flows. Include how to test an older client and an in-place upgrade where applicable. Link to relevant tests or sanitized fixtures. Track any gaps that the next change must account for.
