package de.svws_nrw.service.schueler.leistungsdaten;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;

/**
 * Prüft, ob in Leistungsdaten bereits Daten erfasst sind: eine Note, eine Quartalsnote, eine Note des Berufsabschlusses,
 * benotete Teilleistungen, fachbezogene Bemerkungen, eine Mahnung oder Fehlstunden. Teilleistungen ohne Note zählen nicht.
 * Fehlstunden mit 0 zählen wie fehlende Einträge nicht. Die Teilleistungen werden mit einer Abfrage für alle Leistungsdaten geprüft.
 */
public final class SchuelerLeistungsdatenRecordedData {

	private final SchuelerLeistungsdatenRepository repository;

	/**
	 * Erstellt eine neue Prüfung.
	 *
	 * @param repository   das Repository für die Leistungsdaten der Schüler
	 */
	public SchuelerLeistungsdatenRecordedData(final SchuelerLeistungsdatenRepository repository) {
		this.repository = repository;
	}

	/**
	 * Bestimmt die IDs der Leistungsdaten, in denen bereits Daten erfasst sind.
	 *
	 * @param leistungen   die Leistungsdaten
	 *
	 * @return die IDs der Leistungsdaten mit erfassten Daten, aufsteigend sortiert
	 */
	public Set<Long> getIdsWithRecordedData(final Collection<DTOSchuelerLeistungsdaten> leistungen) {
		final Set<Long> result = new TreeSet<>();
		if (leistungen.isEmpty()) {
			return result;
		}
		final Set<Long> idsMitTeilleistungsnoten = new HashSet<>(repository.findIdsWithTeilleistungsnoten(leistungen.stream().map(ld -> ld.ID).toList()));
		for (final DTOSchuelerLeistungsdaten ld : leistungen) {
			if (idsMitTeilleistungsnoten.contains(ld.ID) || hasRecordedData(ld)) {
				result.add(ld.ID);
			}
		}
		return result;
	}

	private static boolean hasRecordedData(final DTOSchuelerLeistungsdaten ld) {
		return hasValue(ld.NotenKrz) || hasValue(ld.NotenKrzQuartal) || hasValue(ld.NoteAbschlussBA) || hasValue(ld.Lernentw)
				|| Boolean.TRUE.equals(ld.Warnung) || hasValue(ld.Warndatum) || hasValue(ld.FehlStd) || hasValue(ld.uFehlStd);
	}

	private static boolean hasValue(final String text) {
		return (text != null) && !text.isBlank();
	}

	private static boolean hasValue(final Integer anzahl) {
		return (anzahl != null) && (anzahl != 0);
	}

}
