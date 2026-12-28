import { computed, type ComputedRef } from "vue";

import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import type { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import type { LehrerPersonalabschnittsdatenAnrechnungsstunden } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdatenAnrechnungsstunden";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import type { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import type { Schulleitung } from "@core/asd/data/schule/Schulleitung";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { LehrerLeitungsfunktion } from "@core/asd/types/lehrer/LehrerLeitungsfunktion";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { LehrerUnterrichtDeleteRequest } from "@core/core/data/lehrer/LehrerUnterrichtDeleteRequest";
import type { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
import { LehrerUnterrichtLehrerRequest } from "@core/core/data/lehrer/LehrerUnterrichtLehrerRequest";
import type { LehrerUnterrichtsdaten } from "@core/core/data/lehrer/LehrerUnterrichtsdaten";
import type { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import type { Abteilung } from "@core/core/data/schule/Abteilung";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { UnterrichtUtils } from "@core/core/utils/unterricht/UnterrichtUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { Comparator } from "@core/java/util/Comparator";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidationResult } from "@ui/validation/ValidationResult";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { faecherStateImpl } from "../kataloge/FaecherStateImpl";
import { jahrgaengeStateImpl } from "../kataloge/JahrgaengeStateImpl";
import { StundentafelnListeState } from "../StundentafelnListeState";
import { api } from "~/router/Api";
import { routeKlassen } from "~/router/apps/klassen/RouteKlassen";
import { routeKurse } from "~/router/apps/kurse/RouteKurse";
import { routeSchuelerLernabschnitte } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnitte";
import { routeSchuelerLernabschnittLeistungen } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen";
import { RouteManager } from "~/router/RouteManager";
import { getKursartenSchulform } from "~/utils/helfer";

import { ValidatorLehrerUnterrichtKlasse } from "./ValidatorLehrerUnterrichtKlasse";
import { ValidatorLehrerUnterrichtKurs } from "./ValidatorLehrerUnterrichtKurs";
import { ValidatorLehrerUnterrichtKursart } from "./ValidatorLehrerUnterrichtKursart";

/** Ein Schüler eines Unterrichts mit seinem Lernabschnitt und ggf. seinen Leistungsdaten zu dem Unterricht */
export interface LehrerUnterrichtSchueler {
	/** Der Schüler */
	schueler: Schueler;
	/** Der Lernabschnitt (Wechselnummer 0) des Schülers im Schuljahresabschnitt oder null, falls keiner vorhanden ist */
	lernabschnitt: SchuelerLernabschnittListeEintrag | null;
	/** Die Leistungsdaten des Schülers zu dem Unterricht oder null, falls keine vorhanden sind */
	leistungsdaten: SchuelerLeistungsdaten | null;
}

/** Eine Zeile des Klassenunterrichts: Klasse, Fach und Kursart als Fachlehrer oder als Zusatzkraft */
export interface LehrerUnterrichtKlasseRow {
	/** Die Klasse */
	klasse: KlassenDaten;
	/** Die ID des Faches */
	idFach: number;
	/** Die Kursart aus den Leistungsdaten, leer, falls keine eingetragen ist */
	kursart: string;
	/** Gibt an, ob die Lehrkraft in diesem Unterricht Zusatzkraft ist */
	istZusatzkraft: boolean;
	/** Die Wochenstunden der Lehrkraft: das Maximum der Wochenstunden bzw. der Wochenstunden der Zusatzkraft */
	wochenstunden: number;
	/** Die Schüler der Klasse mit Leistungsdaten zu diesem Unterricht */
	schuelerMitLeistungsdaten: LehrerUnterrichtSchueler[];
	/** Die Schüler der Klasse mit Leistungsdaten in dem Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart */
	schuelerAndereLehrkraft: LehrerUnterrichtSchueler[];
	/** Die Schüler der Klasse ohne Leistungsdaten in dem Fach */
	schuelerOhneLeistungsdaten: LehrerUnterrichtSchueler[];
	/** Das Ergebnis der Validierung */
	validation: ValidationResult;
}

/** Eine Zeile des Kursunterrichts: Kurs als Kursleitung oder als weitere Lehrkraft (Zusatzkraft) */
export interface LehrerUnterrichtKursRow {
	/** Der Kurs */
	kurs: KursDaten;
	/** Gibt an, ob die Lehrkraft als weitere Lehrkraft (Zusatzkraft) im Kurs eingetragen ist */
	istZusatzkraft: boolean;
	/** Gibt an, ob die Lehrkraft nur in den Leistungsdaten zu dem Kurs, aber nicht im Kurs eingetragen ist */
	istNurInLeistungsdaten: boolean;
	/** Die Wochenstunden der Lehrkraft laut Kurs (0, falls sie nicht im Kurs eingetragen ist) */
	wochenstunden: number;
	/** Die Schüler des Kurses mit Leistungsdaten zu dem Kurs */
	schuelerMitLeistungsdaten: LehrerUnterrichtSchueler[];
	/** Die Schüler mit Leistungsdaten zu dem Kurs, in denen ein anderer Fachlehrer als die Kursleitung eingetragen ist */
	schuelerAbweichenderFachlehrer: LehrerUnterrichtSchueler[];
	/** Die Schüler des Kurses ohne Leistungsdaten zu dem Kurs */
	schuelerOhneLeistungsdaten: LehrerUnterrichtSchueler[];
	/** Das Ergebnis der Validierung */
	validation: ValidationResult;
}

/** Eine Lehrkraft, die beim Ersetzen einer Lehrkraft im Unterricht ausgewählt werden kann */
export interface LehrerUnterrichtReplacement {
	/** Die Lehrkraft */
	lehrer: LehrerListeEintrag;
	/** Gibt an, ob die Lehrkraft das Fach des Unterrichts als Unterrichtsfach hat */
	hasUnterrichtsfach: boolean;
}

/** Eine Leitungsaufgabe der Lehrkraft */
export interface LehrerUnterrichtLeitungsaufgabe {
	/** Die Art der Leitungsaufgabe */
	art: "Klassenleitung" | "Abteilungsleitung" | "Schulleitung";
	/** Die ID der Klasse, der Abteilung bzw. des Schulleitungseintrags */
	id: number;
	/** Die Bezeichnung, z.B. das Kürzel der Klasse */
	bezeichnung: string;
	/** Der angezeigte Text, z.B. „Klassenleitung (05d)“ */
	text: string;
}

/** Die Bilanz der Wochenstunden der Lehrkraft */
export interface LehrerUnterrichtBilanz {
	/** Die Summe der Wochenstunden im Klassenunterricht */
	klassenunterricht: number;
	/** Die Summe der Wochenstunden im Kursunterricht */
	kursunterricht: number;
	/** Die Zwischensumme der Unterrichte */
	zwischensumme: number;
	/** Die Summe der Anrechnungsstunden (werden addiert) */
	anrechnungen: number;
	/** Die Summe der Minderleistungen (werden addiert) */
	minderleistungen: number;
	/** Die Summe der Mehrleistungen (werden abgezogen) */
	mehrleistungen: number;
	/** Die Gesamtsumme */
	gesamtsumme: number;
	/** Das Pflichtstundensoll oder null, falls keines vorhanden ist */
	pflichtstundensoll: number | null;
	/** Die Bilanz (Gesamtsumme abzüglich Pflichtstundensoll) oder null, falls kein Pflichtstundensoll vorhanden ist */
	bilanz: number | null;
}

/** Die aus den Unterrichtsdaten ermittelten Zeilen */
interface LehrerUnterrichtAuswertung {
	klassenunterricht: LehrerUnterrichtKlasseRow[];
	kursunterricht: LehrerUnterrichtKursRow[];
	leitungsaufgaben: LehrerUnterrichtLeitungsaufgabe[];
}

/** Die Angaben eines Schülers, nach denen Listen von Schülern sortiert werden */
type SchuelerName = Pick<Schueler, "id" | "nachname" | "vorname">;

/**
 * Der State für die Unterrichtsdaten des ausgewählten Lehrers im aktuellen Schuljahresabschnitt. Er stellt die beiden
 * Quellen des Unterrichts gegenüber: die Zuordnung der Lehrkraft in den Kursen und die Leistungsdaten der Schüler.
 * Der State wird im Lazy-Modus betrieben, d.h. die Daten werden nur geladen, solange die Ansicht aktiv ist.
 */
export class LehrerUnterrichtsdatenState extends GenericDatenStateImpl<LehrerListeEintrag, LehrerUnterrichtsdaten> {

	/** Der Comparator für Schüler nach Nachname, Vorname und ID, auch für Einträge der Schülerliste */
	private static readonly comparatorSchueler: Comparator<SchuelerName> = UnterrichtUtils.comparatorSchueler;

	/** Die Funktion, welche die ID des aktuellen Schuljahresabschnittes liefert */
	private readonly _idSchuljahresabschnitt: () => number;

	/** Die aus den Unterrichtsdaten ermittelten Zeilen */
	private readonly _auswertung: ComputedRef<LehrerUnterrichtAuswertung>;

	/** Der Auswahl-State der Lehrer, über den die Kürzel der Lehrkräfte bestimmt werden */
	private readonly _lehrerAuswahl: GenericAuswahlHost<LehrerListeEintrag>;

	/**
	 * Erzeugt einen neuen State für die Unterrichtsdaten.
	 *
	 * @param auswahl                  der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 * @param idSchuljahresabschnitt   die Funktion, welche die ID des aktuellen Schuljahresabschnittes liefert
	 */
	public constructor(auswahl: GenericAuswahlHost<LehrerListeEintrag>, idSchuljahresabschnitt: () => number) {
		super(daten => LehrerUnterrichtsdatenState.getIdLehrer(daten), auswahl, true);
		this._idSchuljahresabschnitt = idSchuljahresabschnitt;
		this._lehrerAuswahl = auswahl;
		this._auswertung = computed(() => {
			const daten = this._state.value.daten;
			if (daten === null) {
				return { klassenunterricht: [], kursunterricht: [], leitungsaufgaben: [] };
			}
			const idLehrer = LehrerUnterrichtsdatenState.getIdLehrer(daten);
			return {
				klassenunterricht: LehrerUnterrichtsdatenState.createKlassenunterrichtRows(daten, idLehrer, this.schuljahr, useSchuleState().schulform),
				kursunterricht: LehrerUnterrichtsdatenState.createKursunterrichtRows(daten, idLehrer),
				leitungsaufgaben: LehrerUnterrichtsdatenState.createLeitungsaufgaben(daten, idLehrer),
			};
		});
	}

	/**
	 * Gibt die Zeilen des Klassenunterrichts zurück: erst als Fachlehrer, dann als Zusatzkraft, jeweils nach Jahrgang und im
	 * Jahrgang nach der Sortierung der Fächer.
	 *
	 * @returns die Zeilen
	 */
	public get klassenunterricht(): LehrerUnterrichtKlasseRow[] {
		return this._auswertung.value.klassenunterricht;
	}

	/**
	 * Gibt die Zeilen des Kursunterrichts zurück: erst als Kursleitung (bzw. nur über Leistungsdaten), dann als weitere Lehrkraft,
	 * jeweils nach Jahrgang und im Jahrgang wie in der Kursauswahl.
	 *
	 * @returns die Zeilen
	 */
	public get kursunterricht(): LehrerUnterrichtKursRow[] {
		return this._auswertung.value.kursunterricht;
	}

	/**
	 * Gibt die Leitungsaufgaben der Lehrkraft zurück: erst die Schulleitung, dann die Stellvertretung, die Abteilungsleitungen
	 * und die Klassenleitungen, jeweils nach Sortierung.
	 *
	 * @returns die Leitungsaufgaben
	 */
	public get leitungsaufgaben(): LehrerUnterrichtLeitungsaufgabe[] {
		return this._auswertung.value.leitungsaufgaben;
	}

	/**
	 * Gibt den Jahrgang des Kurses zurück: das Kürzel des Jahrgangs oder „JU“ bei jahrgangsübergreifenden Kursen.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns der Jahrgang
	 */
	public getJahrgangKurs(kurs: KursDaten): string {
		const ids = kurs.idJahrgaenge;
		if (ids.size() > 1) {
			return "JU";
		}
		if (ids.isEmpty()) {
			return "";
		}
		return useJahrgaengeState().jahrgaenge.byId.get(ids.get(0))?.kuerzel ?? "";
	}

	/**
	 * Gibt den Text eines Kurses zur Auswahl zurück. Der Jahrgang wird angehängt, damit sich gleichnamige Kurse
	 * verschiedener Jahrgänge unterscheiden lassen.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns der Text, z. B. „D-GK1 (EF)“
	 */
	public getTextKurs(kurs: KursDaten): string {
		const jahrgang = this.getJahrgangKurs(kurs);
		return (jahrgang === "") ? kurs.kuerzel : `${kurs.kuerzel} (${jahrgang})`;
	}

	/**
	 * Gibt den Jahrgang der Klasse zurück.
	 *
	 * @param row   die Zeile des Klassenunterrichts
	 *
	 * @returns das Kürzel des Jahrgangs
	 */
	public getJahrgangKlasse(row: LehrerUnterrichtKlasseRow): string {
		const idJahrgang = row.klasse.idJahrgang;
		return (idJahrgang === null) ? "" : (useJahrgaengeState().jahrgaenge.byId.get(idJahrgang)?.kuerzel ?? "");
	}

	/**
	 * Gibt das Kürzel des Faches zurück.
	 *
	 * @param idFach   die ID des Faches
	 *
	 * @returns das Kürzel oder ein leerer String, falls das Fach nicht im Katalog enthalten ist
	 */
	public getKuerzelFach(idFach: number): string {
		return useFaecherState().faecher.byId.get(idFach)?.kuerzel ?? "";
	}

	/**
	 * Gibt das Kürzel der Lehrkraft zurück.
	 *
	 * @param idLehrer   die ID der Lehrkraft oder null
	 *
	 * @returns das Kürzel oder ein leerer String, falls die Lehrkraft nicht in der Auswahlliste enthalten ist
	 */
	public getKuerzelLehrer(idLehrer: number | null): string {
		return (idLehrer === null) ? "" : (this._lehrerAuswahl.getEntry(idLehrer)?.kuerzel ?? "");
	}

	/**
	 * Navigiert zu der Klasse.
	 *
	 * @param idKlasse   die ID der Klasse
	 */
	public async gotoKlasse(idKlasse: number): Promise<void> {
		await RouteManager.doRoute(routeKlassen.getRoute({ id: idKlasse }));
	}

	/**
	 * Navigiert zu dem Kurs.
	 *
	 * @param idKurs   die ID des Kurses
	 */
	public async gotoKurs(idKurs: number): Promise<void> {
		await RouteManager.doRoute(routeKurse.getRoute({ id: idKurs }));
	}

	/**
	 * Navigiert zu den Leistungsdaten des Lernabschnitts.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 */
	public async gotoLeistungsdaten(lernabschnitt: SchuelerLernabschnittListeEintrag): Promise<void> {
		await RouteManager.doRoute(routeSchuelerLernabschnittLeistungen.getRoute({
			id: lernabschnitt.schuelerID, abschnitt: lernabschnitt.schuljahresabschnitt, wechselNr: lernabschnitt.wechselNr,
		}));
	}

	/**
	 * Navigiert zu den Lernabschnitten des Schülers, z.B. wenn er im Schuljahresabschnitt keinen Lernabschnitt hat.
	 *
	 * @param idSchueler   die ID des Schülers
	 */
	public async gotoLernabschnitte(idSchueler: number): Promise<void> {
		await RouteManager.doRoute(routeSchuelerLernabschnitte.getRoute({ id: idSchueler }));
	}

	/**
	 * Ermittelt die Bilanz der Wochenstunden: Die Unterrichte ergeben die Zwischensumme, Anrechnungen und Minderleistungen
	 * werden addiert und Mehrleistungen abgezogen. Von dieser Gesamtsumme wird das Pflichtstundensoll abgezogen.
	 *
	 * @param abschnitt   die Personalabschnittsdaten der Lehrkraft im Schuljahresabschnitt oder null
	 *
	 * @returns die Bilanz
	 */
	public getBilanz(abschnitt: LehrerPersonalabschnittsdaten | null): LehrerUnterrichtBilanz {
		const klassenunterricht = LehrerUnterrichtsdatenState.sum(this.klassenunterricht.map(z => z.wochenstunden));
		const kursunterricht = LehrerUnterrichtsdatenState.sum(this.kursunterricht.map(z => z.wochenstunden));
		const zwischensumme = klassenunterricht + kursunterricht;
		const anrechnungen = LehrerUnterrichtsdatenState.sumAnrechnungen(abschnitt?.anrechnungen ?? null);
		const minderleistungen = LehrerUnterrichtsdatenState.sumAnrechnungen(abschnitt?.minderleistung ?? null);
		const mehrleistungen = LehrerUnterrichtsdatenState.sumAnrechnungen(abschnitt?.mehrleistung ?? null);
		const gesamtsumme = zwischensumme + anrechnungen + minderleistungen - mehrleistungen;
		const pflichtstundensoll = abschnitt?.pflichtstundensoll ?? null;
		const bilanz = (pflichtstundensoll === null) ? null : gesamtsumme - pflichtstundensoll;
		return { klassenunterricht, kursunterricht, zwischensumme, anrechnungen, minderleistungen, mehrleistungen, gesamtsumme, pflichtstundensoll, bilanz };
	}

	/**
	 * Lädt die Unterrichtsdaten des Lehrers im aktuellen Schuljahresabschnitt sowie die benötigten Kataloge.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @returns die Unterrichtsdaten
	 */
	public async ladeDaten(id: number): Promise<LehrerUnterrichtsdaten> {
		const [daten] = await Promise.all([
			api.server.getLehrerUnterrichtsdaten(api.schema, id, this._idSchuljahresabschnitt()),
			faecherStateImpl.init(),
			jahrgaengeStateImpl.init(),
		]);
		return daten;
	}

	/**
	 * Gibt an, ob der Benutzer Unterricht für Schüler anlegen darf, d.h. eine der Kompetenzen zum Ändern von Leistungsdaten
	 * besitzt. Bei funktionsbezogener Kompetenz prüft der Server zusätzlich die Zuständigkeit für die Klassen.
	 *
	 * @returns true, wenn der Benutzer Unterricht anlegen darf
	 */
	public get hatKompetenzUnterrichtCreate(): boolean {
		const benutzerState = useBenutzerState();
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
			|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	/**
	 * Gibt an, ob der Benutzer einen neuen Kurs mit Kursunterricht anlegen darf.
	 *
	 * @returns true, wenn der Benutzer Unterricht und Kurse anlegen darf
	 */
	public get hatKompetenzKursCreate(): boolean {
		return this.hatKompetenzUnterrichtCreate && useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	/**
	 * Gibt die sichtbaren Fächer nach ihrer Sortierung zurück, deren Statistik-Fach im Schuljahr an der Schulform zulässig ist.
	 * Nur diese werden für neuen Unterricht angeboten.
	 *
	 * @returns die Fächer
	 */
	public get faecher(): FachDaten[] {
		return [...UnterrichtUtils.getFaecherUnterricht(useFaecherState().faecher.list, this.schuljahr, useSchuleState().schulform)];
	}

	/**
	 * Gibt die sichtbaren, im Schuljahr gültigen Jahrgänge nach ihrer Sortierung zurück.
	 *
	 * @returns die Jahrgänge
	 */
	public get jahrgaenge(): JahrgangsDaten[] {
		const schuljahr = this.schuljahr;
		return [...useJahrgaengeState().jahrgaenge.list]
			.filter(j => j.istSichtbar && ((j.gueltigVon === null) || (j.gueltigVon <= schuljahr)) && ((j.gueltigBis === null) || (j.gueltigBis >= schuljahr)))
			.sort((a, b) => a.sortierung - b.sortierung);
	}

	/**
	 * Gibt an, ob der Jahrgang zur gymnasialen Oberstufe gehört. In der Oberstufe werden die Leistungsdaten in der Regel
	 * über die Laufbahnplanung und die Kursplanung erzeugt.
	 *
	 * @param idJahrgang   die ID des Jahrgangs oder null
	 *
	 * @returns true, wenn der Jahrgang zur gymnasialen Oberstufe gehört
	 */
	public istOberstufe(idJahrgang: number | null): boolean {
		return UnterrichtUtils.isOberstufe(useJahrgaengeState().jahrgaenge.byId.get(idJahrgang ?? -1) ?? null);
	}

	/**
	 * Gibt die Kursarten zurück, die für einen Klassenunterricht in der Klasse zulässig sind: die Kursarten der Schulform
	 * im Schuljahr, in der gymnasialen Oberstufe davon nur die Kursarten der Oberstufe. Bei Schulformen mit gymnasialer
	 * Oberstufe entfallen außerhalb der Oberstufe die Kursarten, die nur dort verwendet werden (z.B. GKM, LK1). An
	 * Berufs- und Weiterbildungskollegs bleiben sie erhalten, da es dort Bildungsgänge mit Abitur ohne die Jahrgänge
	 * der gymnasialen Oberstufe gibt.
	 *
	 * @param klasse   die Klasse
	 *
	 * @returns die zulässigen Kursarten
	 */
	public getKursartenKlassenunterricht(klasse: KlassenDaten): ZulaessigeKursart[] {
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(klasse.idJahrgang ?? -1) ?? null;
		return [...UnterrichtUtils.getKursartenKlassenunterricht(jahrgang, this.schuljahr, useSchuleState().schulform)];
	}

	/**
	 * Gibt die Kursart zurück, die für einen Klassenunterricht vorbelegt wird: Unterricht im Klassenverband (PUK), falls
	 * diese in der Klasse zulässig ist.
	 *
	 * @param klasse   die Klasse
	 *
	 * @returns die Kursart oder null, falls keine vorbelegt wird
	 */
	public getKursartStandard(klasse: KlassenDaten): ZulaessigeKursart | null {
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(klasse.idJahrgang ?? -1) ?? null;
		return UnterrichtUtils.getKursartStandard(jahrgang, this.schuljahr, useSchuleState().schulform);
	}

	/**
	 * Gibt an, ob beim Anlegen eines Klassenunterrichts eine Kursart angegeben werden muss. An Schulformen, an denen der Unterricht im
	 * Klassenverband (PUK) nicht zulässig ist (z.B. an Waldorfschulen), hat er keine Kursart.
	 *
	 * @returns true, wenn die Kursart erforderlich ist
	 */
	public get istKursartErforderlich(): boolean {
		return ZulaessigeKursart.PUK.hatSchulform(this.schuljahr, useSchuleState().schulform);
	}

	/**
	 * Gibt die allgemeinen Kursarten für einen neuen Kurs zurück, soweit sie für die Schulform zulässig sind.
	 *
	 * @returns die Kursarten (Kürzel auf Bezeichnung)
	 */
	public getKursartenKurs(): Map<string, string> {
		return getKursartenSchulform(this.schuljahr, useSchuleState().schulform);
	}

	/**
	 * Filtert die Schüler nach den Jahrgängen, z.B. eines Kurses, und sortiert sie nach Namen.
	 *
	 * @param schueler      die Schüler
	 * @param idsJahrgaenge die IDs der Jahrgänge; ist die Liste leer, so werden alle Schüler zurückgegeben
	 *
	 * @returns die gefilterten und sortierten Schüler
	 */
	public getSchuelerFuerJahrgaenge(schueler: SchuelerListeEintrag[], idsJahrgaenge: number[]): SchuelerListeEintrag[] {
		return schueler.filter(s => (idsJahrgaenge.length === 0) || idsJahrgaenge.includes(s.idJahrgang))
			.sort((a, b) => LehrerUnterrichtsdatenState.comparatorSchueler.compare(a, b));
	}

	/**
	 * Sortiert die IDs von Schülern, z.B. aus der Prüfung beim Anlegen von Unterricht, nach Nachname, Vorname und ID.
	 * IDs, zu denen kein Schüler übergeben wurde, stehen nach ihrer ID sortiert am Ende.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 * @param schueler      die Schüler mit ihren Namen
	 *
	 * @returns die sortierten IDs
	 */
	public sortSchuelerIds(idsSchueler: Iterable<number>, schueler: Iterable<SchuelerName>): number[] {
		const byId = new Map<number, SchuelerName>();
		for (const s of schueler) {
			byId.set(s.id, s);
		}
		// Die IDs werden kopiert, damit z.B. die Listen der Serverantwort nicht umsortiert werden
		return [...idsSchueler].sort((a, b) => {
			const sa = byId.get(a);
			const sb = byId.get(b);
			if ((sa === undefined) || (sb === undefined)) {
				return (sa === undefined) ? ((sb === undefined) ? (a - b) : 1) : -1;
			}
			return LehrerUnterrichtsdatenState.comparatorSchueler.compare(sa, sb);
		});
	}

	/**
	 * Lädt die Klassen des Schuljahresabschnitts mit ihren Schülern, sortiert nach der Sortierung der Klassen. Bei funktionsbezogener
	 * Kompetenz sind das nur die Klassen, für die der Benutzer zuständig ist.
	 *
	 * @returns die Klassen
	 */
	public async loadKlassen(): Promise<KlassenDaten[]> {
		const klassen = await api.server.getListKlassenDatenBySchuljahresabschnitt(api.schema, this._idSchuljahresabschnitt());
		return [...klassen].filter(k => StundentafelnListeState.hatKompetenzKlasse(k.id)).sort((a, b) => a.sortierung - b.sortierung);
	}

	/**
	 * Lädt die Kurse des Schuljahresabschnitts, sortiert wie der Kursunterricht nach Jahrgang und Kurssortierung.
	 *
	 * @returns die Kurse
	 */
	public async loadKurse(): Promise<KursDaten[]> {
		const kurse = await api.server.getKurseFuerAbschnitt(api.schema, this._idSchuljahresabschnitt());
		const comparator = UnterrichtUtils.createComparatorKurse(useJahrgaengeState().jahrgaenge.list);
		return [...kurse].sort((a, b) => comparator.compare(a, b));
	}

	/**
	 * Lädt die Schüler des Schuljahresabschnitts. Bei funktionsbezogener Kompetenz sind das nur die Schüler der Klassen, für die der
	 * Benutzer zuständig ist, da der Server eine Anfrage mit anderen Schülern ablehnt.
	 *
	 * @returns die Schüler
	 */
	public async loadSchueler(): Promise<SchuelerListeEintrag[]> {
		const schueler = await api.server.getSchuelerFuerAbschnitt(api.schema, this._idSchuljahresabschnitt());
		return [...schueler].filter(s => StundentafelnListeState.hatKompetenzKlasse(s.idKlasse));
	}

	/**
	 * Erstellt die Anfrage zum Anlegen eines Unterrichts der Lehrkraft.
	 *
	 * @param idsSchueler     die IDs der Schüler
	 * @param idFach          die ID des Faches (bei Kursunterricht bestimmt der Kurs das Fach)
	 * @param kursart         die Kursart oder null, falls sie aus dem Kurs bestimmt wird
	 * @param wochenstunden   die Wochenstunden
	 * @param idKurs          die ID des Kurses oder null bei Klassenunterricht
	 *
	 * @returns die Anfrage
	 */
	public createUnterricht(idsSchueler: number[], idFach: number, kursart: string | null, wochenstunden: number, idKurs: number | null): LehrerUnterrichtCreateRequest {
		const daten = new LehrerUnterrichtCreateRequest();
		daten.idLehrer = this.getIdLehrerOrException();
		daten.idFach = idFach;
		daten.kursart = kursart;
		daten.wochenstunden = wochenstunden;
		daten.idKurs = idKurs;
		idsSchueler.forEach(id => daten.idsSchueler.add(id));
		return daten;
	}

	/**
	 * Erstellt die Anfrage zum Prüfen von Kursunterricht für einen noch nicht angelegten Kurs. Fach und allgemeine
	 * Kursart des geplanten Kurses bestimmen dabei, für welche Schüler der Unterricht angelegt werden könnte.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 * @param idFach        die ID des Faches des Kurses
	 * @param kursartAllg   die allgemeine Kursart des Kurses oder null
	 *
	 * @returns die Anfrage
	 */
	public createPruefungNeuerKurs(idsSchueler: number[], idFach: number, kursartAllg: string | null): LehrerUnterrichtCreateRequest {
		const daten = this.createUnterricht(idsSchueler, idFach, kursartAllg, 0, null);
		daten.istKursunterricht = true;
		return daten;
	}

	/**
	 * Gibt die Bezeichnung des Status zurück, wenn dieser weder aktiv noch extern ist.
	 *
	 * @param idStatus   die ID des Status
	 *
	 * @returns die Bezeichnung des Status oder null, wenn kein Hinweis nötig ist
	 */
	public getHinweisStatus(idStatus: number): string | null {
		return UnterrichtUtils.getHinweisStatus(idStatus, this.schuljahr);
	}

	/**
	 * Gibt die Schüler zurück, die beim Anlegen von Klassenunterricht vorausgewählt werden: die aktiven und externen Schüler, für die
	 * der Unterricht anzulegen ist und die das Fach noch nicht belegt haben. Die übrigen Schüler können zusätzlich ausgewählt werden.
	 *
	 * @param ergebnis   das Ergebnis der Prüfung
	 * @param schueler   die Schüler der Klasse
	 *
	 * @returns die IDs der vorausgewählten Schüler
	 */
	public getVorauswahlKlassenunterricht(ergebnis: LehrerUnterrichtCreateResponse, schueler: Iterable<Schueler>): number[] {
		const hinweis = new Set(ergebnis.idsSchuelerFachBelegtHinweis);
		const mitUnterricht = new Set([...schueler].filter(s => UnterrichtUtils.needsUnterricht(s.status)).map(s => s.id));
		return [...ergebnis.idsSchuelerAnzulegen].filter(id => !hinweis.has(id) && mitUnterricht.has(id));
	}

	/**
	 * Prüft, für welche Schüler der Unterricht angelegt würde, ohne etwas anzulegen.
	 *
	 * @param daten   die Anfrage
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public async checkUnterricht(daten: LehrerUnterrichtCreateRequest): Promise<LehrerUnterrichtCreateResponse> {
		return await api.server.checkLehrerUnterricht(daten, api.schema, this._idSchuljahresabschnitt());
	}

	/**
	 * Legt den Unterricht an und lädt anschließend die Unterrichtsdaten neu.
	 *
	 * @param daten   die Anfrage
	 *
	 * @returns das Ergebnis
	 */
	public async addUnterricht(daten: LehrerUnterrichtCreateRequest): Promise<LehrerUnterrichtCreateResponse> {
		const result = await api.server.addLehrerUnterricht(daten, api.schema, this._idSchuljahresabschnitt());
		await this.reload();
		return result;
	}

	/**
	 * Lädt die Unterrichtsdaten der Lehrkraft neu, z.B. nachdem ein Kurs für sie angelegt wurde. Die Kataloge ändern sich dabei nicht und
	 * werden daher nicht erneut geladen. Wurde der Reiter inzwischen verlassen oder die Lehrkraft oder der Schuljahresabschnitt gewechselt,
	 * so bleiben die Daten unverändert.
	 */
	public async reload(): Promise<void> {
		const id = this.id;
		if (id === null) {
			return;
		}
		const daten = await api.server.getLehrerUnterrichtsdaten(api.schema, id, this._idSchuljahresabschnitt());
		if ((this.id === id) && (this.daten?.idSchuljahresabschnitt === daten.idSchuljahresabschnitt)) {
			this.setDaten(daten);
		}
	}

	/**
	 * Gibt an, ob der Benutzer die Lehrkraft in dem Unterricht austragen oder ersetzen darf. Ändert sich dabei der Kurs, weil die
	 * Lehrkraft Kursleitung oder weitere Lehrkraft ist, ist zusätzlich die Kompetenz zum Ändern der Unterrichtsverteilung nötig.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns true, wenn der Benutzer die Lehrkraft austragen oder ersetzen darf
	 */
	public hatKompetenzLehrerPatch(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow): boolean {
		return LehrerUnterrichtsdatenState.changesKurs(row) ? this.hatKompetenzKursCreate : this.hatKompetenzUnterrichtCreate;
	}

	/**
	 * Erstellt die Anfrage zum Austragen oder Ersetzen der Lehrkraft in einem Klassenunterricht.
	 *
	 * @param row           die Zeile des Klassenunterrichts
	 * @param idLehrerNeu   die ID der neuen Lehrkraft oder null zum Austragen
	 *
	 * @returns die Anfrage
	 */
	public createLehrerPatchKlasse(row: LehrerUnterrichtKlasseRow, idLehrerNeu: number | null): LehrerUnterrichtLehrerRequest {
		const daten = this.createLehrerPatch(idLehrerNeu, row.istZusatzkraft);
		daten.idKlasse = row.klasse.id;
		daten.idFach = row.idFach;
		daten.kursart = row.kursart;
		return daten;
	}

	/**
	 * Erstellt die Anfrage zum Austragen oder Ersetzen der Lehrkraft in einem Kursunterricht. Als Zusatzkraft gilt dabei die
	 * Lehrkraft, wenn sie weitere Lehrkraft des Kurses ist.
	 *
	 * @param row           die Zeile des Kursunterrichts
	 * @param idLehrerNeu   die ID der neuen Lehrkraft oder null zum Austragen
	 *
	 * @returns die Anfrage
	 */
	public createLehrerPatchKurs(row: LehrerUnterrichtKursRow, idLehrerNeu: number | null): LehrerUnterrichtLehrerRequest {
		const daten = this.createLehrerPatch(idLehrerNeu, row.istZusatzkraft);
		daten.idKurs = row.kurs.id;
		return daten;
	}

	/**
	 * Gibt die IDs der Lehrkräfte zurück, die nicht als neue Lehrkraft gewählt werden können: die Lehrkraft selbst und, wenn sich
	 * der Kurs ändert, die Kursleitung und die weiteren Lehrkräfte des Kurses.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns die IDs der Lehrkräfte
	 */
	public getLehrerExcluded(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow): number[] {
		const ids = new Set<number>([this.getIdLehrerOrException()]);
		if (("kurs" in row) && LehrerUnterrichtsdatenState.changesKurs(row)) {
			if (row.kurs.idLehrer !== null) {
				ids.add(row.kurs.idLehrer);
			}
			for (const kl of row.kurs.weitereLehrer) {
				ids.add(kl.idLehrer);
			}
		}
		return [...ids];
	}

	/**
	 * Lädt die sichtbaren Lehrkräfte, die eine Lehrkraft im Unterricht ersetzen können. Lehrkräfte mit dem Fach als Unterrichtsfach
	 * stehen vorne, ansonsten wird nach der Sortierung der Lehrkräfte sortiert.
	 *
	 * @param idFach           die ID des Fachs des Unterrichts
	 * @param ausgeschlossen   die IDs der Lehrkräfte, die nicht gewählt werden können
	 *
	 * @returns die Lehrkräfte
	 */
	public async loadLehrerReplacements(idFach: number, ausgeschlossen: number[]): Promise<LehrerUnterrichtReplacement[]> {
		const ohne = new Set(ausgeschlossen);
		const lehrer = [...await api.server.getLehrer(api.schema)].filter(l => l.istSichtbar && !ohne.has(l.id));
		const ids = new ArrayList<number>();
		lehrer.forEach(l => ids.add(l.id));
		const faecher = ids.isEmpty() ? [] : [...await api.server.getLehrerUnterrichtsfaecherMultiple(ids, api.schema)];
		const mitFach = new Set(faecher.filter(f => f.idFach === idFach).map(f => f.idLehrer));
		return lehrer.map(l => ({ lehrer: l, hasUnterrichtsfach: mitFach.has(l.id) })).sort((a, b) => LehrerUnterrichtsdatenState.compareReplacements(a, b));
	}

	/**
	 * Vergleicht zwei Lehrkräfte für das Ersetzen: Lehrkräfte mit dem Unterrichtsfach zuerst, dann nach Sortierung und Kürzel.
	 *
	 * @param a   die erste Lehrkraft
	 * @param b   die zweite Lehrkraft
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareReplacements(a: LehrerUnterrichtReplacement, b: LehrerUnterrichtReplacement): number {
		if (a.hasUnterrichtsfach !== b.hasUnterrichtsfach) {
			return a.hasUnterrichtsfach ? -1 : 1;
		}
		if (a.lehrer.sortierung !== b.lehrer.sortierung) {
			return a.lehrer.sortierung - b.lehrer.sortierung;
		}
		return a.lehrer.kuerzel.localeCompare(b.lehrer.kuerzel, "de-DE");
	}

	/**
	 * Trägt die Lehrkraft im Unterricht aus oder ersetzt sie und lädt anschließend die Unterrichtsdaten neu.
	 *
	 * @param daten   die Anfrage
	 */
	public async patchLehrer(daten: LehrerUnterrichtLehrerRequest): Promise<void> {
		await api.server.patchLehrerUnterrichtLehrer(daten, api.schema, this._idSchuljahresabschnitt());
		await this.reload();
	}

	/**
	 * Gibt an, ob der Unterricht komplett entfernt werden kann. Das ist nur bei Klassenunterricht als Fachlehrer und bei
	 * Kursunterricht als Kursleitung möglich.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns true, wenn der Unterricht entfernt werden kann
	 */
	public canDeleteUnterricht(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow): boolean {
		return !row.istZusatzkraft && !(("kurs" in row) && row.istNurInLeistungsdaten);
	}

	/**
	 * Erstellt die Anfrage zum kompletten Entfernen des Unterrichts der Lehrkraft.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns die Anfrage
	 */
	public createUnterrichtDelete(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow): LehrerUnterrichtDeleteRequest {
		const daten = new LehrerUnterrichtDeleteRequest();
		daten.idLehrer = this.getIdLehrerOrException();
		if ("kurs" in row) {
			daten.idKurs = row.kurs.id;
		} else {
			daten.idKlasse = row.klasse.id;
			daten.idFach = row.idFach;
			daten.kursart = row.kursart;
		}
		return daten;
	}

	/**
	 * Prüft, welche Leistungsdaten beim Entfernen des Unterrichts entfernt würden und welche Schüler bereits Noten haben,
	 * ohne etwas zu entfernen.
	 *
	 * @param daten   die Anfrage
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public async checkDeleteUnterricht(daten: LehrerUnterrichtDeleteRequest): Promise<LehrerUnterrichtDeleteResponse> {
		return await api.server.checkDeleteLehrerUnterricht(daten, api.schema, this._idSchuljahresabschnitt());
	}

	/**
	 * Entfernt den Unterricht und lädt anschließend die Unterrichtsdaten neu.
	 *
	 * @param daten   die Anfrage
	 *
	 * @returns das Ergebnis
	 */
	public async deleteUnterricht(daten: LehrerUnterrichtDeleteRequest): Promise<LehrerUnterrichtDeleteResponse> {
		const result = await api.server.deleteLehrerUnterricht(daten, api.schema, this._idSchuljahresabschnitt());
		await this.reload();
		return result;
	}

	/**
	 * Gibt die Namen der Schüler zu den IDs zurück, ermittelt aus den Schülern der Zeile, nach Namen sortiert. Unbekannte Schüler
	 * werden mit ihrer ID angegeben.
	 *
	 * @param row           die Zeile des Klassen- oder Kursunterrichts
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns die Namen der Schüler
	 */
	public getSchuelerNames(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow, idsSchueler: number[]): string[] {
		const alle = [...row.schuelerMitLeistungsdaten, ...row.schuelerOhneLeistungsdaten,
			...(("kurs" in row) ? row.schuelerAbweichenderFachlehrer : row.schuelerAndereLehrkraft)];
		const namen = new Map(alle.map(s => [s.schueler.id, `${s.schueler.nachname}, ${s.schueler.vorname}`]));
		return idsSchueler.map(id => namen.get(id) ?? `#${id}`).sort((a, b) => a.localeCompare(b, "de-DE"));
	}

	/**
	 * Erstellt eine Anfrage zum Austragen oder Ersetzen der Lehrkraft der Daten.
	 *
	 * @param idLehrerNeu      die ID der neuen Lehrkraft oder null zum Austragen
	 * @param istZusatzkraft   gibt an, ob die Lehrkraft Zusatzkraft bzw. weitere Lehrkraft ist
	 *
	 * @returns die Anfrage
	 */
	private createLehrerPatch(idLehrerNeu: number | null, istZusatzkraft: boolean): LehrerUnterrichtLehrerRequest {
		const daten = new LehrerUnterrichtLehrerRequest();
		daten.idLehrer = this.getIdLehrerOrException();
		daten.idLehrerNeu = idLehrerNeu;
		daten.istZusatzkraft = istZusatzkraft;
		return daten;
	}

	/**
	 * Gibt an, ob sich beim Austragen oder Ersetzen der Kurs ändert, d.h. die Lehrkraft ist Kursleitung oder weitere Lehrkraft
	 * und nicht nur in den Leistungsdaten eingetragen.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns true, wenn sich der Kurs ändert
	 */
	private static changesKurs(row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow): boolean {
		return ("kurs" in row) && !row.istNurInLeistungsdaten;
	}

	/**
	 * Legt einen neuen, sichtbaren Kurs im Schuljahresabschnitt mit der Lehrkraft als Kursleitung an. Die Wochenstunden
	 * der Lehrkraft entsprechen den Wochenstunden des Kurses.
	 *
	 * @param kurs   die Daten des Kurses
	 *
	 * @returns der angelegte Kurs
	 */
	public async addKurs(kurs: Partial<KursDaten>): Promise<KursDaten> {
		return await api.server.addKurs({
			...kurs,
			idSchuljahresabschnitt: this._idSchuljahresabschnitt(),
			idLehrer: this.getIdLehrerOrException(),
			wochenstundenLehrer: kurs.wochenstunden ?? 0,
			istSichtbar: true,
		}, api.schema);
	}

	/**
	 * Gibt das Schuljahr des Schuljahresabschnitts zurück.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return useAbschnittState().get(this._idSchuljahresabschnitt()).schuljahr;
	}

	/**
	 * Gibt die ID der Lehrkraft der geladenen Daten zurück.
	 *
	 * @returns die ID der Lehrkraft
	 *
	 * @throws DeveloperNotificationException   wenn keine Daten geladen sind
	 */
	private getIdLehrerOrException(): number {
		return LehrerUnterrichtsdatenState.getIdLehrer(this.datenOrException());
	}

	protected override hasPermission(): boolean {
		const benutzerState = useBenutzerState();
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN)
			&& benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
	}

	protected doPatch(): Promise<boolean> {
		throw new DeveloperNotificationException("Die Unterrichtsdaten können nicht direkt angepasst werden.");
	}

	/**
	 * Gibt die ID der Lehrkraft zu den Unterrichtsdaten zurück.
	 *
	 * @param daten   die Unterrichtsdaten
	 *
	 * @returns die ID der Lehrkraft
	 *
	 * @throws DeveloperNotificationException   wenn die Unterrichtsdaten nicht genau zu einer Lehrkraft gehören
	 */
	private static getIdLehrer(daten: LehrerUnterrichtsdaten): number {
		if (daten.idsLehrer.size() !== 1) {
			throw new DeveloperNotificationException("Die Unterrichtsdaten müssen zu genau einer Lehrkraft gehören.");
		}
		return daten.idsLehrer.get(0);
	}

	/**
	 * Ermittelt die Zeilen des Klassenunterrichts aus den Leistungsdaten ohne Kurs: eine Zeile je Klasse, Fach und
	 * Kursart als Fachlehrer und eine als Zusatzkraft.
	 *
	 * @param daten       die Unterrichtsdaten
	 * @param idLehrer    die ID der Lehrkraft
	 * @param schuljahr   das Schuljahr, für das die Zulässigkeit der Kursarten geprüft wird
	 * @param schulform   die Schulform, für welche die Zulässigkeit der Kursarten geprüft wird
	 *
	 * @returns die Zeilen, erst als Fachlehrer, dann als Zusatzkraft
	 */
	private static createKlassenunterrichtRows(daten: LehrerUnterrichtsdaten, idLehrer: number, schuljahr: number,
		schulform: Schulform): LehrerUnterrichtKlasseRow[] {
		const lernabschnitte = LehrerUnterrichtsdatenState.mapLernabschnitte(daten);
		const klassen = new Map<number, KlassenDaten>();
		for (const klasse of daten.klassen) {
			klassen.set(klasse.id, klasse);
		}
		// Bestimme die Gruppen aus Klasse, Fach, Kursart und Rolle der Lehrkraft mit den Leistungsdaten der Lehrkraft
		const gruppen = new Map<string, { klasse: KlassenDaten, idFach: number, kursart: string, istZusatzkraft: boolean, leistungen: SchuelerLeistungsdaten[] }>();
		for (const ld of daten.leistungsdaten) {
			const klasse = LehrerUnterrichtsdatenState.getKlasseOhneKurs(ld, lernabschnitte, klassen);
			if (klasse === null) {
				continue;
			}
			for (const istZusatzkraft of [false, true]) {
				if ((istZusatzkraft ? ld.zusatzkraftID : ld.lehrerID) !== idLehrer) {
					continue;
				}
				const kursart = ld.kursart ?? "";
				const key = [istZusatzkraft ? 1 : 0, klasse.id, ld.fachID, kursart].join("|");
				let gruppe = gruppen.get(key);
				if (gruppe === undefined) {
					gruppe = { klasse, idFach: ld.fachID, kursart, istZusatzkraft, leistungen: [] };
					gruppen.set(key, gruppe);
				}
				gruppe.leistungen.push(ld);
			}
		}
		const rows: LehrerUnterrichtKlasseRow[] = [];
		for (const gruppe of gruppen.values()) {
			const idsLeistungen = new Set(gruppe.leistungen.map(ld => ld.id));
			const schuelerMitLeistungsdaten: LehrerUnterrichtSchueler[] = [];
			const schuelerAndereLehrkraft: LehrerUnterrichtSchueler[] = [];
			const schuelerOhneLeistungsdaten: LehrerUnterrichtSchueler[] = [];
			for (const schueler of [...gruppe.klasse.schueler].sort((a, b) => UnterrichtUtils.comparatorSchueler.compare(a, b))) {
				const lernabschnitt = LehrerUnterrichtsdatenState.getLernabschnittBySchueler(daten, schueler.id);
				const leistungenFach = (lernabschnitt === null) ? [] : daten.leistungsdaten.toArray()
					.map(ld => ld as SchuelerLeistungsdaten)
					.filter(ld => (ld.lernabschnittID === lernabschnitt.id) && (ld.kursID === null) && (ld.fachID === gruppe.idFach));
				const eigene = leistungenFach.find(ld => idsLeistungen.has(ld.id)) ?? null;
				if (eigene !== null) {
					schuelerMitLeistungsdaten.push({ schueler, lernabschnitt, leistungsdaten: eigene });
				} else if (leistungenFach.length > 0) {
					schuelerAndereLehrkraft.push({ schueler, lernabschnitt, leistungsdaten: leistungenFach[0] });
				} else {
					schuelerOhneLeistungsdaten.push({ schueler, lernabschnitt, leistungsdaten: null });
				}
			}
			const wochenstunden = Math.max(0, ...gruppe.leistungen.map(ld => gruppe.istZusatzkraft ? ld.zusatzkraftWochenstunden : ld.wochenstunden));
			const fehler = new ValidatorLehrerUnterrichtKlasse(() => schuelerOhneLeistungsdaten.length, () => schuelerAndereLehrkraft.length).getFehler();
			fehler.addAll(new ValidatorLehrerUnterrichtKursart(() => gruppe.kursart, schuljahr, schulform).getFehler());
			rows.push({
				klasse: gruppe.klasse, idFach: gruppe.idFach, kursart: gruppe.kursart, istZusatzkraft: gruppe.istZusatzkraft, wochenstunden,
				schuelerMitLeistungsdaten, schuelerAndereLehrkraft, schuelerOhneLeistungsdaten, validation: new ValidationResult(fehler),
			});
		}
		// Sortiert wird je Rolle nach Jahrgang, im Jahrgang nach Fach und dann nach Klasse, Klassen ohne Jahrgang stehen am Ende
		return rows.sort((a, b) => LehrerUnterrichtsdatenState.compareKlassenunterricht(a, b));
	}

	/**
	 * Vergleicht zwei Zeilen des Klassenunterrichts nach Rolle, Jahrgang, Fach, Klasse und Kursart.
	 *
	 * @param a   die erste Zeile
	 * @param b   die zweite Zeile
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareKlassenunterricht(a: LehrerUnterrichtKlasseRow, b: LehrerUnterrichtKlasseRow): number {
		if (a.istZusatzkraft !== b.istZusatzkraft) {
			return a.istZusatzkraft ? 1 : -1;
		}
		let cmp = LehrerUnterrichtsdatenState.getSortierungJahrgang(a.klasse.idJahrgang) - LehrerUnterrichtsdatenState.getSortierungJahrgang(b.klasse.idJahrgang);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = LehrerUnterrichtsdatenState.getSortierungFach(a.idFach) - LehrerUnterrichtsdatenState.getSortierungFach(b.idFach);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = LehrerUnterrichtsdatenState.compareSortierung(a.klasse, b.klasse);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = a.idFach - b.idFach;
		return (cmp === 0) ? a.kursart.localeCompare(b.kursart, "de-DE") : cmp;
	}

	/**
	 * Vergleicht zwei Einträge, z.B. Klassen oder Abteilungen, nach Sortierung und ID.
	 *
	 * @param a   der erste Eintrag
	 * @param b   der zweite Eintrag
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareSortierung(a: { id: number, sortierung: number }, b: { id: number, sortierung: number }): number {
		const cmp = a.sortierung - b.sortierung;
		return (cmp === 0) ? (a.id - b.id) : cmp;
	}

	/**
	 * Ermittelt die Zeilen des Kursunterrichts aus der Zuordnung der Lehrkraft in den Kursen. Kurse, in denen die
	 * Lehrkraft nur in den Leistungsdaten eingetragen ist, werden ohne Wochenstunden bei der Kursleitung aufgeführt.
	 *
	 * @param daten      die Unterrichtsdaten
	 * @param idLehrer   die ID der Lehrkraft
	 *
	 * @returns die Zeilen, erst als Kursleitung, dann als weitere Lehrkraft
	 */
	private static createKursunterrichtRows(daten: LehrerUnterrichtsdaten, idLehrer: number): LehrerUnterrichtKursRow[] {
		const rows: LehrerUnterrichtKursRow[] = [];
		for (const kurs of daten.kurse) {
			const leistungen = daten.leistungsdaten.toArray().map(ld => ld as SchuelerLeistungsdaten).filter(ld => ld.kursID === kurs.id);
			const weitere = LehrerUnterrichtsdatenState.getWeitereLehrkraft(kurs, idLehrer);
			const istKursleitung = kurs.idLehrer === idLehrer;
			const istNurInLeistungsdaten = !istKursleitung && (weitere === null) && leistungen.some(ld => ld.lehrerID === idLehrer);
			if (!istKursleitung && (weitere === null) && !istNurInLeistungsdaten) {
				continue;
			}
			const schuelerMitLeistungsdaten: LehrerUnterrichtSchueler[] = [];
			const schuelerOhneLeistungsdaten: LehrerUnterrichtSchueler[] = [];
			for (const schueler of [...kurs.schueler].sort((a, b) => UnterrichtUtils.comparatorSchueler.compare(a, b))) {
				const lernabschnitt = LehrerUnterrichtsdatenState.getLernabschnittBySchueler(daten, schueler.id);
				const ld = (lernabschnitt === null) ? undefined : leistungen.find(l => l.lernabschnittID === lernabschnitt.id);
				if (ld === undefined) {
					schuelerOhneLeistungsdaten.push({ schueler, lernabschnitt, leistungsdaten: null });
				} else {
					schuelerMitLeistungsdaten.push({ schueler, lernabschnitt, leistungsdaten: ld });
				}
			}
			const schuelerAbweichenderFachlehrer = schuelerMitLeistungsdaten.filter(s => s.leistungsdaten?.lehrerID !== kurs.idLehrer);
			const istZusatzkraft = !istKursleitung && (weitere !== null);
			const wochenstunden = istKursleitung ? kurs.wochenstundenLehrer : ((weitere !== null) ? weitere.wochenstundenLehrer : 0);
			const validator = new ValidatorLehrerUnterrichtKurs(() => istNurInLeistungsdaten, () => schuelerAbweichenderFachlehrer.length,
				() => schuelerOhneLeistungsdaten.length);
			rows.push({
				kurs, istZusatzkraft, istNurInLeistungsdaten, wochenstunden, schuelerMitLeistungsdaten, schuelerAbweichenderFachlehrer,
				schuelerOhneLeistungsdaten, validation: new ValidationResult(validator.getFehler()),
			});
		}
		// Sortiert wird je Rolle wie in der Kursauswahl
		const comparatorKurse = UnterrichtUtils.createComparatorKurse(useJahrgaengeState().jahrgaenge.list);
		return rows.sort((a, b) => {
			if (a.istZusatzkraft !== b.istZusatzkraft) {
				return a.istZusatzkraft ? 1 : -1;
			}
			return comparatorKurse.compare(a.kurs, b.kurs);
		});
	}

	/**
	 * Gibt den Eintrag der Lehrkraft als weitere Lehrkraft des Kurses zurück.
	 *
	 * @param kurs       der Kurs
	 * @param idLehrer   die ID der Lehrkraft
	 *
	 * @returns der Eintrag oder null, falls die Lehrkraft nicht als weitere Lehrkraft im Kurs eingetragen ist
	 */
	private static getWeitereLehrkraft(kurs: KursDaten, idLehrer: number): KursLehrer | null {
		for (const kursLehrer of kurs.weitereLehrer) {
			if (kursLehrer.idLehrer === idLehrer) {
				return kursLehrer;
			}
		}
		return null;
	}

	/**
	 * Ermittelt die Leitungsaufgaben der Lehrkraft: erst die Schulleitung, dann die Stellvertretung, die Abteilungsleitungen
	 * und die Klassenleitungen, jeweils nach Sortierung.
	 *
	 * @param daten      die Unterrichtsdaten
	 * @param idLehrer   die ID der Lehrkraft
	 *
	 * @returns die Leitungsaufgaben
	 */
	private static createLeitungsaufgaben(daten: LehrerUnterrichtsdaten, idLehrer: number): LehrerUnterrichtLeitungsaufgabe[] {
		const result: LehrerUnterrichtLeitungsaufgabe[] = [];
		const schulleitung = daten.schulleitung.toArray().map(sl => sl as Schulleitung).filter(sl => sl.idLehrer === idLehrer);
		for (const sl of schulleitung.sort((a, b) => LehrerUnterrichtsdatenState.compareSchulleitung(a, b))) {
			result.push({ art: "Schulleitung", id: sl.id, bezeichnung: sl.bezeichnung, text: LehrerUnterrichtsdatenState.getTextSchulleitung(sl) });
		}
		const abteilungen = daten.abteilungen.toArray().map(a => a as Abteilung).filter(a => a.idAbteilungsleiter === idLehrer);
		for (const abteilung of abteilungen.sort((a, b) => LehrerUnterrichtsdatenState.compareSortierung(a, b))) {
			result.push({ art: "Abteilungsleitung", id: abteilung.id, bezeichnung: abteilung.bezeichnung, text: `Abteilungsleitung (${abteilung.bezeichnung})` });
		}
		const klassen = daten.klassen.toArray().map(k => k as KlassenDaten).filter(k => k.klassenLeitungen.contains(idLehrer));
		for (const klasse of klassen.sort((a, b) => LehrerUnterrichtsdatenState.compareSortierung(a, b))) {
			const kuerzel = klasse.kuerzel ?? "";
			result.push({ art: "Klassenleitung", id: klasse.id, bezeichnung: kuerzel, text: `Klassenleitung (${kuerzel})` });
		}
		return result;
	}

	/**
	 * Vergleicht zwei Einträge der Schulleitung nach Funktion und ID.
	 *
	 * @param a   der erste Eintrag
	 * @param b   der zweite Eintrag
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareSchulleitung(a: Schulleitung, b: Schulleitung): number {
		const cmp = LehrerUnterrichtsdatenState.getSortierungLeitungsfunktion(a) - LehrerUnterrichtsdatenState.getSortierungLeitungsfunktion(b);
		return (cmp === 0) ? (a.id - b.id) : cmp;
	}

	/**
	 * Gibt die Position der Schulleitungsfunktion in der Sortierung zurück: erst die Schulleitung, dann die Stellvertretung,
	 * danach unbekannte Funktionen.
	 *
	 * @param schulleitung   der Eintrag der Schulleitung
	 *
	 * @returns die Position
	 */
	private static getSortierungLeitungsfunktion(schulleitung: Schulleitung): number {
		const funktion = LehrerLeitungsfunktion.data().getWertByIDOrNull(schulleitung.idLeitungsfunktion);
		if (funktion === LehrerLeitungsfunktion.SL) {
			return 0;
		}
		return (funktion === LehrerLeitungsfunktion.SL_STV) ? 1 : 2;
	}

	/**
	 * Gibt den Text der Schulleitungsfunktion zurück. Bei unbekannten Funktionen wird die eingetragene Bezeichnung verwendet.
	 *
	 * @param schulleitung   der Eintrag der Schulleitung
	 *
	 * @returns der Text
	 */
	private static getTextSchulleitung(schulleitung: Schulleitung): string {
		const funktion = LehrerLeitungsfunktion.data().getWertByIDOrNull(schulleitung.idLeitungsfunktion);
		if (funktion === LehrerLeitungsfunktion.SL) {
			return "Schulleitung";
		}
		return (funktion === LehrerLeitungsfunktion.SL_STV) ? "Stellvertretende Schulleitung" : schulleitung.bezeichnung;
	}

	/**
	 * Gibt die Sortierung des Jahrgangs zurück. Unbekannte Jahrgänge und Einträge ohne Jahrgang werden ans Ende sortiert.
	 *
	 * @param idJahrgang   die ID des Jahrgangs oder null
	 *
	 * @returns die Sortierung
	 */
	private static getSortierungJahrgang(idJahrgang: number | null): number {
		return (idJahrgang === null) ? Number.MAX_SAFE_INTEGER : (useJahrgaengeState().jahrgaenge.byId.get(idJahrgang)?.sortierung ?? Number.MAX_SAFE_INTEGER);
	}

	/**
	 * Gibt die Sortierung des Faches zurück. Unbekannte Fächer werden ans Ende sortiert.
	 *
	 * @param idFach   die ID des Faches
	 *
	 * @returns die Sortierung
	 */
	private static getSortierungFach(idFach: number): number {
		return useFaecherState().faecher.byId.get(idFach)?.sortierung ?? Number.MAX_SAFE_INTEGER;
	}

	/**
	 * Gibt die Klasse zu Leistungsdaten ohne Kurs zurück.
	 *
	 * @param ld               die Leistungsdaten
	 * @param lernabschnitte   die Lernabschnitte zu ihrer ID
	 * @param klassen          die Klassen zu ihrer ID
	 *
	 * @returns die Klasse oder null, falls die Leistungsdaten zu einem Kurs gehören oder keine Klasse vorhanden ist
	 */
	private static getKlasseOhneKurs(ld: SchuelerLeistungsdaten, lernabschnitte: Map<number, SchuelerLernabschnittListeEintrag>,
		klassen: Map<number, KlassenDaten>): KlassenDaten | null {
		if (ld.kursID !== null) {
			return null;
		}
		const idKlasse = lernabschnitte.get(ld.lernabschnittID)?.klassenID ?? null;
		return (idKlasse === null) ? null : (klassen.get(idKlasse) ?? null);
	}

	/**
	 * Gibt die Lernabschnitte zu ihrer ID zurück.
	 *
	 * @param daten   die Unterrichtsdaten
	 *
	 * @returns die Map der Lernabschnitte
	 */
	private static mapLernabschnitte(daten: LehrerUnterrichtsdaten): Map<number, SchuelerLernabschnittListeEintrag> {
		const result = new Map<number, SchuelerLernabschnittListeEintrag>();
		for (const lernabschnitt of daten.lernabschnitte) {
			result.set(lernabschnitt.id, lernabschnitt);
		}
		return result;
	}

	/**
	 * Gibt den Lernabschnitt des Schülers zurück.
	 *
	 * @param daten       die Unterrichtsdaten
	 * @param idSchueler  die ID des Schülers
	 *
	 * @returns der Lernabschnitt oder null, falls keiner vorhanden ist
	 */
	private static getLernabschnittBySchueler(daten: LehrerUnterrichtsdaten, idSchueler: number): SchuelerLernabschnittListeEintrag | null {
		for (const lernabschnitt of daten.lernabschnitte) {
			if (lernabschnitt.schuelerID === idSchueler) {
				return lernabschnitt;
			}
		}
		return null;
	}

	/**
	 * Summiert die Werte.
	 *
	 * @param werte   die Werte
	 *
	 * @returns die Summe
	 */
	private static sum(werte: number[]): number {
		return werte.reduce((a, b) => a + b, 0);
	}

	/**
	 * Summiert die Anzahl der Anrechnungsstunden.
	 *
	 * @param liste   die Anrechnungsstunden oder null
	 *
	 * @returns die Summe
	 */
	private static sumAnrechnungen(liste: List<LehrerPersonalabschnittsdatenAnrechnungsstunden> | null): number {
		return (liste === null) ? 0 : LehrerUnterrichtsdatenState.sum(liste.toArray().map(a => (a as LehrerPersonalabschnittsdatenAnrechnungsstunden).anzahl));
	}

}
