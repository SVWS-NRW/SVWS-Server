package de.svws_nrw.service.kurse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;

/**
 * Die geladenen Daten eines Kurses für die Schülerzuordnung. Die Lernabschnitte und Leistungsdaten werden für alle Kurse eines
 * Schuljahresabschnitts gemeinsam geladen, so dass Kurse desselben Fachs dieselben Leistungsdaten-Objekte sehen. Die Gleichheit ist
 * die Objektidentität, so dass die Daten als Schlüssel in Maps verwendet werden können.
 */
final class KursSchuelerZuordnungContext {

	private final DTOKurs kurs;
	private final DTOSchuljahresabschnitte abschnitt;
	private final Set<Long> idsJahrgaenge;
	private final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte;
	private final Map<Long, List<DTOSchuelerLeistungsdaten>> leistungen;

	/**
	 * Erstellt die Daten eines Kurses.
	 *
	 * @param kurs             der Kurs
	 * @param abschnitt        der Schuljahresabschnitt des Kurses
	 * @param idsJahrgaenge    die IDs der Jahrgänge des Kurses, leer bei einem jahrgangsübergreifenden Kurs
	 * @param lernabschnitte   die geladenen aktuellen Lernabschnitte im Schuljahresabschnitt, zugeordnet zur ID des Schülers: beim Lesen
	 *                         die der Jahrgänge und der Schüler der Kurse (alle, wenn ein jahrgangsübergreifender Kurs dabei ist), beim
	 *                         Ändern nur die der angefragten Schüler
	 * @param leistungen       die Leistungsdaten dieser Lernabschnitte im Fach des Kurses, zugeordnet zur ID des Lernabschnitts
	 */
	KursSchuelerZuordnungContext(final DTOKurs kurs, final DTOSchuljahresabschnitte abschnitt, final Set<Long> idsJahrgaenge,
			final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte, final Map<Long, List<DTOSchuelerLeistungsdaten>> leistungen) {
		this.kurs = kurs;
		this.abschnitt = abschnitt;
		this.idsJahrgaenge = idsJahrgaenge;
		this.lernabschnitte = lernabschnitte;
		this.leistungen = leistungen;
	}

	DTOKurs kurs() {
		return kurs;
	}

	DTOSchuljahresabschnitte abschnitt() {
		return abschnitt;
	}

	Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte() {
		return lernabschnitte;
	}

	int schuljahr() {
		return abschnitt.Jahr;
	}

	boolean isGost() {
		return GostKursart.fromKuerzel(kurs.KursartAllg) != null;
	}

	boolean isDifferenzierungskurs() {
		return Objects.equals(kurs.KursartAllg, ZulaessigeKursart.E.daten(schuljahr()).kuerzelAllg);
	}

	/**
	 * Gibt die Kursarten zurück, zwischen denen bei den Schülern des Kurses gewechselt werden kann: E und G bei einem
	 * Differenzierungskurs, GKM, GKS, AB3, AB4 und, sofern im Schuljahr gültig, AB5 bei einem Grundkurs und LK1 und LK2 bei einem
	 * Leistungskurs der gymnasialen Oberstufe. AB3 bis AB5 sind nur bei Schülern der Q2 zulässig (siehe {@link #isOnlyInQ2}).
	 *
	 * @return die Kursarten, leer bei den übrigen Kursen
	 */
	List<ZulaessigeKursart> getKursarten() {
		if (isDifferenzierungskurs()) {
			return List.of(ZulaessigeKursart.E, ZulaessigeKursart.G);
		}
		final GostKursart gostKursart = GostKursart.fromKuerzel(kurs.KursartAllg);
		if (gostKursart == GostKursart.LK) {
			return List.of(ZulaessigeKursart.LK1, ZulaessigeKursart.LK2);
		}
		if (gostKursart != GostKursart.GK) {
			return List.of();
		}
		final List<ZulaessigeKursart> result = new ArrayList<>(List.of(ZulaessigeKursart.GKM, ZulaessigeKursart.GKS, ZulaessigeKursart.AB3,
				ZulaessigeKursart.AB4));
		if (ZulaessigeKursart.AB5.daten(schuljahr()) != null) {
			result.add(ZulaessigeKursart.AB5);
		}
		return result;
	}

	/**
	 * Gibt zurück, ob die Kursart ein drittes bis fünftes Abiturfach kennzeichnet (AB3, AB4 oder AB5). Diese Kursarten gibt es wie bei der
	 * Blockung erst in der Q2, in EF und Q1 werden auch die Abiturfächer als GKM bzw. GKS belegt.
	 *
	 * @param kursart   die Kursart
	 *
	 * @return true bei AB3, AB4 und AB5
	 */
	static boolean isOnlyInQ2(final ZulaessigeKursart kursart) {
		return (kursart == ZulaessigeKursart.AB3) || (kursart == ZulaessigeKursart.AB4) || (kursart == ZulaessigeKursart.AB5);
	}

	/**
	 * Gibt zurück, ob der Lernabschnitt in der EF liegt, in der es noch kein Abiturfach gibt.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 *
	 * @return true, wenn der Lernabschnitt in der EF liegt
	 */
	static boolean isEF(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return GostHalbjahr.EF1.jahrgang.equals(lernabschnitt.ASDJahrgang);
	}

	boolean isQ2(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		final GostHalbjahr halbjahr = getHalbjahr(lernabschnitt);
		return (halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22);
	}

	/**
	 * Gibt die Kursart zum Kürzel zurück, sofern bei den Schülern des Kurses zu ihr gewechselt werden kann.
	 *
	 * @param kuerzel   das Kürzel der Kursart
	 *
	 * @return die Kursart oder null, wenn sie beim Kurs nicht zulässig ist
	 */
	ZulaessigeKursart getKursart(final String kuerzel) {
		return getKursarten().stream().filter(k -> k.daten(schuljahr()).kuerzel.equals(kuerzel)).findFirst().orElse(null);
	}

	List<DTOSchuelerLeistungsdaten> getLeistungen(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return leistungen.getOrDefault(lernabschnitt.ID, List.of());
	}

	DTOSchuelerLeistungsdaten getLeistungInKurs(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return getLeistungen(lernabschnitt).stream().filter(ld -> Objects.equals(ld.Kurs_ID, kurs.ID)).findFirst().orElse(null);
	}

	/**
	 * Gibt die Leistungsdaten in einem anderen Kurs des Fachs zurück, die beim Zuordnen mit Kurswechsel in diesen Kurs wechseln. Hat
	 * der Schüler Leistungsdaten im Fach ohne Kurs, so bekommen diese den Kurs und es wechselt kein Kurs.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 *
	 * @return die Leistungsdaten im anderen Kurs oder null
	 */
	DTOSchuelerLeistungsdaten getLeistungForKurswechsel(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		final List<DTOSchuelerLeistungsdaten> list = getLeistungen(lernabschnitt);
		if (list.stream().anyMatch(ld -> ld.Kurs_ID == null)) {
			return null;
		}
		return list.stream().filter(ld -> !Objects.equals(ld.Kurs_ID, kurs.ID)).findFirst().orElse(null);
	}

	boolean isInKurs(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return getLeistungInKurs(lernabschnitt) != null;
	}

	boolean isKandidat(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return idsJahrgaenge.isEmpty() || ((lernabschnitt.Jahrgang_ID != null) && idsJahrgaenge.contains(lernabschnitt.Jahrgang_ID));
	}

	/**
	 * Gibt das Halbjahr der gymnasialen Oberstufe des Lernabschnitts zurück.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 *
	 * @return das Halbjahr oder null, wenn der Lernabschnitt nicht in der gymnasialen Oberstufe liegt
	 */
	GostHalbjahr getHalbjahr(final DTOSchuelerLernabschnittsdaten lernabschnitt) {
		return (lernabschnitt.ASDJahrgang == null) ? null : GostHalbjahr.fromJahrgangUndHalbjahr(lernabschnitt.ASDJahrgang, abschnitt.Abschnitt);
	}

}
