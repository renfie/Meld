# Meld Connect changelog

## Unreleased — repository maintenance

- Make the inherited desktop FFmpeg cache and Spotify hash check manual-only on `meld-connect` to prevent unnecessary scheduled runs and redundant automatic metadata commits. Keep upstream runtime hash lookup, Android preview, signing and release automation unchanged.

## 0.1.1 — 2026-12-20 — setup and documentation

- Add a dedicated Music Assistant page to Android's Integrations menu, accessible without opening the player.
- Show a prominent localized setup/manage button in the player device picker, independent of discovery results.
- Make the setup dialog scrollable, including with the on-screen keyboard open.
- Use Meld Connect branding in the shared application name to distinguish the fork from the original.
- Expand the README with a comparison to upstream Meld, detailed HTTPS/reverse-proxy and token setup, daily usage, troubleshooting and technical limitations.
- Increase the Android version code to 101; preserve the same application ID, signing key and independent updater channel.
- Automatically prepare a signed draft after a successful preview for a new version on the trusted development branch; verify and pin the tested revision, skip existing or older release versions, and keep publication manual.
- Document the first successful direct Echo playback test, the optional LAN IP, automatic player discovery and group limitations in full English-first and German documentation.
- Record successful real-device checks reported for 0.1.1: direct Echo and Chromecast playback via Music Assistant, track changes, pause/resume, volume control, screen-off playback and switching between two players. Group playback and on-device in-app updates remain unverified.

## 0.1.0 — 2026-12-20 — initial release candidate

Base: upstream Meld 1.0.3. Changes in this fork:

- Add a Music Assistant entry to Android's existing cast device picker.
- Configure a trusted HTTPS origin, optional server LAN IP, and securely stored access token.
- Discover MA players through the authenticated API.
- Prototype native MA casting with Meld's existing audio proxy, finite-track playback, playback controls and queue ownership checks.
- Separate Android application ID and release versioning.
- Point the Android updater exclusively to signed Meld Connect releases; no upstream or nightly updates.
- Add a manually triggered signed build and draft release workflow. Build and signing are separate jobs; signing uses the dedicated PKCS#12 key and verifies the exact certificate using the Android APK verifier rather than parsing tool output. The signed APK includes a SHA-256 checksum.
- Add a branch-specific Android preview build workflow, with APK upload before the separate updater test step.
- Keep signing isolated from the test dependency download; only prepare unpublished signed candidates until tests and real-device checks pass. Disable build scans and configuration-cache persistence for signing.
- Fix the first CI build by moving connection strings to the shared catalog used by Android.
- Preserve upstream license and attribution.

See [upstream changelog](docs/changelog.md) for inherited changes.
