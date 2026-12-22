#!/bin/sh
# End-to-end tests of the OIDC login against a mock IdP, with and without curl.
# Usage: svws-webclient/enmserver/oidc-test/test.sh   (needs Docker)
set -e
here=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cp "$here"/idp.php "$here"/seed.php "$here"/router.php "$here"/run.sh "$here"/test.php "$work"/
rc=0
for nocurl in "" 1; do
    if [ -n "$nocurl" ]; then echo "=== without curl"; else echo "=== with curl"; fi
    docker run --rm --user "$(id -u):$(id -g)" -e NOCURL=$nocurl -v "$work":/t -v "$here/../src/php":/src:ro php:8.3-cli sh /t/run.sh || rc=1
done
exit $rc
