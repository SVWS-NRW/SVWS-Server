package de.svws_nrw.core.utils.unterricht;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.kurse.ZulaessigeKursartKatalogEintrag;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.data.schueler.SchuelerStatusKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulformKatalogEintrag;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.data.fach.FachDaten;
import de.svws_nrw.core.data.jahrgang.JahrgangsDaten;
import de.svws_nrw.core.utils.kurse.KursUtils;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt Hilfsmethoden in Bezug auf den Klassen- und Kursunterricht zur Verfügung: zulässige Fächer und Kursarten,
 * ihre Vorbelegung sowie die Sortierung von Schülern und Kursen.
 */
public final class UnterrichtUtils {

	private UnterrichtUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/** Ein Comparator für den Vergleich von Schülern nach Nachname, Vorname und ID. */
	public static final @NotNull Comparator<Schueler> comparatorSchueler =
			(final @NotNull Schueler a, final @NotNull Schueler b) -> {
				int cmp = a.nachname.compareTo(b.nachname);
				if (cmp != 0) {
					return cmp;
				}
				cmp = a.vorname.compareTo(b.vorname);
				return (cmp == 0) ? Long.compare(a.id, b.id) : cmp;
			};


	/**
	 * Erstellt einen Comparator für den Vergleich von Kursen nach dem Jahrgang und im Jahrgang wie in der Kursverwaltung. Kurse ohne
	 * eindeutigen Jahrgang stehen am Ende.
	 *
	 * @param jahrgaenge   die Jahrgänge der Schule
	 *
	 * @return der Comparator
	 */
	public static @NotNull Comparator<KursDaten> createComparatorKurse(final @NotNull List<JahrgangsDaten> jahrgaenge) {
		final @NotNull Map<Long, JahrgangsDaten> jahrgaengeById = new HashMap<>();
		for (final @NotNull JahrgangsDaten jahrgang : jahrgaenge) {
			jahrgaengeById.put(jahrgang.id, jahrgang);
		}
		return (final @NotNull KursDaten a, final @NotNull KursDaten b) -> {
			final int cmp = Integer.compare(getSortierungJahrgang(a, jahrgaengeById), getSortierungJahrgang(b, jahrgaengeById));
			return (cmp == 0) ? KursUtils.comparator.compare(a, b) : cmp;
		};
	}


	/**
	 * Gibt die Sortierung des Jahrgangs zurück, dem der Kurs zugeordnet ist.
	 *
	 * @param kurs             der Kurs
	 * @param jahrgaengeById   die Jahrgänge der Schule nach ihrer ID
	 *
	 * @return die Sortierung, der größte Wert bei Kursen ohne eindeutigen oder mit einem unbekannten Jahrgang
	 */
	private static int getSortierungJahrgang(final @NotNull KursDaten kurs, final @NotNull Map<Long, JahrgangsDaten> jahrgaengeById) {
		final JahrgangsDaten jahrgang = (kurs.idJahrgaenge.size() == 1) ? jahrgaengeById.get(kurs.idJahrgaenge.get(0)) : null;
		return (jahrgang == null) ? Integer.MAX_VALUE : jahrgang.sortierung;
	}


	/**
	 * Gibt die sichtbaren Fächer nach ihrer Sortierung zurück, deren Statistik-Fach im Schuljahr an der Schulform zulässig ist.
	 * Nur diese werden für neuen Unterricht angeboten.
	 *
	 * @param faecher     die Fächer der Schule
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Fächer
	 */
	public static @NotNull List<FachDaten> getFaecherUnterricht(final @NotNull List<FachDaten> faecher, final int schuljahr,
			final @NotNull Schulform schulform) {
		final @NotNull List<FachDaten> result = new ArrayList<>();
		for (final @NotNull FachDaten fachDaten : faecher) {
			final Fach fach = Fach.data().getWertBySchluessel(fachDaten.kuerzelStatistik);
			if (fachDaten.istSichtbar && (fach != null) && (fach.daten(schuljahr) != null) && Fach.data().hatSchulform(schuljahr, schulform, fach)) {
				result.add(fachDaten);
			}
		}
		result.sort((final @NotNull FachDaten a, final @NotNull FachDaten b) -> Integer.compare(a.sortierung, b.sortierung));
		return result;
	}


	/**
	 * Gibt an, ob der Jahrgang zur gymnasialen Oberstufe gehört. In der Oberstufe werden die Leistungsdaten in der Regel
	 * über die Laufbahnplanung und die Kursplanung erzeugt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn der Jahrgang zur gymnasialen Oberstufe gehört
	 */
	public static boolean isOberstufe(final JahrgangsDaten jahrgang) {
		if ((jahrgang == null) || (jahrgang.idJahrgangStatistik == null)) {
			return false;
		}
		final Jahrgaenge statistikJahrgang = Jahrgaenge.data().getWertByIDOrNull(jahrgang.idJahrgangStatistik);
		return (statistikJahrgang != null) && statistikJahrgang.istGymOb();
	}


	/**
	 * Gibt die Kursarten zurück, die für einen Klassenunterricht in einer Klasse des Jahrgangs zulässig sind: die Kursarten der
	 * Schulform im Schuljahr, in der gymnasialen Oberstufe davon nur die Kursarten der Oberstufe. Bei Schulformen mit gymnasialer
	 * Oberstufe entfallen außerhalb der Oberstufe die Kursarten, die nur dort verwendet werden (z.B. GKM, LK1). An
	 * Berufs- und Weiterbildungskollegs bleiben sie erhalten, da es dort Bildungsgänge mit Abitur ohne die Jahrgänge
	 * der gymnasialen Oberstufe gibt.
	 *
	 * @param jahrgang    der Jahrgang der Klasse oder null
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die zulässigen Kursarten
	 */
	public static @NotNull List<ZulaessigeKursart> getKursartenKlassenunterricht(final JahrgangsDaten jahrgang, final int schuljahr,
			final @NotNull Schulform schulform) {
		final boolean oberstufe = isOberstufe(jahrgang);
		final SchulformKatalogEintrag schulformEintrag = schulform.daten(schuljahr);
		final boolean ohneOberstufenkursarten = !oberstufe && (schulformEintrag != null) && schulformEintrag.hatGymOb;
		final @NotNull List<ZulaessigeKursart> result = new ArrayList<>();
		for (final @NotNull ZulaessigeKursart kursart : ZulaessigeKursart.getListBySchuljahrAndSchulform(schuljahr, schulform)) {
			final ZulaessigeKursartKatalogEintrag eintrag = kursart.daten(schuljahr);
			if (eintrag == null) {
				continue;
			}
			final boolean istNurOberstufe = eintrag.erlaubtGOSt && (eintrag.kuerzelAllg != null);
			if (oberstufe ? eintrag.erlaubtGOSt : (!ohneOberstufenkursarten || !istNurOberstufe)) {
				result.add(kursart);
			}
		}
		return result;
	}


	/**
	 * Gibt die Kursart zurück, die für einen Klassenunterricht vorbelegt wird: Unterricht im Klassenverband (PUK), falls
	 * diese in einer Klasse des Jahrgangs zulässig ist.
	 *
	 * @param jahrgang    der Jahrgang der Klasse oder null
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Kursart oder null, falls keine vorbelegt wird
	 */
	public static ZulaessigeKursart getKursartStandard(final JahrgangsDaten jahrgang, final int schuljahr, final @NotNull Schulform schulform) {
		return getKursartenKlassenunterricht(jahrgang, schuljahr, schulform).contains(ZulaessigeKursart.PUK) ? ZulaessigeKursart.PUK : null;
	}


	/**
	 * Gibt an, ob ein Schüler mit dem Status in der Regel Unterricht hat. Das ist nur beim Status aktiv oder extern der Fall.
	 *
	 * @param idStatus   die ID des Status
	 *
	 * @return true, wenn der Schüler in der Regel Unterricht hat
	 */
	public static boolean needsUnterricht(final long idStatus) {
		final SchuelerStatus status = SchuelerStatus.data().getWertByIDOrNull(idStatus);
		return (status == SchuelerStatus.AKTIV) || (status == SchuelerStatus.EXTERN);
	}


	/**
	 * Gibt die Bezeichnung des Status als Hinweis zurück, wenn ein Schüler mit diesem Status in der Regel keinen Unterricht hat.
	 *
	 * @param idStatus    die ID des Status
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Bezeichnung des Status oder null, wenn kein Hinweis nötig ist
	 */
	public static String getHinweisStatus(final long idStatus, final int schuljahr) {
		if (needsUnterricht(idStatus)) {
			return null;
		}
		final SchuelerStatus status = SchuelerStatus.data().getWertByIDOrNull(idStatus);
		final SchuelerStatusKatalogEintrag eintrag = (status == null) ? null : status.daten(schuljahr);
		return (eintrag == null) ? "Unbekannter Status" : eintrag.text;
	}

}
