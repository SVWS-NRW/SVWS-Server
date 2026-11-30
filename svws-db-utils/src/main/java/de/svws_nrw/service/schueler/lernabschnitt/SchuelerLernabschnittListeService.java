package de.svws_nrw.service.schueler.lernabschnitt;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittListeEintragMapper;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service liefert die Liste der Lernabschnitte eines Schülers als {@link SchuelerLernabschnittListeEintrag}.
 */
public final class SchuelerLernabschnittListeService {

	private static final String SCHUELER_NICHT_GEFUNDEN = "Ein Schüler mit der ID %d wurde nicht gefunden.";
	private static final String KEIN_SCHULJAHRESABSCHNITT = "Zum Lernabschnitt mit der ID %d wurde kein Schuljahresabschnitt gefunden.";

	/** Die Wechsel-Nummer des aktuellen Lernabschnitts eines Schuljahresabschnitts. */
	private static final int WECHSEL_NR_AKTUELL = 0;

	/** Sortiert nach Schuljahr, Abschnitt und Wechsel-Nr. Der aktuelle Lernabschnitt steht im Abschnitt zuletzt. */
	private static final Comparator<SchuelerLernabschnittListeEintrag> SORTIERUNG = Comparator
			.comparingInt((final SchuelerLernabschnittListeEintrag e) -> e.schuljahr)
			.thenComparingInt(e -> e.abschnitt)
			.thenComparing(e -> e.wechselNr == WECHSEL_NR_AKTUELL)
			.thenComparingInt(e -> e.wechselNr);

	private final SchuelerRepository schuelerRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final KlassenRepository klassenRepository;
	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final SchuelerLernabschnittListeEintragMapper mapper;

	/**
	 * Erstellt einen neuen {@link SchuelerLernabschnittListeService}.
	 *
	 * @param schuelerRepository                das Repository für die Schüler
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param klassenRepository                 das Repository für die Klassen
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param mapper                            der Mapper für die Listeneinträge
	 */
	public SchuelerLernabschnittListeService(
			final SchuelerRepository schuelerRepository,
			final SchuelerLernabschnittRepository lernabschnittRepository,
			final KlassenRepository klassenRepository,
			final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final SchuelerLernabschnittListeEintragMapper mapper) {
		this.schuelerRepository = schuelerRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.klassenRepository = klassenRepository;
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.mapper = mapper;
	}

	/**
	 * Bestimmt die Lernabschnitte eines Schülers, ergänzt um Klasse und Schuljahresabschnitt. Die Liste ist nach Schuljahr,
	 * Abschnitt und Wechsel-Nr. sortiert, wobei der aktuelle Lernabschnitt (Wechsel-Nr. 0) im Abschnitt zuletzt steht.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die sortierte Liste der Lernabschnitte, leer wenn keine vorhanden sind
	 */
	public List<SchuelerLernabschnittListeEintrag> getListByIdSchueler(final long idSchueler) {
		validateSchuelerExists(idSchueler);
		final var lernabschnitte = lernabschnittRepository.findListBySchuelerIDs(List.of(idSchueler));
		final var klassen = loadKlassen(lernabschnitte);
		final var schuljahresabschnitte = loadSchuljahresabschnitte(lernabschnitte);
		return toSortedList(lernabschnitte, schuljahresabschnitte, klassen);
	}

	private void validateSchuelerExists(final long idSchueler) {
		if (!schuelerRepository.existsById(idSchueler)) {
			throw new ApiOperationException(Status.NOT_FOUND, SCHUELER_NICHT_GEFUNDEN.formatted(idSchueler));
		}
	}

	private Map<Long, DTOKlassen> loadKlassen(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		final var idsKlassen = lernabschnitte.stream()
				.map(l -> l.Klassen_ID)
				.filter(Objects::nonNull)
				.distinct()
				.toList();
		return klassenRepository.findMapByIds(idsKlassen);
	}

	private Map<Long, DTOSchuljahresabschnitte> loadSchuljahresabschnitte(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		final var idsSchuljahresabschnitte = lernabschnitte.stream()
				.map(l -> l.Schuljahresabschnitts_ID)
				.distinct()
				.toList();
		return schuljahresabschnitteRepository.findMapByIds(idsSchuljahresabschnitte);
	}

	private List<SchuelerLernabschnittListeEintrag> toSortedList(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final Map<Long, DTOSchuljahresabschnitte> schuljahresabschnitte, final Map<Long, DTOKlassen> klassen) {
		return lernabschnitte.stream()
				.map(l -> toApi(l, schuljahresabschnitte, klassen))
				.sorted(SORTIERUNG)
				.toList();
	}

	private SchuelerLernabschnittListeEintrag toApi(final DTOSchuelerLernabschnittsdaten lernabschnitt,
			final Map<Long, DTOSchuljahresabschnitte> schuljahresabschnitte, final Map<Long, DTOKlassen> klassen) {
		final var schuljahresabschnitt = schuljahresabschnitte.get(lernabschnitt.Schuljahresabschnitts_ID);
		if (schuljahresabschnitt == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, KEIN_SCHULJAHRESABSCHNITT.formatted(lernabschnitt.ID));
		}
		final var klasse = (lernabschnitt.Klassen_ID == null) ? null : klassen.get(lernabschnitt.Klassen_ID);
		return mapper.toApi(lernabschnitt, schuljahresabschnitt, klasse);
	}

}
