import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import type { SchuelerLernabschnittBemerkungen } from "@core/asd/data/schueler/SchuelerLernabschnittBemerkungen";
import type { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Fach } from "@core/asd/types/fach/Fach";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import type { FoerderschwerpunktEintrag } from "@core/core/data/schule/FoerderschwerpunktEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";
import { KlassenUtils } from "@core/core/utils/klassen/KlassenUtils";
import { KursUtils } from "@core/core/utils/kurse/KursUtils";
import { JavaLong } from "@core/java/lang/JavaLong";
import { JavaString } from "@core/java/lang/JavaString";
import { ArrayList } from "@core/java/util/ArrayList";
import type { Collection } from "@core/java/util/Collection";
import type { Comparator } from "@core/java/util/Comparator";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useFoerderschwerpunkteState } from "@ui/states/kataloge/FoerderschwerpunkteState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { useSchuleState } from "@ui/states/SchuleState";
import { FaecherListeManager } from "@ui/ui/manager/kataloge/FaecherListeManager";
import { FoerderschwerpunkteListeManager } from "@ui/ui/manager/kataloge/FoerderschwerpunkteListeManager";

import { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";
import { StundentafelnListeState } from "~/states/StundentafelnListeState";

import { SchuelerAbschlussState } from "./SchuelerAbschlussState";
import { SchuelerFoerderempfehlungenState } from "./SchuelerFoerderempfehlungenState";
import { SchuelerGostKlausurenState } from "./SchuelerGostKlausurenState";

/**
 * Der ausgewählte Lernabschnitt eines Schülers mit seinen Daten und den Katalogen seines Schuljahresabschnittes.
 */
export interface SchuelerLernabschnittAuswahl {

	/** Der Eintrag des Lernabschnitts in der Liste der Lernabschnitte */
	eintrag: SchuelerLernabschnittListeEintrag;

	/** Die Daten des Lernabschnitts, inklusive der Leistungsdaten */
	daten: SchuelerLernabschnittsdaten;

	/** Der Schuljahresabschnitt des Lernabschnitts */
	schuljahresabschnitt: Schuljahresabschnitt;

	/** Die Klassen des Schuljahresabschnittes */
	klassen: AuswahlKatalog<KlassenDaten>;

	/** Die Kurse des Schuljahresabschnittes */
	kurse: AuswahlKatalog<KursDaten>;

	/** Die Lehrer des Schuljahresabschnittes */
	lehrer: AuswahlKatalog<LehrerListeEintrag>;

	/** Die Fachklassen des Schuljahresabschnittes */
	fachklassen: AuswahlKatalog<FachklasseEintrag>;
}

/**
 * Die Lernabschnitte eines Schülers mit dem ausgewählten Lernabschnitt.
 */
export interface SchuelerLernabschnitte {

	/** Die ID des Schülers */
	idSchueler: number;

	/** Der Eintrag des Schülers in der Schülerliste */
	schueler: SchuelerListeEintrag;

	/** Die Liste der Lernabschnitte des Schülers */
	liste: List<SchuelerLernabschnittListeEintrag>;

	/** Gibt an, ob der Schüler einen Lernabschnitt in der gymnasialen Oberstufe hat */
	hatGymOb: boolean;

	/** Der ausgewählte Lernabschnitt oder null, falls der Schüler keine Lernabschnitte hat */
	auswahl: SchuelerLernabschnittAuswahl | null;

}

/** Der Comparator für die Sortierung der Lehrer nach Nachname, Vorname, Sortierung und ID */
const compLehrer: Comparator<LehrerListeEintrag> = { compare: (a: LehrerListeEintrag, b: LehrerListeEintrag) => {
	let cmp: number = JavaString.compareTo(a.nachname, b.nachname);
	if (cmp !== 0) {
		return cmp;
	}
	cmp = JavaString.compareTo(a.vorname, b.vorname);
	if (cmp !== 0) {
		return cmp;
	}
	cmp = a.sortierung - b.sortierung;
	return (cmp === 0) ? JavaLong.compare(a.id, b.id) : cmp;
} };

/** Der Comparator für die Sortierung der Fachklassen wie bei den Klassen nach der Sortierung und dem Kürzel */
const compFachklassen: Comparator<FachklasseEintrag> = { compare: (a: FachklasseEintrag, b: FachklasseEintrag) =>
	(a.sortierung !== b.sortierung) ? (a.sortierung - b.sortierung) : (a.kuerzel ?? "").localeCompare(b.kuerzel ?? "", "de-DE") };

/**
 * Der State für die Lernabschnitte des ausgewählten Schülers. Er wird im Lazy-Modus betrieben: Die Lernabschnitte werden nur
 * geladen, solange die zugehörige Ansicht aktiv ist (siehe {@link activate}). Dann werden sie beim Wechsel der Auswahl mit neu
 * geladen. Dabei bleibt nach Möglichkeit der bisher ausgewählte Lernabschnitt ausgewählt.
 */
export class SchuelerLernabschnitteState extends GenericDatenStateImpl<SchuelerListeEintrag, SchuelerLernabschnitte> {

	/** Die Kursarten, die ein Abiturfach voraussetzen */
	private static readonly KURSARTEN_MIT_ABITURFACH: ReadonlySet<ZulaessigeKursart> = new Set([ZulaessigeKursart.LK1, ZulaessigeKursart.LK2,
		ZulaessigeKursart.AB3, ZulaessigeKursart.AB4, ZulaessigeKursart.AB5]);

	/** Der State für die Abschlussdaten des ausgewählten Lernabschnitts, sie werden nur für die zugehörige Ansicht geladen */
	public readonly abschluss = new SchuelerAbschlussState(this);

	/** Der State für die Förderempfehlungen des ausgewählten Lernabschnitts, sie werden nur für die zugehörige Ansicht geladen */
	public readonly foerderempfehlungen = new SchuelerFoerderempfehlungenState(() => this.lernabschnitt.id);

	/** Der State für die Klausuren der gymnasialen Oberstufe zu dem ausgewählten Lernabschnitt, sie werden nur für die zugehörige Ansicht geladen */
	public readonly klausuren = new SchuelerGostKlausurenState(this);

	/** Der Teil-State für die Stundentafeln, welche dem Lernabschnitt zugewiesen werden können, sie werden nur für die zugehörige Ansicht geladen */
	public readonly stundentafeln = new StundentafelnListeState();

	/**
	 * Erzeugt einen neuen State für die Lernabschnitte.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(daten => daten.idSchueler, auswahl, true);
	}

	/**
	 * Gibt an, ob ein Lernabschnitt ausgewählt ist.
	 *
	 * @returns true, wenn ein Lernabschnitt ausgewählt ist
	 */
	public get hatAuswahl(): boolean {
		return (this.daten?.auswahl ?? null) !== null;
	}

	/**
	 * Gibt den ausgewählten Lernabschnitt zurück.
	 *
	 * @returns der ausgewählte Lernabschnitt
	 *
	 * @throws DeveloperNotificationException   wenn kein Lernabschnitt ausgewählt ist
	 */
	public auswahlOrException(): SchuelerLernabschnittAuswahl {
		const auswahl = this.daten?.auswahl ?? null;
		if (auswahl === null) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Lernabschnittseintrag nicht festgelegt, es können keine Informationen zu den Leistungsdaten abgerufen oder eingegeben werden.");
		}
		return auswahl;
	}

	/**
	 * Gibt die Liste der Lernabschnitte des Schülers zurück.
	 *
	 * @returns die Liste der Lernabschnitte
	 */
	public get liste(): List<SchuelerLernabschnittListeEintrag> {
		return this.daten?.liste ?? new ArrayList<SchuelerLernabschnittListeEintrag>();
	}

	/**
	 * Gibt an, ob der Schüler einen Lernabschnitt in der gymnasialen Oberstufe hat.
	 *
	 * @returns true, wenn ein Lernabschnitt in der gymnasialen Oberstufe vorhanden ist
	 */
	public get hatGymOb(): boolean {
		return this.daten?.hatGymOb ?? false;
	}

	/**
	 * Gibt den Schüler zurück, zu dem die Lernabschnitte gehören.
	 *
	 * @returns der Eintrag des Schülers
	 */
	public get schueler(): SchuelerListeEintrag {
		return this.datenOrException().schueler;
	}

	/**
	 * Gibt den Eintrag des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns der Eintrag
	 */
	public get eintrag(): SchuelerLernabschnittListeEintrag {
		return this.auswahlOrException().eintrag;
	}

	/**
	 * Gibt die Daten des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Lernabschnittsdaten
	 */
	public get lernabschnitt(): SchuelerLernabschnittsdaten {
		return this.auswahlOrException().daten;
	}

	/**
	 * Gibt den Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns der Schuljahresabschnitt
	 */
	public get schuljahresabschnitt(): Schuljahresabschnitt {
		return this.auswahlOrException().schuljahresabschnitt;
	}

	/**
	 * Gibt das Schuljahr des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return this.schuljahresabschnitt.schuljahr;
	}

	/**
	 * Gibt die sortierte Liste der Jahrgänge der Schule zurück.
	 *
	 * @returns die Jahrgänge
	 */
	public get jahrgaenge(): List<JahrgangsDaten> {
		const liste = new ArrayList<JahrgangsDaten>(useJahrgaengeState().jahrgaenge.list);
		liste.sort(JahrgaengeUtils.comparator);
		return liste;
	}

	/**
	 * Gibt die sortierte Liste der Klassen im Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Klassen
	 */
	public get klassen(): List<KlassenDaten> {
		return this.auswahlOrException().klassen.list();
	}

	/**
	 * Gibt die sortierte Liste der Kurse im Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Kurse
	 */
	public get kurse(): List<KursDaten> {
		return this.auswahlOrException().kurse.list();
	}

	/**
	 * Gibt die sortierte Liste der Lehrer im Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Lehrer
	 */
	public get lehrer(): List<LehrerListeEintrag> {
		return this.auswahlOrException().lehrer.list();
	}

	/**
	 * Gibt an, ob die Schulform der Schule Fachklassen kennt (BK, SB und HI). Nur dann werden die Fachklassen geladen und angezeigt.
	 *
	 * @returns true, wenn die Schulform Fachklassen kennt
	 */
	public get mitFachklassen(): boolean {
		return [Schulform.BK, Schulform.SB, Schulform.HI].includes(useSchuleState().schulform);
	}

	/**
	 * Gibt die sortierte Liste der Fachklassen im Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Fachklassen
	 */
	public get fachklassen(): List<FachklasseEintrag> {
		return this.auswahlOrException().fachklassen.list();
	}

	/**
	 * Gibt die aktiven Lehrer im Schuljahresabschnitt des ausgewählten Lernabschnitts sortiert zurück.
	 *
	 * @returns die aktiven Lehrer
	 */
	public get lehrerAktiv(): List<LehrerListeEintrag> {
		const result = new ArrayList<LehrerListeEintrag>();
		for (const l of this.lehrer) {
			if (l.istAktiv) {
				result.add(l);
			}
		}
		return result;
	}

	/**
	 * Gibt den Lehrer mit der ID aus dem Schuljahresabschnitt des ausgewählten Lernabschnitts zurück.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @returns der Lehrer
	 *
	 * @throws DeveloperNotificationException   wenn es keinen Lehrer mit der ID gibt
	 */
	public getLehrerOrException(id: number): LehrerListeEintrag {
		return DeveloperNotificationException.ifNull("Der Lehrer mit der ID " + id, this.auswahlOrException().lehrer.get(id));
	}

	/**
	 * Gibt die sortierte Liste der Förderschwerpunkte zurück.
	 *
	 * @returns die Förderschwerpunkte
	 */
	public get foerderschwerpunkte(): List<FoerderschwerpunktEintrag> {
		const liste = new ArrayList<FoerderschwerpunktEintrag>(useFoerderschwerpunkteState().foerderschwerpunkte.list);
		liste.sort(FoerderschwerpunkteListeManager.comparator);
		return liste;
	}

	/**
	 * Gibt den Statistik-Jahrgang des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns der Statistik-Jahrgang oder null, falls kein Jahrgang zugeordnet ist
	 */
	public get statistikJahrgang(): Jahrgaenge | null {
		const idJahrgang = this.lernabschnitt.jahrgangID;
		if (idJahrgang === null) {
			return null;
		}
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(idJahrgang);
		if ((jahrgang === undefined) || (jahrgang.idJahrgangStatistik === null)) {
			return null;
		}
		return Jahrgaenge.data().getWertByIDOrNull(jahrgang.idJahrgangStatistik);
	}

	/**
	 * Gibt die Schulgliederung des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Schulgliederung oder null, falls keine zugeordnet ist
	 */
	public get gliederung(): Schulgliederung | null {
		const idSchulgliederung = this.lernabschnitt.idSchulgliederung;
		return (idSchulgliederung === null) ? null : Schulgliederung.data().getWertByIDOrNull(idSchulgliederung);
	}

	/**
	 * Gibt die Bezeichnung für die Lernbereichsnote 1 des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Bezeichnung oder null, falls keine angegeben werden kann
	 */
	public get lernbereichsnote1Bezeichnung(): string | null {
		return this.statistikJahrgang?.getLernbereichsnote1Bezeichnung(useSchuleState().schulform, this.gliederung, this.schuljahr) ?? null;
	}

	/**
	 * Gibt die Bezeichnung für die Lernbereichsnote 2 des ausgewählten Lernabschnitts zurück.
	 *
	 * @returns die Bezeichnung oder null, falls keine angegeben werden kann
	 */
	public get lernbereichsnote2Bezeichnung(): string | null {
		return this.statistikJahrgang?.getLernbereichsnote2Bezeichnung(useSchuleState().schulform, this.gliederung, this.schuljahr) ?? null;
	}

	/**
	 * Gibt die Leistungsdaten des ausgewählten Lernabschnitts sortiert nach den Fächern zurück.
	 *
	 * @returns die sortierte Liste der Leistungsdaten
	 */
	public get leistungenSortiertNachFach(): List<SchuelerLeistungsdaten> {
		const faecher = useFaecherState().faecher;
		const result = new ArrayList<SchuelerLeistungsdaten>(this.lernabschnitt.leistungsdaten);
		result.sort({ compare: (a: SchuelerLeistungsdaten, b: SchuelerLeistungsdaten) => {
			const aFach = faecher.byId.get(a.fachID);
			const bFach = faecher.byId.get(b.fachID);
			if ((aFach === undefined) || (bFach === undefined)) {
				throw new DeveloperNotificationException("Fach nicht gefunden.");
			}
			return FaecherListeManager.comparator.compare(aFach, bFach);
		} });
		return result;
	}

	/**
	 * Gibt die Leistungsdaten mit der ID aus dem ausgewählten Lernabschnitt zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns die Leistungsdaten oder null, falls es keine Leistungsdaten mit der ID gibt
	 */
	private getLeistungOrNull(idLeistung: number): SchuelerLeistungsdaten | null {
		for (const leistung of this.lernabschnitt.leistungsdaten) {
			if (leistung.id === idLeistung) {
				return leistung;
			}
		}
		return null;
	}

	/**
	 * Gibt die Leistungsdaten mit der ID aus dem ausgewählten Lernabschnitt zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns die Leistungsdaten
	 *
	 * @throws DeveloperNotificationException   wenn es keine Leistungsdaten mit der ID gibt
	 */
	private getLeistungOrException(idLeistung: number): SchuelerLeistungsdaten {
		return DeveloperNotificationException.ifNull("Die Leistungsdaten mit der ID " + idLeistung, this.getLeistungOrNull(idLeistung));
	}

	/**
	 * Gibt das Fach der Leistungsdaten mit der ID zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns das Fach oder null, wenn kein Fach zugeordnet ist oder es keine Leistungsdaten mit der ID gibt
	 */
	public getFachByLeistung(idLeistung: number): FachDaten | null {
		const leistung = this.getLeistungOrNull(idLeistung);
		if (leistung === null) {
			return null;
		}
		return useFaecherState().faecher.byId.get(leistung.fachID) ?? null;
	}

	/**
	 * Gibt die Farbe des Faches der Leistungsdaten mit der ID zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns die Farbe oder die Default-Farbe rgb(220,220,220), wenn kein Fach zugeordnet ist oder es keine Leistungsdaten mit der ID gibt
	 */
	public getFachfarbeByLeistung(idLeistung: number): string {
		const fach = this.getFachByLeistung(idLeistung);
		if (fach === null) {
			return "rgb(220,220,220)";
		}
		return Fach.getBySchluesselOrDefault(fach.kuerzelStatistik).getHMTLFarbeRGB(this.schuljahr);
	}

	/**
	 * Gibt den Kurs der Leistungsdaten mit der ID zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns der Kurs oder null, wenn kein Kurs zugeordnet ist
	 *
	 * @throws DeveloperNotificationException   wenn es keine Leistungsdaten mit der ID gibt
	 */
	public getKursByLeistungOrNull(idLeistung: number): KursDaten | null {
		const idKurs = this.getLeistungOrException(idLeistung).kursID;
		return (idKurs === null) ? null : this.auswahlOrException().kurse.get(idKurs);
	}

	/**
	 * Gibt den Lehrer der Leistungsdaten mit der ID zurück.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns der Lehrer oder null, wenn kein Lehrer zugeordnet ist
	 *
	 * @throws DeveloperNotificationException   wenn es keine Leistungsdaten mit der ID gibt
	 */
	public getLehrerByLeistungOrNull(idLeistung: number): LehrerListeEintrag | null {
		const idLehrer = this.getLeistungOrException(idLeistung).lehrerID;
		return (idLehrer === null) ? null : this.auswahlOrException().lehrer.get(idLehrer);
	}

	/**
	 * Gibt die Kurse zurück, die zu den Leistungsdaten mit der ID passen: Die Kurse haben das Fach der Leistungsdaten und sind
	 * für alle Jahrgänge oder für den Jahrgang des ausgewählten Lernabschnitts eingerichtet. In der EF entfallen Leistungskurse, außer
	 * dem bereits zugeordneten Kurs.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns die Kurse in sortierter Reihenfolge
	 *
	 * @throws DeveloperNotificationException   wenn es keine Leistungsdaten mit der ID gibt
	 */
	public getKurseByLeistung(idLeistung: number): List<KursDaten> {
		const leistung = this.getLeistungOrException(idLeistung);
		const isEF = (this.statistikJahrgang === Jahrgaenge.EF);
		const result = new ArrayList<KursDaten>();
		for (const kurs of this.kurse) {
			if (isEF && (kurs.kursartAllg === ZulaessigeKursart.LK1.daten(this.schuljahr)?.kuerzelAllg) && (kurs.id !== leistung.kursID)) {
				continue;
			}
			if ((kurs.idFach === leistung.fachID) && (kurs.idJahrgaenge.isEmpty() || kurs.idJahrgaenge.contains(this.lernabschnitt.jahrgangID))) {
				result.add(kurs);
			}
		}
		return result;
	}

	/**
	 * Gibt die Kursarten zurück, die bei den Leistungsdaten mit der ID im zugeordneten Kurs wählbar sind. In der EF entfallen die
	 * Kursarten, die ein Abiturfach voraussetzen, außer der bereits eingetragenen Kursart.
	 *
	 * @param idLeistung   die ID der Leistungsdaten
	 *
	 * @returns die Kursarten, leer ohne zugeordneten Kurs
	 *
	 * @throws DeveloperNotificationException   wenn es keine Leistungsdaten mit der ID gibt
	 */
	public getKursartenByLeistung(idLeistung: number): List<ZulaessigeKursart> {
		const kurs = this.getKursByLeistungOrNull(idLeistung);
		if (kurs === null) {
			return new ArrayList<ZulaessigeKursart>();
		}
		const kursarten = ZulaessigeKursart.getByAllgemeinerKursart(this.schuljahr, kurs.kursartAllg);
		if (this.statistikJahrgang !== Jahrgaenge.EF) {
			return kursarten;
		}
		const kursartBisher = this.getLeistungOrException(idLeistung).kursart;
		const result = new ArrayList<ZulaessigeKursart>();
		for (const kursart of kursarten) {
			if (!SchuelerLernabschnitteState.KURSARTEN_MIT_ABITURFACH.has(kursart) || (kursart.daten(this.schuljahr)?.kuerzel === kursartBisher)) {
				result.add(kursart);
			}
		}
		return result;
	}

	/**
	 * Lädt die Lernabschnitte des Schülers und wählt einen Lernabschnitt aus: bevorzugt den bisher ausgewählten Schuljahresabschnitt
	 * (mit der Wechselnummer), sonst den des aktuellen Schuljahresabschnittes, sonst den letzten Lernabschnitt.
	 *
	 * @param id   die ID des Schülers
	 *
	 * @returns die Lernabschnitte
	 */
	public async ladeDaten(id: number): Promise<SchuelerLernabschnitte> {
		const liste = await api.server.getSchuelerLernabschnittsliste(api.schema, id);
		let hatGymOb: boolean = false;
		for (const abschnitt of liste) {
			if (("EF" === abschnitt.jahrgang) || ("Q1" === abschnitt.jahrgang) || ("Q2" === abschnitt.jahrgang)) {
				hatGymOb = true;
				break;
			}
		}
		const bisherige = this.daten?.auswahl ?? null;
		const schueler = this.getEintragOrException(id);
		const lernabschnitte: SchuelerLernabschnitte = { idSchueler: id, schueler, liste, hatGymOb, auswahl: null };
		lernabschnitte.auswahl = await this.ladeAuswahl(lernabschnitte, (bisherige === null) ? undefined : bisherige.eintrag.schuljahresabschnitt,
			(bisherige === null) ? 0 : bisherige.eintrag.wechselNr);
		return lernabschnitte;
	}

	private getLernabschnitt(liste: List<SchuelerLernabschnittListeEintrag>, idSchuljahresabschnitt: number, wechselNr: number): SchuelerLernabschnittListeEintrag | null {
		let found: SchuelerLernabschnittListeEintrag | null = null;
		for (const current of liste) {
			if (current.schuljahresabschnitt === idSchuljahresabschnitt) {
				found = current;
				if (current.wechselNr === wechselNr) {
					break;
				}
			}
		}
		return found;
	}

	private async ladeAuswahl(lernabschnitte: SchuelerLernabschnitte, idSchuljahresabschnitt: number | undefined, wechselNr: number): Promise<SchuelerLernabschnittAuswahl | null> {
		const liste = lernabschnitte.liste;
		let found: SchuelerLernabschnittListeEintrag | null = null;
		// Prüfe, ob ein alter Schuljahresabschnitt (und ggf. die Wechselnummer) in der Liste der Lernabschnitte existiert
		if (idSchuljahresabschnitt !== undefined) {
			found = this.getLernabschnitt(liste, idSchuljahresabschnitt, wechselNr);
		}
		// Wenn kein passender Lernabschnitt gefunden wurde, dann prüfe, ob ein Lernabschnitt für das aktuelle Halbjahr vorhanden ist.
		if (found === null) {
			const idAktuell = useAbschnittState().auswahl.id;
			for (const current of liste) {
				if ((current.schuljahresabschnitt === idAktuell) && (current.wechselNr === 0)) {
					found = current;
					break;
				}
			}
		}
		// Ansonsten nimm einfach den letzten Lernabschnitt der Liste
		if (found === null) {
			if (liste.isEmpty()) {
				return null;
			}
			found = liste.get(liste.size() - 1);
		}
		const daten = await api.server.getSchuelerLernabschnittsdatenByID(api.schema, found.id);
		// Die Kataloge des Schuljahresabschnittes werden wiederverwendet, wenn der bisher ausgewählte Lernabschnitt im selben Schuljahresabschnitt liegt
		const bisherige = this.daten?.auswahl ?? null;
		let klassen: AuswahlKatalog<KlassenDaten>;
		let kurse: AuswahlKatalog<KursDaten>;
		let lehrer: AuswahlKatalog<LehrerListeEintrag>;
		let fachklassen: AuswahlKatalog<FachklasseEintrag>;
		if ((bisherige !== null) && (found.schuljahresabschnitt === bisherige.eintrag.schuljahresabschnitt)) {
			klassen = bisherige.klassen;
			kurse = bisherige.kurse;
			lehrer = bisherige.lehrer;
			fachklassen = bisherige.fachklassen;
		} else {
			const [listKurse, listKlassen, listLehrer, listFachklassen] = await Promise.all([
				api.server.getKurseFuerAbschnitt(api.schema, found.schuljahresabschnitt),
				api.server.getListKlassenDatenBySchuljahresabschnitt(api.schema, found.schuljahresabschnitt),
				api.server.getLehrerFuerAbschnitt(api.schema, found.schuljahresabschnitt),
				this.mitFachklassen ? api.server.getFachklassen(api.schema) : new ArrayList<FachklasseEintrag>(),
			]);
			klassen = new AuswahlKatalog<KlassenDaten>(k => k.id, KlassenUtils.comparator);
			klassen.set(listKlassen);
			kurse = new AuswahlKatalog<KursDaten>(k => k.id, KursUtils.comparator);
			kurse.set(listKurse);
			lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, compLehrer);
			lehrer.set(listLehrer);
			fachklassen = new AuswahlKatalog<FachklasseEintrag>(f => f.id, compFachklassen);
			fachklassen.set(listFachklassen);
		}
		const schuljahresabschnitt = useAbschnittState().getOrNull(daten.schuljahresabschnitt);
		if (schuljahresabschnitt === null) {
			throw new DeveloperNotificationException("Der Schülerlernabschnitt hat keinen gültigen Schuljahresabschnitt zugeordnet. Dies darf nicht vorkommen.");
		}
		return { eintrag: found, daten, schuljahresabschnitt, klassen, kurse, lehrer, fachklassen };
	}

	/**
	 * Wählt den Lernabschnitt zu dem Schuljahresabschnitt und der Wechselnummer aus und lädt dessen Daten. Ist bereits dieser
	 * Lernabschnitt ausgewählt, so geschieht nichts. Gibt es keinen solchen Lernabschnitt, so wird wie beim Laden der Lernabschnitte
	 * ein anderer ausgewählt.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 * @param wechselNr                die Wechselnummer
	 */
	public async setLernabschnitt(idSchuljahresabschnitt: number, wechselNr: number): Promise<void> {
		const lernabschnitte = this.daten;
		const bisherige = lernabschnitte?.auswahl ?? null;
		if ((lernabschnitte === null) || (bisherige === null)
			|| ((idSchuljahresabschnitt === bisherige.eintrag.schuljahresabschnitt) && (wechselNr === bisherige.eintrag.wechselNr))) {
			return;
		}
		const auswahl = await this.ladeAuswahl(lernabschnitte, idSchuljahresabschnitt, wechselNr);
		this.setDaten({ ...lernabschnitte, auswahl });
	}

	/**
	 * Wählt den Lernabschnitt mit der angegebenen ID aus und lädt dessen Daten. Ist bereits dieser Lernabschnitt ausgewählt
	 * oder hat der Schüler keinen Lernabschnitt mit dieser ID, so geschieht nichts.
	 *
	 * @param id   die ID des Lernabschnitts
	 */
	public async setLernabschnittByID(id: number): Promise<void> {
		const lernabschnitte = this.daten;
		if (lernabschnitte === null) {
			return;
		}
		for (const eintrag of lernabschnitte.liste) {
			if (eintrag.id === id) {
				await this.setLernabschnitt(eintrag.schuljahresabschnitt, eintrag.wechselNr);
				return;
			}
		}
	}

	public override reset(): void {
		this.abschluss.reset();
		this.foerderempfehlungen.reset();
		this.klausuren.reset();
		this.stundentafeln.reset();
		super.reset();
	}

	protected override hasPermission(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN);
	}

	protected doPatch(data: Partial<SchuelerLernabschnitte>, id: number): Promise<boolean> {
		throw new DeveloperNotificationException("Die Lernabschnitte können nicht als Ganzes angepasst werden, sondern nur über die Methoden für den ausgewählten Lernabschnitt.");
	}

	/**
	 * Löst die Reaktivität nach einer Änderung an den Lernabschnitten aus.
	 */
	public override commit(): void {
		super.commit();
	}

	/**
	 * Passt die Daten des ausgewählten Lernabschnitts an.
	 *
	 * @param data   die Änderungen
	 */
	public patchLernabschnitt = async (data: Partial<SchuelerLernabschnittsdaten>): Promise<void> => {
		const daten = this.lernabschnitt;
		await api.server.patchSchuelerLernabschnittsdaten(data, api.schema, daten.id);
		Object.assign(daten, data);
		// Der Server schreibt die EP-Jahre bei Änderungen an der Laufbahn ggf. fort (Jahrgang 3 und 4) und ermittelt die statistische
		// Fachklasse aus der Fachklasse und dem Schuljahr des Lernabschnitts, daher werden diese Werte neu geladen
		if ((data.jahrgangID !== undefined) || (data.idEpJahre !== undefined) || (data.fachklasseID !== undefined)) {
			const { idEpJahre, idFachklasseStatistik } = await api.server.getSchuelerLernabschnittsdatenByID(api.schema, daten.id);
			Object.assign(daten, { idEpJahre, idFachklasseStatistik });
		}
		this.commit();
	};

	/**
	 * Lädt die Daten des ausgewählten Lernabschnitts neu, z.B. nachdem der Server diese durch eine andere Methode angepasst hat.
	 */
	public async reloadLernabschnitt(): Promise<void> {
		const daten = this.lernabschnitt;
		Object.assign(daten, await api.server.getSchuelerLernabschnittsdatenByID(api.schema, daten.id));
		this.commit();
	}

	/**
	 * Passt die Leistungsdaten mit der ID an.
	 *
	 * @param data   die Änderungen
	 * @param id     die ID der Leistungsdaten
	 */
	public patchLeistung = async (data: Partial<SchuelerLeistungsdaten>, id: number): Promise<void> => {
		await api.server.patchSchuelerLeistungsdaten(data, api.schema, id);
		Object.assign(this.getLeistungOrException(id), data);
		this.commit();
	};

	/**
	 * Fügt dem ausgewählten Lernabschnitt Leistungsdaten zu dem Fach hinzu.
	 *
	 * @param fachID   die ID des Faches
	 */
	public addLeistung = async (fachID: number): Promise<void> => {
		const data: Partial<SchuelerLeistungsdaten> = { lernabschnittID: this.lernabschnitt.id, fachID };
		const result = await api.server.addSchuelerLeistungsdaten(data, api.schema);
		this.lernabschnitt.leistungsdaten.add(result);
		this.commit();
	};

	/**
	 * Übernimmt die sichtbaren Fächer der Stundentafel in die Leistungsdaten des ausgewählten Lernabschnitts. Bereits
	 * vorhandene Fächer werden vom Server übersprungen. Die angelegten Leistungsdaten werden dem Lernabschnitt hinzugefügt.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 *
	 * @returns das Ergebnis der Übernahme
	 */
	public assignStundentafel = async (idStundentafel: number): Promise<StundentafelTransferResponse> => {
		const lernabschnitt = this.lernabschnitt;
		const result = await api.server.transferStundentafelToLernabschnitt(api.schema, idStundentafel, lernabschnitt.id);
		for (const leistung of result.leistungsdaten) {
			lernabschnitt.leistungsdaten.add(leistung);
		}
		this.commit();
		return result;
	};

	/**
	 * Entfernt die Leistungsdaten mit den IDs.
	 *
	 * @param leistungenIDs   die IDs der Leistungsdaten
	 */
	public deleteLeistungen = async (leistungenIDs: Collection<number>): Promise<void> => {
		const responses = await api.server.deleteSchuelerLeistungsdatenMultiple(new ArrayList(leistungenIDs), api.schema);
		const leistungsdaten = this.lernabschnitt.leistungsdaten;
		for (const response of responses) {
			if (response.success && (response.id !== null)) {
				for (let i = leistungsdaten.size() - 1; i >= 0; i--) {
					const leistung = leistungsdaten.get(i);
					if (leistung.id === response.id) {
						leistungsdaten.remove(leistung);
					}
				}
			}
		}
		this.commit();
	};

	/**
	 * Passt die Bemerkungen des ausgewählten Lernabschnitts an.
	 *
	 * @param data   die Änderungen
	 */
	public patchBemerkungen = async (data: Partial<SchuelerLernabschnittBemerkungen>): Promise<void> => {
		const daten = this.lernabschnitt;
		await api.server.patchSchuelerLernabschnittsdatenBemerkungen(data, api.schema, daten.id);
		Object.assign(daten.bemerkungen, data);
		this.commit();
	};

}
