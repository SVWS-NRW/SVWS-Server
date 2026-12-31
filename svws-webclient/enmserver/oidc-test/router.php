<?php
// Router for php -S: /api and /oauth go to wenom.php, as in the nginx config.
$p = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
if (preg_match('#^/(api|oauth)#', $p)) { require __DIR__.'/app/public/wenom.php'; return true; }
echo "SPA"; return true;
