<?php

namespace wenom;

/**
 * Diese Klasse stellt Hilfsmethoden für den Umgang mit ENM-Daten zur Verfügung.
 */
class ENMDatenManager {

    /** Die Datenbank-Verbindung, welche zum Laden der ENM-Daten genutzt wurde */
    public DBConnection $conn;

    /** Eine Map von der Klassen-ID zu der jeweilgen Konfigurationen von Sperrungen für die Klasse */
    private array $mapKlassenSperrkonfigurationen;

    /** Die ENM-Revision mit welcher diese Klasse arbeitet */
    public int $enmRevisionRequired = 1;

    /** Die ENM-Daten ohne Lehrer und Schüler-Informationen */
    protected object $enmDaten;

    /** Die Informationen zu Lehrern, die in der Notendatei vorhanden sind. */
    protected array $enmLehrer;

    /** Die Informationen zu den Schülern, deren Noten in dieser Notendatei verwaltet werden. */
    protected ?array $enmSchueler = null;

    /** Ein Cache für die Noten. */
    protected array | null $mapNoten = null;

    /** Ein Cache für die Klassen, bei denen ein angemeldeter Lehrer ein Klassenlehrer ist. */
    protected array | null $mapKlassen = null;

    /** Ein Cache für die Klassen, bei denen ein angemeldeter Lehrer ein Abteilungsleiter ist. */
    protected array | null $mapKlassenAbteilung = null;

    /** Ein Cache für die Lerngruppen */
    protected array | null $mapLerngruppen = null;

    /** Ein Cache für die Lerngruppen, bei denen ein angemeldeter Lehrer ein Fachlehrer ist. */
    protected array | null $mapLerngruppenFachlehrer = null;

    /** Ein Cache für die Ankreuzkompetenzen */
    protected array | null $mapAnkreuzkompetenzen = null;

    /** Ein Cache für die Schüler */
    protected object | null $mapsSchueler = null;

    /** Ein Cache für die Teilleistungen */
    protected object | null $mapsTeilleistungen = null;

    /** Ein Cache für die Leistungsdaten */
    protected object | null $mapsLeistungsdaten = null;

    /** Ein Cache für die Lernabschnittsdaten */
    protected object | null $mapsLernabschnittsdaten = null;


    /**
     * Erstellt einen neuen nicht initialisierten Manager zur Verfügung.
     *
     * @param Database $db   die Datenbank für den Zugriff auf die ENM-Daten
     */
    private function __construct(private readonly Database $db) {
        $this->conn = $db->conn;
        $this->mapKlassenSperrkonfigurationen = Database::getConfigSperrungNoteneingabe($this->conn);
    }

    /**
     * Bestimmt die Sperrkonfiguration für Klasse mit der übergebenen ID.
     *
     * @param int $idKlasse   die ID der Klasse
     *
     * @return ?object die Sperrkonfiguration oder null, falls keine existiert
     */
    public function getSperrkonfiguration(int $idKlasse): ?object {
        if (array_key_exists($idKlasse, $this->mapKlassenSperrkonfigurationen)) {
            return $this->mapKlassenSperrkonfigurationen[$idKlasse];
        }
        return null;
    }

    /**
     * Erstellt ein neues Objekt aus der übergebenen Datenbank.
     *
     * @param Database $db   die Datenbank für die ENM-Daten
     *
     * @return ENMDatenManager   der initialisierte Manager
     */
    public static function createFromDatabase(Database $db): ENMDatenManager {
        $manager = new ENMDatenManager($db);
        $enmDaten = $db->getJsonENMDaten();
        $manager->enmDaten = json_decode($enmDaten->daten);
        $manager->enmLehrer = $db->getENMLehrerdaten();
        return $manager;
    }

    private function getSchueler(): array {
        return $this->enmSchueler ??= $this->db->getENMSchuelerdaten();
    }

    /**
     * Führt den Export der ENM-Daten aus dem Manager in ein Json-Objekt ENMDaten durch
     *
     * @return string die vollständigen, dh. zusammengesetzten ENM-Daten als php-Objekt
     */
    public function doExport(): string {
        // Nehme die ENM-Daten ohne Lehrer- und Schülerdaten ...
        $daten = $this->enmDaten;
        // ... und integriere die Lehrer-Daten
        $daten->lehrer = $this->enmLehrer;
        // ... und die Schüler-Daten
        $daten->schueler = $this->getSchueler();
        return json_encode($daten, JSON_UNESCAPED_SLASHES);
    }

    /**
     * Bestimme die Noten zugeordnet zu den Kürzeln.
     *
     * @return array eine Map von dem Kürzel der Noten auf das zugehörige Notenobjekt
     */
    public function getMapNoten(): array {
        if ($this->mapNoten === null) {
            $this->mapNoten = [];
            foreach ($this->enmDaten->noten as $note) {
                $this->mapNoten[$note->kuerzel] = $note;
            }
        }
        return $this->mapNoten;
    }

    /**
     * Bestimme die Klassen, bei denen der Lehrer Klassenlehrer ist.
     *
     * @param object $lehrer   der Lehrer, der aktuell angemeldet ist
     *
     * @return array eine Map von der ID der Klasse auf das zugehörige Klassenobjekt
     */
    public function getMapKlassen(object $lehrer): array {
        if ($this->mapKlassen === null) {
            $this->mapKlassen = [];
            foreach ($this->enmDaten->klassen as $klasse) {
                foreach ($klasse->klassenlehrer as $klid) {
                    if ($klid === $lehrer->id) {
                        $this->mapKlassen[$klasse->id] = $klasse;
                    }
                }
            }
        }
        return $this->mapKlassen;
    }

    /**
     * Bestimme die Klassen, bei denen der Lehrer Abteilungsleiter ist.
     *
     * @param object $lehrer   der Lehrer, der aktuell angemeldet ist
     *
     * @return array eine Map von der ID der Klasse auf das zugehörige Klassenobjekt
     */
    public function getMapKlassenAbteilung(object $lehrer): array {
        if ($this->mapKlassenAbteilung !== null) {
            return $this->mapKlassenAbteilung;
        }

        $this->mapKlassenAbteilung = [];
        if (!isset($this->enmDaten->abteilungen)) {
            return $this->mapKlassenAbteilung;
        }

        $klassenIDs = [];
        foreach ($this->enmDaten->abteilungen as $abteilung) {
            if ($abteilung->idAbteilungsleiter === $lehrer->id) {
                foreach($abteilung->klassenzuordnungen as $klassenID) {
                    $klassenIDs[$klassenID] = true;
                }
            }
        }

        foreach ($this->enmDaten->klassen as $klasse) {
            if (isset($klassenIDs[$klasse->id])) {
                $this->mapKlassenAbteilung[$klasse->id] = $klasse;
            }
        }
        return $this->mapKlassenAbteilung;
    }

    /**
     * Erstelle eine Map von der ID der Lerngruppen auf das zugehörige Objekt.
     *
     * @return array eine Map von der ID der Lerngruppe auf das zugehörige Lerngruppenobjekt
     */
    public function getMapLerngruppen(): array {
        if ($this->mapLerngruppen === null) {
            $this->mapLerngruppen = [];
            foreach ($this->enmDaten->lerngruppen as $lerngruppe) {
                $this->mapLerngruppen[$lerngruppe->id] = $lerngruppe;
            }
        }
        return $this->mapLerngruppen;
    }

    /**
     * Bestimme die Lerngruppen, bei denen der Lehrer als Fachlehrer eingesetzt ist.
     *
     * @param object $lehrer   der Lehrer, der aktuell angemeldet ist
     *
     * @return array eine Map von der ID der Lerngruppe auf das zugehörige Lerngruppenobjekt
     */
    public function getMapLerngruppenFachlehrer(object $lehrer): array {
        if ($this->mapLerngruppenFachlehrer === null) {
            $this->mapLerngruppenFachlehrer = [];
            foreach ($this->enmDaten->lerngruppen as $lerngruppe) {
                foreach ($lerngruppe->idsLehrer as $lid) {
                    if ($lid === $lehrer->id) {
                        $this->mapLerngruppenFachlehrer[$lerngruppe->id] = $lerngruppe;
                    }
                }
            }
        }
        return $this->mapLerngruppenFachlehrer;
    }

    /**
     * Erstelle eine Map von den IDs der Ankreuzkompetenzen auf das zugehörige Objekt.
     *
     * @return array die Map
     */
    public function getMapAnkreuzkompetenzen(): array {
        if ($this->mapAnkreuzkompetenzen === null) {
            $this->mapAnkreuzkompetenzen = [];
            foreach ($this->enmDaten->ankreuzkompetenzen->kompetenzen as $kompetenz) {
                $this->mapAnkreuzkompetenzen[$kompetenz->id] = $kompetenz;
            }
        }
        return $this->mapAnkreuzkompetenzen;
    }

    /**
     * Erstelle Maps bezüglich der Schülerdaten, den Leistungsdaten, den Teilleistungen und den Ankreuzkompetenzen,
     * jeweils von deren IDs auf das jeweils zugehörige Objekt.
     */
    private function initMapsSchueler(): void {
        $this->mapsSchueler = (object)[
            'schueler' => [],
            'bemerkungen' => [],
            'lernabschnitte' => [],
            'lernabschnittSchueler' => [],
            'leistungen' => [],
            'teilleistungen' => [],
            'teilleistungLeistung' => [],
            'ankreuzkompetenzen' => [],
            'ankreuzkompetenzSchueler' => [],
            'zp10' => [],
            'zp10Schueler' => [],
        ];
        $this->mapsLeistungsdaten = (object)[
            'schueler' => [],
        ];
        $this->mapsTeilleistungen = (object)[
            'schueler' => [],
        ];
        $this->mapsLernabschnittsdaten = (object)[
            'schueler' => [],
        ];
        foreach ($this->getSchueler() as $schueler) {
            $this->mapsSchueler->schueler[$schueler->id] = $schueler;
            $this->mapsSchueler->bemerkungen[$schueler->id] = $schueler->bemerkungen;
            $this->mapsSchueler->lernabschnitte[$schueler->lernabschnitt->id] = $schueler->lernabschnitt;
            $this->mapsSchueler->lernabschnittSchueler[$schueler->lernabschnitt->id] = $schueler;
            $this->mapsLernabschnittsdaten->schueler[$schueler->lernabschnitt->id] = $schueler;
            foreach ($schueler->leistungsdaten as $leistung) {
                $this->mapsSchueler->leistungen[$leistung->id] = $leistung;
                $this->mapsLeistungsdaten->schueler[$leistung->id] = $schueler;
                foreach ($leistung->teilleistungen as $teilleistung) {
                    $this->mapsSchueler->teilleistungen[$teilleistung->id] = $teilleistung;
                    $this->mapsSchueler->teilleistungLeistung[$teilleistung->id] = $leistung;
                    $this->mapsTeilleistungen->schueler[$teilleistung->id] = $schueler;
                }
            }
            foreach ($schueler->ankreuzkompetenzen as $ankreuzkompetenz) {
                $this->mapsSchueler->ankreuzkompetenzen[$ankreuzkompetenz->id] = $ankreuzkompetenz;
                $this->mapsSchueler->ankreuzkompetenzSchueler[$ankreuzkompetenz->id] = $schueler;
            }
            foreach ($schueler->zp10 as $zp10) {
                $this->mapsSchueler->zp10[$zp10->id] = $zp10;
                $this->mapsSchueler->zp10Schueler[$zp10->id] = $schueler;
            }
        }
    }

    /**
     * Hole Maps bezüglich der Schülerdaten, den Leistungsdaten, den Teilleistungen und den Ankreuzkompetenzen,
     * jeweils von deren IDs auf das jeweils zugehörige Objekt.
     *
     * @return object ein Objekt mit Maps unter den Attributen 'schueler', 'bemerkungen', 'lernabschnitte',
     *                'lernabschnittSchueler', 'leistungen', 'teilleistungen', 'teilleistungLeistung',
     *                'ankreuzkompetenzen', 'ankreuzkompetenzSchueler'
     */
    public function getMapsSchueler(): object {
        if ($this->mapsSchueler === null) {
            $this->initMapsSchueler();
        }
        return $this->mapsSchueler;
    }

    /**
     * Erstelle eine Map bezüglich der Teilleistungen von Schülern.
     *
     * @return object ein Objekt mit Maps unter den Attributen 'schueler'
     */
    public function getMapsTeilleistungen(): object {
        if ($this->mapsTeilleistungen === null) {
            $this->initMapsSchueler();
        }
        return $this->mapsTeilleistungen;
    }

    /**
     * Erstelle eine Map bezüglich der Leistungsdaten von Schülern.
     *
     * @return object ein Objekt mit Maps unter den Attributen 'schueler'
     */
    public function getMapsLeistungsdaten(): object {
        if ($this->mapsLeistungsdaten === null) {
            $this->initMapsSchueler();
        }
        return $this->mapsLeistungsdaten;
    }

    /**
     * Erstelle eine Map bezüglich der Lernabschnittsdaten von Schülern.
     *
     * @return object ein Objekt mit Maps unter den Attributen 'schueler'
     */
    public function getMapsLernabschnittsdaten(): object {
        if ($this->mapsLernabschnittsdaten === null) {
            $this->initMapsSchueler();
        }
        return $this->mapsLernabschnittsdaten;
    }

    /**
     * Ermittelt die ID der Klasse des Schülers für eine ID von einer Ankreuzkompetenz
     *
     * @param int $idAnkreuzkompetenz   die ID der Ankreuzkompetenz
     *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdByAnkreuzkompetenzId(int $idAnkreuzkompetenz): int {
        $map = $this->getMapsSchueler();
        if (!array_key_exists($idAnkreuzkompetenz, $map->ankreuzkompetenzSchueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der Ankreuzkompetenz-ID {$idAnkreuzkompetenz} konnte kein Schüler bestimmt werden.");
        }
        return $map->ankreuzkompetenzSchueler[$idAnkreuzkompetenz]->klasseID;
    }

    /**
     * Ermittelt die ID der Klasse des Schülers für eine ID von ZP10-Daten
     *
     * @param int $idZP10   die ID der ZP10-Daten
    *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdByZP10Id(int $idZP10): int {
        $map = $this->getMapsSchueler();
        if (!array_key_exists($idZP10, $map->zp10Schueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der ZP10-ID {$idZP10} konnte kein Schüler bestimmt werden.");
        }
        return $map->zp10Schueler[$idZP10]->klasseID;
    }

    /**
     * Ermittelt die ID der Klasse des Schülers für eine ID von einer Teilleistung
     *
     * @param int $idTeilleistung   die ID der Teilleistung
     *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdByTeilleistungId(int $idTeilleistung): int {
        $map = $this->getMapsTeilleistungen();
        if (!array_key_exists($idTeilleistung, $map->schueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der Teilleistungs-ID {$idTeilleistung} konnte kein Schüler bestimmt werden.");
        }
        return $map->schueler[$idTeilleistung]->klasseID;
    }

    /**
     * Ermittelt die ID der Klasse des Schüler für eine ID von Leistungsdaten
     *
     * @param int $idLeistung   die ID der Leistungsdaten
     *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdByLeistungsdatenId(int $idLeistung): int {
        $map = $this->getMapsLeistungsdaten();
        if (!array_key_exists($idLeistung, $map->schueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der Leistungsdaten-ID {$idLeistung} konnte kein Schüler bestimmt werden.");
        }
        return $map->schueler[$idLeistung]->klasseID;
    }

    /**
     * Ermittelt die ID der Klasse des Schüler für eine ID von Lernabschnittsdaten
     *
     * @param int $idLernabschnitt   die ID der Lernabschnittsdaten
     *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdByLernabschnittsId(int $idLernabschnitt): int {
        $map = $this->getMapsLernabschnittsdaten();
        if (!array_key_exists($idLernabschnitt, $map->schueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der Lernabschnitts-ID {$idLernabschnitt} konnte kein Schüler bestimmt werden.");
        }
        return $map->schueler[$idLernabschnitt]->klasseID;
    }

    /**
     * Ermittelt die ID der Klasse des Schülers für eine ID des Schülers
     *
     * @param int $idSchueler   die ID des Schülers
     *
     * @return int   die ID der Klasse
     */
    public function getKlassenIdBySchuelerId(int $idSchueler): int {
        $map = $this->getMapsSchueler();
        if (!array_key_exists($idSchueler, $map->schueler)) {
            Http::exit500("Die ENM-Daten sind inkonsistent. Zu der Schüler-ID {$idSchueler} konnte kein Schüler bestimmt werden.");
        }
        return $map->schueler[$idSchueler]->klasseID;
    }


    /**
     * Gibt zurück, ob der übergenene Lehrer ein Mitglied der Schulleitung ist
     *
     * @param object $lehrer   der Lehrer
     *
     * @return bool   true, wenn der Lehrer Mitglied der Schulleitung ist, und ansonsten false
     */
    public function istSchulleitung(object $lehrer): bool {
        return ($this->enmDaten->idSchulleitung === $lehrer->id) ||($this->enmDaten->idSchulleitungStv === $lehrer->id);
    }


    /**
     * Prüft, ob die Ankreuzkompetenz dem Bereich ASV zugeordnet ist. Sonstige Fachkompetenzen ohne Fach
     * gehören nicht dazu, sie werden wie Noten behandelt.
     *
     * @param object $ankreuzkompetenz   die Ankreuzkompetenz des Schülers
     *
     * @return bool   true, wenn die Ankreuzkompetenz ASV ist
     */
    public function istAnkreuzkompetenzASV(object $ankreuzkompetenz): bool {
        $mapAnkreuzkompetenzen = $this->getMapAnkreuzkompetenzen();
        $kompetenz = $mapAnkreuzkompetenzen[$ankreuzkompetenz->kompetenzID];
        return ($kompetenz->fachID === null) && !$kompetenz->istFachkompetenz;
    }

    /**
     * Prüft, ob der Fachlehrer die Kompetenz zum Anpassen der Ankreuzkompetenz besitzt
     *
     * @param object $lehrer             der Fachlehrer
     * @param object $schueler           der Schüler (für den Zugriff auf dessen Leistungsdaten)
     * @param object $ankreuzkompetenz   die Ankreuzkompetenz des Schülers
     *
     * @return bool   true, wenn der Lehrer Fachlehrer für die Ankreuzkompetenz ist
     */
    public function istAnkreuzkompetenzFachlehrer(object $lehrer, object $schueler, object $ankreuzkompetenz): bool {
        $mapAnkreuzkompetenzen = $this->getMapAnkreuzkompetenzen();
        $mapLerngruppen = $this->getMapLerngruppen();
        $mapLerngruppenFachlehrer = $this->getMapLerngruppenFachlehrer($lehrer);

        // Prüfe, ob es sich um eine ASV-Kompetenz handelt. Dann ist der Klassenlehrer verantwortlich.
        $kompetenz = $mapAnkreuzkompetenzen[$ankreuzkompetenz->kompetenzID];
        if ($kompetenz->fachID === null) {
            return false;
        }

        // Durchwandere die Leistungsdaten und prüfe, ob der Lehrer für das Fach der Ankreuzkompetenz Fachlehrer bei der Lerngruppe ist
        foreach ($schueler->leistungsdaten as $leistung) {
            $istFachlehrer = array_key_exists($leistung->lerngruppenID, $mapLerngruppenFachlehrer);
            if ($istFachlehrer) {
                $tmpLerngruppe = $mapLerngruppen[$leistung->lerngruppenID];
                if (($tmpLerngruppe != null) && ($tmpLerngruppe->fachID === $kompetenz->fachID)) {
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * Prüft, ob der angemeldete Lehrer mindestens eine Klassenleitung ausübt.
     *
     * @param object $lehrer   der Lehrer, dessen Rolle geprüft wird
     *
     * @return bool true, wenn der Lehrer mind. eine eine Klassenleitung hat, und ansonsten false
     */
    private function pruefeLehrerfunktionKlassenleitung(object $lehrer): bool {
        if (!isset($this->enmDaten->klassen)) {
            return false;
        }
        foreach ($this->enmDaten->klassen as $klasse) {
            foreach ($klasse->klassenlehrer as $idKlassenlehrer) {
                if ($idKlassenlehrer === $lehrer->id) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Prüft, ob der angemeldete Lehrer mindestens eine Abteilungsleitung ausübt.
     *
     * @param object $lehrer   der Lehrer, dessen Rolle geprüft wird
     *
     * @return bool true, wenn der Lehrer mind. eine eine Abteilungsleitung hat, und ansonsten false
     */
    private function pruefeLehrerfunktionAbteilungsleitung(object $lehrer): bool {
        if (!isset($this->enmDaten->abteilungen)) {
            return false;
        }
        foreach ($this->enmDaten->abteilungen as $abteilung) {
            if ($abteilung->idAbteilungsleiter === $lehrer->id) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prüft, ob der angemeldete Lehrer zur Schulleitung gehört.
     *
     * @param object $lehrer   der Lehrer, dessen Rolle geprüft wird
     *
     * @return bool true, wenn der Lehrer zur Schulleitung gehört, und ansonsten false
     */
    private function pruefeLehrerfunktionSchulleitung(object $lehrer): bool {
        return ($this->enmDaten->idSchulleitung === $lehrer->id) || ($this->enmDaten->idSchulleitungStv === $lehrer->id);
    }

    /**
     * Prüft, ob die übergebene Lehrerfunktion zu dem angemeldeten Lehrer passt oder nicht
     *
     * @param object $lehrer                      der Lehrer, dessen Rolle geprüft wird
     * @param ENMLehrerFunktion $lehrerFunktion   die Funktion mit welcher der Lehrer die Datenabfragt
     *
     * @return bool true, wenn die Lehrer-Funktion zum angemeldeten Lehrer passt, und ansonsten false
     */
    public function pruefeLehrerfunktion(object $lehrer, ENMLehrerFunktion $lehrerFunktion): bool {
        return match ($lehrerFunktion) {
            ENMLehrerFunktion::FACHLEHRER => true,
            ENMLehrerFunktion::KLASSENLEITUNG => $this->pruefeLehrerfunktionKlassenleitung($lehrer),
            ENMLehrerFunktion::ABTEILUNGSLEITUNG => $this->pruefeLehrerfunktionAbteilungsleitung($lehrer),
            ENMLehrerFunktion::SCHULLEITUNG => $this->pruefeLehrerfunktionSchulleitung($lehrer),
            default => false,
        };
    }

    /**
     * Erstellt die ENM-Daten angepasst für den den übergebenen Lehrer
     *
     * @param object $lehrer                      der Lehrer, für den die ENM-Daten zusammengestellt werden sollen
     * @param ENMLehrerFunktion $lehrerFunktion   die Funktion mit welcher der Lehrer die Datenabfragt
     *
     * @return string die für den Lehrer zusammengestellten ENM-Daten
     */
    public function getENMDatenForLehrer(object $lehrer, ENMLehrerFunktion $lehrerFunktion): string {
        // Nehme die ENM-Daten ohne Lehrer- und Schülerdaten ...
        $daten = $this->enmDaten;
        // Bestimme die zu integrierenden Lehrer-Daten, entferne dabei die Informationen zu den Credentials
        $daten->lehrer = $this->enmLehrer;
        foreach ($daten->lehrer as $l) {
            $l->passwordHash = "";
            $l->tsPasswordHash = null;
            $l->art2FA = 0;
            $l->tsArt2FA = null;
            $l->totpSecret = "";
            $l->istErstanmeldung = false;
            $l->tsIstErstanmeldung = null;
        }
        $mapAnkreuzkompetenzen = $this->getMapAnkreuzkompetenzen();
        $mapKlassen = $this->getMapKlassen($lehrer);
        $mapKlassenAbteilung = $this->getMapKlassenAbteilung($lehrer);
        $mapLerngruppen = $this->getMapLerngruppen();
        $mapLerngruppenFachlehrer = $this->getMapLerngruppenFachlehrer($lehrer);
        $klassen = $lehrerFunktion === ENMLehrerFunktion::ABTEILUNGSLEITUNG
            ? $mapKlassen + $mapKlassenAbteilung : $mapKlassen;
        $schuelerdaten = $lehrerFunktion === ENMLehrerFunktion::SCHULLEITUNG
            ? $this->getSchueler()
            : $this->db->getENMSchuelerdaten($lehrer->id, array_keys($klassen), array_keys($mapLerngruppenFachlehrer),
                $lehrerFunktion !== ENMLehrerFunktion::FACHLEHRER);
        $listSchueler = [];
        foreach ($schuelerdaten as $schueler) {
            $istKlassenlehrer =  match ($lehrerFunktion) {
                ENMLehrerFunktion::FACHLEHRER => array_key_exists($schueler->klasseID, $mapKlassen),
                ENMLehrerFunktion::KLASSENLEITUNG => array_key_exists($schueler->klasseID, $mapKlassen),
                ENMLehrerFunktion::ABTEILUNGSLEITUNG => array_key_exists($schueler->klasseID, $mapKlassen) || array_key_exists($schueler->klasseID, $mapKlassenAbteilung),
                ENMLehrerFunktion::SCHULLEITUNG => true,
                default => false,
            };
            // In der Fachlehrer-Ansicht zählt auch in der eigenen Klasse nur der eigene Unterricht, alle Fächer zeigt die Ansicht Klassenleitung
            $istAlleFaecher = $istKlassenlehrer && ($lehrerFunktion !== ENMLehrerFunktion::FACHLEHRER);
            // Bestimme die Leistungsdaten, die übernommen werden müssen
            $leistungen = [];
            $setFachIDs = [];
            foreach ($schueler->leistungsdaten as $leistung) {
                $istFachlehrer = array_key_exists($leistung->lerngruppenID, $mapLerngruppenFachlehrer);
                if ($istFachlehrer || $istAlleFaecher) {
                    $leistungen[] = $leistung;
                    $tmpLerngruppe = $mapLerngruppen[$leistung->lerngruppenID];
                    if ($tmpLerngruppe != null) {
                        $setFachIDs[$tmpLerngruppe->fachID] = $tmpLerngruppe->fachID;
                    }
                }
            }
            // Bestimme die Ankreuzkompetenzen, die dem Lehrer über einen Leistungsdatensatz zugeordnet sind
            $kompetenzen = [];
            foreach ($schueler->ankreuzkompetenzen as $schuelerkompetenz) {
                $kompetenzVorhanden = array_key_exists($schuelerkompetenz->kompetenzID, $mapAnkreuzkompetenzen);
                if (!$kompetenzVorhanden) {
                    continue;
                }
                $kompetenz = $mapAnkreuzkompetenzen[$schuelerkompetenz->kompetenzID];
                $istOhneFach = ($kompetenz->fachID == null);
                if ($istAlleFaecher || ($istOhneFach && $istKlassenlehrer) || (!$istOhneFach && array_key_exists($kompetenz->fachID, $setFachIDs))) {
                    $kompetenzen[] = $schuelerkompetenz;
                }
            }

            // Bestimme die ZP10-Daten, die dem Lehrer zugeordnet sind
            $zp10Liste = [];
            foreach ($schueler->zp10 as $zp10) {
                // Lehrer sieht ZP10, wenn er Klassenlehrer oder der eingetragene Fachlehrer/Prüfer ist
                if ($istKlassenlehrer || ($zp10->idLehrer === $lehrer->id)) {
                    $zp10Liste[] = $zp10;
                }
            }

            // Prüfe, ob der Schüler zurückgegeben werden soll. Leitungsrollen erhalten auch Schüler ohne Daten, damit sie
            // z. B. Fehlstunden und Bemerkungen von Neuzugängen eintragen können.
            if (!$istKlassenlehrer && empty($leistungen) && empty($kompetenzen) && empty($zp10Liste)) {
                continue;
            }
            // Ersetze die Leistungsdaten und die Ankreuzkompetenzen
            $schueler->leistungsdaten = $leistungen;
            $schueler->ankreuzkompetenzen = $kompetenzen;
            $schueler->zp10 = $zp10Liste;
            $listSchueler[] = $schueler;
        }
        $daten->schueler = $listSchueler;
        $daten->lehrerID = $lehrer->id;
        return json_encode($daten, JSON_UNESCAPED_SLASHES);
    }

}

