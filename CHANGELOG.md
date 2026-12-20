# Meld Connect changelog

## 0.1.0 — 2026-12-20 — initial release candidate

Base: upstream Meld 1.0.3. Changes in this fork:

- Add a Music Assistant entry to Android's existing cast device picker.
- Configure a trusted HTTPS origin, optional server LAN IP, and securely stored access token.
- Discover MA players through the authenticated API.
- Prototype native MA casting with Meld's existing audio proxy, finite-track playback, playback controls and queue ownership checks.
- Separate Android application ID and release versioning.
- Point the Android updater exclusively to signed Meld Connect releases; no upstream or nightly updates.
- Add a manually triggered signed build and draft release workflow. The signature and checksum are verified before packaging.
- Add a branch-specific Android preview build workflow.
- Fix the first CI build by moving connection strings to the shared catalog used by Android.
- Preserve upstream license and attribution.

**Validation:** initial debug APK compiled successfully; signed build, updater tests and real-device routing/playback remain pending. Not a stable release yet. No claim of working Echo playback in this fork yet. Existing AriaCast remains an independent fallback.

See [upstream changelog](docs/changelog.md) for inherited changes.
