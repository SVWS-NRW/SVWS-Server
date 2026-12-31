package de.svws_nrw.service.abschluesse;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.Note;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnung;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für die Versetzungs- und Abschlussberechnung. Er stellt die Abschlussinformationen aus den Leistungsdaten der Schüler
 * zusammen und führt die Berechnung für mehrere Schüler durch. Bisher wird nur die Realschule unterstützt.
 */
public final class AbschlussberechnungService {

	/** Die Abschlüsse der Sekundarstufe I in aufsteigender Reihenfolge */
	private static final Set<SchulabschlussAllgemeinbildend> ABSCHLUESSE_SEKI =
			Collections.unmodifiableSet(EnumSet.range(SchulabschlussAllgemeinbildend.HA9A, SchulabschlussAllgemeinbildend.MSA_Q1));

	/** Die Kursarten der Arbeitsgemeinschaften (§ 22 Abs. 5 APO-S I) und des Förderunterrichts. Deren Noten werden nicht gewertet. */
	private static final Set<ZulaessigeKursart> KURSARTEN_OHNE_WERTUNG = Collections.unmodifiableSet(EnumSet.of(
			ZulaessigeKursart.AG, ZulaessigeKursart.AGGT, ZulaessigeKursart.VSU, ZulaessigeKursart.FOGT, ZulaessigeKursart.LRS, ZulaessigeKursart.FDS,
			ZulaessigeKursart.SPFU, ZulaessigeKursart.KMFOE, ZulaessigeKursart.DFG, ZulaessigeKursart.DFK, ZulaessigeKursart.DF));

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final EigeneSchuleRepository schuleRepository;
	private final SchuelerLernabschnittRepository schuelerLernabschnittRepository;
	private final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;
	private final SchuelerRepository schuelerRepository;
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
	 * @param fachRepository                     das Repository für die Fächer
	 * @param benutzerKompetenzService           der Service für die Prüfung der Benutzerkompetenzen
	 */
	public AbschlussberechnungService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final EigeneSchuleRepository schuleRepository,
			final SchuelerLernabschnittRepository schuelerLernabschnittRepository,
			final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository,
			final SchuelerRepository schuelerRepository,
			final FachRepository fachRepository,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.schuleRepository = schuleRepository;
		this.schuelerLernabschnittRepository = schuelerLernabschnittRepository;
		this.schuelerLeistungsdatenRepository = schuelerLeistungsdatenRepository;
		this.schuelerRepository = schuelerRepository;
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
		return getFaecher(getLernabschnitte(idsSchueler, abschnitt), abschnitt, abschnitte, getAnzahlAbschnitte(schule));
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
			final int anzahlAbschnitte = getAnzahlAbschnitte(getSchule());
			final var abschnitte = schuljahresabschnitteRepository.getMap();
			final var abschnitt = getSchuljahresabschnitt(abschnitte, idSchuljahresabschnitt);
			final var lernabschnitte = getLernabschnitte(request.idsSchueler, abschnitt);
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(
					lernabschnitte.stream().map(l -> l.Klassen_ID).distinct().toArray(Long[]::new));

			final var faecher = getFaecher(lernabschnitte, abschnitt, abschnitte, anzahlAbschnitte);
			final List<Abschlussberechnung> result = new ArrayList<>();
			final List<DTOSchuelerLernabschnittsdaten> geaendert = new ArrayList<>();
			for (int i = 0; i < lernabschnitte.size(); i++) {
				final var lernabschnitt = lernabschnitte.get(i);
				final var ergebnis = new ServiceRSAbschlussberechnung().berechne(faecher.get(i), request.mahnungenBeruecksichtigen, anzahlAbschnitte);
				if (ergebnis.istBerechnet) {
					AbschlussService.applyRealschule(lernabschnitt, ergebnis.daten, abschnitt.Jahr);
					geaendert.add(lernabschnitt);
				}
				ergebnis.daten = AbschlussService.toApiRealschule(lernabschnitt, abschnitt.Jahr);
				result.add(ergebnis);
			}
			schuelerLernabschnittRepository.update(geaendert);
			schuelerLernabschnittRepository.flush();
			return result;
		});
	}


	private DTOEigeneSchule getSchule() {
		final var schule = schuleRepository.getFirst();
		if (Schulform.data().getWertByKuerzel(schule.SchulformKuerzel) != Schulform.R) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Abschlussberechnung wird für die Schulform %s aktuell nicht unterstützt.".formatted(schule.SchulformKuerzel));
		}
		return schule;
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


	private List<AbschlussFaecher> getFaecher(final List<DTOSchuelerLernabschnittsdaten> lernabschnitte, final DTOSchuljahresabschnitte abschnitt,
			final Map<Long, DTOSchuljahresabschnitte> abschnitte, final int anzahlAbschnitte) {
		if (lernabschnitte.isEmpty()) {
			return Collections.emptyList();
		}
		final var lernabschnitteHalbjahr = getLernabschnitteHalbjahr(lernabschnitte, abschnitt, abschnitte, anzahlAbschnitte / 2);
		final var abschluesseBisher = getAbschluesseBisher(lernabschnitte, abschnitt, abschnitte);
		final List<Long> idsLernabschnitte = new ArrayList<>(lernabschnitte.stream().map(l -> l.ID).toList());
		idsLernabschnitte.addAll(lernabschnitteHalbjahr.values().stream().map(l -> l.ID).toList());
		final var leistungen = schuelerLeistungsdatenRepository.getMapListByLernabschnittsIds(idsLernabschnitte);
		final var faecher = fachRepository.getMap();
		return lernabschnitte.stream().map(lernabschnitt -> {
			final var halbjahr = lernabschnitteHalbjahr.get(lernabschnitt.Schueler_ID);
			final var result = getFaecher(lernabschnitt, abschnitt, leistungen.getOrDefault(lernabschnitt.ID, List.of()),
					(halbjahr == null) ? List.of() : leistungen.getOrDefault(halbjahr.ID, List.of()), faecher);
			result.idAbschlussBisher = SchulabschlussAllgemeinbildend.data()
					.getIDByWertAndSchuljahr(abschluesseBisher.get(lernabschnitt.Schueler_ID), abschnitt.Jahr);
			return result;
		}).toList();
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
					addAbschluss(result, lernabschnitt.Schueler_ID, SchulabschlussAllgemeinbildend.HA9);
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


	private static AbschlussFaecher getFaecher(final DTOSchuelerLernabschnittsdaten lernabschnitt, final DTOSchuljahresabschnitte abschnitt,
			final List<DTOSchuelerLeistungsdaten> leistungen, final List<DTOSchuelerLeistungsdaten> leistungenHalbjahr, final Map<Long, DTOFach> faecher) {
		final Map<Long, Integer> notenHalbjahr = leistungenHalbjahr.stream()
				.filter(l -> istGewertet(l) && (getNote(l, abschnitt.Jahr) != null))
				.collect(Collectors.toMap(l -> l.Fach_ID, l -> getNote(l, abschnitt.Jahr), (l1, l2) -> l1));
		final var result = new AbschlussFaecher();
		result.idSchueler = lernabschnitt.Schueler_ID;
		result.schuljahr = abschnitt.Jahr;
		result.abschnitt = abschnitt.Abschnitt;
		result.jahrgang = lernabschnitt.ASDJahrgang;
		result.schulgliederung = lernabschnitt.Schulgliederung;
		result.istZieldifferent = lernabschnitt.ZieldifferentesLernen;
		result.istWiederholung = lernabschnitt.Wiederholung;
		for (final var leistung : leistungen) {
			final var fach = faecher.get(leistung.Fach_ID);
			final Integer note = getNote(leistung, abschnitt.Jahr);
			if ((fach == null) || (note == null) || !istGewertet(leistung)) {
				continue;
			}
			final var eintrag = createFach(getKuerzel(leistung, fach), fach.Bezeichnung, note);
			eintrag.kuerzelSchule = fach.Kuerzel;
			eintrag.kuerzelStatistik = fach.StatistikKuerzel;
			eintrag.istFremdsprache = Boolean.TRUE.equals(fach.IstFremdsprache);
			eintrag.kursart = (leistung.Kursart == null) ? ZulaessigeKursart.PUK.daten(abschnitt.Jahr).kuerzel : leistung.Kursart;
			eintrag.istGemahnt = Boolean.TRUE.equals(leistung.Warnung);
			eintrag.noteHalbjahr = notenHalbjahr.get(leistung.Fach_ID);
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


	private static boolean istGewertet(final DTOSchuelerLeistungsdaten leistung) {
		final var kursart = (leistung.Kursart == null) ? null : ZulaessigeKursart.data().getWertByKuerzel(leistung.Kursart);
		return Boolean.TRUE.equals(leistung.AufZeugnis) && !KURSARTEN_OHNE_WERTUNG.contains(kursart);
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
