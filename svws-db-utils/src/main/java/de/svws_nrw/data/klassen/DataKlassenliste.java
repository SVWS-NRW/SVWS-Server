package de.svws_nrw.data.klassen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.klassen.KlassenDatenMinimal;
import de.svws_nrw.asd.data.klassen.KlassenListeEintrag;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.data.DataManagerRevised;
import de.svws_nrw.data.Responses;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassenLeitung;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser DataManager stellt Funktionalität zum Laden von {@link KlassenListeEintrag} Objekten bereit.
 */
public final class DataKlassenliste extends DataManagerRevised<Long, DTOKlassen, KlassenListeEintrag> {

	/**
	 * Default Konstruktor
	 *
	 * @param conn DBEntityManager
	 */
	public DataKlassenliste(final DBEntityManager conn) {
		super(conn);
	}

	/**
	 * Methode liefert eine Liste von {@link KlassenListeEintrag} zur angegebenen SchuljahresabschnittID.
	 *
	 * @param idSchuljahresabschnitt ID des Schuljahresabschnittes
	 *
	 * @return Liste von KlassenListeEintrag Objekten
	 */
	public Response getListBySchuljahresabschnittIDAsResponse(final Long idSchuljahresabschnitt) {
		List<KlassenListeEintrag> klassenListe = new ArrayList<>();

		final Map<Long, Integer> anzahlSchuelerByIdKlasse = getAnzahlSchuelerByIdKlasse(idSchuljahresabschnitt);
		final List<DTOKlassen> klassen = getKlassenByIdSchuljahresabschnitt(idSchuljahresabschnitt);
		final var idsKlassen = klassen.stream()
				.map(k -> k.ID)
				.toList();

		if (!idsKlassen.isEmpty()) {
			klassenListe = getKlassenListen(idsKlassen, klassen, anzahlSchuelerByIdKlasse);
		}

		return Responses.ok(klassenListe);
	}

	/**
	 * Methode liefert eine Liste von {@link KlassenDatenMinimal} zur angegebenen SchuljahresabschnittID.
	 *
	 * @param idSchuljahresabschnitt ID des Schuljahresabschnittes
	 *
	 * @return Liste von KlassenDatenMinimal Objekten
	 */
	public Response getKlassenDatenMinimalByIdSchuljahresabschnitt(final Long idSchuljahresabschnitt) {
		final List<DTOKlassen> klassen = getKlassenByIdSchuljahresabschnitt(idSchuljahresabschnitt);
		if (klassen.isEmpty()) {
			return Responses.ok(List.of());
		}
		final int schuljahr = conn.getUser().schuleGetSchuljahresabschnittByIdOrDefault(idSchuljahresabschnitt).schuljahr;
		final Schulform schulform = conn.getUser().schuleGetSchulform();
		final List<KlassenDatenMinimal> klassenliste = klassen.stream()
				.map(k -> mapKlassenDatenMinimal(k, schuljahr, schulform))
				.toList();
		return Responses.ok(klassenliste);
	}

	@Override
	protected KlassenListeEintrag map(final DTOKlassen entity) {
		final KlassenListeEintrag dto = new KlassenListeEintrag();
		dto.id = entity.ID;
		dto.idSchuljahresabschnitt = entity.Schuljahresabschnitts_ID;
		dto.kuerzel = entity.Klasse;
		dto.idJahrgang = entity.Jahrgang_ID;
		dto.parallelitaet = getParallelitaet(entity);
		dto.beschreibung = Objects.toString(entity.Bezeichnung, "");
		dto.sortierung = Objects.requireNonNullElse(entity.Sortierung, 32000);
		return dto;
	}


	private List<KlassenListeEintrag> getKlassenListen(final List<Long> idsKlassen, final List<DTOKlassen> klassen,
			final Map<Long, Integer> anzahlSchuelerByIdKlasse) {
		final Map<Long, List<Long>> idsLehrerByIdKlasse = conn
				.queryList(DTOKlassenLeitung.QUERY_LIST_BY_KLASSEN_ID, DTOKlassenLeitung.class, idsKlassen).stream()
				.collect(Collectors.groupingBy(
						dto -> dto.Klassen_ID,
						Collectors.mapping(dto -> dto.Lehrer_ID, Collectors.toList())
				));

		return klassen.stream()
				.map(k -> mapWithAnzahlSchueler(k, anzahlSchuelerByIdKlasse, idsLehrerByIdKlasse))
				.toList();
	}

	private static KlassenDatenMinimal mapKlassenDatenMinimal(final DTOKlassen entity, final int schuljahr, final Schulform schulform) {
		final var dto = new KlassenDatenMinimal();
		dto.id = entity.ID;
		dto.idSchuljahresabschnitt = entity.Schuljahresabschnitts_ID;
		dto.kuerzel = entity.Klasse;
		dto.idJahrgang = entity.Jahrgang_ID;
		dto.beschreibung = entity.Bezeichnung;
		dto.parallelitaet = getParallelitaet(entity);
		dto.idFachklasse = entity.Fachklasse_ID;
		final Schulgliederung gliederung = Schulgliederung.getBySchuljahrAndSchulformAndSchluesselOrDefault(schuljahr, schulform, entity.ASDSchulformNr);
		dto.idSchulgliederung = (gliederung == null) ? -1 : gliederung.daten(schuljahr).id;
		return dto;
	}

	private Map<Long, Integer> getAnzahlSchuelerByIdKlasse(final Long idSchuljahresabschnitt) {

		final var querySchueler = """
				SELECT Klassen_ID, COUNT(*)
				FROM SchuelerLernabschnittsdaten
				WHERE Klassen_ID IS NOT NULL
				  AND WechselNr = 0
				  AND Schuljahresabschnitts_ID = ?1
				GROUP BY Klassen_ID
				""";

		return conn.queryNativeWithParameters(querySchueler, idSchuljahresabschnitt)
				.stream()
				.collect(Collectors.toMap(
						row -> ((Number) row[0]).longValue(),
						row -> ((Number) row[1]).intValue()
				));
	}

	private KlassenListeEintrag mapWithAnzahlSchueler(final DTOKlassen dto, final Map<Long, Integer> anzahlZugehoerigerSchuelerByIdKlasse,
			final Map<Long, List<Long>> idsLehrerByIdKlasse) {
		final KlassenListeEintrag klassenListeEintrag = map(dto);
		klassenListeEintrag.anzahlZugeordneteSchueler = anzahlZugehoerigerSchuelerByIdKlasse.getOrDefault(dto.ID, 0);
		klassenListeEintrag.idsKlassenleitungen = idsLehrerByIdKlasse.getOrDefault(dto.ID, Collections.emptyList());
		return klassenListeEintrag;
	}

	private List<DTOKlassen> getKlassenByIdSchuljahresabschnitt(final Long idSchuljahresabschnitt) {
		if (idSchuljahresabschnitt == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die ID für den Schuljahresabschnitt darf nicht null sein.");
		}
		return conn.queryList(DTOKlassen.QUERY_BY_SCHULJAHRESABSCHNITTS_ID, DTOKlassen.class, idSchuljahresabschnitt);
	}

	private static String getParallelitaet(final DTOKlassen klasse) {
		return ((klasse.ASDKlasse == null) || (klasse.ASDKlasse.length() < 3)) ? null : klasse.ASDKlasse.substring(2);
	}

}
