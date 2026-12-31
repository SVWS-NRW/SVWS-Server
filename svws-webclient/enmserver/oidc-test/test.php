<?php
// End-to-end test of the OpenID Connect login against the mock IdP.
$W = 'http://127.0.0.1:9000'; $DB = __DIR__.'/app/db'; $IDP = __DIR__.'/idpdata';
$fails = 0;
function req($method, $url, $headers = [], $body = null) {
    $ch = curl_init($url);
    curl_setopt_array($ch, [CURLOPT_CUSTOMREQUEST => $method, CURLOPT_HTTPHEADER => $headers, CURLOPT_RETURNTRANSFER => true, CURLOPT_HEADER => true]);
    if ($body !== null) curl_setopt($ch, CURLOPT_POSTFIELDS, $body);
    $r = curl_exec($ch); $hs = curl_getinfo($ch, CURLINFO_HEADER_SIZE); $status = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    $head = substr($r, 0, $hs); $cookies = []; $loc = null;
    foreach (explode("\r\n", $head) as $l) {
        if (stripos($l, 'Set-Cookie:') === 0) { [$nv] = explode(';', trim(substr($l, 11))); [$n, $v] = explode('=', $nv, 2); $cookies[$n] = ['value' => $v, 'raw' => trim(substr($l, 11))]; }
        if (stripos($l, 'Location:') === 0) $loc = trim(substr($l, 9));
    }
    return ['status' => $status, 'loc' => $loc, 'cookies' => $cookies, 'body' => substr($r, $hs)];
}
function check($name, $cond, $info = '') { global $fails; echo ($cond ? "ok   " : "FAIL ")."$name".($cond ? '' : "  -> $info")."\n"; if (!$cond) $fails++; }
function setMode($m) { global $IDP; @mkdir($IDP); file_put_contents("$IDP/mode.json", json_encode($m)); }
function setOidc($o) { global $DB; if ($o === null) { @unlink("$DB/oidc.json"); return; } file_put_contents("$DB/oidc.json", json_encode($o + [
    'issuer' => 'http://127.0.0.1:9100/', 'clientId' => 'wenom-client', 'clientSecret' => 'geheim', 'redirectUri' => 'http://127.0.0.1:9000/api/oidc_callback'])); }

// Runs the browser flow up to the redirect back to the client
function sso($stateOverride = null, $dropStateCookie = false) {
    global $W;
    $r1 = req('GET', "$W/api/oidc_start");
    if ($r1['status'] !== 302) return ['step' => 'start', 'r' => $r1];
    $r2 = req('GET', $r1['loc']);
    $cb = $r2['loc'];
    if ($stateOverride !== null) $cb = preg_replace('/state=[^&]+/', 'state='.$stateOverride, $cb);
    $hdr = $dropStateCookie ? [] : ['Cookie: WeNoM-OIDC-State='.$r1['cookies']['WeNoM-OIDC-State']['value']];
    $r3 = req('GET', $cb, $hdr);
    return ['step' => 'callback', 'start' => $r1, 'r' => $r3];
}

// 0. without oidc.json nothing changes
setOidc(null);
$r = req('GET', "$W/api/oidc_config");
check('oidc_config ohne Datei: deaktiviert', $r['status'] === 200 && json_decode($r['body'])->enabled === false && json_decode($r['body'])->passwordLogin === true, $r['body']);
check('oidc_start ohne Datei: 404', req('GET', "$W/api/oidc_start")['status'] === 404);
$basic = 'Authorization: Basic '.base64_encode('doppelt@schule.test:kennwort-sehr-lang-123');
$r = req('POST', "$W/api/login", [$basic]);
check('Kennwort-Login ohne OIDC weiter möglich', $r['status'] === 200 && isset(json_decode($r['body'])->token), $r['status'].' '.$r['body']);

// 1. success, email via userinfo (ZITADEL without "User Info inside ID Token"), teacher with TOTP
setOidc(['buttonLabel' => 'Mit Schulkonto anmelden']); setMode([]);
$r = req('GET', "$W/api/oidc_config"); $c = json_decode($r['body']);
check('oidc_config aktiv', $c->enabled === true && $c->buttonLabel === 'Mit Schulkonto anmelden' && $c->passwordLogin === true, $r['body']);
$s = sso();
$start = $s['start'];
check('start: Weiterleitung mit PKCE S256', str_contains($start['loc'], 'code_challenge_method=S256') && str_contains($start['loc'], 'nonce='), $start['loc']);
check('start: State-Cookie HttpOnly, Lax, Pfad Callback', str_contains($start['cookies']['WeNoM-OIDC-State']['raw'], 'HttpOnly') && str_contains($start['cookies']['WeNoM-OIDC-State']['raw'], 'SameSite=Lax') && str_contains($start['cookies']['WeNoM-OIDC-State']['raw'], 'path=/api/oidc_callback'), $start['cookies']['WeNoM-OIDC-State']['raw']);
check('callback: zurück mit sso=ok', $s['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok', $s['r']['loc'].' '.$s['r']['body']);
$login = $s['r']['cookies']['WeNoM-OIDC-Login']['value'] ?? null;
check('callback: Login-Cookie gesetzt', $login !== null);
$r = req('POST', "$W/api/login_oidc", ["Cookie: WeNoM-OIDC-Login=$login"]);
$tok = json_decode($r['body'])->token ?? null;
check('login_oidc: Access-Token ohne TOTP', $r['status'] === 200 && $tok !== null && json_decode($r['body'])->id === 1, $r['status'].' '.$r['body']);
$r = req('GET', "$W/api/clientconfig", ["Authorization: Bearer $tok"]);
check('Access-Token gilt für die API', $r['status'] === 200, $r['status'].' '.$r['body']);
$r = req('POST', "$W/api/login_oidc", ["Cookie: WeNoM-OIDC-Login=$login"]);
check('login_oidc: Token nur einmal verwendbar', $r['status'] === 401, $r['status']);
$r = req('POST', "$W/api/login_oidc");
check('login_oidc ohne Cookie: 401', $r['status'] === 401, $r['status'].' '.$r['body']);

// 2. error cases
$cases = [
    ['State manipuliert', [], fn() => sso('falsch'), 'state'],
    ['State-Cookie fehlt', [], fn() => sso(null, true), 'state'],
    ['Signatur manipuliert', ['tamper' => true], fn() => sso(), 'token'],
    ['alg none', ['alg' => 'none'], fn() => sso(), 'token'],
    ['falscher Nonce', ['wrongNonce' => true], fn() => sso(), 'token'],
    ['falsche Audience', ['wrongAud' => true], fn() => sso(), 'token'],
    ['abgelaufen', ['expired' => true], fn() => sso(), 'token'],
    ['unbekannte Lehrkraft', ['email' => 'fremd@schule.test'], fn() => sso(), 'unknown_user'],
    ['E-Mail doppelt', ['email' => 'doppelt@schule.test'], fn() => sso(), 'ambiguous_user'],
    ['E-Mail nicht bestätigt', ['emailVerified' => false], fn() => sso(), 'no_email'],
];
foreach ($cases as [$name, $mode, $fn, $code]) {
    setMode($mode); $s = $fn();
    check("Fehler: $name -> $code", $s['r']['loc'] === "http://127.0.0.1:9000/?sso_error=$code" && !isset($s['r']['cookies']['WeNoM-OIDC-Login']), ($s['r']['loc'] ?? '').' '.$s['r']['status']);
}

// 3. ES256 and email directly in the ID token, case-insensitive
setMode(['alg' => 'ES256', 'emailInIdToken' => true, 'email' => 'Lehrer@Schule.TEST']);
$s = sso();
check('ES256 + E-Mail im ID-Token', $s['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok', ($s['r']['loc'] ?? '').' '.$s['r']['body']);

// 4. disable password login
setOidc(['passwordLogin' => false]); setMode([]);
check('oidc_config: passwordLogin false', json_decode(req('GET', "$W/api/oidc_config")['body'])->passwordLogin === false);
check('login mit Kennwort: 403', req('POST', "$W/api/login", [$basic])['status'] === 403);
check('create_pwt: 403', req('POST', "$W/api/create_pwt", ['Content-Type: application/json'], '{"eMailDienstlich":"lehrer@schule.test"}')['status'] === 403);
check('SSO weiter möglich', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok');

// 5. invalid configuration
setOidc(['redirectUri' => 'http://127.0.0.1:9000/falsch']);
check('falsche redirectUri: 500 ohne Pfad und Details', ($r = req('GET', "$W/api/oidc_start"))['status'] === 500 && str_contains($r['body'], 'Fehlerprotokoll') && !str_contains($r['body'], '/db/'), $r['body']);

// 6. matching via SchILD ID (configurable claim, takes precedence, otherwise email)
function ssoLehrerId() {
    global $W;
    $s = sso();
    if (($s['r']['loc'] ?? '') !== 'http://127.0.0.1:9000/?sso=ok') return $s['r']['loc'] ?? ('Status '.$s['r']['status']);
    $r = req('POST', "$W/api/login_oidc", ['Cookie: WeNoM-OIDC-Login='.$s['r']['cookies']['WeNoM-OIDC-Login']['value']]);
    return json_decode($r['body'])->id ?? $r['body'];
}
setOidc([]);
setMode(['schildId' => 4]);
check('ohne schildIdClaim wird die ID ignoriert (E-Mail -> 1)', ($v = ssoLehrerId()) === 1, var_export($v, true));
setOidc(['schildIdClaim' => 'schild_id']);
$idCases = [
    ['ID über Userinfo, Lehrkraft ohne E-Mail', ['schildId' => 4, 'email' => null], 4],
    ['ID als Text im ID-Token hat Vorrang vor E-Mail', ['schildId' => '4', 'schildIdInIdToken' => true, 'emailInIdToken' => true], 4],
    ['ID löst doppelte E-Mail auf', ['schildId' => 2, 'email' => 'doppelt@schule.test'], 2],
    ['unbekannte ID -> E-Mail', ['schildId' => 99], 1],
    ['ungültige ID -> E-Mail', ['schildId' => 'abc'], 1],
    ['negative ID -> E-Mail', ['schildId' => -4], 1],
    ['ID-Claim fehlt -> E-Mail', [], 1],
    ['unbekannte ID und E-Mail', ['schildId' => 99, 'email' => 'fremd@schule.test'], 'http://127.0.0.1:9000/?sso_error=unknown_user'],
    ['unbekannte ID, keine E-Mail', ['schildId' => 99, 'email' => null], 'http://127.0.0.1:9000/?sso_error=no_email'],
    ['ID passt, E-Mail nicht bestätigt', ['schildId' => 4, 'emailVerified' => false], 4],
];
foreach ($idCases as [$name, $mode, $expected]) {
    setMode($mode);
    check("SchILD-ID: $name", ($v = ssoLehrerId()) === $expected, var_export($v, true));
}
setOidc(['schildIdClaim' => 'schild.id']); setMode(['schildId' => 4, 'schildIdNested' => true, 'email' => null]);
check('SchILD-ID: verschachtelter Claim schild.id', ($v = ssoLehrerId()) === 4, var_export($v, true));
setOidc(['schildIdClaim' => '']);
check('schildIdClaim leer: 500', req('GET', "$W/api/oidc_start")['status'] === 500);

// 7. prompt, azp, requiredClaims
setOidc(['prompt' => 'login']); setMode([]);
$s = sso();
check('prompt=login wird an den IdP übergeben', str_contains($s['start']['loc'], 'prompt=login') && $s['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok', $s['start']['loc']);
setOidc(['prompt' => 'none']);
check('prompt none: 500', req('GET', "$W/api/oidc_start")['status'] === 500);
setOidc([]);
setMode(['azp' => 'anderer-client']);
check('azp passt nicht -> token', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso_error=token');
setMode(['azp' => 'wenom-client']);
check('azp passt', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok');
setOidc(['requiredClaims' => ['org_id' => 'schule']]);
setMode(['extraClaims' => ['org_id' => 'schule']]);
check('requiredClaims: Wert passt', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok');
setMode(['extraClaims' => ['org_id' => 'eltern']]);
check('requiredClaims: falscher Wert -> not_allowed', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso_error=not_allowed');
setMode([]);
check('requiredClaims: Claim fehlt -> not_allowed', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso_error=not_allowed');
setOidc(['requiredClaims' => ['roles' => ['lehrer', 'admin']]]);
setMode(['extraClaims' => ['roles' => ['lehrer' => ['123' => 'schule']]]]);
check('requiredClaims: Rolle als Objekt-Schlüssel', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso=ok');
setMode(['extraClaims' => ['roles' => ['schueler' => ['123' => 'schule']]]]);
check('requiredClaims: falsche Rolle -> not_allowed', sso()['r']['loc'] === 'http://127.0.0.1:9000/?sso_error=not_allowed');
setOidc(['requiredClaims' => ['roles' => []]]);
check('requiredClaims leer: 500', req('GET', "$W/api/oidc_start")['status'] === 500);
setOidc([]); setMode([]);
$r = req('GET', "$W/api/oidc_callback?error=x&error_description=".rawurlencode("a\nFAKE LOG LINE"), ['Cookie: WeNoM-OIDC-State=x']);
check('IdP-Fehler -> idp', $r['loc'] === 'http://127.0.0.1:9000/?sso_error=idp', $r['loc']);

echo $fails === 0 ? "\nALLE TESTS OK\n" : "\n$fails FEHLGESCHLAGEN\n";
exit($fails === 0 ? 0 : 1);
