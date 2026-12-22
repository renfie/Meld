# Meld Connect – Deutsche Dokumentation

[English documentation](README.md) · [Releases](https://github.com/renfie/Meld/releases) · [Changelog](CHANGELOG.md)

**Meld Connect** ist ein eigenständiger Android-Fork von [Meld](https://github.com/FrancescoGrazioso/Meld) (Basis: Meld 1.0.3 / Metrolist). Das Ziel ist eine Spotify-Connect-ähnliche Geräteauswahl für die Musik aus Meld: Titel in der App auswählen und direkt auf den in Music Assistant eingerichteten Geräten wiedergeben.

**Aktueller Entwicklungsstand: 0.1.1 – signierte, mit Echo und Chromecast getestete Version.** Im Praxistest wurden die direkte Echo- und Chromecast-Wiedergabe über Music Assistant aus dem Cast-Menü, Titelwechsel, Pause/Fortsetzen, Lautstärkeregelung, Wiedergabe bei ausgeschaltetem Bildschirm und der Wechsel zwischen zwei Wiedergabegeräten bestätigt. Gruppenwiedergabe und praktische In-App-Updates sind noch nicht geprüft. Den Veröffentlichungsstatus findest du unter [Releases](https://github.com/renfie/Meld/releases).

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

#### Wozu dient die optionale LAN-IP?

Die HTTPS-Adresse dient dem authentifizierten API-Zugriff und der Geräteabfrage. Die LAN-IP erfüllt einen anderen Zweck: Das Smartphone wählt anhand der Adresse des Music-Assistant-Servers die lokale Netzwerkschnittstelle für seinen temporären Audio-Proxy, damit der Server die Musik vom Smartphone abrufen kann.

Bei einem Reverse Proxy kann der HTTPS-Hostname auf den Proxy oder eine öffentliche Adresse statt direkt auf den MA-Server verweisen. Die interne Server-IP hilft dann, die richtige lokale Route auszuwählen. Einzutragen ist die IP des Music-Assistant-Servers, **nicht** die IP des Echo, Chromecast oder Reverse Proxys. Ist die Namensauflösung bereits passend und funktioniert die Wiedergabe, kann das Feld leer bleiben. Die HTTPS-API-Adresse und die Zertifikatsprüfung werden dadurch nicht verändert.

### 5. Musik auf einem Gerät abspielen

1. Einen Titel in Meld Connect starten.
2. Das Cast-Symbol im Player antippen (gegebenenfalls lokale Netzwerkberechtigung erteilen; Casting muss in den Wiedergabeeinstellungen aktiviert sein).
3. Den gewünschten Lautsprecher/Fernseher mit der Kennzeichnung **Music Assistant** auswählen. Ein Fernseher kann zweimal erscheinen: als natives Cast-Gerät und als Music-Assistant-Gerät.
4. Titelwechsel, Pause/Fortsetzen und Lautstärke prüfen.

Die ursprünglichen Chromecast-/DLNA-Geräte sind weiterhin sichtbar, auch wenn Music Assistant noch nicht eingerichtet wurde. Eine separate AriaCast-App muss für diesen Weg nicht gestartet oder verbunden werden.

### 6. Neue Geräte und Gruppen

Meld Connect benötigt keine separate Einrichtung jedes Music-Assistant-Geräts. Während das Cast-Menü geöffnet ist, fragt die App die Liste verfügbarer MA-Wiedergabegeräte ungefähr alle zehn Sekunden (zuzüglich Antwortzeit) ab.

- Erkennt der eingerichtete Anbieter in Music Assistant ein neues kompatibles Gerät automatisch, erscheint es nach Aktivierung und Verfügbarkeit auch in Meld Connect.
- Ist der zuständige Wiedergabegeräte-Anbieter noch nicht eingerichtet, diesen zunächst in Music Assistant konfigurieren. Nicht verfügbare oder deaktivierte Geräte werden nicht angezeigt.
- Die native Chromecast-/DLNA-Erkennung bleibt unabhängig davon verfügbar.
- Eine von MA als verfügbares und wiedergabefähiges Gerät bereitgestellte Gruppe sollte ebenfalls als eigenständiges Ziel erscheinen. Die Gruppenverwaltung bleibt in Music Assistant.

Der [Alexa-Provider](https://www.music-assistant.io/player-support/alexa/) unterstützt derzeit keine echte synchrone Alexa-Multiroom-Wiedergabe. Bestehende Echo-Gruppen erscheinen daher nicht zwangsläufig. [Universal Groups](https://www.music-assistant.io/faq/groups/) können unterschiedliche, nicht synchronisierbare Geräte gruppieren; mit Echos ist die zuverlässige Wiedergabe noch nicht praktisch geprüft.

### 7. Fehlerbehebung

| Symptom | Was prüfen? |
| --- | --- |
| Nur direkt erkannte Fernseher sichtbar | In Version 0.1.1 über Profil → Integrationen → Music Assistant die Verbindung einrichten. |
| Verbindungsfehler | HTTPS-Adresse im Smartphone-Browser öffnen; gültiges Zertifikat, Erreichbarkeit, API-Port 8095, Token und Proxy-Zugriff prüfen. |
| Keine Music-Assistant-Geräte | In Music Assistant die Geräte aktivieren und deren Verfügbarkeit prüfen; Cast-Menü erneut öffnen. |
| Neues Gerät fehlt | Erst in Music Assistant prüfen, ob das Gerät verfügbar ist. Nächste Aktualisierung abwarten oder Cast-Menü erneut öffnen. |
| Wiedergabe startet nicht | Optionale Server-LAN-IP, lokale Netzwerkberechtigung, Erreichbarkeit des Smartphones durch den MA-Server und Funktion des ausgewählten MA-Geräts prüfen. Bei Echo auch den Alexa-Provider/Skill prüfen. |

### Technische Grenzen

Der aktuelle Ansatz nutzt einen temporären HTTP-Audio-Proxy von Meld auf dem Smartphone und steuert Music Assistant über seine authentifizierte REST-API. Das Smartphone muss daher erreichbar bleiben. Music Assistant übernimmt nicht eigenständig den Musikkatalog von Meld; dies ist keine vollständig serverseitig autonome Reproduktion von Spotify Connect. Der Smartphone-Audio-Proxy darf nicht öffentlich erreichbar gemacht werden.

Bestätigt im Praxistest mit Version 0.1.1: direkte Echo- und Chromecast-Wiedergabe über Music Assistant aus dem Cast-Menü, Titelwechsel, Pause/Fortsetzen, Lautstärke, Wiedergabe bei ausgeschaltetem Bildschirm und Wechsel zwischen zwei Wiedergabegeräten. Offen: Gruppenwiedergabe. Der signierte APK-Build, die Zertifikatsprüfung und die automatisierten Update-Kanal-Tests waren erfolgreich; der praktische In-App-Update-Test steht noch aus.

## Automatische APK-Erstellung und Releases

Der GitHub-Actions-Workflow **Meld Connect Android Preview** baut die Debug-APK auf dem Branch `meld-connect` und führt die Update-Kanal-Tests aus.

Nach einem erfolgreichen Preview-Build startet **Meld Connect Signed Android Release** automatisch für den vertrauenswürdigen Entwicklungsbranch. Der exakte getestete Commit wird verwendet. Existiert für die Versionsnummer oder eine neuere Version bereits ein Entwurf oder Release, wird die aufwendige Release-Kompilierung und Signierung übersprungen.

Bei einer neuen Version wird die unsignierte Release-APK ohne Signatur-Secrets erstellt. Ein separater Job signiert sie mit dem eigenen Schlüssel, überprüft das exakte Zertifikat mit der Android-APK-Prüfbibliothek, erzeugt die SHA256-Prüfsumme und legt einen **unveröffentlichten Release-Entwurf** an. Bei einem Fehler in der Signierung kann der Job wiederholt werden, solange das Zwischenartefakt verfügbar ist. Ein fehlgeschlagener Preview-Build startet keinen Signaturjob. Die öffentliche Freigabe über **Publish release** erfolgt erst nach dem praktischen Funktionstest manuell.

Der integrierte Android-Updater akzeptiert nur veröffentlichte Releases in `renfie/Meld` mit Tags im Format `meld-connect-vMAJOR.MINOR.PATCH` und der Datei `Meld-Connect.apk`. Die bestehenden Prüfsummen- und Paketsignaturprüfungen bleiben aktiv. Der Signaturschlüssel bleibt identisch; der Android-`versionCode` muss bei jeder APK-Version steigen.

### Signierung und Versionierung

- Den eigenen PKCS#12-Keystore (Alias `meld-connect`) zusätzlich offline sichern.
- GitHub Actions Secrets: `MELD_CONNECT_KEYSTORE_B64` (Base64-Keystore) und `MELD_CONNECT_SIGNING_PASSWORD` (Passwort für Store/Key). Niemals Schlüssel oder Passwort committen.
- Bei einer neuen Version `appVersion`, `versionCode`, beide READMEs und [CHANGELOG.md](CHANGELOG.md) aktualisieren und auf `meld-connect` pushen. Preview und Signierung laufen automatisch.
- Der signierte Workflow kann weiterhin manuell für einen erfolgreich getesteten aktuellen Branch-Commit ohne vorhandenes Release gestartet werden.

## Weiterentwicklung und Upstream-Abgleich

Die übernommenen Workflows **Warm minimal FFmpeg cache** und **Spotify GQL hash check** laufen auf `meld-connect` nur noch bei manuellem Start. Der Desktop-Cache ist für den Android-Build nicht erforderlich, und die App bezieht die Spotify-Hash-Datei bei Bedarf weiterhin vom Originalprojekt. Die ursprünglichen CI-, Tester- und Release-Workflows bleiben erhalten; sie reagieren nicht auf gewöhnliche Pushes auf `meld-connect` (sie nutzen die Upstream-Branch-/Tag-Auslöser). Bei Upstream-Übernahmen die manuellen Auslöser des Forks beibehalten. Preview und signierter Meld-Connect-Release bleiben unverändert.

- `main`: Referenz zum Originalprojekt.
- `meld-connect`: eigener Entwicklungs- und Release-Branch (Standardbranch des Forks).
- Neue Upstream-Commits zunächst prüfen. Sinnvolle Änderungen aus Upstream in den eigenen Entwicklungsbranch mergen, Konflikte lösen und testen. Den Entwicklungsbranch nicht auf das Original zurücksetzen oder per Force-Sync überschreiben.
- GitHubs Ahead-/Behind-Anzeige ist bei einem Fork normal. Reine Metadatenänderungen können warten; funktionale Upstream-Änderungen werden gezielt geprüft.
- Paket-ID, Signaturschlüssel, Update-Kanal, README und Changelog bei der Weiterentwicklung erhalten.

## Lizenz und Credits

Meld Connect ist ein modifizierter GPL-3.0-Fork (erste Änderungen vom 20.12.2026). Die ursprünglichen Autoren und Mitwirkenden behalten ihre Urheberrechte. Siehe [LICENSE](LICENSE), [Original-README](README.upstream.md) und Git-Historie. Quellcode und Build-Anleitung begleiten die APK. Das Projekt steht nicht in offizieller Verbindung zu Meld, Music Assistant oder Metrolist. Für Drittkomponenten gelten deren jeweilige Lizenzhinweise und für Musikdienste deren Nutzungsbedingungen.
