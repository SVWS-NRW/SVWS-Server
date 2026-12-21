package de.svws_nrw.service.statistik;

import java.util.Map;

import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOFachklassen;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;

/**
 * Die Kataloge, die der {@link SchuelerStatistikService} für das Abbilden aller Schüler benötigt.
 *
 * @param schulenBySchulnummer   die Schulen des Schulkatalogs mit ihrer Schulnummer als Schlüssel
 * @param fachklassen            die Fachklassen des schulinternen Katalogs mit ihrer ID als Schlüssel
 */
record SchuelerStatistikKataloge(
		Map<String, DTOSchuleNRW> schulenBySchulnummer,
		Map<Long, DTOFachklassen> fachklassen) {
}
