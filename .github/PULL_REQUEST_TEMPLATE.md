## User-visible outcome

What action did you test, what changed and what happens on failure?

## Verification

Use the checks in `docs/ANDROID-QUALITY.md` that apply. Include test results, device or API level, and gaps. Mark unrelated checks as N/A.

- [ ] Lint, builds and tests for success, failure and retry
- [ ] UI reuses the design system and changes to shared components were checked on affected screens
- [ ] State restoration, Back, resizing, large text and keyboard or TalkBack
- [ ] English and RTL screenshots in both themes with synthetic data
- [ ] Existing clients still work with shared services and data
- [ ] In-place upgrades preserve user data, settings and pending changes
- [ ] New APK permissions explained, denial tested and SDK data use reviewed
- [ ] Help, screenshots and release notes current
- [ ] No credentials or real user data in the change or artifacts

## Compatibility and recovery

Which shipped versions did you check? What remains unverified? If the change fails after deployment, how will you protect users who have already updated and those who have not?
