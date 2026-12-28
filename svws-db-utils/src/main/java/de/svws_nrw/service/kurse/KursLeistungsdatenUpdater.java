package de.svws_nrw.service.kurse;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenAbiturfach;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenKursartResolver;
import jakarta.ws.rs.core.Response.Status;

/**
 * Übernimmt Änderungen an Lehrer, Fach, Kursart und Schulnummer von Kursen in die Leistungsdaten der Schüler dieser Kurse. Die Kurse
 * werden dazu nach dem neuen Wert zusammengefasst, sodass die Anzahl der Datenbankzugriffe nur von der Anzahl der
 * verschiedenen neuen Werte abhängt und nicht von der Anzahl der Kurse oder Schüler.
 */
final class KursLeistungsdatenUpdater {

	private static final String LEISTUNGSKURS_NICHT_IN_EF = "Die Kursart %s ist in der EF nicht zulässig, das trifft auf %d Schüler zu.";

	private final SchuelerLeistungsdatenRepository leistungsdatenRepository;
	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	/**
	 * Die Kursart eines Kurses, wie sie in die Leistungsdaten übernommen wird.
	 *
	 * @param kursartAllg              die allgemeine Kursart
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts, aus dem sich die zulässigen Kursarten ergeben
	 */
	private record KursartImAbschnitt(String kursartAllg, long idSchuljahresabschnitt) { }

	/**
	 * Erstellt ein neues Objekt.
	 *
	 * @param leistungsdatenRepository          das Repository für den Zugriff auf die Leistungsdaten der Schüler
	 * @param schuljahresabschnitteRepository   das Repository für den Zugriff auf die Schuljahresabschnitte
	 */
	KursLeistungsdatenUpdater(final SchuelerLeistungsdatenRepository leistungsdatenRepository,
			final SchuljahresabschnitteRepository schuljahresabschnitteRepository) {
		this.leistungsdatenRepository = leistungsdatenRepository;
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
	}

	/**
	 * Übernimmt die Lehrer der Kurse als Fachlehrer.
	 *
	 * @param kurse   die bereits geänderten Kurse
	 */
	void updateFachlehrer(final List<DTOKurs> kurse) {
		updateNullable(kurse, kurs -> kurs.Lehrer_ID, leistungsdatenRepository::updateFachlehrerByKurse);
	}

	/**
	 * Übernimmt die Schulnummern der Kurse, an denen bei externem Unterricht unterrichtet wird.
	 *
	 * @param kurse   die bereits geänderten Kurse
	 */
	void updateSchulnummer(final List<DTOKurs> kurse) {
		updateNullable(kurse, kurs -> kurs.SchulNr, leistungsdatenRepository::updateSchulnummerByKurse);
	}

	/**
	 * Übernimmt die Fächer der Kurse samt deren Sortierung.
	 *
	 * @param kurse      die bereits geänderten Kurse
	 * @param faecher    die Fächer der Kurse, zugeordnet zu ihrer ID
	 */
	void updateFach(final List<DTOKurs> kurse, final Map<Long, DTOFach> faecher) {
		groupIds(kurse, kurs -> kurs.Fach_ID)
				.forEach((idFach, idsKurse) -> leistungsdatenRepository.updateFachByKurse(idsKurse, idFach, faecher.get(idFach).SortierungAllg));
	}

	/**
	 * Übernimmt die Kursarten der Kurse. Die Kursart der Leistungsdaten und ggf. das Abiturfach ergeben sich dabei wie beim
	 * Zuordnen zu einem Kurs aus der allgemeinen Kursart sowie der bisherigen Kursart, dem bisherigen Abiturfach und dem Jahrgang
	 * des Schülers.
	 *
	 * @param kurse   die bereits geänderten Kurse
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn Schüler der EF dadurch in einem Leistungskurs wären
	 */
	void updateKursart(final List<DTOKurs> kurse) {
		if (kurse.isEmpty()) {
			return;
		}
		final var abschnitte = schuljahresabschnitteRepository.findMapByIds(kurse.stream()
				.map(kurs -> kurs.Schuljahresabschnitts_ID)
				.distinct()
				.toList());
		groupIds(kurse, kurs -> new KursartImAbschnitt(kurs.KursartAllg, kurs.Schuljahresabschnitts_ID))
				.forEach((kursart, idsKurse) -> updateKursart(idsKurse, kursart.kursartAllg(), abschnitte.get(kursart.idSchuljahresabschnitt()).Jahr));
	}

	private void updateKursart(final List<Long> idsKurse, final String kursartAllg, final int schuljahr) {
		final var leistungen = leistungsdatenRepository.findAbiturfaecherByKurseAndAbweichenderKursart(idsKurse, kursartAllg);
		checkLeistungskursEinfuehrungsphase(leistungen, kursartAllg);
		leistungen.stream()
				.collect(Collectors.groupingBy(
						leistung -> SchuelerLeistungsdatenKursartResolver.resolve(kursartAllg, leistung.kursart(), leistung.abiturfach(), schuljahr,
								leistung.jahrgang()),
						Collectors.mapping(SchuelerLeistungsdatenAbiturfach::id, Collectors.toList())))
				.forEach((neu, ids) -> leistungsdatenRepository.updateKursartByIds(ids, kursartAllg, neu.kursart(), neu.abifach()));
	}

	private static void checkLeistungskursEinfuehrungsphase(final List<SchuelerLeistungsdatenAbiturfach> leistungen, final String kursartAllg) {
		if (GostKursart.fromKuerzel(kursartAllg) != GostKursart.LK) {
			return;
		}
		final long anzahl = leistungen.stream()
				.filter(leistung -> GostHalbjahr.EF1.jahrgang.equals(leistung.jahrgang()))
				.count();
		if (anzahl > 0) {
			throw new ApiOperationException(Status.BAD_REQUEST, LEISTUNGSKURS_NICHT_IN_EF.formatted(kursartAllg, anzahl));
		}
	}

	// Führt je Wert ein Update für alle Kurse mit diesem Wert aus. Kurse ohne Wert werden getrennt behandelt, da groupingBy null nicht erlaubt
	private static <V> void updateNullable(final List<DTOKurs> kurse, final Function<DTOKurs, V> getValue, final BiConsumer<List<Long>, V> update) {
		final var idsOhneWert = kurse.stream()
				.filter(kurs -> getValue.apply(kurs) == null)
				.map(kurs -> kurs.ID)
				.toList();
		if (!idsOhneWert.isEmpty()) {
			update.accept(idsOhneWert, null);
		}
		final var kurseMitWert = kurse.stream()
				.filter(kurs -> getValue.apply(kurs) != null)
				.toList();
		groupIds(kurseMitWert, getValue).forEach((value, idsKurse) -> update.accept(idsKurse, value));
	}

	private static <K> Map<K, List<Long>> groupIds(final List<DTOKurs> kurse, final Function<DTOKurs, K> getKey) {
		return kurse.stream()
				.collect(Collectors.groupingBy(getKey, Collectors.mapping(kurs -> kurs.ID, Collectors.toList())));
	}

}
