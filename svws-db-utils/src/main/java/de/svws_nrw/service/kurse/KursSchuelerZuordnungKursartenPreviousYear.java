package de.svws_nrw.service.kurse;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;

/**
 * Die Kursarten E und G der Schüler in den Fächern der Differenzierungskurse im letzten Abschnitt des Vorjahres. Sie werden je
 * Schuljahr der Kurse mit einer Abfrage geladen, ohne die Abschnitte, Lernabschnitte und Leistungsdaten des Vorjahres zu laden.
 */
final class KursSchuelerZuordnungKursartenPreviousYear {

	private final Map<Integer, HashMap2D<Long, Long, String>> kursartenBySchuljahr = new HashMap<>();

	/**
	 * Lädt die Kursarten des Vorjahres. Kurse, die keine Differenzierungskurse sind, werden übergangen.
	 *
	 * @param repository       das Repository für die Leistungsdaten
	 * @param lernabschnitte   die Lernabschnitte der Schüler, zugeordnet zu den Daten ihres Kurses
	 */
	KursSchuelerZuordnungKursartenPreviousYear(final SchuelerLeistungsdatenRepository repository,
			final Map<KursSchuelerZuordnungContext, ? extends Collection<DTOSchuelerLernabschnittsdaten>> lernabschnitte) {
		final Map<Integer, Set<Long>> idsSchuelerBySchuljahr = new HashMap<>();
		final Map<Integer, Set<Long>> idsFaecherBySchuljahr = new HashMap<>();
		for (final var entry : lernabschnitte.entrySet()) {
			final KursSchuelerZuordnungContext context = entry.getKey();
			if (!context.isDifferenzierungskurs() || entry.getValue().isEmpty()) {
				continue;
			}
			final int schuljahr = context.schuljahr();
			entry.getValue().forEach(la -> idsSchuelerBySchuljahr.computeIfAbsent(schuljahr, k -> new LinkedHashSet<>()).add(la.Schueler_ID));
			idsFaecherBySchuljahr.computeIfAbsent(schuljahr, k -> new LinkedHashSet<>()).add(context.kurs().Fach_ID);
		}
		for (final var entry : idsSchuelerBySchuljahr.entrySet()) {
			final int previousYear = entry.getKey() - 1;
			final List<String> kursarten = List.of(ZulaessigeKursart.E.daten(previousYear).kuerzel, ZulaessigeKursart.G.daten(previousYear).kuerzel);
			kursartenBySchuljahr.put(entry.getKey(), repository.getMap2DKursartOfLastAbschnitt(previousYear, List.copyOf(entry.getValue()),
					List.copyOf(idsFaecherBySchuljahr.get(entry.getKey())), kursarten));
		}
	}

	/**
	 * Gibt die Kursart E oder G des Schülers im Fach des Kurses im letzten Abschnitt des Vorjahres zurück.
	 *
	 * @param context      die Daten des Kurses
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Kursart oder null
	 */
	String get(final KursSchuelerZuordnungContext context, final long idSchueler) {
		final HashMap2D<Long, Long, String> kursarten = kursartenBySchuljahr.get(context.schuljahr());
		return (kursarten == null) ? null : kursarten.getOrNull(idSchueler, context.kurs().Fach_ID);
	}

}
