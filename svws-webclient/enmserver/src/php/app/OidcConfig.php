<?php

namespace wenom;

/**
 * Diese Klasse enthält die Konfiguration für die Anmeldung über OpenID Connect (SSO).
 *
 * Die Konfiguration wird aus der Datei oidc.json im Datenbank-Ordner gelesen. Fehlt die Datei, so
 * ist die Anmeldung über OpenID Connect deaktiviert und es ändert sich nichts am bisherigen Verhalten.
 *
 * Beispiel:
 * {
 *     "issuer": "https://login.example.org",
 *     "clientId": "123456789@wenom",
 *     "clientSecret": "...",
 *     "redirectUri": "https://wenom.example.org/api/oidc_callback",
 *     "schildIdClaim": "schild_id",
 *     "prompt": "login",
 *     "requiredClaims": { "urn:zitadel:iam:user:resourceowner:id": "123456789" },
 *     "buttonLabel": "Mit dem Schulkonto anmelden",
 *     "passwordLogin": true
 * }
 */
class OidcConfig {

    // Der Dateiname der Konfigurationsdatei im Datenbank-Ordner
    public static string $configfile = "oidc.json";

    // Der Aussteller (Issuer) des Identity Providers, so wie er im Discovery-Dokument steht
    public string $issuer;

    // Die Client-ID von WeNoM beim Identity Provider
    public string $clientId;

    // Das Client-Secret oder null bei einem öffentlichen Client, der nur PKCE verwendet
    public ?string $clientSecret;

    // Die beim Identity Provider registrierte Redirect-URI, z.B. https://wenom.example.org/api/oidc_callback
    public string $redirectUri;

    // Die angeforderten Scopes
    public string $scopes;

    // Der Claim, welcher mit der dienstlichen E-Mail-Adresse der Lehrkraft verglichen wird
    public string $emailClaim;

    // Der Claim mit der SchILD-ID (bei Lehrkräften die ID der Lehrkraft) oder null, wenn nur über die E-Mail-Adresse
    // zugeordnet wird. Passt der Claim zu einem Datensatz, so hat er Vorrang vor der E-Mail-Adresse.
    public ?string $schildIdClaim;

    // Gibt an, ob der Claim email_verified true sein muss (nur bei emailClaim "email")
    public bool $requireEmailVerified;

    // Der Parameter prompt für den Identity Provider oder null, z.B. "login", damit sich an geteilten Rechnern
    // nicht die Sitzung der vorherigen Person beim Identity Provider fortsetzt
    public ?string $prompt;

    // Claims, die zusätzlich passen müssen: Name (mit Punkten für verschachtelte Claims) => erlaubter Wert oder Liste
    // erlaubter Werte. Ist der Claim ein Objekt (z.B. Rollen bei ZITADEL), so muss einer der Werte als Schlüssel vorkommen.
    /** @var array<string, string[]> */
    public array $requiredClaims;

    // Die Beschriftung des Anmelde-Buttons
    public string $buttonLabel;

    // Gibt an, ob die Anmeldung mit Kennwort weiterhin möglich ist
    public bool $passwordLogin;


    /**
     * Erstellt die Konfiguration aus dem übergebenen JSON-Objekt.
     *
     * @param object $json         das JSON-Objekt aus der Konfigurationsdatei
     * @param bool $allowInsecure  gibt an, ob http-Adressen erlaubt sind (nur außerhalb des stable-Modus)
     */
    private function __construct(object $json, bool $allowInsecure) {
        $this->issuer = rtrim(self::getString($json, 'issuer'), '/');
        $this->clientId = self::getString($json, 'clientId');
        $secret = $json->clientSecret ?? null;
        $this->clientSecret = (is_string($secret) && ($secret !== '')) ? $secret : null;
        $this->redirectUri = self::getString($json, 'redirectUri');
        $this->scopes = self::getOptionalString($json, 'scopes', 'openid email profile');
        $this->emailClaim = self::getOptionalString($json, 'emailClaim', 'email');
        $schildIdClaim = $json->schildIdClaim ?? null;
        if (($schildIdClaim !== null) && (!is_string($schildIdClaim) || (trim($schildIdClaim) === ''))) {
            throw new \InvalidArgumentException("Der Eintrag 'schildIdClaim' muss ein nicht leerer Text sein.");
        }
        $this->schildIdClaim = ($schildIdClaim === null) ? null : trim($schildIdClaim);
        $this->requireEmailVerified = self::getOptionalBool($json, 'requireEmailVerified', true);
        $prompt = $json->prompt ?? null;
        if (($prompt !== null) && (!is_string($prompt) || !in_array($prompt, ['login', 'consent', 'select_account'], true))) {
            throw new \InvalidArgumentException("Der Eintrag 'prompt' muss login, consent oder select_account sein.");
        }
        $this->prompt = $prompt;
        $this->requiredClaims = [];
        $required = $json->requiredClaims ?? null;
        if (($required !== null) && !is_object($required)) {
            throw new \InvalidArgumentException("Der Eintrag 'requiredClaims' muss ein Objekt sein.");
        }
        foreach ((array) ($required ?? []) as $name => $values) {
            $values = is_array($values) ? $values : [$values];
            if (($name === '') || (count($values) === 0) || (count(array_filter($values, fn($v) => !is_string($v) || ($v === ''))) > 0)) {
                throw new \InvalidArgumentException("Der Eintrag 'requiredClaims.$name' muss ein Text oder eine Liste von Texten sein.");
            }
            $this->requiredClaims[(string) $name] = array_values($values);
        }
        $this->buttonLabel = self::getOptionalString($json, 'buttonLabel', 'Mit dem Schulkonto anmelden');
        $this->passwordLogin = self::getOptionalBool($json, 'passwordLogin', true);

        if (!str_contains(' '.$this->scopes.' ', ' openid ')) {
            throw new \InvalidArgumentException("Der Scope 'openid' fehlt in 'scopes'.");
        }
        foreach (['issuer' => $this->issuer, 'redirectUri' => $this->redirectUri] as $key => $url) {
            $scheme = parse_url($url, PHP_URL_SCHEME);
            if (($scheme !== 'https') && !(($scheme === 'http') && $allowInsecure)) {
                throw new \InvalidArgumentException("'$key' muss eine https-Adresse sein.");
            }
        }
        if (parse_url($this->redirectUri, PHP_URL_PATH) !== '/api/oidc_callback') {
            throw new \InvalidArgumentException("'redirectUri' muss auf /api/oidc_callback enden.");
        }
    }


    /**
     * Liest die Konfiguration aus dem Datenbank-Ordner. Ist keine Datei vorhanden, so wird null zurückgegeben.
     * Ist die Datei fehlerhaft, so wird ein Fehlercode 500 zurückgegeben.
     *
     * @param Config $config   die Server-Konfiguration
     *
     * @return OidcConfig | null   die Konfiguration oder null, wenn OpenID Connect nicht konfiguriert ist
     */
    public static function load(Config $config): ?OidcConfig {
        $file = $config->getDatabasePath()."/".self::$configfile;
        if (!file_exists($file)) {
            return null;
        }
        $json = json_decode(file_get_contents($file) ?: '', false);
        try {
            if (!is_object($json)) {
                throw new \InvalidArgumentException("Kein gültiges JSON-Objekt.");
            }
            return new OidcConfig($json, $config->getServerMode() !== 'stable');
        } catch (\InvalidArgumentException $e) {
            // Details nur ins Fehlerprotokoll, nicht an den Client
            error_log("WeNoM OpenID Connect: Fehler in der Datei $file: ".$e->getMessage());
            Http::exit500("Die Anmeldung über OpenID Connect ist fehlerhaft eingerichtet. Details stehen im Fehlerprotokoll des Servers.");
        }
    }


    /**
     * Gibt die Namen der Claims auf oberster Ebene zurück, welche für die Zuordnung des Benutzers gebraucht werden.
     * Fehlt einer davon im ID-Token, so werden die Userinfo-Daten abgefragt.
     *
     * @return string[] die Namen der Claims
     */
    public function getIdentityClaims(): array {
        $claims = [explode('.', $this->emailClaim)[0]];
        if (($this->emailClaim === 'email') && $this->requireEmailVerified) {
            $claims[] = 'email_verified';
        }
        if ($this->schildIdClaim !== null) {
            $claims[] = explode('.', $this->schildIdClaim)[0];
        }
        foreach (array_keys($this->requiredClaims) as $name) {
            $claims[] = explode('.', $name)[0];
        }
        return array_values(array_unique($claims));
    }


    /**
     * Gibt die Adresse zurück, zu welcher der Browser nach der Anmeldung zurückgeleitet wird.
     * Sie wird aus der konfigurierten Redirect-URI abgeleitet und nicht aus dem Host-Header der Anfrage.
     *
     * @return string die Adresse des WeNoM-Clients
     */
    public function getAppUrl(): string {
        $parts = parse_url($this->redirectUri);
        $port = isset($parts['port']) ? ':'.$parts['port'] : '';
        return $parts['scheme'].'://'.$parts['host'].$port.'/';
    }


    private static function getString(object $json, string $key): string {
        $value = $json->$key ?? null;
        if (!is_string($value) || (trim($value) === '')) {
            throw new \InvalidArgumentException("Der Eintrag '$key' fehlt oder ist leer.");
        }
        return trim($value);
    }

    private static function getOptionalString(object $json, string $key, string $default): string {
        $value = $json->$key ?? null;
        if ($value === null) {
            return $default;
        }
        if (!is_string($value) || (trim($value) === '')) {
            throw new \InvalidArgumentException("Der Eintrag '$key' muss ein nicht leerer Text sein.");
        }
        return trim($value);
    }

    private static function getOptionalBool(object $json, string $key, bool $default): bool {
        $value = $json->$key ?? null;
        if ($value === null) {
            return $default;
        }
        if (!is_bool($value)) {
            throw new \InvalidArgumentException("Der Eintrag '$key' muss true oder false sein.");
        }
        return $value;
    }

}
