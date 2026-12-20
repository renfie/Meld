# Meld Connect changelog

## 1.0.3+meld-connect.1 — 2026-12-20 — development preview

Base: upstream Meld 1.0.3. Changes in this fork:

- Add a Music Assistant entry to Android's existing cast device picker.
- Configure a trusted HTTPS origin, optional server LAN IP, and securely stored access token.
- Discover MA players through the authenticated API.
- Prototype native MA casting with Meld's existing audio proxy, finite-track playback, playback controls and queue ownership checks.
- Separate Android application ID and disable upstream release updater to avoid installing an unrelated update.
- Add a branch-specific Android preview build workflow.
- Fix the first CI build by moving connection strings to the shared catalog used by Android.
- Preserve upstream license and attribution.

**Validation pending:** build, real-device routing, playback and regression tests; not a stable release. No claim of working Echo playback in this fork yet. Existing AriaCast remains an independent fallback.

See [upstream changelog](docs/changelog.md) for inherited changes.
