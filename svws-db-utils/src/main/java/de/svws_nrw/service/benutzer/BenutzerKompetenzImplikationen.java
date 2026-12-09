package de.svws_nrw.service.benutzer;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import jakarta.validation.constraints.NotNull;

/**
 * Zentrale Definition der impliziten Benutzerkompetenzen.
 * Eine Kompetenz kann eine andere Kompetenz voraussetzen, z. B. setzt "Ändern" das Recht "Ansehen" voraus.
 * Wird eine Kompetenz gesetzt, wird ihre Voraussetzung mitgesetzt. Wird eine Voraussetzung entfernt,
 * werden die davon abhängigen Kompetenzen mitentfernt.
 * Die Voraussetzungen werden nicht transitiv aufgelöst.
 */
public final class BenutzerKompetenzImplikationen {

	/**
	 * Ordnet jeder vorausgesetzten Kompetenz die Kompetenzen zu, die nur zusammen mit ihr gesetzt sein dürfen.
	 * Schlüssel: die Voraussetzung, Wert: die davon abhängigen Kompetenzen.
	 */
	private static final Map<BenutzerKompetenz, List<BenutzerKompetenz>> DEPENDENTS_BY_PREREQUISITE = Map.of(
			BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN, List.of(
					BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN,
					BenutzerKompetenz.SCHUELER_LOESCHEN,
					BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN,
					BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN,
					BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN));

	private BenutzerKompetenzImplikationen() {
		throw new IllegalStateException("Utility-Klasse darf nicht instanziiert werden.");
	}

	/**
	 * Ergänzt die übergebenen Kompetenz-IDs um die IDs der Kompetenzen, die sie voraussetzen.
	 *
	 * @param ids   die IDs der Kompetenzen
	 *
	 * @return die übergebenen IDs zusammen mit den IDs ihrer Voraussetzungen, aufsteigend sortiert und ohne Duplikate
	 */
	public static @NotNull List<Long> withPrerequisites(final @NotNull Collection<Long> ids) {
		final var voraussetzungen = ids.stream()
				.flatMap(BenutzerKompetenzImplikationen::getPrerequisites);
		return mergeSorted(ids, voraussetzungen);
	}

	/**
	 * Ergänzt die übergebenen Kompetenz-IDs um die IDs der Kompetenzen, die von ihnen abhängen.
	 *
	 * @param ids   die IDs der Kompetenzen
	 *
	 * @return die übergebenen IDs zusammen mit den IDs der abhängigen Kompetenzen, aufsteigend sortiert und ohne Duplikate
	 */
	public static @NotNull List<Long> withDependents(final @NotNull Collection<Long> ids) {
		final var abhaengige = ids.stream()
				.flatMap(BenutzerKompetenzImplikationen::getDependents);
		return mergeSorted(ids, abhaengige);
	}

	private static Stream<Long> getPrerequisites(final long id) {
		final var kompetenz = BenutzerKompetenz.getByID(id);
		if (kompetenz == null) {
			return Stream.empty();
		}
		return DEPENDENTS_BY_PREREQUISITE.entrySet().stream()
				.filter(e -> e.getValue().contains(kompetenz))
				.map(e -> e.getKey().daten.id);
	}

	private static Stream<Long> getDependents(final long id) {
		final var kompetenz = BenutzerKompetenz.getByID(id);
		if (kompetenz == null) {
			return Stream.empty();
		}
		return DEPENDENTS_BY_PREREQUISITE.getOrDefault(kompetenz, List.of()).stream()
				.map(k -> k.daten.id);
	}

	private static List<Long> mergeSorted(final Collection<Long> ids, final Stream<Long> ergaenzungen) {
		return Stream.concat(ids.stream(), ergaenzungen)
				.distinct()
				.sorted()
				.toList();
	}

}
