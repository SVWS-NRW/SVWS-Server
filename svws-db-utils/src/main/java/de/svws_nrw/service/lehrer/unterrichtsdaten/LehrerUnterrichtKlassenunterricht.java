package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;

/**
 * Bestimmt die Leistungsdaten eines Klassenunterrichts einer Lehrkraft: die Leistungsdaten ohne Kurs in Fach und Kursart in den
 * Lernabschnitten der Schüler der Klasse ohne Löschvermerk mit der Wechselnummer 0 im Schuljahresabschnitt, in denen die Lehrkraft
 * Fachlehrer bzw. Zusatzkraft ist. Dies entspricht den Zeilen des Klassenunterrichts im Reiter Unterricht der Lehrkraft.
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
	 * @param idLehrer                   die ID der Lehrkraft oder null für die Leistungsdaten ohne Lehrkraft
	 * @param istZusatzkraft             true, wenn die Lehrkraft als Zusatzkraft eingetragen ist, sonst als Fachlehrer
	 *
	 * @return die Leistungsdaten
	 */
	static List<DTOSchuelerLeistungsdaten> getLeistungsdaten(final SchuelerLernabschnittRepository lernabschnittRepository,
			final SchuelerLeistungsdatenRepository leistungsdatenRepository, final long idSchuljahresabschnitt, final long idKlasse,
			final long idFach, final String kursart, final Long idLehrer, final boolean istZusatzkraft) {
		final List<Long> idsLernabschnitte = getLernabschnitte(lernabschnittRepository, idSchuljahresabschnitt, idKlasse).stream().map(la -> la.ID).toList();
		if (idsLernabschnitte.isEmpty()) {
			return List.of();
		}
		return leistungsdatenRepository.findListByLernabschnitt(idsLernabschnitte).stream()
				.filter(ld -> isKlassenunterricht(ld, idFach, kursart) && isAssigned(ld, idLehrer, istZusatzkraft))
				.toList();
	}

	/**
	 * Bestimmt die Lernabschnitte der Schüler der Klasse mit der Wechselnummer 0. Schüler mit Löschvermerk werden nicht berücksichtigt, da
	 * sie auch in den Ansichten des Unterrichts nicht enthalten sind.
	 *
	 * @param lernabschnittRepository   das Repository für die Lernabschnitte der Schüler
	 * @param idSchuljahresabschnitt    die ID des Schuljahresabschnitts
	 * @param idKlasse                  die ID der Klasse
	 *
	 * @return die Lernabschnitte
	 */
	static List<DTOSchuelerLernabschnittsdaten> getLernabschnitte(final SchuelerLernabschnittRepository lernabschnittRepository,
			final long idSchuljahresabschnitt, final long idKlasse) {
		return lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(idKlasse), idSchuljahresabschnitt);
	}

	/**
	 * Prüft, ob die Leistungsdaten zu einem Klassenunterricht in dem Fach mit der Kursart gehören.
	 *
	 * @param ld        die Leistungsdaten
	 * @param idFach    die ID des Faches
	 * @param kursart   die Kursart oder null
	 *
	 * @return true, wenn die Leistungsdaten ohne Kurs sind und Fach und Kursart übereinstimmen
	 */
	static boolean isKlassenunterricht(final DTOSchuelerLeistungsdaten ld, final long idFach, final String kursart) {
		return (ld.Kurs_ID == null) && (ld.Fach_ID == idFach) && Objects.equals(nullIfBlank(ld.Kursart), nullIfBlank(kursart));
	}

	/**
	 * Prüft, ob die Lehrkraft in den Leistungsdaten als Fachlehrer bzw. als Zusatzkraft eingetragen ist. Ohne Lehrkraft wird
	 * geprüft, ob in den Leistungsdaten keine Lehrkraft eingetragen ist.
	 *
	 * @param ld               die Leistungsdaten
	 * @param idLehrer         die ID der Lehrkraft oder null
	 * @param istZusatzkraft   true, wenn die Zusatzkraft geprüft wird, sonst der Fachlehrer
	 *
	 * @return true, wenn die Lehrkraft eingetragen ist bzw. ohne Lehrkraft, wenn keine eingetragen ist
	 */
	static boolean isAssigned(final DTOSchuelerLeistungsdaten ld, final Long idLehrer, final boolean istZusatzkraft) {
		return Objects.equals(istZusatzkraft ? ld.Zusatzkraft_ID : ld.Fachlehrer_ID, idLehrer);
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
