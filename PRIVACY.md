# Privacy Policy

Last updated: 1 December 2026

GrapheneNotes is built to keep your notes on your device. This page explains what that means.

## Information collection and use

GrapheneNotes does not create an account and does not collect personal information. Notes, titles, folders, tables, and settings stay on the device. The app has no analytics, advertising, or crash-reporting SDK.

## Local data storage and collection

The vault lives in the app's private storage. Note contents are encrypted with AES-256-GCM; the vault key is wrapped with a key derived from your PIN using Argon2id. The PIN itself is never stored.

If you enable fingerprint unlock, a copy of the vault key wrapped by an Android Keystore key is stored on the device. Deleting a note destroys its per-note key, making the ciphertext unreadable.

## Log data

GrapheneNotes does not send logs anywhere. Android and the Google Play system may collect crash or ANR information depending on your device settings; that is handled by the platform, not by the app.

## Update checks

Update checks are **off by default**. If you turn them on in Customise, the app requests the public GitHub Releases API for `AngreeCloud/GrapheneNotes` to see whether a newer release exists. That request sends standard network metadata (such as your IP address and a user agent) to GitHub; no note content or identifiers are included. GitHub's handling of that request is covered by GitHub's privacy policy. Turn the toggle off to stop these requests.

## Links to other sites

The app links to GitHub for the repository, license, privacy policy, third-party notices, releases, and issue tracker. Those pages are governed by GitHub's privacy policy.

## Children's privacy

GrapheneNotes does not knowingly collect information from anyone, including children under 13.

## Changes to this policy

Changes will be posted in this file with a new date.

## Contact me

Questions about this policy: [angreecloud@proton.me](mailto:angreecloud@proton.me)
