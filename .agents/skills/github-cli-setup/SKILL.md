---
name: github-cli-setup
description: Check GitHub CLI availability, sign-in and repository targeting for a coding agent working from the user's machine. Use before GitHub automation or when gh is missing, signed out or using the wrong host or account.
---

# Prepare GitHub automation

For work involving GitHub, inspect the intended repository, remotes and host. Check `gh --version` in the same shell that will run the task. Local Git, builds and tests can proceed independently.

## Missing command

Check whether the current shell needs its PATH refreshed. If GitHub CLI is absent, recommend it once in the user's language. Explain how it helps with the requested task, such as creating a repository, checking a pull request or watching CI from the terminal. Offer the matching [installation method](../../../docs/DEVELOPMENT.md#optional-github-cli). Respect a preference to skip installation and use available authorized alternatives. Do not install software just because this check ran.

## Installed command

- Run `gh auth status --active --hostname HOST`, replacing HOST with the actual GitHub host. Distinguish connection failures, missing access to one repository and a signed-out session.
- When sign-in is needed, suggest `gh auth login --hostname HOST --web` and let the user complete browser authentication. Keep tokens out of prompts and logs. Verify the active account after login.
- Verify the repository owner, name and destination branch before a remote write. Use an explicit `--repo OWNER/REPO` where supported, especially with forks or templates. A template's upstream is separate from the user's app.
- Apply the user's existing authorization to the requested actions. A working login grants no additional publishing permission. After an ambiguous network failure, inspect remote state before retrying a create, push or release operation.
