# Authentifizierung zwischen WeNoM-Client und WeNoM-Server

## Schritt 1: Anmeldung über den Login-Endpunkt (BasicAuth mit Benutzername und Kennwort)
``` mermaid
sequenceDiagram
	participant User as Benutzer (WeNoM-Client)
	participant Server as WeNoM-PHP-Server
	participant DB as SQLite-Datenbank

	Note over User, DB: Anmeldung über Endpunkt login mit EMail-Adresse und Kennwort (erster Faktor)
	User->>Server: Login (EMail-Adresse, Passwort)
	Server->>DB: Hole die Lehrer-Daten zur EMail-Adresse
	Server->>DB: Prüfe Sperrung aufgrund von Fehlversuchen
	DB-->>Server: der Passwort-Hash
	Server->Server: Prüfe das Passwort gegen den Hash, ggf. mit ungültigem Hash wegen pot. Timing-Angriffen
	alt Passwort falsch
		break
			Server->>DB: Aktualisiere Fehlversuche für IP und Lehrer-ID
			Server-->>User: HTTP 401 - Unauthorized
		end
	else Passwort korrekt
		Server->>DB: Entferne Fehlversuche für IP und Lehrer-ID
		Server->>DB: Erhöhe die Lehrer-Token-Version (invalidiert alte Verbindungen)
		alt Erstanmeldung
			break
				Server->>Server: Erstelle JWT-Token für Kennwort-Änderung (Header.Payload.Signature) mit neuen generiertem Kennwort
				Server-->>User: HTTP 202 Accepted (mit ChangePasswort-JWT-Token)
				Note right of User: Benutzer muss sein Kennwort anpassen
			end
		else 2FA deaktiviert
			break
				Server-->>Server: Erstelle JWT-Token für Client-Zugriff (Header.Payload.Signature)
				Server-->>User: HTTP 200 - OK (mit Client-JWT-Token)
				Note right of User: Benutzer ist eingeloggt
			end
		else 2FA mit TOTP aktiv
			Server-->>Server: Erstelle JWT-Token für TOTP-Anmeldung (Header.Payload.Signature)
			Server-->>User: HTTP 202 - Accepted (mit TOTP-JWT-Token) <br> bei Erstanmeldung mit TOTP-Shared-Secret
			Note right of User: Benutzer muss seinen zweiten Faktor (TOTP) eingeben
		end
	end
```

## Schritt 2: Kennwort-Änderung bei Erst-Login als Fortführung des Logins

``` mermaid
sequenceDiagram
	participant User as Benutzer (WeNoM-Client)
	participant Server as WeNoM-PHP-Server
	participant DB as SQLite-Datenbank

	Note over User, DB: Kennwort-Änderung bei Erst-Login über den Endpunkt change_password
	User->>Server: Change Password (ChangePassword-JWT-Token)

	rect rgb(245,245,255)
		Note over User, DB: Validierung der ChangePassword-Session

		Server->>Server: Prüfe JWT-Token auf Gültigkeit (mit ChangePassword-Session-Key)
		break Token ungültig
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>DB: Hole Lehrer-Daten anhand der Lehrer-ID
		DB-->>Server: die Lehrer-Daten

		Server->>Server: Prüfe, anhand der Lehrer-Daten, ob es sich noch um eine Erstanmeldung handelt
		break Keine Erstanmeldung
			Server-->>User: HTTP 403 Forbidden, ggf. Replay-Attacke
		end

		Server->>Server: Prüfe Hardened Cookie, falls konfiguriert
		break Cookie-Prüfung fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe IP-Adresse bei IP-Pinning, falls konfiguriert
		break IP-Adresse fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Erhöhe die Lehrer-Token-Version
		break Lehrer-Token-Version fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
	end

	rect rgb(245,245,255)
		Note over User, DB: Kennwort-Änderung

		Server->>Server: Entnehme das neue signierte Kennwort aus dem Request-Body -> ggf 400
		break Kennwort nicht im Request-Body enthalten
			Server-->>User: HTTP 404 Not Found
		end
		break Kennwort im Request-Body nicht enthalten oder nicht korrekt
			Server-->>User: HTTP 400 BadRequest
		end
		Server->>DB: Setze Kennwort für die Lehrer-ID aus dem JWT-Token

		alt 2FA deaktiviert
			Server-->>Server: Erstelle JWT-Token für Client-Zugriff (Header.Payload.Signature)
			Server-->>User: HTTP 200 - OK (mit Client-JWT-Token)
			Note right of User: Benutzer ist eingeloggt
		else 2FA mit TOTP aktiv
			Server-->>Server: Erstelle JWT-Token für TOTP-Anmeldung (Header.Payload.Signature)
			Server-->>User: HTTP 202 - Accepted (mit TOTP-JWT-Token) <br> bei Erstanmeldung mit TOTP-Shared-Secret
			Note right of User: Benutzer muss seinen zweiten Faktor (TOTP) eingeben
		end
	end
```

## Schritt 3: Eingabe des zweiten Faktors als Fortführung und Abschluss des Logins

``` mermaid
sequenceDiagram
    participant User as Benutzer (WeNoM-Client)
    participant TOTP as Authenticator App
    participant Server as WeNoM-PHP-Server
    participant DB as SQLite-Datenbank

    Note over User, DB: Zweiten Faktor (TOTP) über Endpunkt totp prüfen
    User->>TOTP: Authenticator-App öffnen und 6-stelligen Code ablesen
    TOTP-->>User: Zeigt Code (z.B. 123456)
    User->>Server: TOTP (TOTP-JWT-Token, Code)

	rect rgb(245,245,255)
		Note over User, DB: Validierung der TOTP-Session

		Server->>Server: Prüfe JWT-Token auf Gültigkeit (mit TOTP-Session-Key)
		break Token ungültig
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>DB: Hole Lehrer-Daten anhand der Lehrer-ID
		DB-->>Server: die Lehrer-Daten
		break Lehrer-Daten nicht gefunden
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>DB: Prüfe Sperrung aufgrund von Fehlversuchen für Lehrer-ID und IP-Adresse
		break Zu viele Fehlversuche / IP-Sperre aktiv
			Server-->>User: HTTP 429 Too Many Request
		end

		Server->>Server: Prüfe Hardened Cookie, falls konfiguriert
		break Cookie-Prüfung fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe IP-Adresse bei IP-Pinning, falls konfiguriert
		break IP-Adresse fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Erhöhe die Lehrer-Token-Version 
		break Lehrer-Token-Version fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
	end

	rect rgb(245,245,255)
		Note over User, DB: TOTP-Code-Prüfung und Abschließen des Logins

		Server->>Server: Lese TOTP-Code aus dem Request-Body
		Server->>Server: Prüfe, ob der TOTP-Code vorhanden ist und aus 6 Ziffern besteht
		break TOTP-Code fehlt oder besteht nicht auf 6 Ziffern
			Server-->>User: HTTP 400 Bad Request
		end

		Server->>Server: Prüfe, ob der TOTP-Code im aktuellen Zeitfenster gültig ist
		alt Code ungültig
			Server->>DB: Speichere Fehlversuch für die IP-Adresse und die Lehrer-ID
			Server-->>User: HTTP 403 Forbidden
			Note right of User: Zugriff verweigert
		else
			Server->>DB: Entferne Fehlversuche für IP und Lehrer-ID
			alt Wenn es sich um eine Erstanmeldung handelt
				Server->>DB: Entferne beim Lehrer das Flag für die Erstanmeldung
			end

			Server->>Server: Erstelle JWT-Token für den Client-Zugriff (Header.Payload.Signature)
			Server-->>User: HTTP 200 OK (mit Client-JWT-Token)
			Note right of User: Benutzer ist eingeloggt
		end
	end
```

## Sonstige API Aufrufe

``` mermaid
sequenceDiagram
    participant User as Benutzer (WeNoM-Client)
    participant Server as WeNoM-PHP-Server
    participant DB as SQLite-Datenbank

    Note over User, DB: Sonstige API-Aufrufe
    User->>Server: Sonstige Anfrage an API-Endpunkt mit Client-JWT-Token

	rect rgb(245,245,255)
		Note over User, DB: Validierung der Client-Session

		Server->>Server: Prüfe JWT-Token auf Gültigkeit (mit Client-Session-Key)
		break Token ungültig
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>DB: Hole Lehrer-Daten anhand der Lehrer-ID
		DB-->>Server: die Lehrer-Daten
		break Lehrer-Daten nicht gefunden
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>DB: Prüfe Sperrung aufgrund von Fehlversuchen für Lehrer-ID und IP-Adresse
		break Zu viele Fehlversuche / IP-Sperre aktiv
			Server-->>User: HTTP 429 Too Many Request
		end

		Server->>Server: Prüfe Hardened Cookie, falls konfiguriert
		break Cookie-Prüfung fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe IP-Adresse bei IP-Pinning, falls konfiguriert
		break IP-Adresse fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe die Lehrer-Token-Version
		break Lehrer-Token-Version stimmt nicht überein
			Server-->>User: HTTP 401 Unauthorized
		end
	end

	rect rgb(245,245,255)
		Note over User, DB: Bearbeitung der Anfrage
		Server->>Server: Bearbeitung der Anfrage
		Server-->>User: ??? ggf. Ergebnis der Anfrage
	end
```

## Token Refresh

``` mermaid
sequenceDiagram
    participant User as Benutzer (WeNoM-Client)
    participant Server as WeNoM-PHP-Server
    participant DB as SQLite-Datenbank

    Note over User, DB: Token Refresh kurz vor Ablauf der Gültigkeit über Endpunkt refresh_token
    User->>Server: Aufruf von refresh_token mit Client-JWT-Token

	rect rgb(245,245,255)
		Note over User, DB: Validierung der Client-Session

		Server->>Server: Prüfe JWT-Token auf Gültigkeit (mit Client-Session-Key)
		break Token ungültig
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>DB: Hole Lehrer-Daten anhand der Lehrer-ID
		DB-->>Server: die Lehrer-Daten
		break Lehrer-Daten nicht gefunden
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>DB: Prüfe Sperrung aufgrund von Fehlversuchen für Lehrer-ID und IP-Adresse
		break Zu viele Fehlversuche / IP-Sperre aktiv
			Server-->>User: HTTP 429 Too Many Request
		end

		Server->>Server: Prüfe Hardened Cookie, falls konfiguriert
		break Cookie-Prüfung fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe IP-Adresse bei IP-Pinning, falls konfiguriert
		break IP-Adresse fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>Server: Prüfung, ob der Aufruf in dem definierten Zeitintervall kurz vor Ablauf des Tokens liegt
		break Der Aufruf liegt nicht im definierten Zeitinterval
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>Server: Erhöhe die Lehrer-Token-Version
		break Lehrer-Token-Version fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
	end

	rect rgb(245,245,255)
		Note over User, DB: Bearbeitung der Anfrage
		Server->>Server: Erstelle neues JWT-Token für den Client-Zugriff (Header.Payload.Signature)
		Server-->>User: HTTP 200 OK (mit Client-JWT-Token)
		Note right of User: Client-Session wurde verlängert
	end
```


## Logout

``` mermaid
sequenceDiagram
    participant User as Benutzer (WeNoM-Client)
    participant Server as WeNoM-PHP-Server
    participant DB as SQLite-Datenbank

    Note over User, DB: Logout
    User->>Server: Aufruf von logout mit Client-JWT-Token

	rect rgb(245,245,255)
		Note over User, DB: Validierung der Client-Session

		Server->>Server: Prüfe JWT-Token auf Gültigkeit (mit Client-Session-Key)
		break Token ungültig
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>DB: Hole Lehrer-Daten anhand der Lehrer-ID
		DB-->>Server: die Lehrer-Daten
		break Lehrer-Daten nicht gefunden
			Server-->>User: HTTP 401 Unauthorized
		end

		Server->>DB: Prüfe Sperrung aufgrund von Fehlversuchen für Lehrer-ID und IP-Adresse
		break Zu viele Fehlversuche / IP-Sperre aktiv
			Server-->>User: HTTP 429 Too Many Request
		end

		Server->>Server: Prüfe Hardened Cookie, falls konfiguriert
		break Cookie-Prüfung fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Prüfe IP-Adresse bei IP-Pinning, falls konfiguriert
		break IP-Adresse fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
		Server->>Server: Erhöhe die Lehrer-Token-Version
		break Lehrer-Token-Version fehlerhaft
			Server-->>User: HTTP 401 Unauthorized
		end
	end

	rect rgb(245,245,255)
		Note over User, DB: Logout des angemeldeten Benutzers
		Server->>Server: Hinweis: Der eigentliche Logout wurde durch Erhöhen der Lehrer-Token-Version bereits vorgenommen
		alt Falls Hardened Cookie konfiguriert sind
			Server->>Server: Setze die Ablaufzeit in die Vergangenheit
		end
		Server-->>User: HTTP 204
		Note right of User: Client-Session wurde beendet
	end
```

## Anmeldung über OpenID Connect (SSO, optional)

Statt mit Benutzername und Kennwort können sich Lehrkräfte über einen Identity Provider der Schule anmelden, z.B. ZITADEL, Keycloak, Microsoft Entra ID oder IServ. Verwendet wird der Authorization Code Flow mit PKCE. Die Lehrkraft wird über die SchILD-ID zugeordnet, sofern der Identity Provider sie als Claim liefert, sonst über die dienstliche E-Mail-Adresse aus SchILD (siehe [Zuordnung der Lehrkraft](#zuordnung-der-lehrkraft)). Kennwort, Initialkennwort und TOTP von WeNoM entfallen bei dieser Anmeldung. Einen zweiten Faktor verlangt dann der Identity Provider.

Ist die Datei `oidc.json` nicht vorhanden, so ist die Funktion abgeschaltet und es ändert sich nichts.

``` mermaid
sequenceDiagram
	participant User as Benutzer (WeNoM-Client im Browser)
	participant Server as WeNoM-PHP-Server
	participant IdP as Identity Provider
	participant DB as SQLite-Datenbank

	User->>Server: GET /api/oidc_config
	Server-->>User: enabled, buttonLabel, passwordLogin
	User->>Server: Navigation zu /api/oidc_start
	Server->>Server: Erzeuge state, nonce und PKCE-Verifier
	Server-->>User: HTTP 302 zum IdP, Cookie WeNoM-OIDC-State (signiert, HttpOnly, 10 min, Pfad /api/oidc_callback)
	User->>IdP: Anmeldung (ggf. mit zweitem Faktor)
	IdP-->>User: HTTP 302 zu /api/oidc_callback?code=…&state=…
	User->>Server: GET /api/oidc_callback mit Cookie WeNoM-OIDC-State
	Server->>Server: Prüfe Cookie und state
	Server->>IdP: Token-Endpunkt: code + code_verifier (+ Client-Secret)
	IdP-->>Server: ID-Token (+ Access-Token)
	Server->>Server: Prüfe Signatur (RS256/ES256 über JWKS), iss, aud, exp, iat, nonce
	opt E-Mail- oder SchILD-ID-Claim fehlt im ID-Token
		Server->>IdP: Userinfo-Endpunkt
	end
	Server->>DB: Lehrkraft zur SchILD-ID, sonst zur dienstlichen E-Mail-Adresse (genau eine)
	alt Fehler
		Server-->>User: HTTP 302 zu /?sso_error=<code>
	else Erfolg
		Server->>DB: Erhöhe die Lehrer-Token-Version (beendet andere Sitzungen)
		Server-->>User: HTTP 302 zu /?sso=ok, Cookie WeNoM-OIDC-Login (einmaliges JWT, 1 min, Pfad /api/login_oidc)
		User->>Server: POST /api/login_oidc mit Cookie
		Server->>DB: Prüfe und erhöhe die Token-Version (Token ist danach verbraucht)
		Server-->>User: HTTP 200 mit Client-JWT, Cookie wird gelöscht
		Note right of User: Benutzer ist eingeloggt, weiter wie nach Schritt 1 bis 3
	end
```

Fehlercodes in `sso_error`: `state` (Cookie fehlt, abgelaufen oder state falsch), `denied` (Anmeldung beim IdP abgebrochen), `idp` (sonstiger Fehler des IdP), `token` (Token-Austausch oder Prüfung des ID-Tokens fehlgeschlagen), `config` (IdP nicht erreichbar oder falsch konfiguriert), `no_email` (kein oder kein bestätigter E-Mail-Claim), `not_allowed` (ein Claim aus `requiredClaims` fehlt oder passt nicht), `unknown_user`, `ambiguous_user`. Die Ursache steht im Fehlerprotokoll von PHP (`error_log`).

### Zuordnung der Lehrkraft

1. Ist `schildIdClaim` eingetragen und liefert der Identity Provider in diesem Claim eine ID, zu der es eine Lehrkraft gibt, so wird diese angemeldet. Die E-Mail-Adresse spielt dann keine Rolle. So lassen sich auch Lehrkräfte ohne oder mit doppelter dienstlicher E-Mail-Adresse anmelden.
2. Fehlt der Claim, ist er ungültig (keine positive Ganzzahl) oder gibt es keine Lehrkraft mit dieser ID, so wird über die dienstliche E-Mail-Adresse (`emailClaim`) zugeordnet. Die Adresse muss genau einer Lehrkraft gehören. Ein ungültiger oder unbekannter ID-Claim wird protokolliert.

Die SchILD-ID ist die ID der Lehrkraft in der SVWS-Datenbank, so wie sie auch im ENM-Datensatz steht. Der Claim darf nur von der Verwaltung gepflegt werden. Kann ein Benutzer ihn beim Identity Provider selbst ändern, so kann er sich als eine andere Lehrkraft anmelden.

Die Prüfung der Tokens (`OidcClient`) ist von der Zuordnung getrennt: `OidcClient::authenticate` gibt eine `OidcIdentity` mit den geprüften Claims zurück, die SchILD-ID und E-Mail-Adresse ausliest. Nur die Suche der Lehrkraft (`ApiClient::findeOidcLehrer`) ist WeNoM-spezifisch.

### Einrichtung

Beim Identity Provider eine Web-Anwendung anlegen:

- Redirect-URI: `https://<wenom-adresse>/api/oidc_callback`
- Grant: Authorization Code, PKCE (S256)
- Scopes: `openid email profile`

Danach im Datenbank-Ordner von WeNoM (neben `app.sqlite` und `client.sec`) die Datei `oidc.json` anlegen:

``` json
{
	"issuer": "https://login.example.org",
	"clientId": "123456789@wenom",
	"clientSecret": "…",
	"redirectUri": "https://wenom.example.org/api/oidc_callback",
	"schildIdClaim": "schild_id"
}
```

| Eintrag | Pflicht | Bedeutung |
|---|---|---|
| `issuer` | ja | Issuer des Identity Providers. Unter `<issuer>/.well-known/openid-configuration` muss das Discovery-Dokument liegen. |
| `clientId` | ja | Client-ID der Anwendung beim Identity Provider |
| `clientSecret` | nein | Client-Secret (`client_secret_basic`). Ohne Eintrag wird WeNoM als öffentlicher Client nur mit PKCE angemeldet. |
| `redirectUri` | ja | Muss genau der beim Identity Provider eingetragenen Adresse entsprechen und auf `/api/oidc_callback` enden. Daraus wird auch die Rücksprungadresse des Clients bestimmt, nicht aus dem Host-Header. |
| `scopes` | nein | Standard `openid email profile` |
| `emailClaim` | nein | Claim mit der E-Mail-Adresse, Standard `email`. Für Microsoft Entra ID z.B. `preferred_username` oder `upn`. |
| `schildIdClaim` | nein | Claim mit der SchILD-ID der Lehrkraft, z.B. `schild_id`. Erlaubt sind eine Zahl oder ein Text aus Ziffern. Verschachtelte Claims mit Punkt, z.B. `schild.id`. Ohne Eintrag wird nur über die E-Mail-Adresse zugeordnet. |
| `requireEmailVerified` | nein | Standard `true`: Bei `emailClaim` = `email` muss `email_verified` true sein. |
| `buttonLabel` | nein | Beschriftung des Buttons, Standard „Mit dem Schulkonto anmelden“ |
| `prompt` | nein | Wird als Parameter `prompt` an den Identity Provider gegeben: `login`, `select_account` oder `consent`. Mit `login` muss sich die Person jedes Mal beim Identity Provider anmelden, auch wenn dort noch eine Sitzung besteht (geteilte Rechner, siehe unten). |
| `requiredClaims` | nein | Claims, die zusätzlich passen müssen, z.B. `{"urn:zitadel:iam:user:resourceowner:id": "<ID der Organisation>"}`. Wert: ein Text oder eine Liste erlaubter Texte. Ist der Claim eine Liste, muss einer ihrer Einträge passen, ist er ein Objekt (z.B. die Projektrollen bei ZITADEL), einer seiner Schlüssel. Sonst wird die Anmeldung mit `not_allowed` abgelehnt. Die Claims müssen über `scopes` angefordert werden. |
| `passwordLogin` | nein | Standard `true`. Bei `false` sind `login`, `create_pwt` und `reset_password` gesperrt (403) und der Client zeigt nur noch den SSO-Button. |

Hinweise:

- **Wem WeNoM vertraut:** Ohne `schildIdClaim` und `requiredClaims` meldet WeNoM jede Person als Lehrkraft an, für die der Identity Provider eine bestätigte E-Mail-Adresse liefert, die genau einer dienstlichen E-Mail-Adresse entspricht. Der Identity Provider muss also sicherstellen, dass niemand eine fremde Adresse als bestätigt eintragen kann (z.B. eigene Registrierung, Verknüpfung externer Konten nur über bestätigte Adressen, angebundene Microsoft-Tenants festlegen). Wer das nicht sicherstellen kann, schränkt die Anmeldung mit `requiredClaims` ein (Organisation oder Rolle).
- **Geteilte Rechner:** Die Abmeldung in WeNoM beendet nicht die Sitzung beim Identity Provider. Die nächste Person am selben Rechner würde mit **Anmelden** ohne Eingabe wieder als die vorherige Person angemeldet. Dagegen hilft `"prompt": "login"` oder eine kurze Sitzungsdauer beim Identity Provider.
- **Zweiter Faktor:** Bei SSO entfällt TOTP von WeNoM. Den zweiten Faktor muss dann der Identity Provider verlangen.

- `issuer` und alle Endpunkte müssen https verwenden. Nur außerhalb des Server-Modus `stable` ist http erlaubt (für Tests).
- Das Discovery-Dokument und die Schlüssel werden eine Stunde lang in `oidc-cache.json` im Datenbank-Ordner zwischengespeichert. Bei einem unbekannten Schlüssel werden die Schlüssel sofort neu geladen.
- Ist `oidc.json` fehlerhaft, antworten die Anmelde-Endpunkte mit 500 und einer allgemeinen Meldung; die Ursache steht im Fehlerprotokoll.
- Benötigt wird die PHP-Erweiterung `openssl`. Für die Anfragen an den Identity Provider wird `curl` verwendet, ohne `curl` muss `allow_url_fopen` aktiv sein.
- ZITADEL liefert die E-Mail-Adresse nur im ID-Token, wenn in der Anwendung „User Info inside ID Token“ aktiviert ist. Sonst fragt WeNoM den Userinfo-Endpunkt ab. Beides funktioniert.
- ZITADEL gibt Metadaten eines Benutzers nur Base64-kodiert im Claim `urn:zitadel:iam:user:metadata` aus. Für `schildIdClaim` die SchILD-ID daher als Metadatum hinterlegen und über eine Action (Token-Ergänzung für ID-Token und Userinfo) als eigenen Claim, z.B. `schild_id`, im Klartext ausgeben.

### Tests

`svws-webclient/enmserver/oidc-test/test.sh` startet einen Mock-Identity-Provider und den PHP-Teil von WeNoM in `php:8.3-cli` (Docker) und prüft den ganzen Ablauf einschließlich der Fehlerfälle, einmal mit und einmal ohne die curl-Erweiterung.
