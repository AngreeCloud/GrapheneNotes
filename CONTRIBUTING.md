# Contributing to GrapheneNotes

Thanks for helping. GrapheneNotes is small and privacy-first; keep changes focused and deliberate.

## Before you start

- Search existing issues and pull requests.
- For security issues, email [angreecloud@proton.me](mailto:angreecloud@proton.me). Do not open a public issue for a vulnerability.
- Use the issue templates: **Bug report** or **Idea / feature request**. Blank issues are disabled so reports include the details needed to act on them.

## Workflow

1. Fork the repository (or create a branch if you are a maintainer).
2. Branch from `main` using `feat/...`, `fix/...`, `docs/...`, or `chore/...`.
3. Make the change and run the checks below.
4. Open a pull request against `main`.
5. Keep the pull request focused: one change per PR.

**`main` is protected.** A repository ruleset requires changes to go through a pull request. Direct pushes, force pushes, and deleting `main` are blocked.

## Checks

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

If you change the vault, crypto, or secure-delete code, add or update a unit test. If you change a user-facing flow, include a screenshot in the pull request.

## Style

- Kotlin and Jetpack Compose; keep the UI native.
- Keep dependencies small and justify new ones.
- Do not weaken the privacy defaults: offline by default, a PIN is required, update checks stay opt-in, and there is no telemetry.
- No analytics, advertising, accounts, or mandatory network services.
- Update the relevant documentation (`README.md`, `PRIVACY.md`, `docs/architecture.md`, `THIRD_PARTY.md`) with user-facing changes.

## Pull requests

- Describe what changed and why.
- Link the issue it fixes, if any.
- Confirm the checks pass.
- Do not include keystores, credentials, personal notes, or test vaults.

## License

By contributing, you agree that your contribution is licensed under the [MIT License](LICENSE).
