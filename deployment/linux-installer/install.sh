#!/bin/bash

if [ ! -f "/etc/debian_version" ] && [ ! -f "/etc/debian_release" ]; then
  echo "Dieses Skript wird nicht auf einem Debian-basierten System ausgeführt. Beende Ausführung ..."
  exit 1
fi

if [[ $EUID -ne 0 ]]; then
   echo "Dieses Skript muss als Root ausgeführt werden."
   exit 1
fi

# Standard-Gültigkeitsdauer des selbstsignierten Zertifikats in Tagen
DEFAULT_VALIDITY_DAYS=3650

# Liest eine .env-Datei zeilenweise ein und exportiert die Variablen.
# Die Werte werden unverändert übernommen (Leerzeichen, Backslashes, Sonderzeichen).
# Ein den gesamten Wert umschließendes Paar Anführungszeichen wird entfernt.
load_env() {
	local line key value
	while IFS= read -r line || [[ -n "$line" ]]; do
		line="${line%$'\r'}"
		line="${line#"${line%%[![:space:]]*}"}"
		line="${line%"${line##*[![:space:]]}"}"
		[[ "$line" =~ ^([A-Za-z_][A-Za-z0-9_]*)=(.*)$ ]] || continue
		key="${BASH_REMATCH[1]}"
		value="${BASH_REMATCH[2]}"
		if [[ ${#value} -ge 2 && ( "$value" == \"*\" || "$value" == \'*\' ) ]]; then
			value="${value:1:${#value}-2}"
		fi
		export "$key=$value"
	done < "$1"
}

# Wartet nach dem Start des Services, bis der HTTPS-Port erreichbar ist (max. 60 s).
# systemctl start kehrt wegen Type=simple sofort zurück, auch wenn Java gleich danach abbricht.
# Rückgabe: 0 = Port erreichbar, 1 = Zeitüberschreitung (Service läuft evtl. noch beim Starten),
#           2 = Service ist abgestürzt (failed, auto-restart oder bereits neu gestartet)
wait_for_service() {
	local port="${APP_PORT:-8443}" timeout=60 waited=0 state sub restarts
	echo "Warte auf den Start des SVWS-Servers (Port $port, max. $timeout s) ..."
	while [ $waited -lt $timeout ]; do
		state=$(systemctl show -p ActiveState --value svws.service 2>/dev/null)
		sub=$(systemctl show -p SubState --value svws.service 2>/dev/null)
		restarts=$(systemctl show -p NRestarts --value svws.service 2>/dev/null)
		if [ "$state" = "failed" ] || [ "$sub" = "auto-restart" ] || [ "${restarts:-0}" -gt 0 ] 2>/dev/null; then
			return 2
		fi
		if [ "$state" = "active" ] && timeout 2 bash -c ">/dev/tcp/127.0.0.1/$port" 2>/dev/null; then
			return 0
		fi
		sleep 2
		waited=$((waited + 2))
	done
	return 1
}

# Bricht das Update ab, bevor an der bestehenden Installation etwas verändert wurde
abort_update() {
	echo "FEHLER: $1"
	echo "Das Update wurde abgebrochen. Die bestehende Installation wurde nicht verändert."
	exit 1
}

# Bricht die Neuinstallation mit einer Fehlermeldung ab
abort_install() {
	echo ""
	echo "FEHLER: $1"
	echo "Die Installation wurde abgebrochen und ist unvollständig."
	echo "Bitte die Ursache beheben und das Skript im selben Verzeichnis erneut ausführen."
	echo "Die Eingaben werden dann aus der .env-Datei übernommen. Änderungen bitte direkt in dieser Datei vornehmen."
	if [ -n "$CONF_PATH" ] && [ -f "$CONF_PATH/svwsconfig.json" ]; then
		echo "Hinweis: $CONF_PATH/svwsconfig.json ist bereits vorhanden und wird nicht neu erzeugt."
		echo "Änderungen an Port, Keystore oder Datenbank-Host bitte zusätzlich dort vornehmen."
	fi
	if [[ "$CREATE_KEYSTORE" == [jJ] ]] && [ -n "$SVWS_TLS_KEYSTORE_PATH" ] && [ -f "$SVWS_TLS_KEYSTORE_PATH/keystore" ]; then
		echo "Hinweis: Der Keystore $SVWS_TLS_KEYSTORE_PATH/keystore ist bereits vorhanden und wird weiterverwendet."
		echo "Sollen geänderte Zertifikatsdaten oder ein neues Keystore-Passwort gelten, die Datei vorher löschen."
	fi
	exit 1
}

# Stellt nach einem Fehler beim Austausch der Dateien den vorherigen Stand wieder her
rollback_update() {
	local dir
	echo "FEHLER: $1"
	echo "Stelle den vorherigen Stand wieder her ..."
	for dir in app client adminclient; do
		if [ -e "$BACKUP_PATH/$dir" ]; then
			rm -rf "${APP_PATH:?}/$dir"
			if ! mv "$BACKUP_PATH/$dir" "$APP_PATH/$dir"; then
				echo "FEHLER: $dir konnte nicht wiederhergestellt werden. Die Sicherung liegt in $BACKUP_PATH."
				exit 1
			fi
		fi
	done
	systemctl start svws.service
	echo "Der vorherige Stand wurde wiederhergestellt."
	wait_for_service
	if [ $? -eq 0 ]; then
		echo "Der vorherige Stand läuft wieder."
	else
		echo "WARNUNG: Der vorherige Stand wurde wiederhergestellt, der Server ist aber nicht erreichbar. Details: journalctl -u svws"
	fi
	exit 1
}

# Überprüfe, ob der Service läuft. Beim Update wird er erst gestoppt, wenn die neuen Dateien bereitstehen.
if [[ "$1" != "--update" ]] && systemctl is-active --quiet svws.service; then
	echo "SVWS ist bereits installiert und gestartet! Zum updaten bitte --update verwenden."
	exit 1
fi

script_dir="$PWD"

# Variablen für Passwortlänge und erlaubte Zeichen
LENGTH=12
CHARS="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

# Passwort generieren
password2=$(head /dev/urandom | tr -dc $CHARS | fold -w $LENGTH | head -n 1)
password1=$(head /dev/urandom | tr -dc $CHARS | fold -w $LENGTH | head -n 1)

export CREATE_MARIADB=J
export CREATE_KEYSTORE=J
export MARIADB_ROOT_PASSWORD=${password1}
export MARIADB_HOST=localhost

export APP_PATH=/opt/app/svws
export CONF_PATH=/etc/app/svws/conf

export APP_PORT=8443

export SVWS_TLS_KEYSTORE_PATH=$CONF_PATH/keystore
export SVWS_TLS_KEYSTORE_PASSWORD=${password2}
export SVWS_TLS_KEY_ALIAS=svws




if [[ "$1" == "--update" ]]; then

	if [ -f .env ]; then
		load_env .env
	fi

	if [ ! -f "LINUX_INSTALLER_FILE_NAME" ]; then
		DOWNLOAD_PFAD=BASE_DOWNLOAD_URL/LINUX_INSTALLER_FILE_NAME
	fi

	if [ -z "$APP_PATH" ] || [ ! -d "$APP_PATH/app" ]; then
		abort_update "Unter '$APP_PATH' wurde keine bestehende Installation gefunden. Bitte das Skript in dem Verzeichnis ausführen, in dem die .env-Datei der Installation liegt."
	fi

	# SVWS laden
	echo "Lade SVWS ..."

	# Wenn DOWNLOAD_PFAD gesetzt ist, lade Datei herunter
	if [ -n "$DOWNLOAD_PFAD" ]; then
		echo "Lade Datei herunter von $DOWNLOAD_PFAD ..."
		wget -N "$DOWNLOAD_PFAD" || abort_update "Der Download ist fehlgeschlagen."
		echo "Herunterladen abgeschlossen."
	fi

	# Die neue Version wird zunächst vollständig in einem temporären Verzeichnis vorbereitet
	STAGING_PATH=$(mktemp -d "$APP_PATH/.update.XXXXXX") || abort_update "Es konnte kein temporäres Verzeichnis angelegt werden."
	trap 'rm -rf "$STAGING_PATH"' EXIT
	NEW_PATH="$STAGING_PATH/new"

	echo "Entpacke SVWS ..."
	tar xzf ./LINUX_INSTALLER_FILE_NAME -C "$STAGING_PATH" \
		|| abort_update "Das Archiv LINUX_INSTALLER_FILE_NAME konnte nicht entpackt werden. Ist es unvollständig, bitte löschen und das Update erneut ausführen."

	if ! compgen -G "$STAGING_PATH/svws/app/svws-server-app-*.jar" > /dev/null || ! compgen -G "$STAGING_PATH/svws/app/lib/*.jar" > /dev/null; then
		abort_update "Das Archiv ist unvollständig, es fehlen Jar-Dateien."
	fi

	mkdir "$NEW_PATH" || abort_update "Das Verzeichnis $NEW_PATH konnte nicht angelegt werden."
	mv "$STAGING_PATH/svws/app" "$NEW_PATH/app" || abort_update "Die neue Version konnte nicht vorbereitet werden."

	# Entpacke den Client und den Admin-Client
	unzip -q -d "$NEW_PATH/client" "$NEW_PATH"/app/SVWS-Client*.zip || abort_update "Der Client konnte nicht entpackt werden."
	unzip -q -d "$NEW_PATH/adminclient" "$NEW_PATH"/app/SVWS-Admin-Client*.zip || abort_update "Der Admin-Client konnte nicht entpackt werden."

	# Lösche die entpackten Client-Dateien
	rm -f "$NEW_PATH"/app/SVWS-Client*.zip "$NEW_PATH"/app/SVWS-Admin-Client*.zip

	if id svws > /dev/null 2>&1; then
		chown -R svws:svws "$NEW_PATH" || abort_update "Die Dateirechte konnten nicht gesetzt werden."
	fi

	# SVWS Dienst stoppen
	echo "stoppe SVWS ..."
	systemctl stop svws.service || abort_update "Der SVWS-Service konnte nicht gestoppt werden."

	# Während des Austauschs darf das Skript nicht unterbrochen werden
	trap '' INT TERM HUP

	# Die bisherige Version wird gesichert (es wird nur die letzte Sicherung aufbewahrt)
	echo "sichere die bisherige Version und installiere die neue Version ..."
	BACKUP_PATH="$APP_PATH/update-backup"
	rm -rf "$BACKUP_PATH"
	mkdir "$BACKUP_PATH" || rollback_update "Das Sicherungsverzeichnis konnte nicht angelegt werden."
	for dir in app client adminclient; do
		if [ -e "$APP_PATH/$dir" ]; then
			mv "$APP_PATH/$dir" "$BACKUP_PATH/$dir" || rollback_update "$dir konnte nicht gesichert werden."
		fi
		mv "$NEW_PATH/$dir" "$APP_PATH/$dir" || rollback_update "$dir konnte nicht installiert werden."
	done

	trap - INT TERM HUP

	# Erstelle einen symbolischen Link zur Konfigurationsdatei
	ln -sf "$CONF_PATH/svwsconfig.json" "$APP_PATH/svwsconfig.json"

	# Starten des Services
	# Ein fehlgeschlagenes systemctl start gilt wie ein Absturz (2)
	if systemctl start svws.service; then
		wait_for_service
		start_result=$?
	else
		start_result=2
	fi

	# Überprüfen des Status des Services
	systemctl status svws.service --no-pager

	if [ $start_result -eq 2 ]; then
		# Der Server startet mit der neuen Version nicht: Rückkehr zur bisherigen Version
		systemctl stop svws.service
		rollback_update "Der SVWS-Server konnte nach dem Update nicht gestartet werden. Details: journalctl -u svws"
	fi

	echo "Die bisherige Version wurde in $BACKUP_PATH gesichert."
	if [ $start_result -eq 1 ]; then
		echo "WARNUNG: Der Server war nach 60 s noch nicht erreichbar. Beim ersten Start können Datenbankmigrationen länger dauern."
		echo "Bitte den Status prüfen: journalctl -u svws"
	fi

	exit 0
fi


if [ -f .env ]; then
 load_env .env
 # .env-Dateien älterer Versionen des Skripts enthalten MARIADB_HOST noch nicht
 if ! grep -q '^[[:space:]]*MARIADB_HOST=' .env; then
  echo "Hinweis: Die .env-Datei enthält keinen MARIADB_HOST, verwende '$MARIADB_HOST'."
 fi
else

    if [[ "$1" == "--default" ]]; then
    	echo "verwende defaults ..."
    else
    	#Konfuguration
    	echo "MariaDB-Konfiguration:"

    	read -p "Möchten Sie MariaDB installieren? (j/N): " CREATE_MARIADB

    	if [ "$CREATE_MARIADB" = "j" ] || [ "$CREATE_MARIADB" = "J" ]; then
    		read -p "MARIADB_ROOT_PASSWORD (default: '${password1}'): " MARIADB_ROOT_PASSWORD
    		export MARIADB_ROOT_PASSWORD=${MARIADB_ROOT_PASSWORD:-${password1}}
    		read -p "MARIADB_HOST (default: 'localhost'): " MARIADB_HOST
    		export MARIADB_HOST=${MARIADB_HOST:-localhost}
    	else
    		read -p "MARIADB_ROOT_PASSWORD: " MARIADB_ROOT_PASSWORD
    		export MARIADB_ROOT_PASSWORD=${MARIADB_ROOT_PASSWORD}
    		read -p "MARIADB_HOST: " MARIADB_HOST
    		export MARIADB_HOST=${MARIADB_HOST}
    	fi

    	echo "Installationspfade:"
    	read -p "APP_PATH (default: '/opt/app/svws'): " APP_PATH
    	export APP_PATH=${APP_PATH:-/opt/app/svws}
    	read -p "CONF_PATH (default: '/etc/app/svws/conf'): " CONF_PATH
    	export CONF_PATH=${CONF_PATH:-/etc/app/svws/conf}

    	read -p "APP_PORT (default: 8443): " APP_PORT
    	export APP_PORT=${APP_PORT:-8443}

    	if [ $APP_PORT -lt 1024 ]; then
            echo "Hinweis: Ports unter 1024 erfordern Root-Rechte und müssen entsprechend freigeschaltet/weitergeleitet werden."
        fi

    	read -p "Möchten Sie einen Keystore erstellen? (j/N): " CREATE_KEYSTORE
    	if [ "$CREATE_KEYSTORE" = "j" ] || [ "$CREATE_KEYSTORE" = "J" ]; then
    		echo "Keystore für TLS:"
    		read -p "SVWS_TLS_KEYSTORE_PATH (default: '$CONF_PATH/keystore'): " SVWS_TLS_KEYSTORE_PATH
    		export SVWS_TLS_KEYSTORE_PATH=${SVWS_TLS_KEYSTORE_PATH:-$CONF_PATH/keystore}
    		read -p "SVWS_TLS_KEYSTORE_PASSWORD (default: '${password2}'): " SVWS_TLS_KEYSTORE_PASSWORD
    		export SVWS_TLS_KEYSTORE_PASSWORD=${SVWS_TLS_KEYSTORE_PASSWORD:-${password2}}
    		read -p "SVWS_TLS_KEY_ALIAS (default: 'svws'): " SVWS_TLS_KEY_ALIAS
    		export SVWS_TLS_KEY_ALIAS=${SVWS_TLS_KEY_ALIAS:-svws}
			echo "Bitte geben Sie die folgenden Informationen für den Distinguished Name (dname) an,"
            echo "Umlaute, Sonderzeichen und Leerzeichen sind nicht erlaubt:"
			read -p "Common NAME (CN) (default: '$(hostname)'): " INPUT_COMMON_NAME
			export INPUT_COMMON_NAME=${INPUT_COMMON_NAME:-$(hostname)}
			read -p "Organizational Unit (OU): " INPUT_ORGANIZATIONAL_UNIT
			export INPUT_ORGANIZATIONAL_UNIT=${INPUT_ORGANIZATIONAL_UNIT}
			read -p "Organization (O): " INPUT_ORGANIZATION
			export INPUT_ORGANIZATION=${INPUT_ORGANIZATION}
			read -p "Locality (L): " INPUT_LOCALITY
			export INPUT_LOCALITY=${INPUT_LOCALITY}
			read -p "State (S): " INPUT_STATE
			export INPUT_STATE=${INPUT_STATE}
			read -p "Country (C): " INPUT_COUNTRY
			export INPUT_COUNTRY=${INPUT_COUNTRY}
			read -p "Gültigkeitsdauer des Zertifikats in Tagen (default: ${DEFAULT_VALIDITY_DAYS}): " validity_days
			export validity_days=${validity_days:-${DEFAULT_VALIDITY_DAYS}}
    	else
    		echo "Keystore für TLS:"
    		read -p "SVWS_TLS_KEYSTORE_PATH: " SVWS_TLS_KEYSTORE_PATH
    		export SVWS_TLS_KEYSTORE_PATH=${SVWS_TLS_KEYSTORE_PATH}
    		read -p "SVWS_TLS_KEYSTORE_PASSWORD: " SVWS_TLS_KEYSTORE_PASSWORD
    		export SVWS_TLS_KEYSTORE_PASSWORD=${SVWS_TLS_KEYSTORE_PASSWORD}
    		read -p "SVWS_TLS_KEY_ALIAS: " SVWS_TLS_KEY_ALIAS
    		export SVWS_TLS_KEY_ALIAS=${SVWS_TLS_KEY_ALIAS}
    	fi


    	echo ""
    	echo "Installation auf: "
        echo "Host: $(hostname) - $(hostname -I | cut -d' ' -f1)"
    	echo ""
    	echo "MariaDB-Konfiguration:"
    	echo "  MARIADB_ROOT_PASSWORD: $MARIADB_ROOT_PASSWORD"

    	echo ""
    	echo "Installationspfade:"
    	echo "  APP_PATH: $APP_PATH"
    	echo "  CONF_PATH: $CONF_PATH"
    	echo "  APP_PORT: $APP_PORT"

    	echo ""
    	echo "Keystore für TLS:"
    	echo "  SVWS_TLS_KEYSTORE_PATH: $SVWS_TLS_KEYSTORE_PATH"
    	echo "  SVWS_TLS_KEYSTORE_PASSWORD: $SVWS_TLS_KEYSTORE_PASSWORD"
    	echo "  SVWS_TLS_KEY_ALIAS: $SVWS_TLS_KEY_ALIAS"
		echo "  Common Name (CN): $INPUT_COMMON_NAME"
		echo "  Organizational Unit (OU): $INPUT_ORGANIZATIONAL_UNIT"
		echo "  Organization (O): $INPUT_ORGANIZATION"
		echo "  Locality (L): $INPUT_LOCALITY"
		echo "  State (S): $INPUT_STATE"
		echo "  Country (C): $INPUT_COUNTRY"
        echo "  Gültigkeitsdauer des Zertifikats: $validity_days Tage"

    	read -p "Sind alle Einstellungen korrekt? (j/N): " CONFIRM

    	if [ "$CONFIRM" = "n" ] || [ "$CONFIRM" = "N" ] || [ "$CONFIRM" = "" ]; then
    		echo "Bitte Skript erneut ausführen.";
    		exit 0;
    	fi
    fi

    # Erstelle .env-Datei und schreibe Konfiguration hinein
    echo "Erstelle .env-Datei und schreibe Konfiguration hinein:"
    touch .env
    echo "CREATE_MARIADB=$CREATE_MARIADB" >> .env
    echo "CREATE_KEYSTORE=$CREATE_KEYSTORE" >> .env
    echo "MARIADB_ROOT_PASSWORD=$MARIADB_ROOT_PASSWORD" >> .env
    echo "MARIADB_HOST=$MARIADB_HOST" >> .env
    echo "APP_PATH=$APP_PATH" >> .env
    echo "CONF_PATH=$CONF_PATH" >> .env
    echo "APP_PORT=$APP_PORT" >> .env
    echo "SVWS_TLS_KEYSTORE_PATH=$SVWS_TLS_KEYSTORE_PATH" >> .env
    echo "SVWS_TLS_KEYSTORE_PASSWORD=$SVWS_TLS_KEYSTORE_PASSWORD" >> .env
    echo "SVWS_TLS_KEY_ALIAS=$SVWS_TLS_KEY_ALIAS" >> .env
    echo "INPUT_COMMON_NAME=$INPUT_COMMON_NAME" >> .env
    echo "INPUT_ORGANIZATIONAL_UNIT=$INPUT_ORGANIZATIONAL_UNIT" >> .env
    echo "INPUT_ORGANIZATION=$INPUT_ORGANIZATION" >> .env
    echo "INPUT_LOCALITY=$INPUT_LOCALITY" >> .env
    echo "INPUT_STATE=$INPUT_STATE" >> .env
    echo "INPUT_COUNTRY=$INPUT_COUNTRY" >> .env
    echo "validity_days=$validity_days" >> .env
fi

# Fehlt die Installationsdatei, wird sie heruntergeladen. Ein in der .env-Datei gesetzter DOWNLOAD_PFAD hat Vorrang.
if [ ! -f "LINUX_INSTALLER_FILE_NAME" ] && [ -z "$DOWNLOAD_PFAD" ]; then
	DOWNLOAD_PFAD=BASE_DOWNLOAD_URL/LINUX_INSTALLER_FILE_NAME
fi

# Vorgaben für das Zertifikat ergänzen, z.B. bei --default oder unvollständiger .env-Datei
if [ "$CREATE_KEYSTORE" = "j" ] || [ "$CREATE_KEYSTORE" = "J" ]; then
	if [[ ! "$validity_days" =~ ^[1-9][0-9]*$ ]]; then
		if [ -n "$validity_days" ]; then
			echo "Hinweis: '$validity_days' ist keine gültige Gültigkeitsdauer, verwende $DEFAULT_VALIDITY_DAYS Tage."
		fi
		validity_days=$DEFAULT_VALIDITY_DAYS
	fi
	INPUT_COMMON_NAME=${INPUT_COMMON_NAME:-$(hostname)}
fi

# Laden von Abhängigkeiten
echo "Lade Abhängigkeiten ..."
# Paketliste aktualisieren ohne Ausgabe
apt update
# Installieren von Abhängigkeiten
apt-get -y install gettext unzip wget curl dirmngr gnupg2 apt-transport-https sed grep \
	|| abort_install "Die benötigten Pakete konnten nicht installiert werden."
mkdir -p /etc/apt/keyrings
wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | tee /etc/apt/keyrings/adoptium.asc
if [ "${PIPESTATUS[0]}" -ne 0 ] || [ ! -s /etc/apt/keyrings/adoptium.asc ]; then
	abort_install "Der Schlüssel des Adoptium-Repositorys konnte nicht geladen werden."
fi
osrelease=$(awk -F= '/^NAME/{print$2}' /etc/os-release)
if [[ "$osrelease" == "\"Debian GNU/Linux\"" ]] || [[ "$osrelease" == "Debian GNU/Linux" ]]; then
	echo "deb [signed-by=/etc/apt/keyrings/adoptium.asc] https://packages.adoptium.net/artifactory/deb $(awk -F= '/^VERSION_CODENAME/{print$2}' /etc/os-release) main" | tee /etc/apt/sources.list.d/adoptium.list
else
	echo "deb [signed-by=/etc/apt/keyrings/adoptium.asc] https://packages.adoptium.net/artifactory/deb $(awk -F= '/^UBUNTU_CODENAME/{print$2}' /etc/os-release) main" | tee /etc/apt/sources.list.d/adoptium.list
fi
apt -y update
apt -y install temurin-21-jdk || abort_install "Java (temurin-21-jdk) konnte nicht installiert werden."

# Installation der Datenbank

# Prüfen, ob die Installation der MariaDB-Datenbank gewünscht ist
if [ "$CREATE_MARIADB" = "j" ] || [ "$CREATE_MARIADB" = "J" ]; then
    # Release-Serie der MariaDB (das Repository liefert daraus den aktuellen Patch-Stand)
    MARIADB_VERSION=12.3
    echo "Lade MariaDB $MARIADB_VERSION ..."

    # Herunterladen des Skripts zum Einrichten des MariaDB-Repositorys und Ausführen des Skripts
    curl -LsS https://downloads.mariadb.com/MariaDB/mariadb_repo_setup | bash -s -- --mariadb-server-version=$MARIADB_VERSION --skip-maxscale --skip-tools
    repo_result=("${PIPESTATUS[@]}")
    if [ "${repo_result[0]}" -ne 0 ] || [ "${repo_result[1]}" -ne 0 ]; then
        abort_install "Das MariaDB-Repository konnte nicht eingerichtet werden."
    fi

    # Installieren der MariaDB-Datenbank
    apt-get -y install mariadb-server || abort_install "MariaDB konnte nicht installiert werden."

    # Ausgabe der Erfolgsmeldung
    echo "MariaDB $MARIADB_VERSION erfolgreich installiert."
fi

# SVWS laden und auspacken
echo "Lade SVWS ..."

# Wenn DOWNLOAD_PFAD gesetzt ist, lade Datei herunter
if [ -n "$DOWNLOAD_PFAD" ]; then
	echo "Lade Datei herunter von $DOWNLOAD_PFAD ..."
	archive_existed=false
	[ -f "LINUX_INSTALLER_FILE_NAME" ] && archive_existed=true
	if ! wget "$DOWNLOAD_PFAD"; then
		# Eine unvollständig geladene Datei würde sonst beim nächsten Lauf verwendet
		$archive_existed || rm -f "LINUX_INSTALLER_FILE_NAME"
		abort_install "Der Download ist fehlgeschlagen."
	fi
	echo "Herunterladen abgeschlossen."
fi

# Entpacke die SVWS-Installationsdatei
tar xzf ./LINUX_INSTALLER_FILE_NAME \
	|| abort_install "Das Archiv LINUX_INSTALLER_FILE_NAME konnte nicht entpackt werden. Ist es unvollständig, bitte löschen."

# Erstelle Verzeichnisse
mkdir -p $APP_PATH/client $APP_PATH/adminclient $APP_PATH/conf $CONF_PATH \
	|| abort_install "Die Installationsverzeichnisse konnten nicht angelegt werden."

# Jar-Dateien eines abgebrochenen früheren Laufs entfernen, damit keine Versionen gemischt werden
rm -f "$APP_PATH"/app/svws-*.jar "$APP_PATH"/app/lib/*.jar

# Kopiere App, Konfigurationen und Zertifikate
cp -r ./svws/app $APP_PATH || abort_install "Die Anwendung konnte nicht nach $APP_PATH kopiert werden."
cp -r ./svws/conf/. $CONF_PATH/ || abort_install "Die Konfiguration konnte nicht nach $CONF_PATH kopiert werden."

# Entpacke den Client in das Client-Verzeichnis
unzip -o -d $APP_PATH/client $APP_PATH/app/SVWS-Client*.zip || abort_install "Der Client konnte nicht entpackt werden."

# Lösche die entpackte Client-Datei
rm -rf $APP_PATH/app/SVWS-Client*.zip

# Entpacke den Admin-Client in das Admin-Client-Verzeichnis
unzip -o -d $APP_PATH/adminclient $APP_PATH/app/SVWS-Admin-Client*.zip || abort_install "Der Admin-Client konnte nicht entpackt werden."

# Lösche die entpackte Admin-Client-Datei
rm -rf $APP_PATH/app/SVWS-Admin-Client*.zip

# Erstelle Service-Datei und kopiere sie in das System-Verzeichnis
envsubst < ./svws/svws-template.service > ./svws/svws.service || abort_install "Die Service-Datei konnte nicht erstellt werden."
cp ./svws/svws.service /etc/systemd/system/ || abort_install "Die Service-Datei konnte nicht nach /etc/systemd/system/ kopiert werden."

# Wenn CREATE_KEYSTORE gesetzt ist, erstelle Keystore
if [ "$CREATE_KEYSTORE" = "j" ] || [ "$CREATE_KEYSTORE" = "J" ]; then
	# Keystore erstellen
	#mkdir -p $SVWS_TLS_KEYSTORE_PATH
    echo "Erstelle Keystore in $SVWS_TLS_KEYSTORE_PATH/keystore ..."
    export HOSTNAME=`hostname`
    if [ -f $SVWS_TLS_KEYSTORE_PATH/keystore ] && keytool -list -alias $SVWS_TLS_KEY_ALIAS -keystore $SVWS_TLS_KEYSTORE_PATH/keystore -storepass $SVWS_TLS_KEYSTORE_PASSWORD > /dev/null 2>&1; then
        echo "Der Keystore ist bereits vorhanden und wird weiterverwendet."
    else
        keytool -genkey -noprompt -alias $SVWS_TLS_KEY_ALIAS -validity $validity_days -dname "CN=${INPUT_COMMON_NAME}, OU=${INPUT_ORGANIZATIONAL_UNIT}, O=${INPUT_ORGANIZATION}, L=${INPUT_LOCALITY}, S=${INPUT_STATE}, C=${INPUT_COUNTRY}" -ext "SAN=DNS:localhost,IP:127.0.0.1,DNS:${HOSTNAME}" -keystore $SVWS_TLS_KEYSTORE_PATH/keystore -storepass $SVWS_TLS_KEYSTORE_PASSWORD -keypass $SVWS_TLS_KEYSTORE_PASSWORD  -keyalg RSA \
            || abort_install "Der Keystore konnte nicht erstellt werden. Existiert das Verzeichnis $SVWS_TLS_KEYSTORE_PATH? Eine dort bereits vorhandene Datei 'keystore' muss zu Alias und Passwort aus der .env-Datei passen."
    fi
    keytool -export -keystore $SVWS_TLS_KEYSTORE_PATH/keystore -alias $SVWS_TLS_KEY_ALIAS -file ./SVWS.cer -storepass $SVWS_TLS_KEYSTORE_PASSWORD \
        || abort_install "Das Zertifikat konnte nicht exportiert werden."
else
	# Ein vorhandener Keystore wird kopiert, die Originaldatei bleibt unverändert.
	# Angegeben werden kann das Verzeichnis, das die Datei "keystore" enthält, oder die Keystore-Datei selbst.
	keystore_source=""
	if [ -f "$SVWS_TLS_KEYSTORE_PATH" ]; then
		keystore_source="$SVWS_TLS_KEYSTORE_PATH"
	elif [ -f "$SVWS_TLS_KEYSTORE_PATH/keystore" ]; then
		keystore_source="$SVWS_TLS_KEYSTORE_PATH/keystore"
	fi

	if [ -n "$keystore_source" ]; then
		keystore_target="$CONF_PATH/keystore/keystore"
		if [ ! "$keystore_source" -ef "$keystore_target" ]; then
			echo "Kopiere Keystore $keystore_source nach $keystore_target ..."
			mkdir -p "$CONF_PATH/keystore"
			cp "$keystore_source" "$keystore_target" || abort_install "Der Keystore konnte nicht kopiert werden."
		fi
		export SVWS_TLS_KEYSTORE_PATH="$CONF_PATH/keystore"
	else
		echo "WARNUNG: Unter '$SVWS_TLS_KEYSTORE_PATH' wurde kein Keystore gefunden."
		echo "Bitte die Datei 'keystore' dort ablegen (lesbar für den Benutzer svws) und den SVWS-Service neu starten."
	fi
fi

# Erstelle Konfigurationsdatei
echo "Erstelle Konfiguration ..."

if [ -f $CONF_PATH/svwsconfig.json ]; then
	echo "Hinweis: $CONF_PATH/svwsconfig.json ist bereits vorhanden und wird nicht überschrieben."
else
	if ! envsubst < $CONF_PATH/svwsconfig-template.json > $CONF_PATH/svwsconfig.json.tmp || ! mv $CONF_PATH/svwsconfig.json.tmp $CONF_PATH/svwsconfig.json; then
		rm -f $CONF_PATH/svwsconfig.json.tmp
		abort_install "Die Konfigurationsdatei konnte nicht erstellt werden."
	fi
fi

rm $CONF_PATH/svwsconfig-template.json

# Erstelle einen symbolischen Link zur Konfigurationsdatei
ln -sf $CONF_PATH/svwsconfig.json $APP_PATH/svwsconfig.json || abort_install "Der Link zur Konfigurationsdatei konnte nicht angelegt werden."


# Prüfen, ob die Installation der MariaDB-Datenbank gewünscht ist
if [ "$CREATE_MARIADB" = "j" ] || [ "$CREATE_MARIADB" = "J" ]; then
	# Neuere MariaDB-Versionen verwenden "mariadb", ältere "mysql"
	mariadb_client=$(command -v mariadb || command -v mysql) || abort_install "Der MariaDB-Client wurde nicht gefunden."
	envsubst < ./init-scripts/init-template.sql > ./init-scripts/init.sql || abort_install "Das SQL-Skript konnte nicht erstellt werden."
	# Importiere die Daten in die MariaDB
	if ! "$mariadb_client" < ./init-scripts/init.sql; then
		# Bei einem erneuten Lauf ist das Root-Passwort eventuell bereits gesetzt
		if ! MYSQL_PWD="$MARIADB_ROOT_PASSWORD" "$mariadb_client" -u root -e "SELECT 1" > /dev/null; then
			rm -f ./init-scripts/init.sql
			abort_install "Das MariaDB-Root-Passwort konnte nicht gesetzt werden. Hat die Datenbank bereits ein anderes Root-Passwort, bitte dieses als MARIADB_ROOT_PASSWORD in der .env-Datei eintragen."
		fi
		echo "Das MariaDB-Root-Passwort ist bereits gesetzt."
	fi
fi

cd $script_dir

# Lösche das Verzeichnis 'svws' im Home-Verzeichnis
echo "Lösche das Verzeichnis 'svws' im Home-Verzeichnis ..."
rm -r ./svws

# Lösche das Verzeichnis 'init-scripts' im Home-Verzeichnis
echo "Lösche das Verzeichnis 'init-scripts' im Home-Verzeichnis ..."
rm -r ./init-scripts

# Einrichten des SVWS-Service als Systemd-Service
echo "richte SVWS als Service ein ..."

# Erstellen der Gruppe "svws" und des Nutzers "svws" ohne Login Shell (-s /bin/false)
# Der Nutzer wird der Gruppe "svws" zugewiesen und besitzt Lese-/Schreibzugriff auf die relevanten Verzeichnisse
if ! getent group svws > /dev/null; then
	/usr/sbin/groupadd -r svws || abort_install "Die Gruppe svws konnte nicht angelegt werden."
fi
if ! id svws > /dev/null 2>&1; then
	/usr/sbin/useradd -r -s /bin/false -g svws svws || abort_install "Der Benutzer svws konnte nicht angelegt werden."
fi

chown -R svws:svws $APP_PATH || abort_install "Die Dateirechte für $APP_PATH konnten nicht gesetzt werden."
chown -R svws:svws $CONF_PATH || abort_install "Die Dateirechte für $CONF_PATH konnten nicht gesetzt werden."

# Aktualisieren der Systemd-Konfigurationen und Starten des Services
# Der Service wird automatisch gestartet, sobald das System hochfährt (systemctl enable)
systemctl daemon-reload || abort_install "Die Systemd-Konfiguration konnte nicht neu geladen werden."
systemctl enable svws.service || abort_install "Der SVWS-Service konnte nicht für den Systemstart aktiviert werden."
systemctl start svws.service || abort_install "Der SVWS-Service konnte nicht gestartet werden. Details: journalctl -u svws"
wait_for_service
start_result=$?

# Überprüfen des Status des Services
systemctl status svws.service --no-pager

if [ $start_result -eq 2 ]; then
	# Stoppen, sonst startet systemd den Dienst (Restart=on-failure) weiter neu und ein erneuter Lauf bricht evtl. mit "bereits gestartet" ab
	systemctl stop svws.service
	abort_install "Der SVWS-Server ist nach dem Start abgestürzt. Details: journalctl -u svws"
elif [ $start_result -eq 1 ]; then
	echo "WARNUNG: Der Server war nach 60 s noch nicht erreichbar. Beim ersten Start können Datenbankmigrationen länger dauern."
	echo "Bitte den Status prüfen: journalctl -u svws"
fi
