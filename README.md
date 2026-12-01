<p align="center">
  <img src="design/logos3/banner-sticky.png" alt="GrapheneNotes — PIN unlock, local-first, encrypted" width="100%" />
</p>

<p align="center">
  <b>A quiet place to write.</b><br />
  PIN unlock · fingerprint · no account
</p>

GrapheneNotes is a small notes app for writing, journaling, and drafting. It borrows the calm layout of **Xiaomi Notes** — search up top, a two-column card grid, folders, an editor that stays out of the way — and keeps the notes on your device.

No account. No cloud. Nothing to subscribe to.

## The name

GrapheneNotes is named after **GrapheneOS**, and specifically the duress password incident that made the rounds: a second password that wipes the phone. I wanted that in a notes app, so the duress PIN here erases the real notes and opens a decoy. Unlike a phone wipe, the real PIN is not destroyed — it still opens the now-empty vault.

It's a nod, not an official GrapheneOS app.

## Screens

![GrapheneNotes screens](screenshots/poster.png)

<p align="center">
  <a href="screenshots/unlock.png">Unlock</a> ·
  <a href="screenshots/home.png">Library</a> ·
  <a href="screenshots/folders.png">Folders</a> ·
  <a href="screenshots/editor.png">Editor</a> ·
  <a href="screenshots/customise.png">Customise</a> ·
  <a href="screenshots/about.png">About</a>
</p>

## Unlock

It opens with a **4–16 digit PIN** or your fingerprint. You set the PIN on first launch, inside the app. **Don't keep it in a password manager** — it's the only key to the vault, and the only copy should be in your head.

- **PIN unlock** — Argon2id stretches the PIN; the vault key is never stored.
- **Fingerprint** — optional, through the Android Keystore. The PIN still works as the fallback.
- **Duress PIN** — no note sharing here. Enter the duress PIN and the real notes are erased; a decoy vault opens in their place, while your real PIN still opens the empty vault later. Set or replace it from Customise; the app never says whether one is already configured.
- **Auto-lock** — the vault locks itself after it's been in the background.

<p align="center">
  <a href="docs/architecture.md"><b>Architecture &amp; build</b></a> ·
  <a href="CONTRIBUTING.md">Contributing</a> ·
  <a href="PRIVACY.md">Privacy</a> ·
  <a href="THIRD_PARTY.md">Third-party</a> ·
  <a href="LICENSE">MIT</a>
</p>

## What it does

- A serif editor with just enough formatting: bold, italic, underline, strike, lists, headings, quotes, inline code.
- Folders, a card grid or list, and local search.
- PIN unlock with Argon2id; notes at rest as AES-256-GCM ciphertext.
- Optional fingerprint unlock through the Keystore.
- A duress PIN that erases the real notes and opens a decoy, without destroying the real PIN.
- Change PIN from Customise; only the key wrapping is rewritten, never the notes.
- Auto-lock after the app has been in the background.
- Optional update checks, off by default; the app contacts GitHub only when enabled.
- A table block alongside the rich text, encrypted with the note.
- Secure delete: best-effort overwrite, with the per-note key destroyed along with the file. Delete from the editor's trash button or by long-pressing a note.
- Themes: Dark, Light, Parchment, Slate, and Graphite & Amber; four typefaces; grid or list.

## What it doesn't do

- No account, no cloud, no sync.
- No telemetry, no analytics, no advertising.
- No network access unless you turn on update checks.

## Contact

[angreecloud@proton.me](mailto:angreecloud@proton.me)

---

<p align="center"><sub>Inspired by Xiaomi Notes' layout, not its privacy policy.</sub></p>
