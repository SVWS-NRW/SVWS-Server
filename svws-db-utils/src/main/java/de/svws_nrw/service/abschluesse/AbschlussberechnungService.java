package de.svws_nrw.service.abschluesse;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.Note;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.abschluss.gy.GYAbschlussManager;
import de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussberechnung;
import de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussberechnung;
import de.svws_nrw.core.abschluss.rs.RSAbschlussManager;
import de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnung;
import de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schueler.sprachenfolge.SchuelerSprachenfolgeRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für die Versetzungs- und Abschlussberechnung. Er stellt die Abschlussinformationen aus den Leistungsdaten der Schüler
 * zusammen und führt die Berechnung für mehrere Schüler durch. Unterstützt
 * werden die Hauptschule, die Realschule und das Gymnasium in der Sekundarstufe I.
 */
public final class AbschlussberechnungService {

	/** Die Abschlüsse der Sekundarstufe I in aufsteigender Reihenfolge */
	private static final Set<SchulabschlussAllgemeinbildend> ABSCHLUESSE_SEKI =
			Collections.unmodifiableSet(EnumSet.range(SchulabschlussAllgemeinbildend.HA9A, SchulabschlussAllgemeinbildend.MSA_Q1));

	/** Die Schulformen, für die eine Berechnung zur Verfügung steht */
	private static final Set<Schulform> SCHULFORMEN = Collections.unmodifiableSet(EnumSet.of(Schulform.H, Schulform.R, Schulform.GY));

	/**
	 * Die Kursarten der Arbeitsgemeinschaften (§ 22 Abs. 5 APO-S I), der zusätzlichen Unterrichtsveranstaltungen, des Förderunterrichts (VV 22.3)
	 * und des herkunftssprachlichen Unterrichts (BASS 13-61 Nr. 2, Ziffer 5.3). Deren Noten werden nicht gewertet.
	 */
	private static final Set<ZulaessigeKursart> KURSARTEN_OHNE_WERTUNG = Collections.unmodifiableSet(EnumSet.of(
			ZulaessigeKursart.AG, ZulaessigeKursart.AGGT, ZulaessigeKursart.ZUV, ZulaessigeKursart.VSU, ZulaessigeKursart.FOGT, ZulaessigeKursart.LRS,
			ZulaessigeKursart.FDS, ZulaessigeKursart.SPFU, ZulaessigeKursart.KMFOE, ZulaessigeKursart.DFG, ZulaessigeKursart.DFK, ZulaessigeKursart.DF,
			ZulaessigeKursart.MEU));

	/** Die Kursarten des Wahlpflichtunterrichts am Gymnasium, die nicht mit WP beginnen: Einzelfach, schwerpunktübergreifende Angebote, dritte Fremdsprache */
	private static final Set<ZulaessigeKursart> KURSARTEN_WAHLPFLICHT_GYMNASIUM = Collections.unmodifiableSet(
			EnumSet.of(ZulaessigeKursart.F3, ZulaessigeKursart.SPA, ZulaessigeKursart.FS3));

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final EigeneSchuleRepository schuleRepository;
	private final SchuelerLernabschnittRepository schuelerLernabschnittRepository;
	private final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;
	private final SchuelerRepository schuelerRepository;
	private final SchuelerSprachenfolgeRepository schuelerSprachenfolgeRepository;
	private final FachRepository fachRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository    das Repository für die Schuljahresabschnitte
	 * @param schuleRepository                   das Repository für die Informationen zur Schule
	 * @param schuelerLernabschnittRepository    das Repository für die Schülerlernabschnitte
	 * @param schuelerLeistungsdatenRepository   das Repository für die Leistungsdaten der Schüler
	 * @param schuelerRepository                 das Repository für die Schüler
	 * @param schuelerSprachenfolgeRepository    das Repository für die Sprachenfolge der Schüler
	 * @param fachRepository                     das Repository für die Fächer
	 * @param benutzerKompetenzService           der Service für die Prüfung der Benutzerkompetenzen
	 */
	public AbschlussberechnungService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final EigeneSchuleRepository schuleRepository,
			final SchuelerLernabschnittRepository schuelerLernabschnittRepository,
			final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository,
			final SchuelerRepository schuelerRepository,
			final SchuelerSprachenfolgeRepository schuelerSprachenfolgeRepository,
			final FachRepository fachRepository,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.schuleRepository = schuleRepository;
		this.schuelerLernabschnittRepository = schuelerLernabschnittRepository;
		this.schuelerLeistungsdatenRepository = schuelerLeistungsdatenRepository;
		this.schuelerRepository = schuelerRepository;
		this.schuelerSprachenfolgeRepository = schuelerSprachenfolgeRepository;
		this.fachRepository = fachRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}


	/**
	 * Ermittelt die Informationen für die Abschlussberechnung für die angegebenen Schüler in dem angegebenen Schuljahresabschnitt.
	 *
	 * @param idsSchueler              die IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Abschlussinformationen in der Reihenfolge der IDs
	 */
	public List<AbschlussFaecher> getFaecher(final Collection<Long> idsSchueler, final long idSchuljahresabschnitt) {
		final var schule = getSchule();
		final var abschnitte = schuljahresabschnitteRepository.getMap();
		final var abschnitt = getSchuljahresabschnitt(abschnitte, idSchuljahresabschnitt);
		return getFaecher(getSchulform(schule), getLernabschnitte(idsSchueler, abschnitt), abschnitt, abschnitte, getAnzahlAbschnitte(schule));
	}


	/**
	 * Führt die Versetzungs- und Abschlussberechnung für mehrere Schüler durch und speichert die Ergebnisse in den Lernabschnitten. Ist
	 * für einen Schüler keine Berechnung möglich, so bleibt sein Lernabschnitt unverändert. Der Versetzungsvermerk und der Abschluss
	 * werden in der Regel nur am Ende des Schuljahres gesetzt, ansonsten wird nur das Log der Berechnung gespeichert.
	 *
	 * @param request                  der Auftrag mit den IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Ergebnisse in der Reihenfolge der IDs
	 */
	public List<Abschlussberechnung> berechne(final AbschlussberechnungRequest request, final long idSchuljahresabschnitt) {
		return transactional(() -> {
			final var schule = getSchule();
			final var schulform = getSchulform(schule);
			final int anzahlAbschnitte = getAnzahlAbschnitte(schule);
			final var abschnitte = schuljahresabschnitteRepository.getMap();
			final var abschnitt = getSchuljahresabschnitt(abschnitte, idSchuljahresabschnitt);
			final var lernabschnitte = getLernabschnitte(request.idsSchueler, abschnitt);
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(
					lernabschnitte.stream().map(l -> l.Klassen_ID).distinct().toArray(Long[]::new));

			final var faecher = getFaecher(schulform, lernabschnitte, abschnitt, abschnitte, anzahlAbschnitte);
			final List<Abschlussberechnung> result = new ArrayList<>();
			final List<DTOSchuelerLernabschnittsdaten> geaendert = new ArrayList<>();
			for (int i = 0; i < lernabschnitte.size(); i++) {
				final var lernabschnitt = lernabschnitte.get(i);
				final var ergebnis = createBerechnung(schulform).berechne(faecher.get(i), request.mahnungenBeruecksichtigen, anzahlAbschnitte);
				if (ergebnis.istBerechnet) {
					AbschlussService.applySek1(lernabschnitt, schulform, ergebnis.daten, abschnitt.Jahr);
					geaendert.add(lernabschnitt);
				}
				ergebnis.daten = AbschlussService.toApiSek1(lernabschnitt, schulform, abschnitt.Jahr);
				result.add(ergebnis);
			}
			schuelerLernabschnittRepository.update(geaendert);
			schuelerLernabschnittRepository.flush();
			return result;
		});
	}


	private DTOEigeneSchule getSchule() {
		final var schule = schuleRepository.getFirst();
		if (!SCHULFORMEN.contains(getSchulform(schule))) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Abschlussberechnung wird für die Schulform %s aktuell nicht unterstützt.".formatted(schule.SchulformKuerzel));
		}
		return schule;
	}


	private static Schulform getSchulform(final DTOEigeneSchule schule) {
		return Schulform.data().getWertByKuerzel(schule.SchulformKuerzel);
	}


	private static ServiceSek1Abschlussberechnung createBerechnung(final Schulform schulform) {
		return switch (schulform) {
			case H -> new ServiceHSAbschlussberechnung();
			case GY -> new ServiceGYAbschlussberechnung();
			default -> new ServiceRSAbschlussberechnung();
		};
	}


	private static DTOSchuljahresabschnitte getSchuljahresabschnitt(final Map<Long, DTOSchuljahresabschnitte> abschnitte, final long idSchuljahresabschnitt) {
		final var abschnitt = abschnitte.get(idSchuljahresabschnitt);
		if (abschnitt == null) {
			throw new ApiOperationException(Status.NOT_FOUND,
					"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt));
		}
		return abschnitt;
	}


	private static int getAnzahlAbschnitte(final DTOEigeneSchule schule) {
		return (schule.AnzahlAbschnitte == null) ? 2 : schule.AnzahlAbschnitte;
	}


	private List<DTOSchuelerLernabschnittsdaten> getLernabschnitte(final Collection<Long> idsSchueler, final DTOSchuljahresabschnitte abschnitt) {
		final var lernabschnitte = schuelerLernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(idsSchueler, abschnitt.ID);
		return idsSchueler.stream().distinct().map(idSchueler -> {
			final var lernabschnitt = lernabschnitte.get(idSchueler);
			if (lernabschnitt == null) {
				throw new ApiOperationException(Status.NOT_FOUND,
						"Es konnte kein Lernabschnitt für den Schüler mit der ID %d in dem Schuljahresabschnitt mit der ID %d gefunden werden."
								.formatted(idSchueler, abschnitt.ID));
			}
			return lernabschnitt;
		}).toList();
	}


	private List<AbschlussFaecher> getFaecher(final Schulform schulform, final List<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final DTOSchuljahresabschnitte abschnitt, final Map<Long, DTOSchuljahresabschnitte> abschnitte, final int anzahlAbschnitte) {
		if (lernabschnitte.isEmpty()) {
			return Collections.emptyList();
		}
		final var lernabschnitteHalbjahr = getLernabschnitteHalbjahr(lernabschnitte, abschnitt, abschnitte, anzahlAbschnitte / 2);
		final var abschluesseBisher = getAbschluesseBisher(lernabschnitte, abschnitt, abschnitte);
		final List<Long> idsLernabschnitte = new ArrayList<>(lernabschnitte.stream().map(l -> l.ID).toList());
		idsLernabschnitte.addAll(lernabschnitteHalbjahr.values().stream().map(l -> l.ID).toList());
		final var leistungen = schuelerLeistungsdatenRepository.getMapListByLernabschnittsIds(idsLernabschnitte);
		final var faecher = fachRepository.getMap();
		final var sprachenfolgen = (schulform != Schulform.GY) ? Collections.<Long, List<DTOSchuelerSprachenfolge>>emptyMap()
				: schuelerSprachenfolgeRepository.getMapBySchuelerIds(lernabschnitte.stream().map(l -> l.Schueler_ID).toList());
		return lernabschnitte.stream().map(lernabschnitt -> {
			final var halbjahr = lernabschnitteHalbjahr.get(lernabschnitt.Schueler_ID);
			final var result = getFaecher(schulform, lernabschnitt, abschnitt, leistungen.getOrDefault(lernabschnitt.ID, List.of()),
					(halbjahr == null) ? List.of() : leistungen.getOrDefault(halbjahr.ID, List.of()), faecher);
			result.idAbschlussBisher = SchulabschlussAllgemeinbildend.data()
					.getIDByWertAndSchuljahr(abschluesseBisher.get(lernabschnitt.Schueler_ID), abschnitt.Jahr);
			if (schulform == Schulform.GY) {
				setPositionenSprachenfolge(result, leistungen.getOrDefault(lernabschnitt.ID, List.of()), faecher,
						sprachenfolgen.getOrDefault(lernabschnitt.Schueler_ID, List.of()));
			}
			return result;
		}).toList();
	}


	/**
	 * Ergänzt bei den Fremdsprachen die Position in der Sprachenfolge des Schülers. Fehlt die Angabe dort, so ergibt sich die Position aus
	 * dem Beginn der Fremdsprache. Dabei werden auch Fremdsprachen ohne Note und nicht belegte Fremdsprachen der Sprachenfolge
	 * berücksichtigt, damit keine andere Fremdsprache deren Position einnimmt.
	 *
	 * @param daten            die Abschlussinformationen des Schülers
	 * @param leistungen       die Leistungsdaten des Schülers
	 * @param faecher          die Fächer der Schule
	 * @param sprachenfolge    die Sprachenfolge des Schülers
	 */
	private static void setPositionenSprachenfolge(final AbschlussFaecher daten, final List<DTOSchuelerLeistungsdaten> leistungen,
			final Map<Long, DTOFach> faecher, final List<DTOSchuelerSprachenfolge> sprachenfolge) {
		final List<AbschlussFach> alle = new ArrayList<>(daten.faecher);
		for (final var leistung : leistungen) {
			final var fach = faecher.get(leistung.Fach_ID);
			if ((fach != null) && istGewertet(leistung, fach, daten.schuljahr) && (getNote(leistung, daten.schuljahr) == null)) {
				final var ohneNote = createFach(getKuerzel(leistung, fach), fach.Bezeichnung, -1);
				ohneNote.kuerzelStatistik = fach.StatistikKuerzel;
				ohneNote.istFremdsprache = Boolean.TRUE.equals(fach.IstFremdsprache);
				ohneNote.kursart = leistung.Kursart;
				alle.add(ohneNote);
			}
		}
		final Map<String, Integer> positionen = new HashMap<>();
		sprachenfolge.stream().filter(s -> s.ReihenfolgeNr != null).forEach(s -> positionen.put(s.Sprache, s.ReihenfolgeNr));
		final Set<String> sprachenBelegt = new HashSet<>();
		for (final var fach : alle) {
			final boolean istFremdsprache = Boolean.TRUE.equals(fach.istFremdsprache) || "E".equals(fach.kuerzel);
			final var eintrag = (!istFremdsprache || (fach.kuerzelStatistik == null)) ? null
					: Fach.getBySchluesselOrDefault(fach.kuerzelStatistik).daten(daten.schuljahr);
			if (eintrag != null) {
				fach.positionSprachenfolge = positionen.get(eintrag.kuerzel);
				sprachenBelegt.add(eintrag.kuerzel);
			}
		}
		positionen.forEach((sprache, position) -> {
			if (!sprachenBelegt.contains(sprache)) {
				final var nichtBelegt = createFach(sprache, sprache, -1);
				nichtBelegt.istFremdsprache = true;
				nichtBelegt.positionSprachenfolge = position;
				alle.add(nichtBelegt);
			}
		});
		GYAbschlussManager.setPositionenFremdsprachen(alle);
	}


	/**
	 * Bestimmt die Lernabschnitte mit den Noten des Halbjahreszeugnisses in demselben Schuljahr.
	 *
	 * @param lernabschnitte      die Lernabschnitte der Schüler
	 * @param abschnitt           der Schuljahresabschnitt der Lernabschnitte
	 * @param abschnitte          alle Schuljahresabschnitte
	 * @param abschnittHalbjahr   die Nummer des Abschnittes mit dem Halbjahreszeugnis
	 *
	 * @return die Lernabschnitte, zugeordnet zu der ID des Schülers. Die Map ist im ersten Halbjahr leer.
	 */
	private Map<Long, DTOSchuelerLernabschnittsdaten> getLernabschnitteHalbjahr(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final DTOSchuljahresabschnitte abschnitt, final Map<Long, DTOSchuljahresabschnitte> abschnitte, final int abschnittHalbjahr) {
		if (abschnitt.Abschnitt <= abschnittHalbjahr) {
			return Collections.emptyMap();
		}
		return abschnitte.values().stream().filter(a -> (a.Jahr == abschnitt.Jahr) && (a.Abschnitt == abschnittHalbjahr)).findFirst()
				.map(halbjahr -> schuelerLernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(
						lernabschnitte.stream().map(l -> l.Schueler_ID).toList(), halbjahr.ID))
				.orElse(Collections.emptyMap());
	}


	/**
	 * Ermittelt für die Schüler der Klasse 10 den höchsten Abschluss, der vor dem Schuljahresabschnitt erworben wurde. Dieser ergibt sich
	 * aus den früheren Lernabschnitten oder aus den Angaben zur vorherigen Schule.
	 *
	 * @param lernabschnitte   die Lernabschnitte der Schüler
	 * @param abschnitt        der Schuljahresabschnitt
	 * @param abschnitte       alle Schuljahresabschnitte
	 *
	 * @return die Abschlüsse, zugeordnet zu den IDs der Schüler. Schüler ohne bekannten Abschluss sind nicht enthalten.
	 */
	private Map<Long, SchulabschlussAllgemeinbildend> getAbschluesseBisher(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte,
			final DTOSchuljahresabschnitte abschnitt, final Map<Long, DTOSchuljahresabschnitte> abschnitte) {
		final var idsSchueler = lernabschnitte.stream().filter(l -> "10".equals(l.ASDJahrgang)).map(l -> l.Schueler_ID).toList();
		if (idsSchueler.isEmpty()) {
			return Collections.emptyMap();
		}
		final Map<Long, SchulabschlussAllgemeinbildend> result = new HashMap<>();
		for (final var lernabschnitt : schuelerLernabschnittRepository.findListBySchuelerIDs(idsSchueler)) {
			if (istVor(abschnitte.get(lernabschnitt.Schuljahresabschnitts_ID), abschnitt)) {
				addAbschluss(result, lernabschnitt.Schueler_ID, getErworbenenAbschluss(lernabschnitt));
				// Mit der Versetzung am Ende der Klasse 9 ist der ESA erworben (§ 40 APO-S I), unabhängig von dem eingetragenen Abschluss
				if (istVersetztInKlasse10(lernabschnitt)) {
					// An der Hauptschule ergibt sich aus dem Vermerk nicht, ob damit die Berechtigung zum Besuch der Klasse 10 Typ B verbunden ist
					final boolean istHauptschule = (lernabschnitt.PruefOrdnung != null) && lernabschnitt.PruefOrdnung.startsWith("H/");
					addAbschluss(result, lernabschnitt.Schueler_ID, istHauptschule ? SchulabschlussAllgemeinbildend.HA9A : SchulabschlussAllgemeinbildend.HA9);
				}
			}
		}
		for (final var schueler : schuelerRepository.findListByIds(idsSchueler)) {
			addAbschluss(result, schueler.ID, getAbschlussVorherigeSchule(schueler));
		}
		return result;
	}


	private static boolean istVor(final DTOSchuljahresabschnitte a, final DTOSchuljahresabschnitte b) {
		return (a != null) && ((a.Jahr < b.Jahr) || ((a.Jahr == b.Jahr) && (a.Abschnitt < b.Abschnitt)));
	}


	private static void addAbschluss(final Map<Long, SchulabschlussAllgemeinbildend> abschluesse, final long idSchueler,
			final SchulabschlussAllgemeinbildend abschluss) {
		if (ABSCHLUESSE_SEKI.contains(abschluss)) {
			abschluesse.merge(idSchueler, abschluss, (a, b) -> (a.compareTo(b) >= 0) ? a : b);
		}
	}


	private static SchulabschlussAllgemeinbildend getErworbenenAbschluss(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return Boolean.TRUE.equals(lernabschnitt.AbschlIstPrognose) ? null : AbschlussService.getSchulabschlussAllgemeinbildend(lernabschnitt.Abschluss);
	}


	private static boolean istVersetztInKlasse10(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return "09".equals(lernabschnitt.ASDJahrgang)
				&& (Versetzungsvermerk.data().getWertByKuerzel(lernabschnitt.VersetzungKrz) == Versetzungsvermerk.VERSETZT);
	}


	private static SchulabschlussAllgemeinbildend getAbschlussVorherigeSchule(final DTOSchueler schueler) {
		if ((schueler.LSEntlassArt == null) || schueler.LSEntlassArt.isBlank()) {
			return null;
		}
		// Bei zwei Stellen steht der allgemeinbildende Abschluss an der zweiten Stelle
		return SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schueler.LSEntlassArt.substring(schueler.LSEntlassArt.length() - 1));
	}


	private static AbschlussFaecher getFaecher(final Schulform schulform, final DTOSchuelerLernabschnittsdaten lernabschnitt,
			final DTOSchuljahresabschnitte abschnitt, final List<DTOSchuelerLeistungsdaten> leistungen, final List<DTOSchuelerLeistungsdaten> leistungenHalbjahr, final Map<Long, DTOFach> faecher) {
		final boolean istHauptschule = (schulform == Schulform.H)
				|| ((schulform == Schulform.R) && RSAbschlussManager.istHauptschulbildungsgang(lernabschnitt.Schulgliederung));
		final boolean istGymnasium = (schulform == Schulform.GY);
		final Predicate<DTOSchuelerLeistungsdaten> istWahlpflichtMitEigenemKuerzel = l -> istHauptschule ? istWahlpflicht(l)
				: (istGymnasium && istWahlpflichtGymnasium(l, faecher.get(l.Fach_ID)));
		final Map<Boolean, Map<Long, Integer>> notenHalbjahr = leistungenHalbjahr.stream()
				.filter(l -> istGewertet(l, faecher.get(l.Fach_ID), abschnitt.Jahr) && (getNote(l, abschnitt.Jahr) != null))
				.collect(Collectors.partitioningBy(istWahlpflichtMitEigenemKuerzel,
						Collectors.toMap(l -> l.Fach_ID, l -> getNote(l, abschnitt.Jahr), (l1, l2) -> l1)));
		final var result = new AbschlussFaecher();
		result.idSchueler = lernabschnitt.Schueler_ID;
		result.schuljahr = abschnitt.Jahr;
		result.abschnitt = abschnitt.Abschnitt;
		result.jahrgang = lernabschnitt.ASDJahrgang;
		result.schulgliederung = lernabschnitt.Schulgliederung;
		result.istZieldifferent = lernabschnitt.ZieldifferentesLernen;
		result.istWiederholung = lernabschnitt.Wiederholung;
		if ((schulform == Schulform.H) && "10".equals(lernabschnitt.ASDJahrgang)) {
			result.typKlasse10 = AbschlussService.getTypKlasse10(lernabschnitt.PruefOrdnung);
		}
		// Am Gymnasium ist die zweite Fremdsprache das erste Fach des Wahlpflichtunterrichts, sie behält aber ihr Kürzel
		int nummerWahlpflicht = istGymnasium ? 1 : 0;
		for (final var leistung : leistungen) {
			final var fach = faecher.get(leistung.Fach_ID);
			final Integer note = getNote(leistung, abschnitt.Jahr);
			if ((fach == null) || (note == null) || !istGewertet(leistung, fach, abschnitt.Jahr)) {
				continue;
			}
			final boolean istWahlpflicht = istWahlpflichtMitEigenemKuerzel.test(leistung);
			if (istWahlpflicht) {
				nummerWahlpflicht++;
			}
			final var eintrag = createFach(istWahlpflicht ? ("WP" + nummerWahlpflicht) : getKuerzel(leistung, fach), fach.Bezeichnung, note);
			eintrag.kuerzelSchule = fach.Kuerzel;
			eintrag.kuerzelStatistik = fach.StatistikKuerzel;
			eintrag.istFremdsprache = Boolean.TRUE.equals(fach.IstFremdsprache);
			eintrag.kursart = (leistung.Kursart == null) ? ZulaessigeKursart.PUK.daten(abschnitt.Jahr).kuerzel : leistung.Kursart;
			eintrag.istGemahnt = Boolean.TRUE.equals(leistung.Warnung);
			eintrag.noteHalbjahr = notenHalbjahr.get(istWahlpflicht).get(leistung.Fach_ID);
			result.faecher.add(eintrag);
		}
		if (Note.fromNoteSekI(lernabschnitt.Gesamtnote_NW) != null) {
			result.faecher.add(createFach("LBNW", "LBNW", lernabschnitt.Gesamtnote_NW));
		}
		if (Note.fromNoteSekI(lernabschnitt.Gesamtnote_GS) != null) {
			result.faecher.add(createFach("LBAL", "LBAL", lernabschnitt.Gesamtnote_GS));
		}
		return result;
	}


	private static AbschlussFach createFach(final String kuerzel, final String bezeichnung, final int note) {
		final var result = new AbschlussFach();
		result.kuerzel = kuerzel;
		result.bezeichnung = bezeichnung;
		result.note = note;
		return result;
	}


	private static boolean istGewertet(final DTOSchuelerLeistungsdaten leistung, final DTOFach fach, final int schuljahr) {
		return Boolean.TRUE.equals(leistung.AufZeugnis) && !KURSARTEN_OHNE_WERTUNG.contains(getKursart(leistung))
				&& !istHerkunftssprachlicherUnterricht(fach, schuljahr);
	}


	private static boolean istHerkunftssprachlicherUnterricht(final DTOFach fach, final int schuljahr) {
		final var eintrag = ((fach == null) || (fach.StatistikKuerzel == null)) ? null : Fach.getBySchluesselOrDefault(fach.StatistikKuerzel).daten(schuljahr);
		return (eintrag != null) && eintrag.istHKFS;
	}


	private static ZulaessigeKursart getKursart(final DTOSchuelerLeistungsdaten leistung) {
		return (leistung.Kursart == null) ? null : ZulaessigeKursart.data().getWertByKuerzel(leistung.Kursart);
	}


	/**
	 * Gibt an, ob es sich um Wahlpflichtunterricht handelt. An der Hauptschule und im Hauptschulbildungsgang der Realschule kann ein Fach
	 * zugleich im Pflicht- und im Wahlpflichtunterricht vorkommen und es sind mehrere Wahlpflichtfächer möglich, sodass diese eigene
	 * Kürzel erhalten.
	 *
	 * @param leistung   die Leistungsdaten
	 *
	 * @return true, wenn es sich um Wahlpflichtunterricht handelt
	 */
	private static boolean istWahlpflicht(final DTOSchuelerLeistungsdaten leistung) {
		return (leistung.Kursart != null) && leistung.Kursart.startsWith("WP");
	}


	/**
	 * Gibt an, ob es sich um Wahlpflichtunterricht nach § 17 Abs. 3 APO-S I am Gymnasium handelt, der ein eigenes Kürzel erhält. Auch dort
	 * kann ein Fach zugleich im Pflichtunterricht vorkommen. Fremdsprachen behalten ihr Kürzel, da ihre Position zu bestimmen ist.
	 *
	 * @param leistung   die Leistungsdaten
	 * @param fach       das Fach oder null, wenn es dieses nicht gibt
	 *
	 * @return true, wenn es sich um Wahlpflichtunterricht handelt, der keine Fremdsprache ist
	 */
	private static boolean istWahlpflichtGymnasium(final DTOSchuelerLeistungsdaten leistung, final DTOFach fach) {
		final boolean istWahlpflicht = istWahlpflicht(leistung) || KURSARTEN_WAHLPFLICHT_GYMNASIUM.contains(getKursart(leistung));
		return istWahlpflicht && (fach != null) && !Boolean.TRUE.equals(fach.IstFremdsprache);
	}


	private static Integer getNote(final DTOSchuelerLeistungsdaten leistung, final int schuljahr) {
		final Note note = (leistung.NotenKrz == null) ? null : Note.data().getWertByKuerzel(leistung.NotenKrz);
		return ((note == null) || !note.istNote(schuljahr)) ? null : note.getNoteSekI(schuljahr);
	}


	/**
	 * Bestimmt das Kürzel des Faches für die Berechnung. Das Fach des Wahlpflichtunterrichts wird anhand der Kursart erkannt. Ist keine
	 * Kursart eingetragen, so handelt es sich an der Realschule um Pflichtunterricht im Klassenverband (PUK).
	 *
	 * @param leistung   die Leistungsdaten
	 * @param fach       das Fach
	 *
	 * @return das Kürzel
	 */
	private static String getKuerzel(final DTOSchuelerLeistungsdaten leistung, final DTOFach fach) {
		if ((leistung.Kursart != null) && leistung.Kursart.startsWith("WP1")) {
			return "WP1";
		}
		return "E5".equals(fach.StatistikKuerzel) ? "E" : fach.StatistikKuerzel;
	}

}
