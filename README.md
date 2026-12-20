# Meld Connect

**Meld Connect** ist ein eigenständiger Android-Fork von [Meld](https://github.com/FrancescoGrazioso/Meld) (Basis: Meld 1.0.3 / Metrolist). Das Ziel ist eine Spotify-Connect-ähnliche Geräteauswahl für die Musik aus Meld: Titel in der App auswählen und direkt auf den in Music Assistant eingerichteten Geräten wiedergeben.

**Aktueller Entwicklungsstand: 0.1.1 – Release-Kandidat.** Die Music-Assistant-Integration ist implementiert; die Wiedergabe auf echten Geräten, einschließlich Amazon Echo, muss noch bestätigt werden. Noch kein stabiles veröffentlichtes Release.

## Was unterscheidet Meld Connect vom Original?

| Funktion | Original Meld | Meld Connect |
| --- | --- | --- |
| Musikauswahl, Bibliothek, bestehende Wiedergabefunktionen | Vorhanden | Übernommen |
| Native Cast-Verfahren (z. B. Chromecast und DLNA) | Vorhanden | Weiterhin vorhanden |
| Music Assistant als Wiedergabeziel | Nicht Bestandteil der ursprünglichen Integration | Neue direkte Verbindung zur Music-Assistant-API |
| In Music Assistant eingerichtete Lautsprecher auswählen | Keine direkte Auswahl über diese Integration | Geräte erscheinen nach einmaliger Einrichtung im Cast-Menü |
| Separate AriaCast-Sender-App | Für den bisherigen externen Streaming-Umweg erforderlich | Für die neue Integration nicht erforderlich |
| App-Installation | Original-App | Separate Android-App `com.meld.connect`, parallel installierbar |
| In-App-Updates | Upstream-Releases | Eigener signierter Update-Kanal in diesem Repository |

Music Assistant verwaltet die Ausgabegeräte, nicht die Musikauswahl in Meld Connect. Home Assistant ist **nicht** erforderlich. Für Echo-Lautsprecher muss die Alexa-Integration in Music Assistant bereits funktionsfähig eingerichtet sein.

## Einrichtung (Android)

### 1. Voraussetzungen

- Music Assistant 2.11.x, mit den gewünschten, aktivierten Wiedergabegeräten.
- Android-Gerät und Music-Assistant-Server im selben erreichbaren lokalen Netzwerk.
- Ein HTTPS-Zugang zur Music-Assistant-Weboberfläche mit einem gültigen, vom Android-Gerät als vertrauenswürdig akzeptierten Zertifikat. HTTP und selbstsignierte, nicht vertrauenswürdige Zertifikate werden für die API-Verbindung nicht akzeptiert.
- Die signierte App `Meld-Connect.apk` aus den [Releases](https://github.com/renfie/Meld/releases). Ein unveröffentlichter Entwurf dient nur zur internen Prüfung; Debug-APK und signierte APK sind unterschiedliche Apps.

### 2. HTTPS-Zugang vorbereiten (einmalig)

Wenn die Music-Assistant-Weboberfläche bereits über eine vertrauenswürdige HTTPS-Adresse erreichbar ist, kann diese verwendet werden.

Andernfalls einen Reverse Proxy einrichten, beispielsweise Nginx Proxy Manager. Beispielwerte (an das eigene Netzwerk anpassen):

| Proxy-Einstellung | Beispiel |
| --- | --- |
| Hostname | music-assistant.example.net |
| Forward Scheme | http |
| Forward Host | 192.168.1.10 (Music-Assistant-Server) |
| Forward Port | 8095 (Weboberfläche und API) |
| WebSocket Support | Aktiviert |
| TLS | Gültiges Zertifikat für den Hostnamen |
| Zugriff | Auf das eigene vertrauenswürdige Netz beschränken |

Der Hostname muss vom Smartphone auf den Proxy auflösbar sein. Bei rein internem Zugriff sind lokale DNS-Auflösung und ein gültiges Zertifikat (z. B. per DNS-Challenge) sinnvoll. Keine zusätzliche HTTP-Basic-Authentifizierung für den API-Zugriff einrichten, da dieser einen Bearer-Token verwendet. Der Audio-Streaming-Port 8097 ist **nicht** die API-Adresse und wird nicht als Server-URL in Meld Connect eingetragen. Bestehende Streaming- und Alexa-Proxy-Hosts bleiben unverändert.

### 3. Zugriffstoken in Music Assistant erstellen (einmalig)

1. Die Music-Assistant-Weboberfläche öffnen und anmelden.
2. **Einstellungen → Profil → Sicherheit** öffnen.
3. Einen langlebigen Zugriffstoken für Meld Connect erstellen.
4. Den Token kopieren. Nicht teilen, nicht in Screenshots oder GitHub einfügen. Der Token wird über den vorhandenen geschützten Android-Einstellungsspeicher gespeichert.

Siehe [Music Assistant API](https://www.music-assistant.io/api/).

### 4. Meld Connect verbinden (einmalig)

Ab Version **0.1.1** stehen zwei Wege zur Verfügung:

- **Profil-/Kontomenü → Integrationen → Music Assistant → Music Assistant einrichten** (auch vor Start eines Titels erreichbar).
- Alternativ im geöffneten Player auf das Cast-Symbol und dann auf **Music Assistant einrichten** tippen.

In Version 0.1.0 war die Einrichtung lediglich im erweiterten Geräte-Dialog des Players vorgesehen; der separate Integrationsmenü-Eintrag fehlt dort.

| Feld in der App | Beispiel / Bedeutung |
| --- | --- |
| Music-Assistant-HTTPS-Adresse | `https://music-assistant.example.net` – nur der HTTPS-Ursprung: ohne `/api`, zusätzliche Pfade oder Query-Parameter |
| Server-LAN-IP (optional) | `192.168.1.10` – interne IP des Music-Assistant-Servers, empfohlen bei Nutzung eines Reverse Proxys |
| Zugriffstoken | Der in Schritt 3 erzeugte Token |

**Verbinden** antippen. Die App prüft die Verbindung, bevor sie die Einstellungen übernimmt. Über **Music Assistant verwalten** lässt sich die Konfiguration ändern oder entfernen; den Token bei Bedarf zusätzlich in Music Assistant widerrufen.

### 5. Musik auf einem Gerät abspielen

1. Einen Titel in Meld Connect starten.
2. Das Cast-Symbol im Player antippen (gegebenenfalls lokale Netzwerkberechtigung erteilen; Casting muss in den Wiedergabeeinstellungen aktiviert sein).
3. Den gewünschten Lautsprecher/Fernseher mit der Kennzeichnung **Music Assistant** auswählen. Ein Fernseher kann zweimal erscheinen: als natives Cast-Gerät und als Music-Assistant-Gerät.
4. Titelwechsel, Pause/Fortsetzen und Lautstärke prüfen.

Die ursprünglichen Chromecast-/DLNA-Geräte sind weiterhin sichtbar, auch wenn Music Assistant noch nicht eingerichtet wurde. Eine separate AriaCast-App muss für diesen Weg nicht gestartet oder verbunden werden.

### 6. Fehlerbehebung

| Symptom | Was prüfen? |
| --- | --- |
| Nur direkt erkannte Fernseher sichtbar | In Version 0.1.1 über Profil → Integrationen → Music Assistant die Verbindung einrichten. |
| Verbindungsfehler | HTTPS-Adresse im Smartphone-Browser öffnen; gültiges Zertifikat, Erreichbarkeit, API-Port 8095, Token und Proxy-Zugriff prüfen. |
| Keine Music-Assistant-Geräte | In Music Assistant die Geräte aktivieren und deren Verfügbarkeit prüfen; Cast-Menü erneut öffnen. |
| Wiedergabe startet nicht | Lokale Netzwerkberechtigung, Erreichbarkeit des Smartphones durch den MA-Server und Funktion des ausgewählten MA-Geräts prüfen. Bei Echo auch den Alexa-Provider/Skill prüfen. |

### Technische Grenzen

Der aktuelle Ansatz nutzt einen temporären HTTP-Audio-Proxy von Meld auf dem Smartphone und steuert Music Assistant über seine authentifizierte REST-API. Das Smartphone muss daher erreichbar bleiben. Music Assistant übernimmt nicht eigenständig den Musikkatalog von Meld; dies ist keine vollständig serverseitig autonome Reproduktion von Spotify Connect. Der Smartphone-Audio-Proxy darf nicht öffentlich erreichbar gemacht werden.

Vor der stabilen Veröffentlichung sind insbesondere Echo- und Chromecast-Wiedergabe, Titelwechsel, Sperrbildschirm, Pause/Fortsetzen, Lautstärke und Gerätewechsel auf echten Geräten zu prüfen.

## English quick start

Meld Connect adds Music Assistant device selection to the Android fork of Meld; existing native casting stays available. Configure a trusted HTTPS origin for the Music Assistant web API (port 8095 behind a local reverse proxy), create a long-lived token in Music Assistant under Settings → Profile → Security, then open the app's account menu → Integrations → Music Assistant → Set up Music Assistant, or use the setup button in the player's cast dialog. Enter the origin, the optional private server LAN IP, and the token. Select a Music Assistant-labelled device in the cast picker. This is a release candidate, not a fully server-side Spotify Connect replacement. No separate AriaCast sender app or Home Assistant is required.

## Automatische APK-Erstellung und Releases / Build & release workflow

Bei einer neuen Versionsnummer genügt der Push auf `meld-connect`. Nach erfolgreichem Preview-Build samt Update-Test wird automatisch eine signierte APK als neuer **unveröffentlichter Release-Entwurf** erstellt. Existiert für diese oder eine neuere Version bereits ein Entwurf oder Release, wird die Signierung übersprungen. Die Freigabe über **Publish release** bleibt manuell. Ein erneuter Versuch der Signierung ist bei Bedarf über Actions möglich.

GitHub Actions workflow **Meld Connect Android Preview** builds and uploads a debug APK on the `meld-connect` branch, then runs the updater selection tests. **Meld Connect Signed Android Release** starts automatically after a successful Preview run on the trusted `meld-connect` branch. It checks the exact tested commit and only continues for a version newer than all existing Meld Connect drafts and releases; a documentation or code change at the same version does not create another APK. It builds an unsigned release APK in a secret-free job, then signs it in a separate job with the repository's dedicated signing secrets, verifies the exact certificate using Android's APK verification library, and creates an unpublished draft release. If signing fails, only the failed signing job needs to be retried while the intermediate artifact still exists. A failed preview does not trigger signing. Publish the draft manually only after real-device verification. No workflow publishes a release automatically.

The updater checks releases in `renfie/Meld`, accepts only published `meld-connect-vMAJOR.MINOR.PATCH` tags and the `Meld-Connect.apk` asset. The existing digest and package-signature checks remain enabled. The installed release always uses the same signing key; `versionCode` must increase for every Android release.

Signing setup: maintain an offline backup of the PKCS#12 keystore (alias `meld-connect`). Add the repository Actions secrets `MELD_CONNECT_KEYSTORE_B64` (base64 keystore) and `MELD_CONNECT_SIGNING_PASSWORD` (same store/key password). Never commit the keystore or password. For each version bump, update `appVersion`, `versionCode`, README and changelog; push to `meld-connect` and let the Preview and signing workflows run automatically. Manual dispatch remains available for a successfully tested current branch revision that has not yet been released.

## Development and updates

- `main`: keep as an upstream reference.
- `meld-connect`: project changes and eventual releases.
- Merge reviewed upstream changes into the development branch, resolve conflicts and run tests before releasing. Do not reset the development branch to upstream.
- Update this README and [CHANGELOG.md](CHANGELOG.md) for every Meld Connect release.

## Credits and license

Meld Connect is a modified GPL-3.0 fork (initial changes dated 2026-12-20). Original authors and contributors retain their copyright. See [LICENSE](LICENSE), [the original README](README.upstream.md), and Git history. Source and build instructions accompany the APK. Not affiliated with or endorsed by the original Meld, Music Assistant, or Metrolist projects. Third-party components retain their applicable notices and licenses. Access to third-party music services remains subject to their own terms and rights.
