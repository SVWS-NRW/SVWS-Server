<?php

namespace wenom;

/**
 * Diese Klasse implementiert die Client-Seite von OpenID Connect (Authorization Code Flow mit PKCE),
 * soweit sie für die Anmeldung der Lehrkräfte benötigt wird. Es werden keine externen Bibliotheken
 * verwendet, nur die PHP-Erweiterung openssl und, sofern vorhanden, curl.
 */
class OidcClient {

    // Die erlaubten Signatur-Algorithmen für das ID-Token
    private const ALGORITHMS = ['RS256', 'ES256'];

    // Die Lebensdauer des Caches für das Discovery-Dokument und die Schlüssel in Sekunden
    private const CACHE_LIFETIME = 3600;

    // Die erlaubte Abweichung der Uhren bei der Prüfung von Zeitstempeln in Sekunden
    private const LEEWAY = 60;

    // Der Dateiname für den Cache im Datenbank-Ordner
    private static string $cachefile = "oidc-cache.json";

    // Die OpenID-Connect-Konfiguration
    private OidcConfig $oidc;

    // Der Pfad der Cache-Datei
    private string $cachePath;

    // Gibt an, ob http-Adressen erlaubt sind (nur außerhalb des stable-Modus)
    private bool $allowInsecure;

    // Der Inhalt des Caches nach dem Laden
    private ?object $cache = null;


    /**
     * Erstellt einen neuen Client.
     *
     * @param OidcConfig $oidc   die OpenID-Connect-Konfiguration
     * @param Config $config     die Server-Konfiguration
     */
    public function __construct(OidcConfig $oidc, Config $config) {
        if (!function_exists('openssl_verify')) {
            throw new OidcException('config', 'Die PHP-Erweiterung openssl ist nicht verfügbar.');
        }
        $this->oidc = $oidc;
        $this->cachePath = $config->getDatabasePath()."/".self::$cachefile;
        $this->allowInsecure = ($config->getServerMode() !== 'stable');
    }


    /**
     * Erzeugt eine zufällige, URL-sichere Zeichenkette, z.B. für state, nonce und den PKCE-Verifier.
     *
     * @return string die Zeichenkette mit 43 Zeichen
     */
    public static function randomToken(): string {
        return self::base64UrlEncode(random_bytes(32));
    }


    /**
     * Erstellt die Adresse des Identity Providers, an welche der Browser für die Anmeldung weitergeleitet wird.
     *
     * @param string $state      der Wert für den Schutz vor CSRF
     * @param string $nonce      der Wert, der im ID-Token zurückkommen muss
     * @param string $verifier   der PKCE-Code-Verifier
     *
     * @return string die Adresse
     */
    public function buildAuthorizationUrl(string $state, string $nonce, string $verifier): string {
        $endpoint = $this->getEndpoint('authorization_endpoint');
        $params = [
            'response_type' => 'code',
            'client_id' => $this->oidc->clientId,
            'redirect_uri' => $this->oidc->redirectUri,
            'scope' => $this->oidc->scopes,
            'state' => $state,
            'nonce' => $nonce,
            'code_challenge' => self::base64UrlEncode(hash('sha256', $verifier, true)),
            'code_challenge_method' => 'S256',
        ];
        $separator = str_contains($endpoint, '?') ? '&' : '?';
        return $endpoint.$separator.http_build_query($params, '', '&', PHP_QUERY_RFC3986);
    }


    /**
     * Tauscht den Code aus der Weiterleitung gegen die Tokens, prüft das ID-Token und gibt
     * die E-Mail-Adresse des angemeldeten Benutzers zurück.
     *
     * @param string $code       der Code aus der Weiterleitung
     * @param string $verifier   der PKCE-Code-Verifier
     * @param string $nonce      der beim Start erzeugte Nonce
     *
     * @return string die E-Mail-Adresse aus dem konfigurierten Claim
     */
    public function authenticate(string $code, string $verifier, string $nonce): string {
        $tokens = $this->exchangeCode($code, $verifier);
        $claims = $this->verifyIdToken($tokens->id_token, $nonce);
        return $this->resolveEmail($claims, $tokens->access_token ?? null);
    }


    /**
     * Tauscht den Code am Token-Endpunkt gegen die Tokens.
     *
     * @param string $code       der Code aus der Weiterleitung
     * @param string $verifier   der PKCE-Code-Verifier
     *
     * @return object die Antwort des Token-Endpunktes mit mindestens dem ID-Token
     */
    private function exchangeCode(string $code, string $verifier): object {
        $params = [
            'grant_type' => 'authorization_code',
            'code' => $code,
            'redirect_uri' => $this->oidc->redirectUri,
            'code_verifier' => $verifier,
        ];
        $headers = ['Content-Type: application/x-www-form-urlencoded', 'Accept: application/json'];
        if ($this->oidc->clientSecret === null) {
            $params['client_id'] = $this->oidc->clientId;
        } else {
            // client_secret_basic nach RFC 6749, Abschnitt 2.3.1: beide Werte werden vorher URL-kodiert
            $credentials = urlencode($this->oidc->clientId).':'.urlencode($this->oidc->clientSecret);
            $headers[] = 'Authorization: Basic '.base64_encode($credentials);
        }
        [$status, $body] = $this->request('POST', $this->getEndpoint('token_endpoint'), $headers, http_build_query($params, '', '&'));
        $json = json_decode($body, false);
        if (($status !== 200) || !is_object($json)) {
            $error = is_object($json) ? (($json->error ?? '').' '.($json->error_description ?? '')) : '';
            throw new OidcException('token', "Der Token-Endpunkt hat mit Status $status geantwortet: $error");
        }
        if (!isset($json->id_token) || !is_string($json->id_token)) {
            throw new OidcException('token', 'Die Antwort des Token-Endpunktes enthält kein ID-Token.');
        }
        return $json;
    }


    /**
     * Prüft Signatur und Inhalt des ID-Tokens und gibt die Claims zurück.
     *
     * @param string $idToken   das ID-Token
     * @param string $nonce     der beim Start erzeugte Nonce
     *
     * @return object die Claims des ID-Tokens
     */
    public function verifyIdToken(string $idToken, string $nonce): object {
        $parts = explode('.', $idToken);
        if (count($parts) !== 3) {
            throw new OidcException('token', 'Das ID-Token ist kein JWT.');
        }
        $header = json_decode(self::base64UrlDecode($parts[0]), false);
        $claims = json_decode(self::base64UrlDecode($parts[1]), false);
        if (!is_object($header) || !is_object($claims)) {
            throw new OidcException('token', 'Das ID-Token kann nicht dekodiert werden.');
        }

        // Prüfe die Signatur. Der Algorithmus muss zu den erlaubten gehören (insbesondere nicht 'none' oder HS256)
        $alg = $header->alg ?? '';
        if (!in_array($alg, self::ALGORITHMS, true)) {
            throw new OidcException('token', "Der Signatur-Algorithmus '$alg' wird nicht unterstützt.");
        }
        $pem = $this->findKey($header->kid ?? null, $alg);
        $signature = self::base64UrlDecode($parts[2]);
        if ($alg === 'ES256') {
            $signature = self::ecSignatureToDer($signature);
        }
        if (openssl_verify($parts[0].'.'.$parts[1], $signature, $pem, OPENSSL_ALGO_SHA256) !== 1) {
            throw new OidcException('token', 'Die Signatur des ID-Tokens ist ungültig.');
        }

        // Prüfe Aussteller, Empfänger, Gültigkeit und Nonce
        $now = TimeUtils::timestamp();
        if (($claims->iss ?? null) !== $this->getMetadata()->issuer) {
            throw new OidcException('token', 'Der Aussteller des ID-Tokens stimmt nicht.');
        }
        $aud = is_array($claims->aud ?? null) ? $claims->aud : [$claims->aud ?? null];
        if (!in_array($this->oidc->clientId, $aud, true)) {
            throw new OidcException('token', 'Das ID-Token ist nicht für diesen Client ausgestellt.');
        }
        if ((count($aud) > 1) && (($claims->azp ?? null) !== $this->oidc->clientId)) {
            throw new OidcException('token', 'Der Claim azp des ID-Tokens stimmt nicht.');
        }
        if (!is_numeric($claims->exp ?? null) || ($claims->exp + self::LEEWAY < $now)) {
            throw new OidcException('token', 'Das ID-Token ist abgelaufen.');
        }
        if (!is_numeric($claims->iat ?? null) || ($claims->iat - self::LEEWAY > $now)) {
            throw new OidcException('token', 'Das ID-Token wurde in der Zukunft ausgestellt.');
        }
        if (!is_string($claims->nonce ?? null) || !hash_equals($nonce, $claims->nonce)) {
            throw new OidcException('token', 'Der Nonce des ID-Tokens stimmt nicht.');
        }
        if (!is_string($claims->sub ?? null) || ($claims->sub === '')) {
            throw new OidcException('token', 'Das ID-Token enthält keinen Claim sub.');
        }
        return $claims;
    }


    /**
     * Bestimmt die E-Mail-Adresse aus dem konfigurierten Claim. Fehlt der Claim im ID-Token, so wird
     * der Userinfo-Endpunkt abgefragt (z.B. bei ZITADEL, wenn die Benutzerdaten nicht im ID-Token stehen).
     *
     * @param object $claims              die geprüften Claims des ID-Tokens
     * @param string | null $accessToken  das Access-Token für den Userinfo-Endpunkt
     *
     * @return string die E-Mail-Adresse
     */
    private function resolveEmail(object $claims, ?string $accessToken): string {
        $claimName = $this->oidc->emailClaim;
        $source = $claims;
        if (!isset($claims->$claimName) && ($accessToken !== null) && isset($this->getMetadata()->userinfo_endpoint)) {
            $source = $this->fetchUserInfo($accessToken, $claims->sub);
        }
        $email = $source->$claimName ?? null;
        if (!is_string($email) || (trim($email) === '')) {
            throw new OidcException('no_email', "Der Claim '$claimName' ist weder im ID-Token noch in den Userinfo-Daten enthalten.");
        }
        if (($claimName === 'email') && $this->oidc->requireEmailVerified) {
            $verified = $source->email_verified ?? false;
            if (($verified !== true) && ($verified !== 'true')) {
                throw new OidcException('no_email', 'Die E-Mail-Adresse ist beim Identity Provider nicht bestätigt (email_verified).');
            }
        }
        return trim($email);
    }


    /**
     * Fragt den Userinfo-Endpunkt ab.
     *
     * @param string $accessToken   das Access-Token
     * @param string $sub           der Claim sub aus dem ID-Token, der übereinstimmen muss
     *
     * @return object die Userinfo-Daten
     */
    private function fetchUserInfo(string $accessToken, string $sub): object {
        [$status, $body] = $this->request('GET', $this->getEndpoint('userinfo_endpoint'), ['Authorization: Bearer '.$accessToken, 'Accept: application/json']);
        $json = json_decode($body, false);
        if (($status !== 200) || !is_object($json)) {
            throw new OidcException('token', "Der Userinfo-Endpunkt hat mit Status $status geantwortet.");
        }
        if (($json->sub ?? null) !== $sub) {
            throw new OidcException('token', 'Der Claim sub der Userinfo-Daten stimmt nicht mit dem ID-Token überein.');
        }
        return $json;
    }


    /**
     * Sucht den Schlüssel für die Prüfung der Signatur. Ist der Schlüssel nicht bekannt, so werden die Schlüssel
     * einmal neu geladen, da der Identity Provider seine Schlüssel gewechselt haben könnte.
     *
     * @param string | null $kid   die Schlüssel-ID aus dem Header des ID-Tokens
     * @param string $alg          der Algorithmus aus dem Header des ID-Tokens
     *
     * @return string der öffentliche Schlüssel im PEM-Format
     */
    private function findKey(?string $kid, string $alg): string {
        $kty = ($alg === 'ES256') ? 'EC' : 'RSA';
        foreach ([false, true] as $refresh) {
            $candidates = [];
            foreach ($this->getJwks($refresh) as $jwk) {
                if (!is_object($jwk) || (($jwk->kty ?? null) !== $kty) || (isset($jwk->use) && ($jwk->use !== 'sig'))) {
                    continue;
                }
                if (($kid === null) || (($jwk->kid ?? null) === $kid)) {
                    $candidates[] = $jwk;
                }
            }
            if (count($candidates) === 1) {
                return self::jwkToPem($candidates[0]);
            }
            if (count($candidates) > 1) {
                throw new OidcException('token', 'Der Schlüssel für das ID-Token ist nicht eindeutig.');
            }
        }
        throw new OidcException('token', 'Der Schlüssel für das ID-Token wurde nicht gefunden.');
    }


    /**
     * Gibt die Adresse eines Endpunktes aus dem Discovery-Dokument zurück.
     *
     * @param string $name   der Name des Endpunktes, z.B. token_endpoint
     *
     * @return string die Adresse
     */
    private function getEndpoint(string $name): string {
        $url = $this->getMetadata()->$name ?? null;
        if (!is_string($url) || !$this->isAllowedUrl($url)) {
            throw new OidcException('config', "Der Endpunkt '$name' fehlt im Discovery-Dokument oder ist keine https-Adresse.");
        }
        return $url;
    }


    /**
     * Gibt das Discovery-Dokument des Identity Providers zurück. Es wird im Datenbank-Ordner zwischengespeichert.
     *
     * @return object das Discovery-Dokument
     */
    private function getMetadata(): object {
        $cache = $this->loadCache();
        if ($cache !== null) {
            return $cache->metadata;
        }
        [$status, $body] = $this->request('GET', $this->oidc->issuer.'/.well-known/openid-configuration', ['Accept: application/json']);
        $metadata = json_decode($body, false);
        if (($status !== 200) || !is_object($metadata)) {
            throw new OidcException('config', "Das Discovery-Dokument konnte nicht geladen werden (Status $status).");
        }
        if (rtrim($metadata->issuer ?? '', '/') !== $this->oidc->issuer) {
            throw new OidcException('config', 'Der Issuer im Discovery-Dokument stimmt nicht mit der Konfiguration überein.');
        }
        $this->cache = (object) ['issuer' => $this->oidc->issuer, 'time' => TimeUtils::timestamp(), 'metadata' => $metadata, 'jwks' => null];
        $this->saveCache();
        return $metadata;
    }


    /**
     * Gibt die Schlüssel des Identity Providers zurück.
     *
     * @param bool $refresh   gibt an, ob die Schlüssel neu geladen werden sollen
     *
     * @return array die Schlüssel als JWK-Objekte
     */
    private function getJwks(bool $refresh): array {
        $this->getMetadata();
        if (!$refresh && is_array($this->cache->jwks)) {
            return $this->cache->jwks;
        }
        [$status, $body] = $this->request('GET', $this->getEndpoint('jwks_uri'), ['Accept: application/json']);
        $json = json_decode($body, false);
        if (($status !== 200) || !is_object($json) || !is_array($json->keys ?? null)) {
            throw new OidcException('config', "Die Schlüssel des Identity Providers konnten nicht geladen werden (Status $status).");
        }
        $this->cache->jwks = $json->keys;
        $this->saveCache();
        return $json->keys;
    }


    /**
     * Lädt den Cache, sofern er zum konfigurierten Issuer passt und nicht abgelaufen ist.
     *
     * @return object | null der Cache oder null
     */
    private function loadCache(): ?object {
        if ($this->cache !== null) {
            return $this->cache;
        }
        if (!file_exists($this->cachePath)) {
            return null;
        }
        $cache = json_decode(file_get_contents($this->cachePath) ?: '', false);
        if (!is_object($cache) || (($cache->issuer ?? null) !== $this->oidc->issuer) || !is_object($cache->metadata ?? null)
                || !is_numeric($cache->time ?? null) || ($cache->time + self::CACHE_LIFETIME < TimeUtils::timestamp())) {
            return null;
        }
        $this->cache = $cache;
        return $cache;
    }


    /**
     * Schreibt den Cache in den Datenbank-Ordner. Schlägt das fehl, so wird ohne Cache weitergearbeitet.
     */
    private function saveCache(): void {
        $tmp = $this->cachePath.'.'.bin2hex(random_bytes(4));
        if (@file_put_contents($tmp, json_encode($this->cache, JSON_UNESCAPED_SLASHES)) !== false) {
            @rename($tmp, $this->cachePath);
        }
    }


    /**
     * Prüft, ob eine Adresse für Anfragen an den Identity Provider erlaubt ist.
     *
     * @param string $url   die Adresse
     *
     * @return bool true, wenn sie https verwendet oder http außerhalb des stable-Modus
     */
    private function isAllowedUrl(string $url): bool {
        $scheme = parse_url($url, PHP_URL_SCHEME);
        return ($scheme === 'https') || (($scheme === 'http') && $this->allowInsecure);
    }


    /**
     * Führt eine HTTP-Anfrage an den Identity Provider aus. Weiterleitungen werden nicht verfolgt.
     *
     * @param string $method        die HTTP-Methode
     * @param string $url           die Adresse
     * @param array $headers        die Header-Zeilen
     * @param string | null $body   der Body
     *
     * @return array der Status-Code und der Body der Antwort
     */
    private function request(string $method, string $url, array $headers, ?string $body = null): array {
        if (!$this->isAllowedUrl($url)) {
            throw new OidcException('config', "Die Adresse $url ist keine https-Adresse.");
        }
        if (function_exists('curl_init')) {
            $ch = curl_init($url);
            curl_setopt_array($ch, [
                CURLOPT_CUSTOMREQUEST => $method,
                CURLOPT_HTTPHEADER => $headers,
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_FOLLOWLOCATION => false,
                CURLOPT_CONNECTTIMEOUT => 5,
                CURLOPT_TIMEOUT => 10,
            ]);
            if ($body !== null) {
                curl_setopt($ch, CURLOPT_POSTFIELDS, $body);
            }
            $response = curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            $error = curl_error($ch);
            if ($response === false) {
                throw new OidcException('config', "Der Identity Provider ist nicht erreichbar: $error");
            }
            return [$status, (string) $response];
        }

        $context = stream_context_create(['http' => [
            'method' => $method,
            'header' => implode("\r\n", $headers),
            'content' => $body ?? '',
            'timeout' => 10,
            'ignore_errors' => true,
            'follow_location' => 0,
        ]]);
        $response = @file_get_contents($url, false, $context);
        if ($response === false) {
            throw new OidcException('config', 'Der Identity Provider ist nicht erreichbar (curl fehlt, allow_url_fopen prüfen).');
        }
        $responseHeaders = function_exists('http_get_last_response_headers') ? (http_get_last_response_headers() ?? []) : ($http_response_header ?? []);
        $status = preg_match('/^HTTP\/\S+\s+(\d{3})/', $responseHeaders[0] ?? '', $m) ? (int) $m[1] : 0;
        return [$status, $response];
    }


    /**
     * Wandelt einen öffentlichen Schlüssel im JWK-Format (RSA oder EC P-256) in das PEM-Format um.
     *
     * @param object $jwk   der Schlüssel
     *
     * @return string der Schlüssel im PEM-Format
     */
    public static function jwkToPem(object $jwk): string {
        if ($jwk->kty === 'RSA') {
            if (!is_string($jwk->n ?? null) || !is_string($jwk->e ?? null)) {
                throw new OidcException('config', 'Ein RSA-Schlüssel des Identity Providers ist unvollständig.');
            }
            $rsaKey = self::derSequence(self::derInteger(self::base64UrlDecode($jwk->n)).self::derInteger(self::base64UrlDecode($jwk->e)));
            $algorithm = "\x30\x0d\x06\x09\x2a\x86\x48\x86\xf7\x0d\x01\x01\x01\x05\x00"; // rsaEncryption, NULL
            $der = self::derSequence($algorithm."\x03".self::derLength(strlen($rsaKey) + 1)."\x00".$rsaKey);
        } else {
            $x = self::base64UrlDecode($jwk->x ?? '');
            $y = self::base64UrlDecode($jwk->y ?? '');
            if ((($jwk->crv ?? null) !== 'P-256') || (strlen($x) !== 32) || (strlen($y) !== 32)) {
                throw new OidcException('config', 'Ein EC-Schlüssel des Identity Providers ist kein gültiger P-256-Schlüssel.');
            }
            // SubjectPublicKeyInfo für id-ecPublicKey mit prime256v1, gefolgt vom unkomprimierten Punkt
            $der = hex2bin('3059301306072a8648ce3d020106082a8648ce3d030107034200')."\x04".$x.$y;
        }
        return "-----BEGIN PUBLIC KEY-----\n".chunk_split(base64_encode($der), 64, "\n")."-----END PUBLIC KEY-----\n";
    }


    /**
     * Wandelt eine ES256-Signatur (r und s mit je 32 Byte) in das DER-Format um, welches openssl erwartet.
     *
     * @param string $signature   die Signatur aus dem JWT
     *
     * @return string die Signatur im DER-Format
     */
    private static function ecSignatureToDer(string $signature): string {
        if (strlen($signature) !== 64) {
            throw new OidcException('token', 'Die ES256-Signatur des ID-Tokens hat eine ungültige Länge.');
        }
        return self::derSequence(self::derInteger(substr($signature, 0, 32)).self::derInteger(substr($signature, 32)));
    }

    private static function derLength(int $length): string {
        if ($length < 0x80) {
            return chr($length);
        }
        $bytes = ltrim(pack('N', $length), "\x00");
        return chr(0x80 | strlen($bytes)).$bytes;
    }

    private static function derInteger(string $value): string {
        $value = ltrim($value, "\x00");
        if (($value === '') || (ord($value[0]) > 0x7f)) {
            $value = "\x00".$value;
        }
        return "\x02".self::derLength(strlen($value)).$value;
    }

    private static function derSequence(string $content): string {
        return "\x30".self::derLength(strlen($content)).$content;
    }

    public static function base64UrlEncode(string $data): string {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }

    public static function base64UrlDecode(string $data): string {
        $decoded = base64_decode(strtr($data, '-_', '+/'), false);
        return ($decoded === false) ? '' : $decoded;
    }

}
