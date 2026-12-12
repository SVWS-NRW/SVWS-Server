package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;

/**
 * Bestimmt die Leistungsdaten eines Klassenunterrichts einer Lehrkraft: die Leistungsdaten ohne Kurs in Fach und Kursart in den
 * Lernabschnitten der Schüler der Klasse mit der Wechselnummer 0 im Schuljahresabschnitt, in denen die Lehrkraft Fachlehrer bzw.
 * Zusatzkraft ist. Dies entspricht den Zeilen des Klassenunterrichts im Reiter Unterricht der Lehrkraft.
 */
final class LehrerUnterrichtKlassenunterricht {

	private LehrerUnterrichtKlassenunterricht() {
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Bestimmt die Leistungsdaten des Klassenunterrichts.
	 *
	 * @param lernabschnittRepository    das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository   das Repository für die Leistungsdaten der Schüler
	 * @param idSchuljahresabschnitt     die ID des Schuljahresabschnitts
	 * @param idKlasse                   die ID der Klasse
	 * @param idFach                     die ID des Faches
	 * @param kursart                    die Kursart der Leistungsdaten oder null
	 * @param idLehrer                   die ID der Lehrkraft
	 * @param istZusatzkraft             true, wenn die Lehrkraft als Zusatzkraft eingetragen ist, sonst als Fachlehrer
	 *
	 * @return die Leistungsdaten
	 */
	static List<DTOSchuelerLeistungsdaten> getLeistungsdaten(final SchuelerLernabschnittRepository lernabschnittRepository,
			final SchuelerLeistungsdatenRepository leistungsdatenRepository, final long idSchuljahresabschnitt, final long idKlasse,
			final long idFach, final String kursart, final long idLehrer, final boolean istZusatzkraft) {
		final List<Long> idsLernabschnitte = lernabschnittRepository.findListByKlasseAndSchuljahresabschnitt(idKlasse, idSchuljahresabschnitt).stream()
				.filter(la -> (la.WechselNr != null) && (la.WechselNr == 0))
				.map(la -> la.ID)
				.toList();
		if (idsLernabschnitte.isEmpty()) {
			return List.of();
		}
		return leistungsdatenRepository.findListByLernabschnitt(idsLernabschnitte).stream()
				.filter(ld -> (ld.Kurs_ID == null) && (ld.Fach_ID == idFach)
						&& Objects.equals(nullIfBlank(ld.Kursart), nullIfBlank(kursart))
						&& isAssigned(ld, idLehrer, istZusatzkraft))
				.toList();
	}

	/**
	 * Prüft, ob die Lehrkraft in den Leistungsdaten als Fachlehrer bzw. als Zusatzkraft eingetragen ist.
	 *
	 * @param ld               die Leistungsdaten
	 * @param idLehrer         die ID der Lehrkraft
	 * @param istZusatzkraft   true, wenn die Zusatzkraft geprüft wird, sonst der Fachlehrer
	 *
	 * @return true, wenn die Lehrkraft eingetragen ist
	 */
	static boolean isAssigned(final DTOSchuelerLeistungsdaten ld, final long idLehrer, final boolean istZusatzkraft) {
		final Long id = istZusatzkraft ? ld.Zusatzkraft_ID : ld.Fachlehrer_ID;
		return (id != null) && (id == idLehrer);
	}

	/**
	 * Gibt null für einen leeren Text zurück, damit Leistungsdaten ohne Kursart unabhängig von ihrer Speicherung gleich behandelt werden.
	 *
	 * @param text   der Text
	 *
	 * @return der Text oder null, wenn er leer ist
	 */
	private static String nullIfBlank(final String text) {
		return ((text == null) || text.isBlank()) ? null : text;
	}

}
