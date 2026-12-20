# Meld Connect

Meld Connect is an independent Android fork of [Meld](https://github.com/FrancescoGrazioso/Meld), based on Meld 1.0.3 / Metrolist. It aims to make Music Assistant players selectable directly from Meld's existing cast menu, without a separate Android sender app.

**Version 0.1.0 — initial release candidate, real-device verification pending.** The first implementation reuses Meld's existing per-stream HTTP cast proxy and Music Assistant's authenticated playback API. It does not contain the AriaCast app or rely on Home Assistant. The existing external AriaCast setup is unaffected.

## Music Assistant

- Target: Music Assistant 2.11.x.
- Open the Android player and its cast menu, then select **Music Assistant** to configure the server.
- Enter a trusted HTTPS origin for the Music Assistant API (not the audio stream port), a long-lived access token, and optionally the LAN IP of the Music Assistant host for audio routing.
- The integration lists available Music Assistant players using the same cast dialog.
- The token is stored by Meld's secure settings mechanism; do not commit it, share it or add it to logs.
- Audio is requested by Music Assistant from Meld's temporary cast proxy on the phone. The phone must remain reachable on the LAN. Do not expose the cast proxy to the Internet.
- The original app can remain installed. Meld Connect uses its own Android application ID (`com.meld.connect`), a separate signing key and its own GitHub release channel. Debug previews use `com.meld.connect.debug` and cannot update the signed release.

The Android application is currently the only target for Music Assistant configuration. Real-device playback, Alexa, Chromecast, track transitions, lock-screen playback and switching between devices must be verified before a stable release. The existing native Meld casting paths remain available.

## Building the preview

GitHub Actions workflow **Meld Connect Android Preview** builds and uploads a debug APK on the `meld-connect` branch, then runs the updater selection tests. **Meld Connect Signed Android Release** builds an unsigned release APK in a secret-free job, then signs it in a separate job with the repository's dedicated signing secrets, verifies the exact certificate using Android's APK verification library, and creates an unpublished draft release. If signing fails, only the failed signing job needs to be retried while the intermediate artifact still exists. Tests do not block preparation of a private draft candidate if dependency downloads fail; failed tests remain visible in Actions. Publish the draft only after successful updater tests for the same source revision and real-device verification.

The updater checks releases in `renfie/Meld`, accepts only published `meld-connect-vMAJOR.MINOR.PATCH` tags and the `Meld-Connect.apk` asset. The existing digest and package-signature checks remain enabled. The installed release always uses the same signing key; `versionCode` must increase for every Android release.

Signing setup: maintain an offline backup of the PKCS#12 keystore (alias `meld-connect`). Add the repository Actions secrets `MELD_CONNECT_KEYSTORE_B64` (base64 keystore) and `MELD_CONNECT_SIGNING_PASSWORD` (same store/key password). Never commit the keystore or password. Start the signed release workflow from `meld-connect` after updating README and changelog.

## Development and updates

- `main`: keep as an upstream reference.
- `meld-connect`: project changes and eventual releases.
- Merge reviewed upstream changes into the development branch, resolve conflicts and run tests before releasing. Do not reset the development branch to upstream.
- Update this README and [CHANGELOG.md](CHANGELOG.md) for every Meld Connect release.

## Credits and license

Meld Connect is a modified GPL-3.0 fork (initial changes dated 2026-12-20). Original authors and contributors retain their copyright. See [LICENSE](LICENSE), [the original README](README.upstream.md), and Git history. Source and build instructions accompany the APK. Not affiliated with or endorsed by the original Meld, Music Assistant, or Metrolist projects. Third-party components retain their applicable notices and licenses. Access to third-party music services remains subject to their own terms and rights.
