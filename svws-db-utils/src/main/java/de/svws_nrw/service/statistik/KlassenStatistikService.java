package de.svws_nrw.service.statistik;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.klassen.KlassenleitungenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.validation.constraints.NotNull;

/**
 * Ein Service für den Zugriff auf die Klassendaten für die Statistik
 */
public final class KlassenStatistikService {

	/** Das Repository für den Zugriff auf die Klassen-Daten */
	private final EigeneSchuleRepository eigeneSchuleRepository;

	/** Das Repository für den Zugriff auf die Klassen-Daten */
	private final KlassenRepository klassenRepository;

	/** Das Repository für den Zugriff auf die Klassenleitungen */
	private final KlassenleitungenRepository klassenleitungenRepository;

	/** Das Repository für den Zugriff auf die Lernabschnitte für die Bestimmung der Schüler einer Klasse */
	private final SchuelerLernabschnittRepository lernabschnitteRepository;

	/** Der Service für den Zugriff auf die Schuljahresabschnitte */
	private final SchuljahresabschnittService schuljahresabschnittService;


	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param eigeneSchuleRepository             das Repository für die Schuldaten
	 * @param klassenRepository            das Repository für die Klassendaten
	 * @param klassenleitungenRepository   das Repository für die Klassenleitungen
	 * @param lernabschnitteRepository     das Repository für die Lernabschnitte
	 * @param schuljahresabschnittService  der SchuljahresabschnittService
	 */
	public KlassenStatistikService(final EigeneSchuleRepository eigeneSchuleRepository,
			final KlassenRepository klassenRepository,
			final KlassenleitungenRepository klassenleitungenRepository,
			final SchuelerLernabschnittRepository lernabschnitteRepository,
			final SchuljahresabschnittService schuljahresabschnittService) {
		this.eigeneSchuleRepository = eigeneSchuleRepository;
		this.klassenRepository = klassenRepository;
		this.klassenleitungenRepository = klassenleitungenRepository;
		this.lernabschnitteRepository = lernabschnitteRepository;
		this.schuljahresabschnittService = schuljahresabschnittService;
	}


	private static KlassenStatistikGesamt map(final DTOKlassen dtoKlasse, final List<Long> klassenleitungen, final List<Long> idsSchueler,
			final Schulform schulform, final int schuljahr) {
		// Erzeuge das Core-DTO mit den grundlegenden Daten
		final var daten = new KlassenStatistikGesamt();
		daten.id = dtoKlasse.ID;
		daten.idSchuljahresabschnitt = dtoKlasse.Schuljahresabschnitts_ID;
		daten.kuerzel = dtoKlasse.Klasse;
		daten.idJahrgang = dtoKlasse.Jahrgang_ID;
		daten.parallelitaet = ((dtoKlasse.ASDKlasse == null) || (dtoKlasse.ASDKlasse.length() < 3)) ? null : dtoKlasse.ASDKlasse.substring(2);
		daten.idSchulgliederung = mapIdSchulgliederung(dtoKlasse.ASDSchulformNr, schulform, schuljahr);
		daten.sortierung = dtoKlasse.Sortierung;
		daten.teilstandort = Objects.toString(dtoKlasse.AdrMerkmal, "");
		daten.istJva = Boolean.TRUE.equals(dtoKlasse.istJva);
		daten.istReformpaedagogik = Boolean.TRUE.equals(dtoKlasse.istReformpaedagogik);

		daten.klassenLeitungen = klassenleitungen;
		daten.idsSchueler = idsSchueler;
		return daten;
	}


	/**
	 * Gibt die Liste aller Statistik-relevanten Lehrer für den an der Schule aktuellen Schuljahresabschnitt zurück.
	 *
	 * @return die Liste aller Statistik-relevanten Lehrer
	 */
	public @NotNull List<KlassenStatistikGesamt> getList() {
		// Bestimme den aktuellen Schuljahresabschnitt der Schule
		final long idSchuljahresabschnitt = eigeneSchuleRepository.getIdSchuljahresabschnitt();

		// Bestimme zunächst die Statistik-Relevanten Lehrkräfte und deren IDs
		final List<DTOKlassen> listKlassen = klassenRepository.getListBySchuljahresabschnitt(idSchuljahresabschnitt);
		final List<Long> listKlassenIDs = listKlassen.stream().map(l -> l.ID).toList();

		// Bestimme die Zuordnung der Klassenleitungen zu den einzelnen Klassen
		final var mapKlassenleitungen = klassenleitungenRepository.getMapKlassenleitungen(listKlassenIDs);

		// Bestimme über die zugehörigen Lernabschnittsdaten die Zuordnung der Schüler zu den einzelnen Klassen
		final var mapKlassenSchueler = lernabschnitteRepository.getMapKlassenSchueler(listKlassenIDs);

		// Bestimme die Schulform und das Schuljahr
		final Schulform schulform = eigeneSchuleRepository.getSchulform();
		final int schuljahr = schuljahresabschnittService.getById(idSchuljahresabschnitt).schuljahr;

		// Erstelle die Liste der Core-DTOs anhand der zuvor geladenen Daten
		return listKlassen.stream().map(dtoKlasse -> map(dtoKlasse,
				mapKlassenleitungen.getOrDefault(dtoKlasse.ID, Collections.emptyList()),
				mapKlassenSchueler.getOrDefault(dtoKlasse.ID, Collections.emptyList()), schulform, schuljahr)).toList();
	}

	/**
	 * Bestimmt die ID der Schulgliederung anhand des Schlüssels aus der Klasse. Wird dazu keine Schulgliederung
	 * gefunden, so wird die Default-Schulgliederung der Schulform verwendet. Gibt es auch diese nicht,
	 * so ist das Ergebnis null.
	 *
	 * @param schluessel   der Schlüssel der Schulgliederung (ASD-Schulform-Nr.) aus der Klasse, kann null sein
	 * @param schulform    die Schulform der Schule
	 * @param schuljahr    das Schuljahr des aktuellen Schuljahresabschnitts
	 *
	 * @return die ID der Schulgliederung oder null
	 */
	private static Long mapIdSchulgliederung(final String schluessel,
			final Schulform schulform, final int schuljahr) {
		return Optional.ofNullable(
				Schulgliederung.getBySchuljahrAndSchulformAndSchluessel(
						schuljahr, schulform, schluessel))
				.or(() -> Optional.ofNullable(Schulgliederung.getDefault(schulform)))
				.map(gliederung -> gliederung.daten(schuljahr).id)
				.orElse(null);
	}

}
