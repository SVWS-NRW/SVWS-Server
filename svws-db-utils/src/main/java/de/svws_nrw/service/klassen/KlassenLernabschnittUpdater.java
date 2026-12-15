package de.svws_nrw.service.klassen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;

/**
 * Übernimmt Änderungen an Klassen in die aktuellen Lernabschnitte der Schüler dieser Klassen. Die Klassen werden dazu nach dem
 * neuen Wert zusammengefasst, sodass die Anzahl der Datenbankzugriffe nur von der Anzahl der verschiedenen neuen Werte abhängt
 * und nicht von der Anzahl der Klassen oder Schüler.
 */
final class KlassenLernabschnittUpdater {

	private final SchuelerLernabschnittRepository lernabschnittRepository;

	/**
	 * Die Werte einer Klasse, die in die Lernabschnitte übernommen werden.
	 *
	 * @param idJahrgang            die ID des Jahrgangs oder null bei einer jahrgangsübergreifenden Klasse
	 * @param schulgliederung       das Kürzel der Schulgliederung
	 * @param idFachklasse          die ID der Fachklasse
	 * @param klassenart            das Kürzel der Klassenart
	 * @param organisationsform     das Kürzel der Organisationsform
	 * @param istReformpaedagogik   gibt an, ob reformpädagogisch unterrichtet wird
	 * @param pruefungsordnung      das Kürzel der Prüfungsordnung
	 */
	record Values(Long idJahrgang, String schulgliederung, Long idFachklasse, String klassenart, String organisationsform, Boolean istReformpaedagogik,
			String pruefungsordnung) {

		private static Values of(final DTOKlassen klasse) {
			return new Values(klasse.Jahrgang_ID, klasse.ASDSchulformNr, klasse.Fachklasse_ID, klasse.Klassenart, klasse.OrgFormKrz,
					klasse.istReformpaedagogik, klasse.PruefOrdnung);
		}
	}

	/**
	 * Erstellt ein neues Objekt.
	 *
	 * @param lernabschnittRepository   das Repository für den Zugriff auf die Lernabschnitte der Schüler
	 */
	KlassenLernabschnittUpdater(final SchuelerLernabschnittRepository lernabschnittRepository) {
		this.lernabschnittRepository = lernabschnittRepository;
	}

	/**
	 * Bestimmt die Werte der Klassen, um nach dem Ändern die Unterschiede zu erkennen.
	 *
	 * @param klassen   die noch nicht geänderten Klassen
	 *
	 * @return die Werte, zugeordnet zur ID der Klasse
	 */
	static Map<Long, Values> getValues(final List<DTOKlassen> klassen) {
		return klassen.stream()
				.collect(Collectors.toMap(klasse -> klasse.ID, Values::of));
	}

	/**
	 * Übernimmt die geänderten Werte der Klassen. Wird eine Klasse jahrgangsübergreifend, so behalten die Schüler ihren Jahrgang.
	 *
	 * @param klassen        die bereits geänderten Klassen
	 * @param valuesBefore   die Werte der Klassen vor der Änderung
	 * @param jahrgaenge     die neuen Jahrgänge der Klassen, zugeordnet zu ihrer ID
	 */
	void update(final List<DTOKlassen> klassen, final Map<Long, Values> valuesBefore, final Map<Long, DTOJahrgang> jahrgaenge) {
		updateChanged(klassen, valuesBefore, Values::idJahrgang, (idsKlassen, idJahrgang) -> {
			if (idJahrgang != null) {
				lernabschnittRepository.updateJahrgangByKlassen(idsKlassen, idJahrgang, jahrgaenge.get(idJahrgang).ASDJahrgang);
			}
		});
		updateChanged(klassen, valuesBefore, Values::schulgliederung, lernabschnittRepository::updateSchulgliederungByKlassen);
		updateChanged(klassen, valuesBefore, Values::idFachklasse, lernabschnittRepository::updateFachklasseByKlassen);
		updateChanged(klassen, valuesBefore, Values::klassenart, lernabschnittRepository::updateKlassenartByKlassen);
		updateChanged(klassen, valuesBefore, Values::organisationsform, lernabschnittRepository::updateOrganisationsformByKlassen);
		updateChanged(klassen, valuesBefore, Values::istReformpaedagogik, lernabschnittRepository::updateReformpaedagogikByKlassen);
		updateChanged(klassen, valuesBefore, Values::pruefungsordnung, lernabschnittRepository::updatePruefungsordnungByKlassen);
	}

	private static <V> void updateChanged(final List<DTOKlassen> klassen, final Map<Long, Values> valuesBefore, final Function<Values, V> getValue,
			final BiConsumer<List<Long>, V> update) {
		// Kein groupingBy, da auch der Wert null übernommen wird
		final var idsByValue = new HashMap<V, List<Long>>();
		for (final var klasse : klassen) {
			final var value = getValue.apply(Values.of(klasse));
			if (!Objects.equals(value, getValue.apply(valuesBefore.get(klasse.ID)))) {
				idsByValue.computeIfAbsent(value, v -> new ArrayList<>()).add(klasse.ID);
			}
		}
		idsByValue.forEach((value, idsKlassen) -> update.accept(idsKlassen, value));
	}

}
