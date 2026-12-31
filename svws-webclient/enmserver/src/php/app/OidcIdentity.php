<?php

namespace wenom;

/**
 * Diese Klasse enthält die geprüften Claims eines über OpenID Connect angemeldeten Benutzers und liest daraus
 * die Merkmale, über welche der Benutzer einem Datensatz aus SchILD zugeordnet wird: die SchILD-ID und die
 * E-Mail-Adresse. Welche Claims das sind, legt die OidcConfig fest. Die Suche des Datensatzes selbst ist Sache
 * der jeweiligen Anwendung (z.B. Lehrkräfte in WeNoM).
 */
class OidcIdentity {

    // Die geprüften Claims aus dem ID-Token, ggf. ergänzt um die Userinfo-Daten
    public readonly object $claims;

    // Die OpenID-Connect-Konfiguration
    private OidcConfig $oidc;


    /**
     * Erstellt die Identität aus den geprüften Claims.
     *
     * @param object $claims       die geprüften Claims
     * @param OidcConfig $oidc     die OpenID-Connect-Konfiguration
     */
    public function __construct(object $claims, OidcConfig $oidc) {
        $this->claims = $claims;
        $this->oidc = $oidc;
    }


    /**
     * Gibt den Wert eines Claims zurück. Verschachtelte Claims werden mit Punkten angegeben,
     * z.B. "schild.id" für {"schild": {"id": 42}}.
     *
     * @param string $path   der Name des Claims
     *
     * @return mixed der Wert oder null, wenn der Claim fehlt
     */
    public function getClaim(string $path): mixed {
        $value = $this->claims;
        foreach (explode('.', $path) as $name) {
            if (!is_object($value) || !isset($value->$name)) {
                return null;
            }
            $value = $value->$name;
        }
        return $value;
    }


    /**
     * Prüft die in requiredClaims konfigurierten Claims. Ein Claim passt, wenn sein Wert einem der erlaubten Werte
     * entspricht, bei einer Liste einer ihrer Einträge, bei einem Objekt einer seiner Schlüssel.
     *
     * @throws OidcException wenn ein Claim fehlt oder nicht passt
     */
    public function pruefeErforderlicheClaims(): void {
        foreach ($this->oidc->requiredClaims as $name => $allowed) {
            $value = $this->getClaim($name);
            $present = match (true) {
                is_object($value) => array_map('strval', array_keys((array) $value)),
                is_array($value) => array_map(fn($v) => is_scalar($v) ? (string) $v : '', $value),
                is_scalar($value) => [(string) $value],
                default => [],
            };
            if (count(array_intersect($allowed, $present)) === 0) {
                throw new OidcException('not_allowed', "Der Claim '$name' fehlt oder hat keinen erlaubten Wert.");
            }
        }
    }


    /**
     * Gibt die SchILD-ID aus dem konfigurierten Claim zurück. Erlaubt sind eine positive Ganzzahl oder ein Text,
     * der nur aus Ziffern besteht.
     *
     * Ein ungültiger Wert wird protokolliert und wie ein fehlender Claim behandelt, damit die Zuordnung
     * über die E-Mail-Adresse weiterhin möglich ist.
     *
     * @return int | null die SchILD-ID oder null, wenn kein Claim konfiguriert ist, er fehlt oder ungültig ist
     */
    public function getSchildId(): ?int {
        if ($this->oidc->schildIdClaim === null) {
            return null;
        }
        $value = $this->getClaim($this->oidc->schildIdClaim);
        if (($value === null) || ($value === '')) {
            return null;
        }
        if (is_string($value) && (preg_match('/^\s*\d{1,18}\s*$/', $value) === 1)) {
            $value = (int) trim($value);
        }
        if (!is_int($value) || ($value <= 0)) {
            error_log("OpenID Connect: Der Claim '{$this->oidc->schildIdClaim}' enthält keine gültige SchILD-ID und wird ignoriert.");
            return null;
        }
        return $value;
    }


    /**
     * Gibt die E-Mail-Adresse aus dem konfigurierten Claim zurück. Beim Claim "email" muss der Identity Provider
     * die Adresse als bestätigt melden (email_verified), sofern das nicht abgeschaltet ist.
     *
     * @return string die E-Mail-Adresse
     *
     * @throws OidcException wenn die Adresse fehlt oder nicht bestätigt ist
     */
    public function getEmail(): string {
        $claimName = $this->oidc->emailClaim;
        $email = $this->getClaim($claimName);
        if (!is_string($email) || (trim($email) === '')) {
            throw new OidcException('no_email', "Der Claim '$claimName' ist weder im ID-Token noch in den Userinfo-Daten enthalten.");
        }
        if (($claimName === 'email') && $this->oidc->requireEmailVerified) {
            $verified = $this->claims->email_verified ?? false;
            if (($verified !== true) && ($verified !== 'true')) {
                throw new OidcException('no_email', 'Die E-Mail-Adresse ist beim Identity Provider nicht bestätigt (email_verified).');
            }
        }
        return trim($email);
    }

}
