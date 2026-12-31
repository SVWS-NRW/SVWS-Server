package de.svws_nrw.service.abschluesse;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import de.svws_nrw.asd.types.Note;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.types.ge.GELeistungsdifferenzierteKursart;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service, der die Fächer für die Prognose- bzw. Abschlussberechnung in der Sek I der Gesamtschule aus den Leistungsdaten eines
 * Schülers zusammenstellt.
 */
public final class GesamtschuleAbschlussFaecherService {

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final EigeneSchuleRepository schuleRepository;
	private final SchuelerLernabschnittRepository schuelerLernabschnittRepository;
	private final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;
	private final FachRepository fachRepository;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository    das Repository für die Schuljahresabschnitte
	 * @param schuleRepository                   das Repository für die Informationen zur Schule
	 * @param schuelerLernabschnittRepository    das Repository für die Lernabschnitte der Schüler
	 * @param schuelerLeistungsdatenRepository   das Repository für die Leistungsdaten der Schüler
	 * @param fachRepository                     das Repository für die Fächer
	 */
	public GesamtschuleAbschlussFaecherService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final EigeneSchuleRepository schuleRepository, final SchuelerLernabschnittRepository schuelerLernabschnittRepository,
			final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository, final FachRepository fachRepository) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.schuleRepository = schuleRepository;
		this.schuelerLernabschnittRepository = schuelerLernabschnittRepository;
		this.schuelerLeistungsdatenRepository = schuelerLeistungsdatenRepository;
		this.fachRepository = fachRepository;
	}

	/**
	 * Ermittelt die Fächer des Schülers in dem aktuellen Schuljahresabschnitt der Schule.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param istQuartal   gibt an, ob die Quartalsnoten statt der Noten des Halbjahres verwendet werden
	 *
	 * @return die Fächer für die Abschlussberechnung
	 *
	 * @throws ApiOperationException   siehe {@link #getBySchuljahresabschnitt(long, long, boolean)}
	 */
	public AbschlussFaecher getAktuell(final long idSchueler, final boolean istQuartal) {
		return transactional(() -> {
			final Long idSchuljahresabschnitt = schuleRepository.getFirst().Schuljahresabschnitts_ID;
			if (idSchuljahresabschnitt == null) {
				throw new ApiOperationException(Status.NOT_FOUND, "Bei der Schule ist kein aktueller Schuljahresabschnitt eingetragen.");
			}
			return getBySchuljahresabschnitt(idSchueler, idSchuljahresabschnitt, istQuartal);
		});
	}

	/**
	 * Ermittelt die Fächer des Schülers in dem angegebenen Schuljahresabschnitt.
	 *
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 * @param istQuartal               gibt an, ob die Quartalsnoten statt der Noten des Halbjahres verwendet werden
	 *
	 * @return die Fächer für die Abschlussberechnung
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn der Schuljahresabschnitt nicht existiert, (NOT_FOUND) wenn der Lernabschnitt des
	 *                                 Schülers oder dessen Leistungsdaten nicht existieren
	 */
	public AbschlussFaecher getBySchuljahresabschnitt(final long idSchueler, final long idSchuljahresabschnitt, final boolean istQuartal) {
		return transactional(() -> {
			final DTOSchuljahresabschnitte abschnitt = schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
					.orElseThrow(() -> new ApiOperationException(Status.BAD_REQUEST,
							"Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.".formatted(idSchuljahresabschnitt)));
			// Bei einem Wechsel in dem Schuljahresabschnitt gibt es mehrere Lernabschnitte, maßgeblich ist der aktuelle
			final DTOSchuelerLernabschnittsdaten lernabschnitt = schuelerLernabschnittRepository
					.getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(idSchueler), idSchuljahresabschnitt).get(idSchueler);
			if (lernabschnitt == null) {
				throw new ApiOperationException(Status.NOT_FOUND,
						"Es konnte kein Lernabschnitt für den Schüler mit der ID %d gefunden werden.".formatted(idSchueler));
			}
			final List<DTOSchuelerLeistungsdaten> leistungen = schuelerLeistungsdatenRepository.findListByLernabschnitt(List.of(lernabschnitt.ID));
			if (leistungen.isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND,
						"Es konnten keine Leistungsdaten für den Schüler mit der ID %d gefunden werden.".formatted(idSchueler));
			}
			return createFaecher(abschnitt, lernabschnitt, leistungen, fachRepository.getMap(), istQuartal);
		});
	}


	private static AbschlussFaecher createFaecher(final DTOSchuljahresabschnitte abschnitt, final DTOSchuelerLernabschnittsdaten lernabschnitt,
			final List<DTOSchuelerLeistungsdaten> leistungen, final Map<Long, DTOFach> faecher, final boolean istQuartal) {
		final AbschlussFaecher result = new AbschlussFaecher();
		result.idSchueler = lernabschnitt.Schueler_ID;
		result.schuljahr = abschnitt.Jahr;
		result.abschnitt = abschnitt.Abschnitt;
		result.jahrgang = lernabschnitt.ASDJahrgang;
		result.faecher = new ArrayList<>();
		for (final DTOSchuelerLeistungsdaten leistung : leistungen) {
			final AbschlussFach fach = createFach(leistung, faecher.get(leistung.Fach_ID), abschnitt.Jahr, istQuartal);
			if (fach != null) {
				result.faecher.add(fach);
			}
		}

		// Füge die Lernbereichsnoten hinzu, sofern sie definiert wurden
		addLernbereich(result, "LBNW", lernabschnitt.Gesamtnote_NW);
		addLernbereich(result, "LBAL", lernabschnitt.Gesamtnote_GS);
		return result;
	}


	/**
	 * Erstellt das Fach für die Abschlussberechnung zu den Leistungsdaten.
	 *
	 * @param leistung     die Leistungsdaten
	 * @param fach         das Fach der Leistungsdaten oder null
	 * @param schuljahr    das Schuljahr
	 * @param istQuartal   gibt an, ob die Quartalsnote statt der Note des Halbjahres verwendet wird
	 *
	 * @return das Fach oder null, wenn die Leistungsdaten bei der Abschlussberechnung nicht berücksichtigt werden
	 */
	private static AbschlussFach createFach(final DTOSchuelerLeistungsdaten leistung, final DTOFach fach, final int schuljahr, final boolean istQuartal) {
		if (!Boolean.TRUE.equals(leistung.AufZeugnis) || (fach == null) || (leistung.Kursart == null) || (leistung.KursartAllg == null)) {
			return null;
		}
		final Integer note = getNote(istQuartal ? leistung.NotenKrzQuartal : leistung.NotenKrz, schuljahr);
		if (note == null) {
			return null;
		}
		final GELeistungsdifferenzierteKursart kursart = switch (leistung.Kursart) {
			case "E" -> GELeistungsdifferenzierteKursart.E;
			case "G" -> GELeistungsdifferenzierteKursart.G;
			default -> GELeistungsdifferenzierteKursart.Sonstige;
		};
		final String kuerzel = getKuerzel(leistung, fach);
		// Die Fächer M, D und E werden nur leistungsdifferenziert berücksichtigt
		if (("M".equals(kuerzel) || "D".equals(kuerzel) || "E".equals(kuerzel)) && (kursart == GELeistungsdifferenzierteKursart.Sonstige)) {
			return null;
		}
		final AbschlussFach result = AbschlussManager.erstelleAbschlussFach(kuerzel, fach.Kuerzel, note, kursart, fach.IstFremdsprache);
		result.kuerzelSchule = fach.Kuerzel;
		result.kuerzelStatistik = fach.StatistikKuerzel;
		return result;
	}


	private static String getKuerzel(final DTOSchuelerLeistungsdaten leistung, final DTOFach fach) {
		// Erkenne das WP-Fach anhand der Kursart bei den Leistungsdaten
		if ("WPI".equals(leistung.KursartAllg)) {
			return "WP";
		}
		return "E5".equals(fach.StatistikKuerzel) ? "E" : fach.StatistikKuerzel;
	}


	private static Integer getNote(final String kuerzel, final int schuljahr) {
		final Note note = (kuerzel == null) ? null : Note.data().getWertByKuerzel(kuerzel);
		return ((note == null) || !note.istNote(schuljahr)) ? null : note.getNoteSekI(schuljahr);
	}


	private static void addLernbereich(final AbschlussFaecher faecher, final String kuerzel, final Integer note) {
		if (Note.fromNoteSekI(note) != null) {
			faecher.faecher.add(AbschlussManager.erstelleAbschlussFach(kuerzel, kuerzel, note, GELeistungsdifferenzierteKursart.Sonstige, false));
		}
	}

}
