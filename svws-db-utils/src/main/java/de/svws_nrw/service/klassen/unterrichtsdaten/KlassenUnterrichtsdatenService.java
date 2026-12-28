package de.svws_nrw.service.klassen.unterrichtsdaten;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.klassen.KlassenUnterrichtLeistungsdaten;
import de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.SchuelerMapper;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.service.kurse.KursService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Der Service für den Klassen- und Kursunterricht der Schüler einer Klasse. Die Anzahl der Datenbankabfragen hängt nicht von der
 * Anzahl der Schüler oder Kurse ab.
 */
public final class KlassenUnterrichtsdatenService {

	private final KlassenRepository klassenRepository;
	private final SchuelerRepository schuelerRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final KursService kursService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param klassenRepository          das Repository für die Klassen
	 * @param schuelerRepository         das Repository für die Schüler
	 * @param lernabschnittRepository    das Repository für die Lernabschnitte der Schüler
	 * @param leistungsdatenRepository   das Repository für die Leistungsdaten der Schüler
	 * @param kursService                der Service für die Daten der Kurse
	 */
	public KlassenUnterrichtsdatenService(final KlassenRepository klassenRepository, final SchuelerRepository schuelerRepository,
			final SchuelerLernabschnittRepository lernabschnittRepository, final SchuelerLeistungsdatenRepository leistungsdatenRepository,
			final KursService kursService) {
		this.klassenRepository = klassenRepository;
		this.schuelerRepository = schuelerRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.kursService = kursService;
	}

	/**
	 * Gibt die Daten zum Unterricht der Schüler der Klasse zurück.
	 *
	 * @param idKlasse   die ID der Klasse
	 *
	 * @return die Unterrichtsdaten
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn die Klasse nicht existiert
	 */
	public KlassenUnterrichtsdaten getByIdKlasse(final long idKlasse) {
		final DTOKlassen klasse = klassenRepository.findById(idKlasse)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Es konnte keine Klasse mit der ID %d gefunden werden.".formatted(idKlasse)));
		final KlassenUnterrichtsdaten daten = new KlassenUnterrichtsdaten();
		daten.idKlasse = klasse.ID;
		daten.idSchuljahresabschnitt = klasse.Schuljahresabschnitts_ID;

		final Map<Long, Long> idsSchuelerByLernabschnitt = lernabschnittRepository
				.findListAktuellNichtGeloeschtByKlassen(List.of(klasse.ID), klasse.Schuljahresabschnitts_ID).stream()
				.collect(Collectors.toMap((final DTOSchuelerLernabschnittsdaten la) -> la.ID, la -> la.Schueler_ID));
		if (idsSchuelerByLernabschnitt.isEmpty()) {
			return daten;
		}
		schuelerRepository.findListByIds(new TreeSet<>(idsSchuelerByLernabschnitt.values())).stream()
				.sorted(Comparator.comparingLong(s -> s.ID))
				.map(SchuelerMapper.INSTANCE::toSchueler)
				.forEach(daten.schueler::add);
		leistungsdatenRepository.findListByLernabschnitt(idsSchuelerByLernabschnitt.keySet()).stream()
				.sorted(Comparator.comparingLong(ld -> ld.ID))
				.map(ld -> map(ld, idsSchuelerByLernabschnitt.get(ld.Abschnitt_ID)))
				.forEach(daten.leistungsdaten::add);

		final Set<Long> idsKurse = daten.leistungsdaten.stream().map(ld -> ld.idKurs).filter(Objects::nonNull).collect(Collectors.toCollection(TreeSet::new));
		if (!idsKurse.isEmpty()) {
			kursService.getListByIds(idsKurse, true).stream().sorted(Comparator.comparingLong(k -> k.id)).forEach(daten.kurse::add);
		}
		return daten;
	}

	private static KlassenUnterrichtLeistungsdaten map(final DTOSchuelerLeistungsdaten ld, final long idSchueler) {
		final KlassenUnterrichtLeistungsdaten result = new KlassenUnterrichtLeistungsdaten();
		result.id = ld.ID;
		result.idSchueler = idSchueler;
		result.idFach = ld.Fach_ID;
		result.idKurs = ld.Kurs_ID;
		result.kursart = ld.Kursart;
		result.kursartAllg = ld.KursartAllg;
		result.idLehrer = ld.Fachlehrer_ID;
		result.wochenstunden = Objects.requireNonNullElse(ld.Wochenstunden, 0);
		result.idZusatzkraft = ld.Zusatzkraft_ID;
		result.wochenstundenZusatzkraft = Objects.requireNonNullElse(ld.WochenstdZusatzkraft, 0);
		result.istEpochal = Boolean.TRUE.equals(ld.VorherAbgeschl);
		result.gewichtungAllgemeinbildend = Objects.requireNonNullElse(ld.Gewichtung, 1);
		return result;
	}

}
