# Meld Connect

[Deutsche Dokumentation](README.de.md) · [Releases](https://github.com/renfie/Meld/releases) · [Changelog](CHANGELOG.md)

**Meld Connect** is an independent Android fork of [Meld](https://github.com/FrancescoGrazioso/Meld), based on Meld 1.0.3 / Metrolist. It adds a Spotify Connect-like device picker for music selected in Meld: choose a track in the app, then play it on a device managed by Music Assistant, without opening a separate sender app.

**Current version: 0.1.1 — signed, Echo- and Chromecast-tested build.** Real-device testing confirmed direct Echo and Chromecast playback via Music Assistant from the cast menu, track changes, pause/resume, volume control, screen-off playback and switching between two players. Group playback and real-device in-app updates remain unverified. See [Releases](https://github.com/renfie/Meld/releases) for publication status.

## What is different from upstream Meld?

| Feature | Original Meld | Meld Connect |
| --- | --- | --- |
| Music selection, library and existing playback features | Available | Preserved |
| Native casting, e.g. Chromecast and DLNA | Available | Preserved |
| Music Assistant as an output | No direct integration of this kind | Direct connection to the Music Assistant API |
| Select speakers managed by Music Assistant | Not through this integration | Available players appear in the cast picker after one-time setup |
| Sender app for the previous external AriaCast workaround | Required for that workaround | Not required for the new integration |
| Android installation | Original application | Separate application ID: `com.meld.connect`; both apps can coexist |
| In-app updates | Upstream release channel | Independent, signed release channel in this repository |

Music Assistant handles output devices; music is still selected in Meld Connect. **Home Assistant is not required.** For Echo speakers, the Alexa player provider and its skill must already be configured and working in Music Assistant.

## Setup on Android

### 1. Requirements

- Music Assistant 2.11.x, with the intended output devices enabled.
- An Android phone and Music Assistant server that can reach each other on the local network.
- A trusted HTTPS origin for the Music Assistant web interface and API. The certificate must be valid and trusted by Android. Plain HTTP and untrusted self-signed certificates are not accepted for the authenticated API connection.
- The signed `Meld-Connect.apk` from [Releases](https://github.com/renfie/Meld/releases). Unpublished drafts are for internal testing. The debug preview has a different application ID and cannot upgrade the signed app.

### 2. Prepare HTTPS access (one time)

If the Music Assistant web interface already has a trusted HTTPS address, reuse that.

Otherwise configure a reverse proxy, such as Nginx Proxy Manager. The values below are examples; replace the hostname and address with your own.

| Proxy setting | Example |
| --- | --- |
| Hostname | music-assistant.example.net |
| Forward scheme | http |
| Forward host | 192.168.1.10 (Music Assistant server) |
| Forward port | 8095 (web interface and API) |
| WebSocket support | Enabled |
| TLS | Valid certificate for the hostname |
| Access | Restrict to your trusted local network |

The hostname must resolve to the proxy from the phone. For LAN-only access, local DNS and a trusted certificate (for example one issued using a DNS challenge) are useful. Do not configure additional HTTP Basic authentication for this API connection: it uses a Bearer access token. Port 8097 is used for audio streaming, **not** for the API origin in Meld Connect. Existing Alexa-skill and audio-stream proxy hosts can stay unchanged.

### 3. Create an access token (one time)

1. Sign in to the Music Assistant web interface.
2. Open **Settings → Profile → Security**.
3. Create a long-lived access token for Meld Connect.
4. Copy the token to the app. Never share it, commit it, or include it in screenshots or logs. On Android it is handled by the existing secure settings mechanism.

See the official [Music Assistant API documentation](https://www.music-assistant.io/api/).

### 4. Connect Meld Connect (one time)

Version **0.1.1** offers two entry points:

- **Account/profile menu → Integrations → Music Assistant → Set up Music Assistant**. No music needs to be playing.
- In the player, tap the cast icon and choose **Set up Music Assistant**.

Version 0.1.0 only offered the setup in the extended player device dialog.

| App field | Example / meaning |
| --- | --- |
| Music Assistant HTTPS address | `https://music-assistant.example.net` — only the HTTPS origin; omit `/api`, other paths and query parameters |
| Server LAN IP (optional) | `192.168.1.10` — the Music Assistant server's actual private IP address; recommended behind a reverse proxy |
| Access token | The token created in step 3 |

Tap **Connect**. The app checks the API connection before saving it. Use **Manage Music Assistant** to change or remove the configuration. Revoke the token in Music Assistant if it is no longer needed.

#### Why is the optional LAN IP useful?

The HTTPS address is used for authenticated control requests and device discovery. The LAN IP has a separate purpose: the phone chooses the local network interface for its temporary audio proxy based on the Music Assistant server's address, so that the server can retrieve the music from the phone.

A hostname may resolve to a reverse proxy or a public-facing address instead of the actual Music Assistant host. Entering the server's private IP helps select the right local route. This is the IP of the Music Assistant server, **not** the Echo, Chromecast or reverse proxy. The field can be left blank when the HTTPS hostname already resolves appropriately and playback works. Setting it does not change the HTTPS API URL or bypass certificate verification.

### 5. Play music

1. Start a track in Meld Connect.
2. Tap the player's cast icon. Grant local-network access if Android asks for it; casting must be enabled in the playback settings.
3. Select the intended speaker or television labelled **Music Assistant**. A TV can appear twice: once as a native cast device and once as a Music Assistant player.
4. Use the existing playback controls. Verify track transitions, pause/resume and volume for your devices.

The original Chromecast/DLNA devices remain available even before Music Assistant is configured. No separate AriaCast sender app needs to be opened or connected for the new playback path.

### 6. Add new devices and groups

Meld Connect does not require each Music Assistant player to be added individually. While the cast picker is open, it refreshes the available Music Assistant player list about every ten seconds (plus network response time).

- If the appropriate provider in Music Assistant automatically discovers a new compatible device and that device is enabled and available, it should appear automatically in Meld Connect.
- If a provider (such as Alexa or a new type of speaker) is not set up, first configure it in Music Assistant. An unavailable or disabled player will not be listed.
- Native Chromecast/DLNA discovery in Meld Connect remains independent of Music Assistant.
- A group registered by Music Assistant as an available playback-capable player should also appear as a separate output; group creation and management stay in Music Assistant.

The [Alexa player provider](https://www.music-assistant.io/player-support/alexa/) currently does not support true synchronized Alexa multi-room playback. Do not assume that native Echo groups will appear. Music Assistant's [Universal Groups](https://www.music-assistant.io/faq/groups/) may allow mixed or otherwise non-synchronizable players to play the same audio, but this is not guaranteed to be synchronized or reliable with Echo devices. Group playback in Meld Connect has not yet been verified.

### 7. Troubleshooting

| Symptom | What to check |
| --- | --- |
| Only directly discovered TVs appear | In 0.1.1, open Account → Integrations → Music Assistant and complete setup. |
| Connection fails | Open the HTTPS address in the phone's browser. Check DNS, certificate, reachability, API port 8095, token and proxy access. |
| No Music Assistant players | Ensure the correct provider is configured and the players are enabled and available in Music Assistant; reopen the cast menu. |
| New device missing | Check whether it is visible in Music Assistant first. Wait for the next refresh or reopen the picker. |
| Playback fails after selecting a device | Check the optional server LAN IP, local-network permission, whether Music Assistant can reach the phone and whether the selected player works within Music Assistant. For Echo also check the Alexa provider and skill. |

## Technical limitations and testing

The current integration reuses Meld's temporary HTTP audio proxy on the phone and controls Music Assistant via its authenticated REST API. The phone must remain reachable by the server; Music Assistant does not independently acquire Meld's music catalogue. This is not a fully server-side autonomous replacement for Spotify Connect.

Do not expose the phone's audio proxy to the Internet. Device availability, multi-room capabilities and supported outputs are determined by Music Assistant and its respective player providers.

- Confirmed in real-device testing of 0.1.1: direct Echo and Chromecast playback via Music Assistant from the cast picker, track changes, pause/resume, volume adjustment, screen-off playback and switching between two players.
- Pending: group playback.
- The signed APK build, certificate verification and updater selection tests succeeded. Real-device verification of in-app updates remains pending.

## Automated builds and release process

GitHub Actions workflow **Meld Connect Android Preview** builds and uploads a debug APK on the `meld-connect` branch, then runs the updater selection tests.

After a successful preview, **Meld Connect Signed Android Release** starts automatically for the trusted branch. It pins the exact tested source revision and checks whether the version is newer than every existing Meld Connect release and draft. If that version (or a newer one) already exists, expensive release compilation and signing are skipped.

For a new version, an unsigned release APK is built without secrets. A separate job signs it with the dedicated key, verifies the exact certificate using Android's APK verification library, produces the SHA-256 checksum and creates an **unpublished draft release**. If signing fails, only that job needs to be retried while the intermediate artifact remains available. A failed preview cannot trigger signing. Publication via **Publish release** is manual, after real-device verification.

The Android updater checks releases in `renfie/Meld`. It only accepts published `meld-connect-vMAJOR.MINOR.PATCH` tags and the `Meld-Connect.apk` asset; digest and package-signature checks remain enabled. The installed version must always use the same signing key, and Android `versionCode` must increase for every APK release.

### Signing and versioning

- Keep an offline backup of the dedicated PKCS#12 keystore (alias `meld-connect`).
- Repository Actions secrets: `MELD_CONNECT_KEYSTORE_B64` (base64 keystore) and `MELD_CONNECT_SIGNING_PASSWORD` (store/key password). Never commit the keystore or password.
- For a new version, update `appVersion`, `versionCode`, both READMEs and [CHANGELOG.md](CHANGELOG.md). Push to `meld-connect`; preview and signing run automatically.
- Manual signing dispatch remains available for a successfully tested current branch revision that has not already been released.

## Maintaining the fork and upstream updates

The inherited **Warm minimal FFmpeg cache** and **Spotify GQL hash check** workflows are manual-only on `meld-connect`. Desktop cache warming is unnecessary for the Android build, and the app still reads the upstream Spotify hash registry when needed. The upstream CI, tester and release workflows are retained for reference; they do not respond to ordinary `meld-connect` pushes (they use upstream branch/tag triggers). Preserve the fork's manual-only settings when integrating upstream updates. The Meld Connect preview and signed-release workflows remain unchanged.

- `main`: keep as the upstream reference.
- `meld-connect`: independent development and release branch (default branch of this fork).
- When upstream moves ahead, inspect its commits first. Integrate useful changes by merging the updated upstream reference into the development branch, resolving conflicts and testing. Do not reset or force-sync the development branch to upstream.
- A GitHub ahead/behind indicator is normal for a fork: it does not mean the fork is broken. Pure metadata changes can be deferred; review functional upstream changes deliberately.
- Keep the existing application ID, release channel, signing key, README and changelog up to date.

## Credits and license

Meld Connect is a modified GPL-3.0 fork (initial changes dated 2026-12-20). Original authors and contributors retain their copyright. See [LICENSE](LICENSE), [the original README](README.upstream.md), and Git history. Source and build instructions accompany the APK. Not affiliated with or endorsed by the original Meld, Music Assistant, or Metrolist projects. Third-party components retain their applicable notices and licenses. Access to third-party music services remains subject to their own terms and rights.
