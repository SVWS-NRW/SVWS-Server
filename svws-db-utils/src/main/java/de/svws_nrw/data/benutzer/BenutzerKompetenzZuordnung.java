package de.svws_nrw.data.benutzer;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.benutzer.BenutzerKompetenzImplikationen;
import jakarta.ws.rs.core.Response.Status;

/**
 * Setzt und entfernt die direkt zugeordneten Kompetenzen eines Benutzers bzw. einer Benutzergruppe.
 * Dabei werden die impliziten Kompetenzen aus {@link BenutzerKompetenzImplikationen} berücksichtigt.
 *
 * @param <T>   der Typ des Datenbank-DTOs für die Zuordnung einer Kompetenz
 */
final class BenutzerKompetenzZuordnung<T> {

	private final DBEntityManager conn;
	private final Class<T> dtoClass;
	private final BiFunction<Long, Long, T> dtoFactory;
	private final Consumer<Long> validateOwnerExists;
	private final Consumer<List<Long>> validateKompetenzenZulaessig;
	private final Function<Long, Map<Long, List<String>>> getBezeichnungenGruppenByIdKompetenz;
	private final String fehlermeldungIdNull;

	/**
	 * Erstellt die Kompetenzzuordnung für einen Benutzer bzw. eine Benutzergruppe.
	 *
	 * @param conn                                   die Datenbank-Verbindung
	 * @param dtoClass                               die Klasse des Datenbank-DTOs für die Zuordnung einer Kompetenz
	 * @param dtoFactory                             erzeugt das DTO aus der ID des Inhabers und der ID der Kompetenz
	 * @param validateOwnerExists                    prüft, ob der Inhaber (Benutzer oder Benutzergruppe) mit der ID existiert
	 * @param validateKompetenzenZulaessig           prüft, ob die Kompetenzen für die Schulform zulässig sind
	 * @param getBezeichnungenGruppenByIdKompetenz   bestimmt zu jeder Kompetenz, die dem Inhaber über Benutzergruppen vererbt wird,
	 *                                               die Bezeichnungen der vererbenden Benutzergruppen
	 * @param fehlermeldungIdNull                    die Fehlermeldung, falls die ID des Inhabers oder der Kompetenzen fehlt
	 */
	BenutzerKompetenzZuordnung(
			final DBEntityManager conn,
			final Class<T> dtoClass,
			final BiFunction<Long, Long, T> dtoFactory,
			final Consumer<Long> validateOwnerExists,
			final Consumer<List<Long>> validateKompetenzenZulaessig,
			final Function<Long, Map<Long, List<String>>> getBezeichnungenGruppenByIdKompetenz,
			final String fehlermeldungIdNull) {
		this.conn = conn;
		this.dtoClass = dtoClass;
		this.dtoFactory = dtoFactory;
		this.validateOwnerExists = validateOwnerExists;
		this.validateKompetenzenZulaessig = validateKompetenzenZulaessig;
		this.getBezeichnungenGruppenByIdKompetenz = getBezeichnungenGruppenByIdKompetenz;
		this.fehlermeldungIdNull = fehlermeldungIdNull;
	}

	/**
	 * Setzt die übergebenen Kompetenzen und die Kompetenzen, die von ihnen vorausgesetzt werden.
	 * Bereits gesetzte Kompetenzen werden übersprungen.
	 *
	 * @param idOwner          die ID des Inhabers (Benutzer oder Benutzergruppe)
	 * @param idsKompetenzen   die IDs der Kompetenzen
	 *
	 * @return die aufsteigend sortierten IDs der übergebenen Kompetenzen und ihrer Voraussetzungen
	 */
	List<Long> add(final Long idOwner, final List<Long> idsKompetenzen) {
		validateKompetenzAenderung(idOwner, idsKompetenzen);
		final var idsKompetenzenMitVoraussetzungen = BenutzerKompetenzImplikationen.withPrerequisites(idsKompetenzen);
		validateKompetenzenZulaessig.accept(idsKompetenzenMitVoraussetzungen);

		idsKompetenzenMitVoraussetzungen.forEach(idKompetenz -> persistIfMissing(idOwner, idKompetenz));
		return idsKompetenzenMitVoraussetzungen;
	}

	/**
	 * Entfernt die übergebenen Kompetenzen und die Kompetenzen, die von ihnen abhängen.
	 * Nicht gesetzte Kompetenzen werden übersprungen. Wird eine der übergebenen Kompetenzen über eine Benutzergruppe
	 * vererbt, wird nichts entfernt und eine ApiOperationException mit dem Status 409 geworfen, damit die davon
	 * abhängigen Kompetenzen nicht verloren gehen.
	 *
	 * @param idOwner          die ID des Inhabers (Benutzer oder Benutzergruppe)
	 * @param idsKompetenzen   die IDs der Kompetenzen
	 *
	 * @return die aufsteigend sortierten IDs der übergebenen Kompetenzen und der von ihnen abhängigen Kompetenzen
	 */
	List<Long> remove(final Long idOwner, final List<Long> idsKompetenzen) {
		validateKompetenzAenderung(idOwner, idsKompetenzen);
		validateKompetenzenZulaessig.accept(idsKompetenzen);
		validateNotVererbt(idOwner, idsKompetenzen);

		final var idsKompetenzenMitAbhaengigen = BenutzerKompetenzImplikationen.withDependents(idsKompetenzen);
		idsKompetenzenMitAbhaengigen.forEach(idKompetenz -> removeIfPresent(idOwner, idKompetenz));
		return idsKompetenzenMitAbhaengigen;
	}

	private void validateKompetenzAenderung(final Long idOwner, final List<Long> idsKompetenzen) {
		if ((idOwner == null) || (idsKompetenzen == null) || containsNull(idsKompetenzen)) {
			throw new ApiOperationException(Status.NOT_FOUND, fehlermeldungIdNull);
		}
		validateOwnerExists.accept(idOwner);

		idsKompetenzen.stream()
				.filter(idKompetenz -> BenutzerKompetenz.getByID(idKompetenz) == null)
				.findFirst()
				.ifPresent(idKompetenz -> {
					throw new ApiOperationException(Status.NOT_FOUND, "Die Benutzerkompetenz mit der ID " + idKompetenz + " existiert nicht!");
				});
	}

	private void validateNotVererbt(final Long idOwner, final List<Long> idsKompetenzen) {
		final var bezeichnungenGruppenByIdKompetenz = getBezeichnungenGruppenByIdKompetenz.apply(idOwner);
		idsKompetenzen.stream()
				.filter(bezeichnungenGruppenByIdKompetenz::containsKey)
				.findFirst()
				.ifPresent(idKompetenz -> {
					throw new ApiOperationException(Status.CONFLICT,
							createFehlermeldungVererbt(idKompetenz, bezeichnungenGruppenByIdKompetenz.get(idKompetenz)));
				});
	}

	private static String createFehlermeldungVererbt(final long idKompetenz, final List<String> bezeichnungenGruppen) {
		final var bezeichnungGruppen = bezeichnungenGruppen.stream()
				.sorted()
				.collect(Collectors.joining(", "));
		final var gruppeLabel = (bezeichnungenGruppen.size() == 1) ? "Benutzergruppe" : "Benutzergruppen";
		return String.format("Über die %s '%s' wird dem Benutzer die Kompetenz '%s' bereits vererbt. Sie kann daher nicht direkt entzogen werden.",
				 gruppeLabel, bezeichnungGruppen, BenutzerKompetenz.getByID(idKompetenz).daten.bezeichnung);
	}

	private static boolean containsNull(final List<Long> idsKompetenzen) {
		return idsKompetenzen.stream()
				.anyMatch(Objects::isNull);
	}

	private void persistIfMissing(final long idOwner, final long idKompetenz) {
		if (conn.queryByKey(dtoClass, idOwner, idKompetenz) == null) {
			conn.transactionPersist(dtoFactory.apply(idOwner, idKompetenz));
		}
	}

	private void removeIfPresent(final long idOwner, final long idKompetenz) {
		final var dto = conn.queryByKey(dtoClass, idOwner, idKompetenz);
		if (dto != null) {
			conn.transactionRemove(dto);
		}
	}

}
