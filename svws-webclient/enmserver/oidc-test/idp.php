<?php
// Mock OpenID provider for the tests. Behaviour is controlled via idpdata/mode.json.
$dir = __DIR__.'/idpdata';
@mkdir($dir);
$mode = json_decode(@file_get_contents($dir.'/mode.json') ?: '{}', true) + [
    'email' => 'lehrer@schule.test', 'emailInIdToken' => false, 'emailVerified' => true,
    'alg' => 'RS256', 'tamper' => false, 'wrongNonce' => false, 'wrongAud' => false, 'expired' => false,
    'schildId' => null, 'schildIdInIdToken' => false, 'schildIdNested' => false,
    'extraClaims' => [], 'azp' => null,
];
function schild_claims($mode) {
    if ($mode['schildId'] === null) return [];
    return $mode['schildIdNested'] ? ['schild' => ['id' => $mode['schildId']]] : ['schild_id' => $mode['schildId']];
}
$issuer = 'http://127.0.0.1:9100';
function b64u($d) { return rtrim(strtr(base64_encode($d), '+/', '-_'), '='); }
function key_for($alg, $dir) {
    $f = "$dir/key-$alg.pem";
    if (!file_exists($f)) {
        $k = ($alg === 'ES256') ? openssl_pkey_new(['private_key_type' => OPENSSL_KEYTYPE_EC, 'curve_name' => 'prime256v1'])
                                : openssl_pkey_new(['private_key_type' => OPENSSL_KEYTYPE_RSA, 'private_key_bits' => 2048]);
        openssl_pkey_export($k, $pem); file_put_contents($f, $pem);
    }
    return openssl_pkey_get_private(file_get_contents($f));
}
function jwk($alg, $dir) {
    $d = openssl_pkey_get_details(key_for($alg, $dir));
    if ($alg === 'ES256') return ['kty' => 'EC', 'crv' => 'P-256', 'kid' => 'k-es', 'use' => 'sig', 'x' => b64u($d['ec']['x']), 'y' => b64u($d['ec']['y'])];
    return ['kty' => 'RSA', 'kid' => 'k-rs', 'use' => 'sig', 'n' => b64u($d['rsa']['n']), 'e' => b64u($d['rsa']['e'])];
}
function sign($claims, $mode, $dir) {
    $alg = $mode['alg'];
    if ($alg === 'none') { return b64u(json_encode(['alg' => 'none'])).'.'.b64u(json_encode($claims)).'.'; }
    $h = b64u(json_encode(['alg' => $alg, 'typ' => 'JWT', 'kid' => $alg === 'ES256' ? 'k-es' : 'k-rs']));
    $p = b64u(json_encode($claims));
    openssl_sign("$h.$p", $sig, key_for($alg, $dir), OPENSSL_ALGO_SHA256);
    if ($alg === 'ES256') { // DER -> r||s
        $off = 3 + (ord($sig[1]) & 0x80 ? 1 : 0); $rl = ord($sig[$off]); $r = substr($sig, $off + 1, $rl);
        $sl = ord($sig[$off + 2 + $rl]); $s = substr($sig, $off + 3 + $rl, $sl);
        $sig = str_pad(ltrim($r, "\0"), 32, "\0", STR_PAD_LEFT).str_pad(ltrim($s, "\0"), 32, "\0", STR_PAD_LEFT);
    }
    if ($mode['tamper']) { $sig[5] = chr(ord($sig[5]) ^ 1); }
    return "$h.$p.".b64u($sig);
}
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
header('Content-Type: application/json');
switch ($path) {
    case '/.well-known/openid-configuration':
        echo json_encode(['issuer' => $issuer, 'authorization_endpoint' => "$issuer/authorize", 'token_endpoint' => "$issuer/token",
            'userinfo_endpoint' => "$issuer/userinfo", 'jwks_uri' => "$issuer/jwks"], JSON_UNESCAPED_SLASHES); break;
    case '/jwks':
        echo json_encode(['keys' => [jwk('RS256', $dir), jwk('ES256', $dir)]]); break;
    case '/authorize':
        $code = bin2hex(random_bytes(8));
        file_put_contents("$dir/code-$code.json", json_encode($_GET));
        header('Location: '.$_GET['redirect_uri'].'?code='.$code.'&state='.urlencode($_GET['state']), true, 302); break;
    case '/token':
        parse_str(file_get_contents('php://input'), $body);
        $auth = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
        if ($auth !== 'Basic '.base64_encode('wenom-client:geheim')) { http_response_code(401); echo '{"error":"invalid_client"}'; break; }
        $f = "$dir/code-".basename($body['code'] ?? '').".json";
        if (!file_exists($f)) { http_response_code(400); echo '{"error":"invalid_grant"}'; break; }
        $req = json_decode(file_get_contents($f), true); unlink($f);
        if (b64u(hash('sha256', $body['code_verifier'], true)) !== $req['code_challenge'] || $body['redirect_uri'] !== $req['redirect_uri']) {
            http_response_code(400); echo '{"error":"invalid_grant","error_description":"pkce"}'; break;
        }
        $now = time();
        $claims = ['iss' => $issuer, 'sub' => 'user-1', 'aud' => $mode['wrongAud'] ? 'other' : 'wenom-client', 'iat' => $now,
            'exp' => $mode['expired'] ? $now - 600 : $now + 300, 'nonce' => $mode['wrongNonce'] ? 'x' : $req['nonce']];
        if ($mode['emailInIdToken']) { $claims['email'] = $mode['email']; $claims['email_verified'] = $mode['emailVerified']; }
        if ($mode['schildIdInIdToken']) { $claims += schild_claims($mode); }
        $claims += $mode['extraClaims'];
        if ($mode['azp'] !== null) { $claims['azp'] = $mode['azp']; }
        file_put_contents("$dir/last-authorize.json", json_encode($req));
        file_put_contents("$dir/at", 'at-'.$now);
        echo json_encode(['access_token' => 'at-'.$now, 'token_type' => 'Bearer', 'id_token' => sign($claims, $mode, $dir)]); break;
    case '/userinfo':
        if (($_SERVER['HTTP_AUTHORIZATION'] ?? '') !== 'Bearer '.file_get_contents("$dir/at")) { http_response_code(401); break; }
        echo json_encode(['sub' => 'user-1', 'email' => $mode['email'], 'email_verified' => $mode['emailVerified']] + schild_claims($mode)); break;
    default: http_response_code(404);
}
