package de.svws_nrw.service.lehrer.unterrichtsdaten;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten;
import de.svws_nrw.core.data.schule.Abteilung;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassenLeitung;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursLehrer;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.leistungsdaten.SchuelerLeistungsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittListeEintragMapper;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.klassen.KlassenleitungenRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.kurse.KurslehrerRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungenRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.klassen.KlassenService;
import de.svws_nrw.service.kurse.KursService;
import de.svws_nrw.service.schule.schulleitung.SchulleitungService;
import jakarta.ws.rs.core.Response;

/**
 * Dieser Service stellt die Daten zum Unterricht von Lehrkräften in einem Schuljahresabschnitt zusammen. Er aggregiert
 * dabei nicht, sondern liefert die Daten aus beiden Quellen des Unterrichts: Klassen und Kurse auf der einen Seite und
 * die Leistungsdaten der Lernabschnitte der Schüler auf der anderen Seite. Es werden nur die Lernabschnitte mit der
 * Wechselnummer 0 berücksichtigt. Die Anzahl der Datenbankabfragen hängt nicht von der Anzahl der Lehrkräfte ab.
 */
public final class LehrerUnterrichtsdatenService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final KlassenRepository klassenRepository;
	private final KlassenleitungenRepository klassenleitungenRepository;
	private final KurseRepository kurseRepository;
	private final KurslehrerRepository kurslehrerRepository;
	private final AbteilungenRepository abteilungenRepository;
	private final KlassenService klassenService;
	private final KursService kursService;
	private final SchulleitungService schulleitungService;
	private final SchuelerLeistungsdatenMapper leistungsdatenMapper;
	private final SchuelerLernabschnittListeEintragMapper lernabschnittMapper;

	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param lehrerRepository                  das Repository für die Lehrer
	 * @param leistungsdatenRepository          das Repository für die Leistungsdaten der Schüler
	 * @param lernabschnittRepository           das Repository für die Lernabschnitte der Schüler
	 * @param klassenRepository                 das Repository für die Klassen
	 * @param klassenleitungenRepository        das Repository für die Klassenleitungen
	 * @param kurseRepository                   das Repository für die Kurse
	 * @param kurslehrerRepository              das Repository für die weiteren Lehrkräfte der Kurse
	 * @param abteilungenRepository             das Repository für die Abteilungen
	 * @param klassenService                    der Service für die Daten der Klassen
	 * @param kursService                       der Service für die Daten der Kurse
	 * @param schulleitungService               der Service für die Schulleitung
	 * @param leistungsdatenMapper              der Mapper für die Leistungsdaten
	 * @param lernabschnittMapper               der Mapper für die Lernabschnitte
	 * @param benutzerKompetenzService          der Service für die Kompetenzen des angemeldeten Benutzers
	 */
	public LehrerUnterrichtsdatenService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository, final LehrerRepository lehrerRepository,
			final SchuelerLeistungsdatenRepository leistungsdatenRepository, final SchuelerLernabschnittRepository lernabschnittRepository,
			final KlassenRepository klassenRepository, final KlassenleitungenRepository klassenleitungenRepository, final KurseRepository kurseRepository,
			final KurslehrerRepository kurslehrerRepository, final AbteilungenRepository abteilungenRepository, final KlassenService klassenService,
			final KursService kursService, final SchulleitungService schulleitungService, final SchuelerLeistungsdatenMapper leistungsdatenMapper,
			final SchuelerLernabschnittListeEintragMapper lernabschnittMapper, final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.lehrerRepository = lehrerRepository;
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.klassenRepository = klassenRepository;
		this.klassenleitungenRepository = klassenleitungenRepository;
		this.kurseRepository = kurseRepository;
		this.kurslehrerRepository = kurslehrerRepository;
		this.abteilungenRepository = abteilungenRepository;
		this.klassenService = klassenService;
		this.kursService = kursService;
		this.schulleitungService = schulleitungService;
		this.leistungsdatenMapper = leistungsdatenMapper;
		this.lernabschnittMapper = lernabschnittMapper;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Gibt die Unterrichtsdaten der Lehrkraft im angegebenen Schuljahresabschnitt zurück.
	 *
	 * @param idLehrer                 die ID der Lehrkraft
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Unterrichtsdaten
	 *
	 * @throws ApiOperationException   (NOT_FOUND) falls die Lehrkraft oder der Schuljahresabschnitt nicht existiert
	 */
	public LehrerUnterrichtsdaten getByIdLehrer(final long idLehrer, final long idSchuljahresabschnitt) {
		return getInternal(List.of(idLehrer), idSchuljahresabschnitt);
	}

	/**
	 * Gibt die Unterrichtsdaten der Lehrkräfte im angegebenen Schuljahresabschnitt zurück.
	 *
	 * @param idsLehrer                die IDs der Lehrkräfte
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Unterrichtsdaten
	 *
	 * @throws ApiOperationException   (NOT_FOUND) falls eine der Lehrkräfte oder der Schuljahresabschnitt nicht existiert
	 */
	public LehrerUnterrichtsdaten getByIdsLehrer(final Collection<Long> idsLehrer, final long idSchuljahresabschnitt) {
		return getInternal((idsLehrer == null) ? List.of() : idsLehrer, idSchuljahresabschnitt);
	}

	/**
	 * Gibt die Unterrichtsdaten aller Lehrkräfte im angegebenen Schuljahresabschnitt zurück.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Unterrichtsdaten
	 *
	 * @throws ApiOperationException   (NOT_FOUND) falls der Schuljahresabschnitt nicht existiert
	 */
	public LehrerUnterrichtsdaten getAll(final long idSchuljahresabschnitt) {
		final DTOSchuljahresabschnitte abschnitt = getSchuljahresabschnitt(idSchuljahresabschnitt);
		return getInternal(lehrerRepository.getAllIds(), abschnitt);
	}

	/**
	 * Prüft den Schuljahresabschnitt und die Lehrkräfte und stellt die Unterrichtsdaten zusammen.
	 *
	 * @param idsLehrer                die IDs der Lehrkräfte
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Unterrichtsdaten
	 */
	private LehrerUnterrichtsdaten getInternal(final Collection<Long> idsLehrer, final long idSchuljahresabschnitt) {
		final DTOSchuljahresabschnitte abschnitt = getSchuljahresabschnitt(idSchuljahresabschnitt);
		final Set<Long> ids = new LinkedHashSet<>(idsLehrer);
		final Set<Long> vorhanden = ids.isEmpty() ? Set.of() : lehrerRepository.existsByIds(ids);
		final List<Long> fehlend = ids.stream().filter(id -> !vorhanden.contains(id)).toList();
		if (!fehlend.isEmpty()) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, "Kein Lehrer zu folgenden IDs gefunden: %s".formatted(fehlend));
		}
		return getInternal(ids, abschnitt);
	}

	/**
	 * Stellt die Unterrichtsdaten der Lehrkräfte im Schuljahresabschnitt zusammen. Die Lehrkräfte und der Abschnitt
	 * müssen bereits geprüft sein.
	 *
	 * @param idsLehrer   die IDs der Lehrkräfte
	 * @param abschnitt   der Schuljahresabschnitt
	 *
	 * @return die Unterrichtsdaten
	 */
	private LehrerUnterrichtsdaten getInternal(final Collection<Long> idsLehrer, final DTOSchuljahresabschnitte abschnitt) {
		final Set<Long> ids = new LinkedHashSet<>(idsLehrer);
		final LehrerUnterrichtsdaten daten = new LehrerUnterrichtsdaten();
		daten.idSchuljahresabschnitt = abschnitt.ID;
		daten.idsLehrer.addAll(ids);
		if (ids.isEmpty()) {
			return daten;
		}

		// Quelle 1: Leistungsdaten, in denen die Lehrkräfte Fachlehrer oder Zusatzkraft sind, und deren Lernabschnitte
		final List<DTOSchuelerLeistungsdaten> leistungsdatenLehrer = leistungsdatenRepository.findListBySchuljahresabschnittAndLehrer(abschnitt.ID, ids);
		final Set<Long> idsLernabschnitteLehrer = new HashSet<>();
		for (final DTOSchuelerLeistungsdaten ld : leistungsdatenLehrer) {
			idsLernabschnitteLehrer.add(ld.Abschnitt_ID);
		}
		final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitteLehrer = idsLernabschnitteLehrer.isEmpty() ? Map.of()
				: lernabschnittRepository.findMapByIds(idsLernabschnitteLehrer);

		// Die Klassen mit Unterricht ohne Kurs und die Fächer, welche die Lehrkräfte dort unterrichten
		final Set<Long> idsKlassen = new TreeSet<>();
		final Set<Long> idsKurse = new TreeSet<>();
		final Map<Long, Set<Long>> faecherByKlasse = new HashMap<>();
		for (final DTOSchuelerLeistungsdaten ld : leistungsdatenLehrer) {
			if (ld.Kurs_ID != null) {
				idsKurse.add(ld.Kurs_ID);
				continue;
			}
			final DTOSchuelerLernabschnittsdaten la = lernabschnitteLehrer.get(ld.Abschnitt_ID);
			if ((la != null) && (la.Klassen_ID != null)) {
				idsKlassen.add(la.Klassen_ID);
				faecherByKlasse.computeIfAbsent(la.Klassen_ID, k -> new HashSet<>()).add(ld.Fach_ID);
			}
		}

		// Quelle 2: Klassenleitungen sowie Kursleitungen und weitere Lehrkräfte der Kurse
		final Map<Long, DTOKlassen> klassenAbschnitt = klassenRepository.getMapBySchuljahresabschnitt(abschnitt.ID);
		if (!klassenAbschnitt.isEmpty()) {
			for (final DTOKlassenLeitung kl : klassenleitungenRepository.findListByIdsKlassen(klassenAbschnitt.keySet())) {
				if (ids.contains(kl.Lehrer_ID)) {
					idsKlassen.add(kl.Klassen_ID);
				}
			}
		}
		final List<DTOKurs> kurseAbschnitt = kurseRepository.getListBySchuljahresabschnitt(abschnitt.ID);
		for (final DTOKurs kurs : kurseAbschnitt) {
			if ((kurs.Lehrer_ID != null) && ids.contains(kurs.Lehrer_ID)) {
				idsKurse.add(kurs.ID);
			}
		}
		if (!kurseAbschnitt.isEmpty()) {
			for (final List<DTOKursLehrer> weitere : kurslehrerRepository.getMapZusatzkraefte(kurseAbschnitt.stream().map(k -> k.ID).toList()).values()) {
				for (final DTOKursLehrer kl : weitere) {
					if (ids.contains(kl.Lehrer_ID)) {
						idsKurse.add(kl.Kurs_ID);
					}
				}
			}
		}

		// Die Klassen und Kurse mit ihren Schülern
		final List<KlassenDaten> klassen = idsKlassen.isEmpty() ? List.of() : klassenService.getListByIds(new ArrayList<>(idsKlassen), true);
		final List<KursDaten> kurse = idsKurse.isEmpty() ? List.of() : kursService.getListByIds(idsKurse, true);
		daten.klassen.addAll(klassen.stream().filter(Objects::nonNull).sorted(Comparator.comparingLong(k -> k.id)).toList());
		daten.kurse.addAll(kurse.stream().filter(Objects::nonNull).sorted(Comparator.comparingLong(k -> k.id)).toList());

		// Die Lernabschnitte (Wechselnummer 0) der Schüler dieser Klassen und Kurse
		final Set<Long> idsSchueler = new HashSet<>();
		for (final KlassenDaten klasse : daten.klassen) {
			for (final Schueler s : klasse.schueler) {
				idsSchueler.add(s.id);
			}
		}
		for (final KursDaten kurs : daten.kurse) {
			for (final Schueler s : kurs.schueler) {
				idsSchueler.add(s.id);
			}
		}
		for (final DTOSchuelerLernabschnittsdaten la : lernabschnitteLehrer.values()) {
			idsSchueler.add(la.Schueler_ID);
		}
		final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = idsSchueler.isEmpty() ? Map.of()
				: lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(idsSchueler, abschnitt.ID);
		lernabschnitte.values().stream()
				.sorted(Comparator.comparingLong(la -> la.ID))
				.map(la -> lernabschnittMapper.toApi(la, abschnitt, (la.Klassen_ID == null) ? null : klassenAbschnitt.get(la.Klassen_ID)))
				.forEach(daten.lernabschnitte::add);

		// Die Leistungsdaten dieser Lernabschnitte, welche zu dem Unterricht der Lehrkräfte gehören. Bewertungen und
		// Fehlstunden werden nur mit der Kompetenz zum Ansehen der Leistungsdaten übertragen.
		final List<DTOSchuelerLeistungsdaten> leistungsdaten = lernabschnitte.isEmpty() ? List.of()
				: leistungsdatenRepository.findListByLernabschnitt(lernabschnitte.keySet());
		final boolean mitBewertungen = benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN);
		leistungsdaten.stream()
				.filter(ld -> isRelevant(ld, ids, idsKurse, faecherByKlasse, lernabschnitte))
				.sorted(Comparator.comparingLong(ld -> ld.ID))
				.map(ld -> toApi(ld, abschnitt.Jahr))
				.map(ld -> mitBewertungen ? ld : removeBewertungen(ld))
				.forEach(daten.leistungsdaten::add);

		// Die Sonderfunktionen Abteilungsleitung und Schulleitung
		abteilungenRepository.getListBySchuljahresabschnitt(abschnitt.ID).stream()
				.filter(a -> (a.AbteilungsLeiter_ID != null) && ids.contains(a.AbteilungsLeiter_ID))
				.sorted(Comparator.comparingLong(a -> a.ID))
				.map(LehrerUnterrichtsdatenService::mapAbteilung)
				.forEach(daten.abteilungen::add);
		schulleitungService.getAll().stream()
				.filter(s -> ids.contains(s.idLehrer))
				.sorted(Comparator.comparingLong(s -> s.id))
				.forEach(daten.schulleitung::add);
		return daten;
	}

	/**
	 * Wandelt die Leistungsdaten um. Anders als der Mapper wird eine fehlende Kursart nicht durch PUK ersetzt: PUK ist nicht an allen
	 * Schulformen zulässig, und beim Ändern oder Entfernen des Unterrichts wird nach der gespeicherten Kursart gesucht.
	 *
	 * @param dto         die Leistungsdaten aus der Datenbank
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Leistungsdaten
	 */
	private SchuelerLeistungsdaten toApi(final DTOSchuelerLeistungsdaten dto, final int schuljahr) {
		final SchuelerLeistungsdaten result = leistungsdatenMapper.toApi(dto, schuljahr);
		result.kursart = dto.Kursart;
		return result;
	}

	/**
	 * Entfernt die Bewertungen und Fehlstunden aus den Leistungsdaten. Die Angaben zum Unterricht bleiben erhalten.
	 *
	 * @param ld   die Leistungsdaten
	 *
	 * @return dieselben Leistungsdaten ohne Bewertungen und Fehlstunden
	 */
	private static SchuelerLeistungsdaten removeBewertungen(final SchuelerLeistungsdaten ld) {
		ld.note = null;
		ld.noteQuartal = null;
		ld.istGemahnt = false;
		ld.mahndatum = null;
		ld.noteBerufsabschluss = null;
		ld.textFachbezogeneLernentwicklung = "";
		ld.umfangLernstandsbericht = "";
		ld.fehlstundenGesamt = 0;
		ld.fehlstundenUnentschuldigt = 0;
		return ld;
	}

	/**
	 * Prüft, ob die Leistungsdaten zum Unterricht der Lehrkräfte gehören: Eine der Lehrkräfte ist Fachlehrer oder
	 * Zusatzkraft, die Leistungsdaten gehören zu einem der Kurse oder sie liegen ohne Kurs in einem Fach einer Klasse,
	 * das eine der Lehrkräfte dort unterrichtet.
	 *
	 * @param ld                die Leistungsdaten
	 * @param idsLehrer         die IDs der Lehrkräfte
	 * @param idsKurse          die IDs der Kurse
	 * @param faecherByKlasse   die Fächer der Lehrkräfte ohne Kurs je Klasse
	 * @param lernabschnitte    die Lernabschnitte zu ihrer ID
	 *
	 * @return true, falls die Leistungsdaten zum Unterricht gehören
	 */
	private static boolean isRelevant(final DTOSchuelerLeistungsdaten ld, final Set<Long> idsLehrer, final Set<Long> idsKurse,
			final Map<Long, Set<Long>> faecherByKlasse, final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte) {
		if (((ld.Fachlehrer_ID != null) && idsLehrer.contains(ld.Fachlehrer_ID)) || ((ld.Zusatzkraft_ID != null) && idsLehrer.contains(ld.Zusatzkraft_ID))) {
			return true;
		}
		if (ld.Kurs_ID != null) {
			return idsKurse.contains(ld.Kurs_ID);
		}
		final DTOSchuelerLernabschnittsdaten la = lernabschnitte.get(ld.Abschnitt_ID);
		if ((la == null) || (la.Klassen_ID == null)) {
			return false;
		}
		final Set<Long> faecher = faecherByKlasse.get(la.Klassen_ID);
		return (faecher != null) && faecher.contains(ld.Fach_ID);
	}

	/**
	 * Bestimmt den Schuljahresabschnitt.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return der Schuljahresabschnitt
	 *
	 * @throws ApiOperationException   (NOT_FOUND) falls der Schuljahresabschnitt nicht existiert
	 */
	private DTOSchuljahresabschnitte getSchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND,
						"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
	}

	/**
	 * Erzeugt die Abteilung ohne ihre Klassenzuordnungen.
	 *
	 * @param dto   der Datenbank-DTO der Abteilung
	 *
	 * @return die Abteilung
	 */
	private static Abteilung mapAbteilung(final DTOAbteilungen dto) {
		final Abteilung abteilung = new Abteilung();
		abteilung.id = dto.ID;
		abteilung.bezeichnung = dto.Bezeichnung;
		abteilung.idSchuljahresabschnitt = dto.Schuljahresabschnitts_ID;
		abteilung.idAbteilungsleiter = dto.AbteilungsLeiter_ID;
		abteilung.raum = dto.Raum;
		abteilung.email = dto.Email;
		abteilung.durchwahl = dto.Durchwahl;
		abteilung.sortierung = Objects.requireNonNullElse(dto.Sortierung, 32000);
		abteilung.istSichtbar = Boolean.TRUE.equals(dto.Sichtbar);
		return abteilung;
	}

}
