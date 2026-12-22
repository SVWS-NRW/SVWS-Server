#!/bin/sh
# Runs inside php:8.3-cli: /t = this folder (writable copy), /src = svws-webclient/enmserver/src/php (read-only).
# NOCURL=1 disables the curl extension for WeNoM to test the stream fallback.
set -e
rm -rf /t/app /t/idpdata && cp -r /src /t/app && rm -f /t/app/db/*.sqlite /t/app/db/oidc*.json
printf dev > /t/app/db/server.mode
cd /t && php seed.php
php -S 127.0.0.1:9100 /t/idp.php >/t/idp.log 2>&1 &
if [ -n "$NOCURL" ]; then DISABLE="-d disable_functions=curl_init"; fi
php $DISABLE -S 127.0.0.1:9000 /t/router.php >/t/wenom.log 2>&1 &
sleep 1
set +e
php /t/test.php; rc=$?
echo "--- WeNoM error log (excerpt)"; grep -i "OpenID\|Fatal\|Warning" /t/wenom.log | tail -20
exit $rc
