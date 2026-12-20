# Meld Connect

Meld Connect is an independent Android fork of [Meld](https://github.com/FrancescoGrazioso/Meld), based on Meld 1.0.3 / Metrolist. It aims to make Music Assistant players selectable directly from Meld's existing cast menu, without a separate Android sender app.

**Development preview — not a verified release yet.** The first implementation reuses Meld's existing per-stream HTTP cast proxy and Music Assistant's authenticated playback API. It does not contain the AriaCast app or rely on Home Assistant. The existing external AriaCast setup is unaffected.

## Music Assistant

- Target: Music Assistant 2.11.x.
- Open the Android player and its cast menu, then select **Music Assistant** to configure the server.
- Enter a trusted HTTPS origin for the Music Assistant API (not the audio stream port), a long-lived access token, and optionally the LAN IP of the Music Assistant host for audio routing.
- The integration lists available Music Assistant players using the same cast dialog.
- The token is stored by Meld's secure settings mechanism; do not commit it, share it or add it to logs.
- Audio is requested by Music Assistant from Meld's temporary cast proxy on the phone. The phone must remain reachable on the LAN. Do not expose the cast proxy to the Internet.
- The original app can remain installed. The preview uses a separate Android package ID and disables the upstream release updater.

The Android application is currently the only target for Music Assistant configuration. Real-device playback, Alexa, Chromecast, track transitions, lock-screen playback and switching between devices must be verified before a stable release. The existing native Meld casting paths remain available.

## Building the preview

GitHub Actions workflow **Meld Connect Android Preview** builds a debug APK on the `meld-connect` branch. A successful build produces an APK artifact. There is no production signing key or stable release yet.

## Development and updates

- `main`: keep as an upstream reference.
- `meld-connect`: project changes and eventual releases.
- Merge reviewed upstream changes into the development branch, resolve conflicts and run tests before releasing. Do not reset the development branch to upstream.
- Update this README and [CHANGELOG.md](CHANGELOG.md) for every Meld Connect release.

## Credits and license

Meld Connect is a modified GPL-3.0 fork (initial changes dated 2026-12-20). Original authors and contributors retain their copyright. See [LICENSE](LICENSE), [the original README](README.upstream.md), and Git history. Source and build instructions accompany the APK. Not affiliated with or endorsed by the original Meld, Music Assistant, or Metrolist projects. Third-party components retain their applicable notices and licenses. Access to third-party music services remains subject to their own terms and rights.
