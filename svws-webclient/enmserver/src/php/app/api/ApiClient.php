<?php

namespace wenom\api;

use wenom\Config;
use wenom\Database;
use wenom\ENMAuth;
use wenom\Http;
use wenom\OidcClient;
use wenom\OidcConfig;
use wenom\OidcException;
use wenom\OidcIdentity;
use wenom\PatchManager;
use wenom\ENMDatenManager;
use wenom\ENMLehrerFunktion;
use wenom\TimeUtils;
use wenom\Version;

/**
 * Diese Klasse verwaltet die Client-Schnittstelle des WeNoM-Servers.
 * Die Endpunkte befinden sich unter /api/* (nicht unter /api/secure/).
 */
class ApiClient {

    // Das Cookie mit state, nonce und PKCE-Verifier während der Anmeldung über OpenID Connect
    private const OIDC_STATE_COOKIE = 'WeNoM-OIDC-State';

    // Das Cookie mit dem einmalig verwendbaren Token nach der Anmeldung über OpenID Connect
    private const OIDC_LOGIN_COOKIE = 'WeNoM-OIDC-Login';

    /**
     * Erstellt Konfiguration, Datenbank-Verbindung und Authentifizierung für einen Endpunkt.
     *
     * @param bool $requireAuthHeader   gibt an, ob der Endpunkt einen Authorization-Header erwartet
     * @param bool $passwordLogin       gibt an, ob der Endpunkt zur Anmeldung mit Kennwort gehört
     *
     * @return array Konfiguration, Datenbank-Verbindung und Authentifizierung
     */
    private function createAppContext(bool $requireAuthHeader = true, bool $passwordLogin = false): array {
        $config = new Config();
        if ($passwordLogin && !(OidcConfig::load($config)?->passwordLogin ?? true)) {
            Http::exit403Forbidden("Die Anmeldung mit Kennwort ist deaktiviert. Bitte melden Sie sich über das Schulkonto an.");
        }
        $db = new Database($config);
        return [$config, $db, new ENMAuth($db, $config, $requireAuthHeader)];
    }

    /**
     * Prüft den HTTP-Request und delegiert den Aufruf - sofern gültig an die konkrete API-Methode
     * Eine Prüfung der HTTP-Methode erfolgt hier vor dem konkreten Methodenaufruf.
     *
     * @param string $endpoint   der Name des Endpunkts (z.B. 'Check')
     */
    public function handle(string $endpoint): void {
        $method = $_SERVER['REQUEST_METHOD'];

        $routes = [
            'alive' => [
                'GET' => [
                    'init' => fn() => [],
                    'auth' => fn() => true,
                    'call' => fn() => $this->alive()
                ]
            ],
            'ankreuzkompetenz' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->patchAnkreuzkompetenz($db, $lehrer)
                ]
            ],
            'auskunft' => [
                'GET' => [
                    'init' => fn() => [new Config(), null, null],
                    'auth' => fn() => true,
                    'call' => fn($config) => $this->auskunft($config)
                ]
            ],
            'bemerkungen' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->patchBemerkungen($db, $lehrer)
                ]
            ],
            'check_smtp' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => true,
                    'call' => fn($config, $db, $auth) => $this->checkSmtp($db)
                ]
            ],
            'clientconfig' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->getClientConfig($db, $lehrer)
                ],
                'PUT' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->putClientConfig($db, $lehrer)
                ]
            ],
            'change_password' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerPasswordChangeSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->changePassword($config, $auth, $lehrer)
                ]
            ],
            'create_pwt' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(true, true),
                    'auth' => fn($config, $db, $auth) => true,
                    'call' => fn($config, $db, $auth) => $this->createPwt($db)
                ]
            ],
            'daten' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->getDaten($db, $lehrer)
                ]
            ],
            'leistung' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->patchLeistung($db, $lehrer)
                ]
            ],
            'lernabschnitt' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->patchLernabschnitt($db, $lehrer)
                ]
            ],
            'login' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(true, true),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerBasicAuth(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->login($config, $auth, $lehrer)
                ]
            ],
            'login_oidc' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(false),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerOidcLoginSession(Http::getCookie(self::OIDC_LOGIN_COOKIE, $config->getTrustedProxies())),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->loginOidc($config, $auth, $lehrer)
                ]
            ],
            'login_totp' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerTotpSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->loginTotp($config, $db, $auth, $lehrer)
                ]
            ],
            'logout' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(true),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->logout($config)
                ]
            ],
            'mode' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => true,
                    'call' => fn($config, $db, $auth) => $this->getMode($config)
                ]
            ],
            'oidc_callback' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(false),
                    'auth' => fn($config, $db, $auth) => true,
                    'call' => fn($config, $db, $auth) => $this->oidcCallback($config, $db, $auth)
                ]
            ],
            'oidc_config' => [
                'GET' => [
                    'init' => fn() => [new Config()],
                    'auth' => fn($config) => true,
                    'call' => fn($config) => $this->getOidcConfig($config)
                ]
            ],
            'oidc_start' => [
                'GET' => [
                    'init' => fn() => [new Config()],
                    'auth' => fn($config) => true,
                    'call' => fn($config) => $this->oidcStart($config)
                ]
            ],
            'refresh_token' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSessionForAccessTokenRefresh(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->refreshToken($config, $auth, $lehrer)
                ]
            ],
            'reset_password' => [
                'PUT' => [
                    'init' => fn() => $this->createAppContext(true, true),
                    'auth' => fn($config, $db, $auth) => true, // Validierung erfolgt fachlich über den Token
                    'call' => fn($config, $db, $auth) => $this->resetPassword($db)
                ]
            ],
            'schulform' => [
                'GET' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->getSchulform($db)
                ]
            ],
            'setup' => [
                'GET' => [
                    'init' => fn() => [],
                    'auth' => fn() => true,
                    'call' => fn() => $this->setup()
                ]
            ],
            'teilleistung' => [
                'POST' => [
                    'init' => fn() => $this->createAppContext(),
                    'auth' => fn($config, $db, $auth) => $auth->pruefeLehrerSession(),
                    'call' => fn($config, $db, $auth, $lehrer) => $this->patchTeilleistung($db, $lehrer)
                ]
            ],
            'version' => [
                'GET' => [
                    'init' => fn() => [],
                    'auth' => fn() => true,
                    'call' => fn() => $this->version()
                ]
            ]
        ];

        if (!isset($routes[$endpoint][$method])) {
            isset($routes[$endpoint]) ? Http::exit405MethodNotAllowed() : Http::exit404NotFound();
        }

        $route = $routes[$endpoint][$method];
        $context = $route['init']();
        $lehrer = $route['auth'](...$context);
        $route['call'](...array_merge($context, [$lehrer]));
    }

    /**
     * Einfache Überprüfung, ob die API erreichbar ist
     */
    private function alive(): void {
        Http::exit204NoContent();
    }

    /**
     * Einfache Abfrage der Version und des Git-Hash
     */
    private function version(): void {
        try {
            $version = Version::VERSION;
            $githash = Version::GITHASH;
        } catch (\Throwable $e) {
            $version = "";
            $githash = null;
        }
        Http::exit200OKJson(json_encode([
            "version" => $version,
            "githash" => $githash
        ]));
    }

    /**
     * Einfache Abfrage der Auskünfte über Impressum und Datenschutz, wenn vorhanden
     */
    private function auskunft(Config $config): void {
        $dbPath = $config->getDatabasePath();
        $impressumPath = $dbPath.'/Impressum.md';
        $datenschutzPath = $dbPath.'/Datenschutz.md';

        $impressum = file_exists($impressumPath) ? file_get_contents($impressumPath) : null;
        $datenschutz = file_exists($datenschutzPath) ? file_get_contents($datenschutzPath) : null;

        Http::exit200OKJson(json_encode([
            "impressum" => $impressum,
            "datenschutz" => $datenschutz
        ]));
    }
    /**
     * Initialisiert den Server beim ersten Aufruf.
     * Erstellt das Client Secret und die Datenbankstruktur.
     */
    private function setup(): void {
        // Wenn die Anwendung bereits initialisiert ist, dann gib den Code 409 (Conflict) zurück.
        if (Config::isAppInitialized()) {
            http_response_code(409);
            exit();
        }

        // Initialisiere die Konfiguration
        $config = new Config();

        // Initialisiere die Datenbank-Verbindung
        $db = new Database($config);
        unset($db);

        // Erfolg melden
        Http::exit204NoContent();
    }
    

    /**
     * Gibt die Schulform aus den ENM-Daten zurück.
     *
     * @param Database $db die Datenbank-Verbindung
     */
    private function getSchulform(Database $db): void {
        $enmDaten = json_decode($db->getJsonENMDaten()->daten);
        Http::exit200OKJson($enmDaten->schulform);
    }

    /**
     * Gibt den konfigurierten Server-Modus (dev / alpha / beta / stable) zurück.
     *
     * @param Config $config die WeNoM-Server-Konfiguration
     */
    private function getMode(Config $config): void {
        Http::exit200OKJson($config->getServerMode());
    }


    /**
     * Authentifiziert den Lehrer mit dem ersten Faktor. Ist ein zweiter Faktor aktiviert,
     * so wird dies zurückgemeldet (202). Ansonsten wird das JSON-Web-Token (JWT) zurückgegeben (200)
     *
     * @param Config $config   die WeNoM-Server-Konfiguration
     * @param object $lehrer   das authentifizierte Lehrer-Objekt
     */
    private function continueLogin(Config $config, ENMAuth $auth, object $lehrer): void {
        // Fall 0: 2FA deaktiviert (für den Lehrer)
        if ($lehrer->art2FA === 0) {
            $jwt = $auth->createJsonWebToken($config->getClientSessionKey(), $lehrer->id, $config->getLifetimeAccessToken());
            Http::exit200OKJson($jwt);
        }
        // Fall 1: 2FA mit TOTP wird verwendet
        if ($lehrer->art2FA === 1) {
            $lifetimeAccessToken = $lehrer->istErstanmeldung ? $config->getLifetimeTotpAccessTokenInitial() : $config->getLifetimeTotpAccessToken();
            $jwt = $auth->createJsonWebToken($config->getClientTotpAuthSessionKey(), $lehrer->id, $lifetimeAccessToken);
            if ($lehrer->istErstanmeldung) {
                $token = json_decode($jwt);
                $response = [
                    'token' => $token,
                    'setup' => [
                        'secret'  => $lehrer->totpSecret,
                        'issuer'  => 'WeNoM',
                        'account' => $lehrer->eMailDienstlich
                    ]
                ];
                Http::exit202AcceptedJson(json_encode($response, JSON_UNESCAPED_SLASHES));
            }
            Http::exit202AcceptedJson($jwt);
        }
        Http::exit400BadRequest("Eine 2FA mit der ID ".$lehrer->art2FA." wird vom Server noch nicht unterstützt.");
    }


    /**
     * Authentifiziert den Lehrer mit dem ersten Faktor.
     * Wird dabei ein Initial-Kennwort verwendet, so wird eine Änderung des Kennwortes gefordert.
     * Ansonsten wird entweder ein JSON-Web-Token (JWT) zurückgegeben oder ein zweiter Faktor angefordert.
     *
     * @param Config $config   die WeNoM-Server-Konfiguration
     * @param object $lehrer   das authentifizierte Lehrer-Objekt
     */
    private function login(Config $config, ENMAuth $auth, object $lehrer): void {
        if ($lehrer->istInitialPassword) {
            $jwt = $auth->createJsonWebToken($config->getClientChangePasswordSessionKey(), $lehrer->id, $config->getLifetimeChangePasswordToken(), true);
            $token = json_decode($jwt);
            Http::exit202AcceptedJson(json_encode([
                'token' => $token,
                'changePassword' => true
            ]));
        }
        $this->continueLogin($config, $auth, $lehrer);
    }


    /**
     * Ändert das Initial-Kennwort eines Benutzers und setzt danach den Login fort.
     *
     * @param Config $config   die Konfiguration
     * @param ENMAuth $auth    die Klasse für Authentifizierung
     * @param object $lehrer   das authentifizierte Lehrer-Objekt
     */
    private function changePassword(Config $config, ENMAuth $auth, object $lehrer): void {
        $newPassword = $auth->getNewPassword();
        if ($newPassword === null) {
            Http::exit400BadRequest("Kein neues Passwort im Token gefunden.");
        }
        $auth->updatePassword($lehrer, $newPassword);
        $this->continueLogin($config, $auth, $lehrer);
    }


    /**
     * Prüft beim Login-Vorgang nach erfolgreicher Prüfung des ersten Faktors den zweiten Faktor per TOTP
     * und gibt ein JSON-Web-Token (JWT) für den Client-Zugriff zurück.
     *
     * Anmerkung: Der Zugang zu diesem Endpunkt erfolgt über ein spezielles JWT des login-Endpunktes, welches nur für
     * TOTP bestimmt ist.
     *
     * @param Config $config   die Konfiguration
     * @param Database $db     die Datenbank-Verbindung
     * @param ENMAuth $auth    die Klasse für Authentifizierung
     * @param object $lehrer   das authentifizierte Lehrer-Objekt
     */
    private function loginTotp(Config $config, Database $db, ENMAuth $auth, object $lehrer): void {
        $body = Http::getBodyJsonObject();

        if (!isset($body->code)) {
            Http::exit400BadRequest("Es muss ein JSON-Objekt mit dem Attribut 'code' übergeben werden.");
        }
        $code = (string)$body->code;
        if (!preg_match('/^\d{6}$/', $code)) {
            Http::exit400BadRequest("Der Code muss 6 Ziffern beinhalten.");
        }

        $success = $auth->pruefeLehrerTotpToken($lehrer->totpSecret, $code);
        if ($success) {
            $db->clearLoginFailures($auth->getRemoteAddr(), $lehrer->id);
            if ($lehrer->istErstanmeldung) {
                $db->setLehrerErstanmeldungAbgeschlossen($lehrer->id);
            }
            $jwt = $auth->createJsonWebToken($config->getClientSessionKey(), $lehrer->id, $config->getLifetimeAccessToken());
            Http::exit200OKJson($jwt);
        } else {
            $db->updateLoginFailures($auth->getRemoteAddr(), $lehrer->id);
            Http::exit403Forbidden();
        }
    }


    /**
     * Gibt zurück, ob die Anmeldung über OpenID Connect eingerichtet ist, wie der Button beschriftet ist
     * und ob die Anmeldung mit Kennwort weiterhin angeboten wird.
     *
     * @param Config $config   die Konfiguration
     */
    private function getOidcConfig(Config $config): void {
        $oidc = OidcConfig::load($config);
        Http::exit200OKJson(json_encode([
            'enabled' => ($oidc !== null),
            'buttonLabel' => $oidc?->buttonLabel,
            'passwordLogin' => $oidc?->passwordLogin ?? true,
        ], JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE));
    }


    /**
     * Startet die Anmeldung über OpenID Connect: state, nonce und PKCE-Verifier werden in einem signierten,
     * kurzlebigen Cookie abgelegt und der Browser zum Identity Provider weitergeleitet.
     *
     * @param Config $config   die Konfiguration
     */
    private function oidcStart(Config $config): void {
        $oidc = OidcConfig::load($config) ?? Http::exit404NotFound("Die Anmeldung über OpenID Connect ist nicht eingerichtet.");
        $state = OidcClient::randomToken();
        $nonce = OidcClient::randomToken();
        $verifier = OidcClient::randomToken();
        try {
            $url = (new OidcClient($oidc, $config))->buildAuthorizationUrl($state, $nonce, $verifier);
        } catch (OidcException $e) {
            $this->exitOidcError($oidc, $e);
        }
        $exp = TimeUtils::timestamp() + $config->getLifetimeOidcState();
        $cookie = Http::createJsonWebToken(['state' => $state, 'nonce' => $nonce, 'verifier' => $verifier, 'exp' => $exp], $config->getOidcStateKey());
        Http::setEndpointCookie(self::OIDC_STATE_COOKIE, $cookie, $exp, '/api/oidc_callback', $this->isSecureCookie($oidc));
        Http::exit302Found($url);
    }


    /**
     * Schließt die Anmeldung über OpenID Connect ab: Der Code wird gegen das ID-Token getauscht, die Lehrkraft über
     * die SchILD-ID oder die dienstliche E-Mail-Adresse bestimmt und ein einmalig verwendbares Token als Cookie
     * gesetzt. Danach wird der Browser zum WeNoM-Client zurückgeleitet, welcher mit dem Cookie über login_oidc sein Access-Token abholt.
     * Die Anmeldung mit Kennwort, das Initialkennwort und TOTP entfallen dabei. Ein zweiter Faktor ist Sache des Identity Providers.
     *
     * @param Config $config   die Konfiguration
     * @param Database $db     die Datenbank-Verbindung
     * @param ENMAuth $auth    die Klasse für Authentifizierung
     */
    private function oidcCallback(Config $config, Database $db, ENMAuth $auth): void {
        $oidc = OidcConfig::load($config) ?? Http::exit404NotFound("Die Anmeldung über OpenID Connect ist nicht eingerichtet.");
        $secure = $this->isSecureCookie($oidc);
        $cookie = Http::getCookie(self::OIDC_STATE_COOKIE, $config->getTrustedProxies());
        Http::setEndpointCookie(self::OIDC_STATE_COOKIE, '', 0, '/api/oidc_callback', $secure);
        try {
            if (isset($_GET['error'])) {
                $error = is_string($_GET['error']) ? $_GET['error'] : '';
                $description = is_string($_GET['error_description'] ?? null) ? $_GET['error_description'] : '';
                throw new OidcException(($error === 'access_denied') ? 'denied' : 'idp', "Der Identity Provider meldet: $error $description");
            }
            $session = ($cookie === null) ? null : Http::verifyJsonWebToken($cookie, $config->getOidcStateKey());
            $state = $_GET['state'] ?? null;
            $code = $_GET['code'] ?? null;
            if (($session === null) || !isset($session->exp, $session->state, $session->nonce, $session->verifier) || ($session->exp < TimeUtils::timestamp())) {
                throw new OidcException('state', 'Das Cookie für den Anmeldevorgang fehlt oder ist abgelaufen.');
            }
            if (!is_string($state) || !hash_equals($session->state, $state) || !is_string($code) || ($code === '')) {
                throw new OidcException('state', 'Der Parameter state stimmt nicht oder der Code fehlt.');
            }

            $identity = (new OidcClient($oidc, $config))->authenticate($code, $session->verifier, $session->nonce);
            $identity->pruefeErforderlicheClaims();
            $lehrer = $this->findeOidcLehrer($db, $identity);
        } catch (OidcException $e) {
            $this->exitOidcError($oidc, $e);
        }

        $exp = TimeUtils::timestamp() + $config->getLifetimeOidcLoginToken();
        Http::setEndpointCookie(self::OIDC_LOGIN_COOKIE, $auth->createOidcLoginToken($lehrer->id), $exp, '/api/login_oidc', $secure);
        Http::exit302Found($oidc->getAppUrl().'?sso=ok');
    }


    /**
     * Bestimmt die Lehrkraft zu einer über OpenID Connect angemeldeten Identität. Liefert der Identity Provider
     * eine SchILD-ID und gibt es dazu eine Lehrkraft, so hat diese Vorrang. Sonst wird über die dienstliche
     * E-Mail-Adresse zugeordnet, die genau einer Lehrkraft gehören muss.
     *
     * @param Database $db              die Datenbank-Verbindung
     * @param OidcIdentity $identity    die geprüfte Identität
     *
     * @return object die Lehrkraft
     *
     * @throws OidcException wenn keine eindeutige Lehrkraft gefunden wird
     */
    private function findeOidcLehrer(Database $db, OidcIdentity $identity): object {
        $id = $identity->getSchildId();
        if ($id !== null) {
            $lehrer = $db->getENMLehrerByID($id);
            if ($lehrer !== null) {
                return $lehrer;
            }
            error_log("WeNoM OpenID Connect: Zur SchILD-ID $id gibt es keine Lehrkraft, es wird über die E-Mail-Adresse zugeordnet.");
        }
        $email = $identity->getEmail();
        $lehrer = $db->getENMLehrerByEmail($email);
        if ($lehrer === null) {
            throw new OidcException('unknown_user', "Zu der E-Mail-Adresse $email gibt es keine Lehrkraft in WeNoM.");
        }
        if (!$db->checkENMLehrerByEmail($email)) {
            throw new OidcException('ambiguous_user', "Die E-Mail-Adresse $email ist mehreren Lehrkräften zugeordnet.");
        }
        return $lehrer;
    }


    /**
     * Gibt nach der Anmeldung über OpenID Connect das Access-Token für den Client zurück. Das einmalig verwendbare
     * Token aus dem Cookie wurde bereits geprüft und ist danach ungültig.
     *
     * @param Config $config   die Konfiguration
     * @param ENMAuth $auth    die Klasse für Authentifizierung
     * @param object $lehrer   das authentifizierte Lehrer-Objekt
     */
    private function loginOidc(Config $config, ENMAuth $auth, object $lehrer): void {
        $oidc = OidcConfig::load($config);
        Http::setEndpointCookie(self::OIDC_LOGIN_COOKIE, '', 0, '/api/login_oidc', ($oidc === null) || $this->isSecureCookie($oidc));
        $jwt = $auth->createJsonWebToken($config->getClientSessionKey(), $lehrer->id, $config->getLifetimeAccessToken());
        if ($jwt === false) {
            Http::exit500("Fehler beim Generieren des Access-Tokens.");
        }
        // Der Client kennt den Benutzernamen bei SSO nicht, daher wird die dienstliche E-Mail-Adresse mitgeliefert
        $data = json_decode($jwt, true);
        $data['user'] = $lehrer->eMailDienstlich ?? '';
        Http::exit200OKJson(json_encode($data, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE));
    }


    /**
     * Gibt an, ob die Cookies bei der Anmeldung über OpenID Connect nur über HTTPS gesendet werden. Das wird
     * aus der konfigurierten Redirect-URI bestimmt, da WeNoM oft hinter einem Proxy betrieben wird.
     *
     * @param OidcConfig $oidc   die OpenID-Connect-Konfiguration
     *
     * @return bool true bei einer https-Adresse
     */
    private function isSecureCookie(OidcConfig $oidc): bool {
        return parse_url($oidc->redirectUri, PHP_URL_SCHEME) === 'https';
    }


    /**
     * Schreibt den Fehler in das Fehlerprotokoll und leitet den Browser mit dem Fehlercode zum WeNoM-Client zurück.
     *
     * @param OidcConfig $oidc     die OpenID-Connect-Konfiguration
     * @param OidcException $e     der Fehler
     */
    private function exitOidcError(OidcConfig $oidc, OidcException $e): never {
        // Steuerzeichen entfernen, die Meldung kann Text des Identity Providers aus der URL enthalten
        $message = mb_substr(preg_replace('/[\x00-\x1F\x7F]+/u', ' ', $e->getMessage()) ?? '', 0, 500);
        error_log('WeNoM OpenID Connect ('.$e->errorCode.'): '.$message);
        Http::exit302Found($oidc->getAppUrl().'?sso_error='.urlencode($e->errorCode));
    }


    /**
     * Loggt den Lehrer aus. Die Token-Version wurde bei korrektem JWT-Token bereits erhöht. Hier werden
     * dann die Cookies gelöscht.
     *
     * @param Config $config   die Konfiguration
     */
    private function logout(Config $config): void {
        // Entferne den Hardened Cookie beim Client, dadurch, das der Ablauf in die Vergangenheit gesetzt wird
        if ($config->getUseHardenedCookies()) {
            Http::setHardenedCookie($config->getHardenedCookieName(), '', time() - 3600, Http::isTrustedConnection($config->getTrustedProxies()));
        }

        Http::exit204NoContent();
    }


    /**
     * Prüft, ob eine SMTP-Client-Konfiguration vorhanden ist oder nicht.
     *
     * @param Database $db   die Datenbank-Verbindung
     */
    private function checkSmtp(Database $db): void {
        $smtpClient = $db->getSMTPClient();
        $isValid = ($smtpClient !== null);
        Http::exit200OKJson(json_encode(['isValid' => $isValid]));
    }


    /**
     * Endpunkt zur Anforderung eines neuen Passworts für Lehrer.
     *
     * @param Database $db die Datenbank-Verbindung
     */
    private function createPwt(Database $db): void {
        // Lehrerdaten aus der Datenbank lesen
        $data = Http::getBodyJsonObject();
        $eMailDienstlich = $data->eMailDienstlich ?? null;

        // Überprüfen, ob die erforderlichen Daten vorhanden sind
        if (empty($eMailDienstlich)) {
            Http::exit400BadRequest(json_encode(['fehler' => 'Die Dienst-E-Mail ist erforderlich.']));
        }

        // Lehrerdaten anhand der E-Mail-Adresse holen
        if (!$db->checkENMLehrerByEmail($eMailDienstlich)) {
            http_response_code(409);
            echo json_encode(['fehler' => 'Mehrere Lehrer mit dieser E-Mail-Adresse gefunden.']);
            exit;
        }

        $lehrerDaten = $db->getENMLehrerByEmail($eMailDienstlich);
        $lehrerId = $lehrerDaten->id;

        // Abbrechen, wenn das Token noch gültig ist
        if ($db->isENMLehrerTokenValid($lehrerId)) {
            // Token ist noch gültig
            http_response_code(429);
            echo json_encode(['error' => 'Es wurde bereits eine E-Mail zum Zurücksetzen des Passworts versendet. Bitte warten Sie, bevor Sie es erneut versuchen.']);
            exit;
        }

        // Token in DB speichern/aktualisieren
        $token = $db->writeENMLehrerToken($lehrerId);

        // Email Attribute setzen
        $to = $eMailDienstlich;
        $subject = 'WeNoM - neue Passwortanforderung';
        $body = "Sie haben ein neues Passwort für Ihr WeNoM-Account angefordert. \r\n";
        $body .= "Ihr Passwort-Token: " . $token;

        // SMTP-Client prüfen
        $smtpClient = $db->getSMTPClient();
        if ($smtpClient !== null) {
            // und E-Mail versenden ...
            $smtpClient->setEmail($to, $subject, $body);
            $smtpClient->sendEmail();
        }

        Http::exit204NoContent();
    }


    /**
     * Führt ein Refresh des Access Tokens aus und gib den neuen Access-Token in der Response zurück.
     *
     * @param Config $config   die Konfiguration
     * @param ENMAuth $auth    die Klasse für Authentifizierung
     * @param object $lehrer   die Daten zum Lehrer
     */
    private function refreshToken(Config $config, ENMAuth $auth, object $lehrer): void {
        $jwt = $auth->createJsonWebToken($config->getClientSessionKey(), $lehrer->id, $config->getLifetimeAccessToken());
        if ($jwt === false) {
            Http::exit500("Fehler beim Generieren des neuen Access-Tokens.");
        }
        Http::exit200OKJson($jwt);
    }


    /**
     * Setzt das Passwort eines Lehrers mithilfe eines Tokens zurück.
     *
     * @param Database $db die Datenbank-Verbindung
     */
    private function resetPassword(Database $db): void {
        // Lehrerdaten aus der Datenbank lesen
        $data = Http::getBodyJsonObject();
        $eMailDienstlich = $data->eMailDienstlich ?? null;
        $password = $data->password ?? null;
        $token = $data->token ?? null;

        // Überprüfen, ob die erforderlichen Daten vorhanden sind
        if (empty($eMailDienstlich) || empty($password) || empty($token)) {
            http_response_code(400);
            echo json_encode(['fehler' => 'Die Dienst-E-Mail und das Passwort sind erforderlich.']);
            exit;
        }

        // Gültigkeit des Tokens prüfen (Dauer und Token vorhanden)
        if (!$db->isENMLehrerTokenValid($token)) {
            http_response_code(409);
            echo json_encode(['fehler' => 'Der Token ist nicht gültig.']);
            exit;
        }

        // Passwort validieren
        if (!Config::validatePassword($password)) {
            http_response_code(409);
            echo json_encode(['fehler' => 'Das Passwort entspricht nicht den Konventionen.']);
            exit;
        }

        // Lehrerdaten anhand der E-Mail-Adresse holen
        if (!$db->checkENMLehrerByEmail($eMailDienstlich)) {
            http_response_code(409);
            echo json_encode(['fehler' => 'Mehrere Lehrer mit dieser E-Mail-Adresse gefunden.']);
            exit;
        }

        // Erstelle einen Patch für den Patch-Manager
        $lehrerDaten = $db->getENMLehrerByEmail($eMailDienstlich);
        $lehrerId = $lehrerDaten->id;
        $passwordHash = password_hash($password, PASSWORD_DEFAULT);
        $lehrerPatch = (object)[
            'id' => $lehrerId,
            'passwordHash' => $passwordHash,
            'tsPasswordHash' => TimeUtils::now(),
        ];

        // Daten in die Datenbank zurückschreiben
        PatchManager::patchENMLehrerPassword($db->conn, $lehrerDaten, $lehrerPatch);
        $db->deleteENMLehrerToken($lehrerId);

        Http::exit204NoContent();
    }


    /**
     * Liefere die gesamte Konfiguration - benutzerspezifisch und global zurück.
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function getClientConfig(Database $db, object $lehrer): void {
        Http::exit200OKJson(Database::getClientConfig($db->conn, $lehrer->id));
    }

    /**
     * Setze einen Eintrag bei der benutzerspezifischen Konfiguration.
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function putClientConfig(Database $db, object $lehrer): void {
        $obj = Http::getBodyJsonObject();
        if (!property_exists($obj, "key") || !property_exists($obj, "value")) {
            Http::exit400BadRequest("Fehlerhafte Anfrage: Es muss ein Schlüsselwert angegeben sein und ein Wert muss entweder gültig gesetzt oder explizit null für ein Entfernen des Eintrags sein.");
        }
        $keytype = gettype($obj->key);
        if (strcmp($keytype, "string") !== 0) {
            Http::exit400BadRequest("Fehlerhafte Anfrage: Der Schlüsselwert muss eine Zeichenkette sein.");
        }
        $valuetype = gettype($obj->value);
        if ((strcmp($valuetype, "string") !== 0) && (strcmp($valuetype, "NULL") !== 0)) {
            Http::exit400BadRequest("Fehlerhafte Anfrage: Der Wert muss entweder eine Zeichenkette oder NULL sein.");
        }
        $db->putClientUserConfig($lehrer->id, $obj->key, $obj->value);
        Http::exit204NoContent();
    }


    /**
     * Liefert die gefilterten ENM-Daten für den angemeldeten Lehrer als GZip.
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function getDaten(Database $db, object $lehrer): void {
        // Prüfung, GZip-Komprimierung unterstützt wird. Das wird von /api/daten gefordert
        if (!Http::checkAcceptGZipEncoding()) {
            Http::exit400BadRequest("Der Client unterstützt laut Header (accept-encoding) keine GZip-Komprimierung.");
        }

        $idLehrerFunktion = filter_input(INPUT_GET, 'funktion', FILTER_VALIDATE_INT, array('options' => array(
           'min_range' => ENMLehrerFunktion::FACHLEHRER->value,
           'max_range' => ENMLehrerFunktion::SCHULLEITUNG->value
        )));
        if ($idLehrerFunktion === false) {
            Http::exit400BadRequest("Die übergebene Lehrerfunktion wird nicht unterstützt.");
        }
        if ($idLehrerFunktion === null) {
            $idLehrerFunktion = ENMLehrerFunktion::FACHLEHRER->value;
        }
        $lehrerFunktion = ENMLehrerFunktion::from($idLehrerFunktion);

        // 2. Daten über den Manager abrufen
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        if (!$enmDatenManager->pruefeLehrerfunktion($lehrer, $lehrerFunktion)) {
            Http::exit400BadRequest("Die Lehrerfunktion passt nicht zu dem angemeldeten Lehrer.");
        }
        $content = $enmDatenManager->getENMDatenForLehrer($lehrer, $lehrerFunktion);

        // 3. Export via Http-Helper (nutzt intern gzencode($data, 5))
        Http::exit200OKGZipJson($content);
    }


    /**
     * Aktualisiert Schüler-Ankreuzkompetenzen
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function patchAnkreuzkompetenz(Database $db, object $lehrer): void {
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        $patchManager = new PatchManager($enmDatenManager);

        $patch = Http::getBodyJsonObject();
        $patchManager->patchENMSchuelerAnkreuzkompetenzen($lehrer, $patch);
        Http::exit204NoContent();
    }

    /**
     * Aktualisiert Schülerbemerkungen (ASV, AUE, ZB, etc.)
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function patchBemerkungen(Database $db, object $lehrer): void {
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        $patchManager = new PatchManager($enmDatenManager);
        $patch = Http::getBodyJsonObject();
        $patchManager->patchENMSchuelerBemerkungen($lehrer, $patch->id, $patch->patch);
        Http::exit204NoContent();
    }

    /**
     * Aktualisiert Schüler-Leistungsdaten (Noten, Fehlstunden, Bemerkungen).
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function patchLeistung(Database $db, object $lehrer): void {
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        $patchManager = new PatchManager($enmDatenManager);
        $patch = Http::getBodyJsonObject();
        $patchManager->patchENMLeistung($lehrer, $patch);
        Http::exit204NoContent();
    }

    /**
     * Aktualisiert Schüler-Lernabschnittsdaten (Gesamt-Fehlstunden).
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function patchLernabschnitt(Database $db, object $lehrer): void {
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        $patchManager = new PatchManager($enmDatenManager);
        $patch = Http::getBodyJsonObject();
        $patchManager->patchENMSchuelerLernabschnitt($lehrer, $patch);
        Http::exit204NoContent();
    }

    /**
     * Aktualisiert Schüler-Teilleistungsdaten (Noten, Art, Datum, Bemerkung).
     *
     * @param Database $db      die Datenbank-Verbindung
     * @param object   $lehrer  das authentifizierte Lehrer-Objekt
     */
    private function patchTeilleistung(Database $db, object $lehrer): void {
        $enmDatenManager = ENMDatenManager::createFromDatabase($db);
        $patchManager = new PatchManager($enmDatenManager);
        $patch = Http::getBodyJsonObject();
        $patchManager->patchENMTeilleistung($lehrer, $patch);
        Http::exit204NoContent();
    }

}
