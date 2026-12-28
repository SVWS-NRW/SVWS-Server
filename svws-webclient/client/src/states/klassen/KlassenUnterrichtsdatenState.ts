import { computed, type ComputedRef } from "vue";

import { OpenApiError } from "@core/api/OpenApiError";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import type { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import type { KlassenUnterrichtsdaten } from "@core/core/data/klassen/KlassenUnterrichtsdaten";
import { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import type { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { LehrerUnterrichtDeleteRequest } from "@core/core/data/lehrer/LehrerUnterrichtDeleteRequest";
import type { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
import { LehrerUnterrichtKursartRequest } from "@core/core/data/lehrer/LehrerUnterrichtKursartRequest";
import type { LehrerUnterrichtKursartResponse } from "@core/core/data/lehrer/LehrerUnterrichtKursartResponse";
import { LehrerUnterrichtLehrerRequest } from "@core/core/data/lehrer/LehrerUnterrichtLehrerRequest";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { UnterrichtUtils } from "@core/core/utils/unterricht/UnterrichtUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import { Arrays } from "@core/java/util/Arrays";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidationResult } from "@ui/validation/ValidationResult";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { faecherStateImpl } from "../kataloge/FaecherStateImpl";
import { jahrgaengeStateImpl } from "../kataloge/JahrgaengeStateImpl";
import { StundentafelnListeState } from "../StundentafelnListeState";
import { api } from "~/router/Api";
import { routeKurse } from "~/router/apps/kurse/RouteKurse";
import { routeSchuelerLernabschnittLeistungen } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen";
import { RouteManager } from "~/router/RouteManager";
import { getKursartenSchulform } from "~/utils/helfer";

import { type KlassenKursgruppe, KlassenKursgruppenBuilder } from "./KlassenKursgruppenBuilder";
import { KlassenStundentafelBuilder, type KlassenStundentafelEintrag } from "./KlassenStundentafelBuilder";
import { ValidatorKlassenKursunterricht } from "./ValidatorKlassenKursunterricht";
import { ValidatorKlassenUnterricht } from "./ValidatorKlassenUnterricht";

/** Ein Schüler der Klasse mit seinen Leistungsdaten zu einem Unterricht */
export interface KlassenUnterrichtSchueler {
	/** Der Schüler */
	schueler: Schueler;
	/** Die Leistungsdaten zu dem Unterricht bzw. die abweichenden Leistungsdaten im Fach oder null, falls keine vorhanden sind */
	leistungsdaten: KlassenUnterrichtLeistungsdaten | null;
	/** Bei Kursunterricht die vom Kurs abweichenden Angaben, z.B. „PUK statt WPII, 2 statt 3 Std.“ */
	abweichung?: string;
}

/** Eine Aktion für ausgewählte Schüler einer Gruppe, z.B. das Entfernen des Unterrichts */
export interface KlassenUnterrichtSchuelerAktion {
	/** Die Beschriftung der Aktion */
	label: string;
	/** Die Schüler, die nicht ausgewählt werden können, mit der Begründung oder null, solange das noch geprüft wird */
	gesperrt: Map<number, string> | null;
	/** Hinweise zu Schülern, die trotzdem ausgewählt werden können */
	hinweise?: Map<number, string>;
	/** Ein allgemeiner Hinweis zu der Aktion */
	hinweis?: string;
	/** Der Text, der vor der Ausführung zu bestätigen ist; ohne Angabe wird die Aktion sofort ausgeführt */
	bestaetigung?: string;
	/** Führt die Aktion für die Schüler aus */
	execute: (idsSchueler: number[]) => Promise<void>;
}

/** Eine Gruppe von Schülern in der Schüleransicht eines Unterrichts */
export interface KlassenUnterrichtSchuelerGruppe {
	/** Die Überschrift der Gruppe */
	titel: string;
	/** Die Schüler der Gruppe */
	schueler: KlassenUnterrichtSchueler[];
	/** Gibt an, ob die Gruppe auf eine mögliche Fehleintragung hinweist */
	istHinweis: boolean;
	/** Die Aktion für ausgewählte Schüler; ohne Angabe wird die Gruppe nur angezeigt */
	aktion?: KlassenUnterrichtSchuelerAktion;
}

/** Eine Zeile des Klassenunterrichts: Fach, Kursart und Lehrkraft */
export interface KlassenUnterrichtRow {
	/** Die ID des Faches */
	idFach: number;
	/** Das Kürzel der Kursart oder null, falls keine eingetragen ist */
	kursart: string | null;
	/** Die ID der Lehrkraft oder null, falls keine eingetragen ist */
	idLehrer: number | null;
	/** Die IDs der Zusatzkräfte */
	idsZusatzkraefte: number[];
	/** Die Wochenstunden, bei unterschiedlichen Angaben der größte Wert */
	wochenstunden: number;
	/** Die Schüler mit diesem Unterricht, nach Namen sortiert */
	schueler: KlassenUnterrichtSchueler[];
	/** Die übrigen Schüler mit dem Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart, nach Namen sortiert */
	schuelerAbweichend: KlassenUnterrichtSchueler[];
	/** Die Schüler, die das Fach weder im Klassenunterricht noch in einem Kurs haben, nach Namen sortiert */
	schuelerOhneFach: KlassenUnterrichtSchueler[];
	/** Das Ergebnis der Validierung */
	validation: ValidationResult;
}

/** Eine Zeile des Kursunterrichts: ein Kurs, in dem Schüler der Klasse sind */
export interface KlassenKursunterrichtRow {
	/** Der Kurs */
	kurs: KursDaten;
	/** Die Schüler der Klasse in dem Kurs, nach Namen sortiert */
	schueler: KlassenUnterrichtSchueler[];
	/** Die Schüler der Klasse, bei denen in den Leistungsdaten eine andere Lehrkraft als die Kursleitung eingetragen ist */
	schuelerAbweichend: KlassenUnterrichtSchueler[];
	/** Die Schüler der Klasse, bei denen Kursart oder Wochenstunden in den Leistungsdaten vom Kurs abweichen */
	schuelerAbweichendeAngaben: KlassenUnterrichtSchueler[];
	/** Die Schüler anderer Klassen in dem Kurs, nach Namen sortiert */
	schuelerAndereKlassen: Schueler[];
	/** Das Ergebnis der Validierung */
	validation: ValidationResult;
}

/** Die aus den Unterrichtsdaten ermittelten Zeilen */
interface KlassenUnterrichtAuswertung {
	klassenunterricht: KlassenUnterrichtRow[];
	kursunterricht: KlassenKursunterrichtRow[];
	kursgruppen: KlassenKursgruppe[];
}

/**
 * Der State für den Unterricht der ausgewählten Klasse. Er ermittelt den Klassenunterricht aus den Leistungsdaten der Schüler ohne Kurs
 * und den Kursunterricht aus den Kursen, in denen Schüler der Klasse sind. Der State wird im Lazy-Modus betrieben, d.h. die Daten werden
 * nur geladen, solange die Ansicht aktiv ist.
 */
export class KlassenUnterrichtsdatenState extends GenericDatenStateImpl<KlassenListeEintrag, KlassenUnterrichtsdaten> {

	/** Die Begründung, warum ein Unterricht bei einem Schüler nicht entfernt werden kann */
	private static readonly TEXT_ERFASSTE_DATEN = "es sind bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst";

	/** Der Katalog der Lehrkräfte des Schuljahresabschnitts */
	private readonly _lehrer: AuswahlKatalog<LehrerListeEintrag>;

	/** Die Funktion, welche die Stammdaten der ausgewählten Klasse liefert */
	private readonly _klasse: () => KlassenDaten;

	/** Die Schüler der Klasse, nach Namen sortiert */
	private readonly _schueler: ComputedRef<Schueler[]>;

	/** Die aus den Unterrichtsdaten ermittelten Zeilen */
	private readonly _auswertung: ComputedRef<KlassenUnterrichtAuswertung>;

	/**
	 * Erzeugt einen neuen State für den Unterricht einer Klasse.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 * @param lehrer    der Katalog der Lehrkräfte des Schuljahresabschnitts
	 * @param klasse    die Funktion, welche die Stammdaten der ausgewählten Klasse liefert
	 */
	public constructor(auswahl: GenericAuswahlHost<KlassenListeEintrag>, lehrer: AuswahlKatalog<LehrerListeEintrag>, klasse: () => KlassenDaten) {
		super(daten => daten.idKlasse, auswahl, true);
		this._lehrer = lehrer;
		this._klasse = klasse;
		this._schueler = computed(() => [...this.daten?.schueler ?? []].sort((a, b) => UnterrichtUtils.comparatorSchueler.compare(a, b)));
		this._auswertung = computed(() => {
			const daten = this._state.value.daten;
			return (daten === null) ? { klassenunterricht: [], kursunterricht: [], kursgruppen: [] } : {
				klassenunterricht: this.createKlassenunterrichtRows(daten),
				kursunterricht: KlassenUnterrichtsdatenState.createKursunterrichtRows(daten, this.schueler),
				// In der gymnasialen Oberstufe wird die Belegung in der Laufbahnplanung geprüft
				kursgruppen: this.istOberstufe ? [] : new KlassenKursgruppenBuilder(daten,
					[...daten.schueler].filter(s => UnterrichtUtils.needsUnterricht(s.status)), this.schuljahr).build(),
			};
		});
	}

	/**
	 * Gibt die Zeilen des Klassenunterrichts zurück, sortiert nach der Sortierung der Fächer, der Kursart und der Lehrkraft.
	 *
	 * @returns die Zeilen
	 */
	public get klassenunterricht(): KlassenUnterrichtRow[] {
		return this._auswertung.value.klassenunterricht;
	}

	/**
	 * Gibt die Zeilen des Kursunterrichts zurück, sortiert wie in der Kursauswahl.
	 *
	 * @returns die Zeilen
	 */
	public get kursunterricht(): KlassenKursunterrichtRow[] {
		return this._auswertung.value.kursunterricht;
	}

	/**
	 * Gibt die Gruppen von Kursen zurück, von denen jeder Schüler in der Regel einen besucht, mit den Schülern ohne einen solchen Kurs. In der
	 * gymnasialen Oberstufe gibt es keine Gruppen.
	 *
	 * @returns die Gruppen
	 */
	public get kursgruppen(): KlassenKursgruppe[] {
		return this._auswertung.value.kursgruppen;
	}

	/**
	 * Gibt die Schüler der Klasse nach Namen sortiert zurück.
	 *
	 * @returns die Schüler
	 */
	public get schueler(): Schueler[] {
		return this._schueler.value;
	}

	/**
	 * Gibt die Stammdaten der ausgewählten Klasse zurück.
	 *
	 * @returns die Klasse
	 */
	public get klasse(): KlassenDaten {
		return this._klasse();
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
	 * @returns das Kürzel, ein leerer String ohne Lehrkraft oder die ID, falls die Lehrkraft nicht zum Schuljahresabschnitt gehört
	 */
	public getKuerzelLehrer(idLehrer: number | null): string {
		return (idLehrer === null) ? "" : (this._lehrer.get(idLehrer)?.kuerzel ?? `#${idLehrer}`);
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
		if (ids.isEmpty()) {
			return "";
		}
		return (ids.size() > 1) ? "JU" : (useJahrgaengeState().jahrgaenge.byId.get(ids.get(0))?.kuerzel ?? "");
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
	 * Navigiert zu den Leistungsdaten eines Schülers der Klasse im Schuljahresabschnitt der Klasse.
	 *
	 * @param idSchueler   die ID des Schülers
	 */
	public async gotoLeistungsdaten(idSchueler: number): Promise<void> {
		await RouteManager.doRoute(routeSchuelerLernabschnittLeistungen.getRoute({
			id: idSchueler, abschnitt: this.datenOrException().idSchuljahresabschnitt, wechselNr: 0,
		}));
	}

	/**
	 * Lädt die Unterrichtsdaten der Klasse sowie die benötigten Kataloge.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @returns die Unterrichtsdaten
	 */
	public async ladeDaten(id: number): Promise<KlassenUnterrichtsdaten> {
		const [daten] = await Promise.all([
			api.server.getKlassenUnterrichtsdaten(api.schema, id),
			faecherStateImpl.init(),
			jahrgaengeStateImpl.init(),
		]);
		return daten;
	}

	/**
	 * Lädt die Unterrichtsdaten der Klasse neu, z.B. nachdem ihr eine Stundentafel zugewiesen wurde. Die Kataloge ändern sich dabei nicht und
	 * werden daher nicht erneut geladen. Wurde der Reiter inzwischen verlassen oder die Klasse gewechselt, so bleiben die Daten unverändert.
	 */
	public async reload(): Promise<void> {
		const id = this.id;
		if (id === null) {
			return;
		}
		const daten = await api.server.getKlassenUnterrichtsdaten(api.schema, id);
		if (this.id === id) {
			this.setDaten(daten);
		}
	}

	/**
	 * Gibt das Schuljahr der Klasse zurück.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return useAbschnittState().get(this.klasse.idSchuljahresabschnitt).schuljahr;
	}

	/**
	 * Gibt an, ob die Klasse zur gymnasialen Oberstufe gehört.
	 *
	 * @returns true, wenn die Klasse zur gymnasialen Oberstufe gehört
	 */
	public get istOberstufe(): boolean {
		return UnterrichtUtils.isOberstufe(useJahrgaengeState().jahrgaenge.byId.get(this.klasse.idJahrgang ?? -1) ?? null);
	}

	/**
	 * Gibt den Hinweis zum Anlegen von Klassenunterricht in der gymnasialen Oberstufe zurück.
	 *
	 * @returns der Hinweis oder undefined, falls die Klasse nicht zur gymnasialen Oberstufe gehört
	 */
	public get hinweisOberstufeKlassenunterricht(): string | undefined {
		return this.istOberstufe
			? "Die Klasse gehört zur gymnasialen Oberstufe. Dort werden die Leistungsdaten in der Regel über die Laufbahn- und Kursplanung angelegt." : undefined;
	}

	/**
	 * Gibt den Hinweis zum Zuordnen von Schülern zu Kursen in der gymnasialen Oberstufe zurück.
	 *
	 * @returns der Hinweis oder undefined, falls die Klasse nicht zur gymnasialen Oberstufe gehört
	 */
	public get hinweisOberstufeKursunterricht(): string | undefined {
		return this.istOberstufe
			? "Die Klasse gehört zur gymnasialen Oberstufe. Dort werden die Kurszuordnungen in der Regel über die Kursplanung vorgenommen." : undefined;
	}

	/**
	 * Gibt die Fächer zurück, die für neuen Unterricht angeboten werden.
	 *
	 * @returns die Fächer nach ihrer Sortierung
	 */
	public get faecher(): FachDaten[] {
		return [...UnterrichtUtils.getFaecherUnterricht(useFaecherState().faecher.list, this.schuljahr, useSchuleState().schulform)];
	}

	/**
	 * Gibt die Kursarten zurück, die für einen Klassenunterricht der Klasse zulässig sind.
	 *
	 * @returns die Kursarten
	 */
	public get kursartenKlassenunterricht(): ZulaessigeKursart[] {
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(this.klasse.idJahrgang ?? -1) ?? null;
		return [...UnterrichtUtils.getKursartenKlassenunterricht(jahrgang, this.schuljahr, useSchuleState().schulform)];
	}

	/**
	 * Gibt die Kursart zurück, die für einen Klassenunterricht der Klasse vorbelegt wird.
	 *
	 * @returns die Kursart oder null, falls keine vorbelegt wird
	 */
	public get kursartStandard(): ZulaessigeKursart | null {
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(this.klasse.idJahrgang ?? -1) ?? null;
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
	 * Gibt die Lehrkräfte zurück, die im Unterricht eingetragen werden können: die sichtbaren Lehrkräfte sowie die Lehrkräfte, die im
	 * Unterricht der Klasse bereits eingetragen sind.
	 *
	 * @returns die Lehrkräfte
	 */
	public get lehrkraefte(): LehrerListeEintrag[] {
		const result = new Map([...this._lehrer.list()].filter(l => l.istSichtbar).map(l => [l.id, l]));
		for (const id of [...this.klassenunterricht.map(row => row.idLehrer), ...this.kursunterricht.map(row => row.kurs.idLehrer)]) {
			if (id !== null) {
				result.set(id, this.getLehrkraftOrPlaceholder(id));
			}
		}
		return [...result.values()];
	}

	/**
	 * Gibt die Lehrkraft zu der ID zurück. Gehört sie nicht zum Schuljahresabschnitt, so wird ein Platzhalter mit der ID als Kürzel
	 * zurückgegeben, damit die Eintragung erkennbar bleibt.
	 *
	 * @param idLehrer   die ID der Lehrkraft
	 *
	 * @returns die Lehrkraft
	 */
	private getLehrkraftOrPlaceholder(idLehrer: number): LehrerListeEintrag {
		return this._lehrer.get(idLehrer) ?? Object.assign(new LehrerListeEintrag(), { id: idLehrer, kuerzel: this.getKuerzelLehrer(idLehrer) });
	}

	/**
	 * Gibt die Lehrkraft für ein Auswahlfeld zurück.
	 *
	 * @param idLehrer   die ID der Lehrkraft oder null
	 *
	 * @returns die Lehrkraft oder null, falls keine eingetragen ist
	 */
	public getLehrkraft(idLehrer: number | null): LehrerListeEintrag | null {
		return (idLehrer === null) ? null : this.getLehrkraftOrPlaceholder(idLehrer);
	}

	/**
	 * Gibt den Text einer Lehrkraft für ein Auswahlfeld zurück.
	 *
	 * @param lehrer   die Lehrkraft
	 *
	 * @returns das Kürzel und der Name
	 */
	public getTextLehrkraft(lehrer: LehrerListeEintrag): string {
		return (lehrer.nachname === "") ? lehrer.kuerzel : `${lehrer.kuerzel} (${lehrer.nachname}, ${lehrer.vorname})`;
	}

	/**
	 * Gibt an, ob der Benutzer den Unterricht der Klasse ändern darf, d.h. ob er die Leistungsdaten ihrer Schüler ändern darf.
	 *
	 * @returns true, wenn der Benutzer den Unterricht ändern darf
	 */
	public get hatKompetenzUnterricht(): boolean {
		return StundentafelnListeState.hatKompetenzKlasse(this.klasse.id);
	}

	/**
	 * Gibt an, ob der Benutzer Kursarten im Unterricht der Klasse ändern darf. In der gymnasialen Oberstufe hängt das Abiturfach von der
	 * Kursart ab, dort wird sie über die Laufbahn- und Kursplanung festgelegt.
	 *
	 * @returns true, wenn der Benutzer die Kursarten ändern darf
	 */
	public get canChangeKursart(): boolean {
		return this.hatKompetenzUnterricht && !this.istOberstufe;
	}

	/**
	 * Gibt die Namen der Schüler der Klasse zu den IDs zurück, nach Namen sortiert.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns die IDs mit den Namen
	 */
	public getSchuelerNames(idsSchueler: Iterable<number>): { id: number, name: string }[] {
		const ids = new Set(idsSchueler);
		const result = this.schueler.filter(s => ids.has(s.id)).map(s => ({ id: s.id, name: `${s.nachname}, ${s.vorname}` }));
		// IDs, die nicht zu Schülern der Klasse gehören, stehen am Ende
		const bekannt = new Set(result.map(s => s.id));
		const unbekannt = [...ids].filter(id => !bekannt.has(id)).sort((a, b) => a - b);
		return [...result, ...unbekannt.map(id => ({ id, name: `#${id}` }))];
	}

	/**
	 * Gibt die Bezeichnung des Status eines Schülers der Klasse zurück, wenn dieser weder aktiv noch extern ist.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @returns die Bezeichnung des Status oder null, wenn kein Hinweis nötig ist
	 */
	public getHinweisStatus(idSchueler: number): string | null {
		const schueler = this.schueler.find(s => s.id === idSchueler);
		return (schueler === undefined) ? null : UnterrichtUtils.getHinweisStatus(schueler.status, this.schuljahr);
	}

	/**
	 * Gibt die Schüler zurück, die beim Anlegen von Klassenunterricht vorausgewählt werden: die aktiven und externen Schüler, für die der
	 * Unterricht anzulegen ist und die das Fach noch nicht belegt haben. Die übrigen Schüler können zusätzlich ausgewählt werden.
	 *
	 * @param ergebnis   das Ergebnis der Prüfung
	 *
	 * @returns die IDs der vorausgewählten Schüler
	 */
	public getVorauswahlKlassenunterricht(ergebnis: LehrerUnterrichtCreateResponse): number[] {
		const hinweis = new Set(ergebnis.idsSchuelerFachBelegtHinweis);
		return [...ergebnis.idsSchuelerAnzulegen].filter(id => !hinweis.has(id) && (this.getHinweisStatus(id) === null));
	}

	/**
	 * Erstellt die Anfrage zum Anlegen eines Klassenunterrichts.
	 *
	 * @param idsSchueler     die IDs der Schüler
	 * @param idFach          die ID des Faches
	 * @param kursart         das Kürzel der Kursart oder null
	 * @param idLehrer        die ID der Lehrkraft oder null
	 * @param wochenstunden   die Wochenstunden
	 *
	 * @returns die Anfrage
	 */
	public createKlassenunterricht(idsSchueler: number[], idFach: number, kursart: string | null, idLehrer: number | null,
		wochenstunden: number): LehrerUnterrichtCreateRequest {
		const request = Object.assign(new LehrerUnterrichtCreateRequest(), { idFach, kursart, idLehrer, wochenstunden });
		idsSchueler.forEach(id => request.idsSchueler.add(id));
		return request;
	}

	/**
	 * Prüft, für welche Schüler der Unterricht angelegt würde, ohne etwas anzulegen.
	 *
	 * @param request   die Anfrage
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public async checkUnterricht(request: LehrerUnterrichtCreateRequest): Promise<LehrerUnterrichtCreateResponse> {
		return await api.server.checkLehrerUnterricht(request, api.schema, this.datenOrException().idSchuljahresabschnitt);
	}

	/**
	 * Legt den Unterricht an und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param request   die Anfrage
	 */
	public async addUnterricht(request: LehrerUnterrichtCreateRequest): Promise<void> {
		await api.server.addLehrerUnterricht(request, api.schema, this.datenOrException().idSchuljahresabschnitt);
		await this.reload();
	}

	/**
	 * Trägt die Lehrkraft bei den Schülern der Zeile des Klassenunterrichts ein, ersetzt sie oder trägt sie aus und lädt anschließend den
	 * Unterricht der Klasse neu.
	 *
	 * @param row           die Zeile des Klassenunterrichts
	 * @param idLehrerNeu   die ID der neuen Lehrkraft oder null zum Austragen
	 */
	public async patchLehrerKlassenunterricht(row: KlassenUnterrichtRow, idLehrerNeu: number | null): Promise<void> {
		await this.patchLehrer(Object.assign(new LehrerUnterrichtLehrerRequest(), {
			idLehrer: row.idLehrer, idLehrerNeu, idKlasse: this.datenOrException().idKlasse, idFach: row.idFach, kursart: row.kursart,
		}));
	}

	/**
	 * Erstellt die Anfrage zum Ändern der Kursart eines Klassenunterrichts.
	 *
	 * @param row          die Zeile des Klassenunterrichts
	 * @param kursartNeu   das Kürzel der neuen Kursart
	 *
	 * @returns die Anfrage
	 */
	private createKursartRequest(row: KlassenUnterrichtRow, kursartNeu: string): LehrerUnterrichtKursartRequest {
		return Object.assign(new LehrerUnterrichtKursartRequest(), {
			idLehrer: row.idLehrer, idKlasse: this.datenOrException().idKlasse, idFach: row.idFach, kursart: row.kursart, kursartNeu,
		});
	}

	/**
	 * Prüft, bei welchen Schülern der Zeile die Kursart geändert würde und welche übersprungen werden, ohne etwas zu ändern.
	 *
	 * @param row          die Zeile des Klassenunterrichts
	 * @param kursartNeu   das Kürzel der neuen Kursart
	 *
	 * @returns das Ergebnis der Prüfung
	 */
	public async checkKursartKlassenunterricht(row: KlassenUnterrichtRow, kursartNeu: string): Promise<LehrerUnterrichtKursartResponse> {
		return await api.server.checkLehrerUnterrichtKursart(this.createKursartRequest(row, kursartNeu), api.schema, this.datenOrException().idSchuljahresabschnitt);
	}

	/**
	 * Ändert die Kursart bei den Schülern der Zeile und lädt anschließend den Unterricht der Klasse neu. Schüler, die das Fach bereits mit der
	 * neuen Kursart belegt haben, werden übersprungen.
	 *
	 * @param row          die Zeile des Klassenunterrichts
	 * @param kursartNeu   das Kürzel der neuen Kursart
	 */
	public async patchKursartKlassenunterricht(row: KlassenUnterrichtRow, kursartNeu: string): Promise<void> {
		await api.server.patchLehrerUnterrichtKursart(this.createKursartRequest(row, kursartNeu), api.schema, this.datenOrException().idSchuljahresabschnitt);
		await this.reload();
	}

	/**
	 * Ändert die Lehrkraft in einem Unterricht, sofern sie sich unterscheidet, und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param request   die Anfrage
	 */
	private async patchLehrer(request: LehrerUnterrichtLehrerRequest): Promise<void> {
		if (request.idLehrer === request.idLehrerNeu) {
			return;
		}
		await api.server.patchLehrerUnterrichtLehrer(request, api.schema, this.datenOrException().idSchuljahresabschnitt);
		await this.reload();
	}

	/**
	 * Erstellt die Anfrage zum Entfernen eines Klassen- oder Kursunterrichts. Die Klasse wird auch beim Kursunterricht angegeben, damit der
	 * Server den Kurs nur entfernt, wenn alle Schüler des Kurses zu dieser Klasse gehören.
	 *
	 * @param row   die Zeile des Klassen- oder Kursunterrichts
	 *
	 * @returns die Anfrage
	 */
	public createUnterrichtDelete(row: KlassenUnterrichtRow | KlassenKursunterrichtRow): LehrerUnterrichtDeleteRequest {
		const idKlasse = this.datenOrException().idKlasse;
		return Object.assign(new LehrerUnterrichtDeleteRequest(), ("kurs" in row) ? { idLehrer: row.kurs.idLehrer, idKlasse, idKurs: row.kurs.id }
			: { idLehrer: row.idLehrer, idKlasse, idFach: row.idFach, kursart: row.kursart });
	}

	/**
	 * Prüft, welche Leistungsdaten beim Entfernen des Unterrichts entfernt würden und bei welchen Schülern bereits Daten erfasst sind, ohne
	 * etwas zu entfernen.
	 *
	 * @param request   die Anfrage
	 *
	 * @returns das Ergebnis der Prüfung
	 *
	 * @throws UserNotificationException mit der Begründung des Servers, wenn der Unterricht nicht entfernt werden kann
	 */
	public async checkDeleteUnterricht(request: LehrerUnterrichtDeleteRequest): Promise<LehrerUnterrichtDeleteResponse> {
		try {
			return await api.server.checkDeleteLehrerUnterricht(request, api.schema, this.datenOrException().idSchuljahresabschnitt);
		} catch (e) {
			if ((e instanceof OpenApiError) && (e.response?.status === 409)) {
				throw new UserNotificationException(await e.response.text());
			}
			throw e;
		}
	}

	/**
	 * Entfernt den Unterricht und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param request   die Anfrage
	 */
	public async deleteUnterricht(request: LehrerUnterrichtDeleteRequest): Promise<void> {
		await api.server.deleteLehrerUnterricht(request, api.schema, this.datenOrException().idSchuljahresabschnitt);
		await this.reload();
	}

	/**
	 * Gibt die aktuelle Zeile zu Fach, Kursart und Lehrkraft der übergebenen Zeile zurück, z.B. nachdem der Unterricht neu geladen wurde.
	 *
	 * @param row   die Zeile des Klassenunterrichts
	 *
	 * @returns die aktuelle Zeile oder null, wenn kein Schüler der Klasse den Unterricht mehr hat
	 */
	public findKlassenunterricht(row: KlassenUnterrichtRow): KlassenUnterrichtRow | null {
		return this.klassenunterricht.find(r => (r.idFach === row.idFach) && (r.kursart === row.kursart) && (r.idLehrer === row.idLehrer)) ?? null;
	}

	/**
	 * Bestimmt die Schüler, bei denen der Klassenunterricht nicht entfernt werden kann, da in ihren Leistungsdaten bereits Daten erfasst sind.
	 *
	 * @param row   die Zeile des Klassenunterrichts
	 *
	 * @returns die IDs der Schüler mit der Begründung
	 */
	public async loadGesperrteSchuelerKlassenunterricht(row: KlassenUnterrichtRow): Promise<Map<number, string>> {
		const result = await this.checkDeleteUnterricht(this.createUnterrichtDelete(row));
		return new Map([...result.idsSchuelerMitNoten].map(id => [id, KlassenUnterrichtsdatenState.TEXT_ERFASSTE_DATEN]));
	}

	/**
	 * Entfernt den Klassenunterricht der Zeile bei einzelnen Schülern und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param row           die Zeile des Klassenunterrichts
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async removeSchuelerFromKlassenunterricht(row: KlassenUnterrichtRow, idsSchueler: number[]): Promise<void> {
		const request = this.createUnterrichtDelete(row);
		request.idsSchueler = Arrays.asList(idsSchueler);
		await this.deleteUnterricht(request);
	}

	/**
	 * Legt den Klassenunterricht der Zeile mit Kursart, Lehrkraft und Wochenstunden für weitere Schüler an und lädt anschließend den Unterricht
	 * der Klasse neu.
	 *
	 * @param row           die Zeile des Klassenunterrichts
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async addSchuelerToKlassenunterricht(row: KlassenUnterrichtRow, idsSchueler: number[]): Promise<void> {
		await this.addUnterricht(this.createKlassenunterricht(idsSchueler, row.idFach, row.kursart, row.idLehrer, row.wochenstunden));
	}

	/**
	 * Gibt an, ob der Benutzer die Kurse der Klasse ändern darf, d.h. die Unterrichtsverteilung und die Leistungsdaten der Schüler.
	 *
	 * @returns true, wenn der Benutzer die Kurse ändern darf
	 */
	public get hatKompetenzKurse(): boolean {
		return this.hatKompetenzUnterricht && useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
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
	 * Gibt die allgemeinen Kursarten für einen Kurs zurück, soweit sie für die Schulform zulässig sind.
	 *
	 * @returns die Kursarten (Kürzel auf Bezeichnung)
	 */
	public get kursartenKurs(): Map<string, string> {
		return getKursartenSchulform(this.schuljahr, useSchuleState().schulform);
	}

	/**
	 * Gibt den Text eines Kurses zur Auswahl zurück. Der Jahrgang wird angehängt, damit sich gleichnamige Kurse verschiedener Jahrgänge
	 * unterscheiden lassen.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns der Text, z. B. „PP-07 (07)“
	 */
	public getTextKurs(kurs: KursDaten): string {
		const jahrgang = this.getJahrgangKurs(kurs);
		return (jahrgang === "") ? kurs.kuerzel : `${kurs.kuerzel} (${jahrgang})`;
	}

	/**
	 * Lädt die Kurse des Schuljahresabschnitts der Klasse, sortiert wie in der Kursauswahl.
	 *
	 * @returns die Kurse
	 */
	public async loadKurse(): Promise<KursDaten[]> {
		const kurse = await api.server.getKurseFuerAbschnitt(api.schema, this.datenOrException().idSchuljahresabschnitt);
		const comparator = UnterrichtUtils.createComparatorKurse(useJahrgaengeState().jahrgaenge.list);
		return [...kurse].sort((a, b) => comparator.compare(a, b));
	}

	/**
	 * Gibt an, ob der Kurs für Schüler der Klasse vorgesehen ist, d.h. ob er zu dem Jahrgang der Klasse gehört. Kurse und Klassen ohne
	 * Jahrgang werden dabei nicht eingeschränkt.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns true, wenn der Kurs für Schüler der Klasse vorgesehen ist
	 */
	public isKursForKlasse(kurs: KursDaten): boolean {
		const idJahrgang = this.klasse.idJahrgang;
		return (idJahrgang === null) || kurs.idJahrgaenge.isEmpty() || kurs.idJahrgaenge.contains(idJahrgang);
	}

	/**
	 * Legt einen neuen, sichtbaren Kurs im Schuljahresabschnitt der Klasse an. Die Wochenstunden der Kursleitung entsprechen den
	 * Wochenstunden des Kurses.
	 *
	 * @param kurs   die Daten des Kurses
	 *
	 * @returns der angelegte Kurs
	 */
	public async addKurs(kurs: Partial<KursDaten>): Promise<KursDaten> {
		const idLehrer = kurs.idLehrer ?? null;
		return await api.server.addKurs({
			...kurs,
			idSchuljahresabschnitt: this.datenOrException().idSchuljahresabschnitt,
			idLehrer,
			wochenstundenLehrer: (idLehrer === null) ? 0 : (kurs.wochenstunden ?? 0),
			istSichtbar: true,
		}, api.schema);
	}

	/**
	 * Erstellt die Anfrage zum Anlegen von Kursunterricht. Fach, Kursart, Wochenstunden und Lehrkraft bestimmt der Kurs.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 * @param kurs          der Kurs
	 *
	 * @returns die Anfrage
	 */
	public createKursunterricht(idsSchueler: number[], kurs: KursDaten): LehrerUnterrichtCreateRequest {
		return Object.assign(this.createKlassenunterricht(idsSchueler, kurs.idFach, null, null, kurs.wochenstunden), { idKurs: kurs.id });
	}

	/**
	 * Erstellt die Anfrage zum Prüfen von Kursunterricht für einen noch nicht angelegten Kurs.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 * @param idFach        die ID des Faches des Kurses
	 * @param kursartAllg   die allgemeine Kursart des Kurses oder null
	 *
	 * @returns die Anfrage
	 */
	public createPruefungNeuerKurs(idsSchueler: number[], idFach: number, kursartAllg: string | null): LehrerUnterrichtCreateRequest {
		return Object.assign(this.createKlassenunterricht(idsSchueler, idFach, kursartAllg, null, 0), { istKursunterricht: true });
	}

	/**
	 * Ändert die Kursleitung des Kurses für alle Schüler des Kurses und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param row           die Zeile des Kursunterrichts
	 * @param idLehrerNeu   die ID der neuen Kursleitung oder null zum Austragen
	 */
	public async patchKursleitung(row: KlassenKursunterrichtRow, idLehrerNeu: number | null): Promise<void> {
		await this.patchLehrer(Object.assign(new LehrerUnterrichtLehrerRequest(), { idLehrer: row.kurs.idLehrer, idLehrerNeu, idKurs: row.kurs.id }));
	}

	/**
	 * Ändert die Kursart des Kurses, sofern sie sich unterscheidet, und lädt anschließend den Unterricht der Klasse neu. Der Server übernimmt
	 * sie in die Leistungsdaten aller Schüler des Kurses.
	 *
	 * @param row           die Zeile des Kursunterrichts
	 * @param kursartAllg   die neue allgemeine Kursart
	 */
	public async patchKursartKurs(row: KlassenKursunterrichtRow, kursartAllg: string): Promise<void> {
		if (kursartAllg === row.kurs.kursartAllg) {
			return;
		}
		await api.server.patchKurse(Arrays.asList([{ id: row.kurs.id, kursartAllg }]), api.schema);
		await this.reload();
	}

	/**
	 * Gibt die aktuelle Zeile zu einem Kurs zurück, z.B. nachdem der Unterricht neu geladen wurde.
	 *
	 * @param idKurs   die ID des Kurses
	 *
	 * @returns die aktuelle Zeile oder null, wenn kein Schüler der Klasse mehr in dem Kurs ist
	 */
	public findKursunterricht(idKurs: number): KlassenKursunterrichtRow | null {
		return this.kursunterricht.find(r => r.kurs.id === idKurs) ?? null;
	}

	/**
	 * Gibt die Schüler der Klasse zurück, die nicht in dem Kurs sind.
	 *
	 * @param row   die Zeile des Kursunterrichts
	 *
	 * @returns die nach Namen sortierten Schüler
	 */
	public getSchuelerNichtImKurs(row: KlassenKursunterrichtRow): Schueler[] {
		const idsImKurs = new Set(row.schueler.map(s => s.schueler.id));
		return this.schueler.filter(s => !idsImKurs.has(s.id));
	}

	/**
	 * Bestimmt die Schüler der Klasse, die nicht aus dem Kurs genommen werden können, da in ihren Leistungsdaten bereits Daten erfasst sind.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns die IDs der Schüler mit der Begründung
	 */
	public async loadGesperrteSchuelerKurs(kurs: KursDaten): Promise<Map<number, string>> {
		const zuordnung = await api.server.getKursSchuelerZuordnung(api.schema, kurs.id);
		return new Map([...zuordnung.schueler].filter(s => s.hatErfassteDaten).map(s => [s.idSchueler, KlassenUnterrichtsdatenState.TEXT_ERFASSTE_DATEN]));
	}

	/**
	 * Ordnet weitere Schüler der Klasse dem Kurs zu und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param kurs          der Kurs
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async addSchuelerToKurs(kurs: KursDaten, idsSchueler: number[]): Promise<void> {
		await this.addUnterricht(this.createKursunterricht(idsSchueler, kurs));
	}

	/**
	 * Nimmt die Schüler aus dem Kurs, löscht dabei ihre Leistungsdaten in dem Kurs und lädt anschließend den Unterricht der Klasse neu.
	 *
	 * @param kurs          der Kurs
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async removeSchuelerFromKurs(kurs: KursDaten, idsSchueler: number[]): Promise<void> {
		const request = Object.assign(new KursSchuelerZuordnungRequest(), { leistungsdatenLoeschen: true });
		idsSchueler.forEach(id => request.idsSchueler.add(id));
		await api.server.removeKursSchueler(request, api.schema, kurs.id);
		await this.reload();
	}

	/**
	 * Gibt an, ob der Benutzer bei Kursen Schienen eintragen darf.
	 *
	 * @returns true, wenn der Benutzer Schienen eintragen darf
	 */
	public get hatKompetenzSchienen(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	/**
	 * Lädt die Kurse, bei denen die Schienen der Gruppe nachgetragen werden können: alle Kurse des Jahrgangs der Klasse, die nach Fach und
	 * Kursart zu der Gruppe gehören und noch keine Schiene haben, auch wenn kein Schüler der Klasse in ihnen ist.
	 *
	 * @param gruppe   die Gruppe
	 *
	 * @returns die Kurse, sortiert wie in der Kursauswahl
	 */
	public async loadKurseWithoutSchiene(gruppe: KlassenKursgruppe): Promise<KursDaten[]> {
		const kurse = await this.loadKurse();
		return kurse.filter(k => k.schienen.isEmpty() && this.isKursForKlasse(k) && (KlassenKursgruppenBuilder.getKeyByKurs(k, this.schuljahr) === gruppe.key));
	}

	/**
	 * Trägt die Schienen bei den Kursen in einer Anfrage ein und lädt anschließend den Unterricht der Klasse neu. Kurse, die bereits Schienen
	 * haben, bleiben unverändert.
	 *
	 * @param kurse      die Kurse
	 * @param schienen   die Schienen
	 */
	public async addSchienen(kurse: KursDaten[], schienen: number[]): Promise<void> {
		const patches = new ArrayList<Partial<KursDaten>>();
		for (const kurs of kurse) {
			if (kurs.schienen.isEmpty()) {
				patches.add({ id: kurs.id, schienen: Arrays.asList([...schienen].sort((a, b) => a - b)) });
			}
		}
		if (patches.isEmpty() || (schienen.length === 0)) {
			return;
		}
		await api.server.patchKurse(patches, api.schema);
		await this.reload();
	}

	/**
	 * Gibt an, ob der Benutzer aus dem Unterricht der Klasse eine Stundentafel erstellen darf.
	 *
	 * @returns true, wenn der Benutzer Kataloge ändern darf
	 */
	public get hatKompetenzStundentafel(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Gibt den Unterricht der Klasse als mögliche Einträge einer neuen Stundentafel zurück.
	 *
	 * @returns die Einträge, sortiert nach dem Fach
	 */
	public get stundentafelEintraege(): KlassenStundentafelEintrag[] {
		return new KlassenStundentafelBuilder(this.klassenunterricht, this.kursunterricht).build();
	}

	/**
	 * Legt in einer Anfrage eine Stundentafel mit ihren Fächern für den Jahrgang der Klasse an. Bei Schulformen mit Fachklassen wird auch die
	 * Fachklasse der Klasse übernommen.
	 *
	 * @param bezeichnung       die Bezeichnung der Stundentafel
	 * @param eintraege         die Einträge, je Fach höchstens einer
	 * @param mitLehrkraeften   gibt an, ob die Lehrkräfte übernommen werden
	 */
	public async addStundentafel(bezeichnung: string, eintraege: KlassenStundentafelEintrag[], mitLehrkraeften: boolean): Promise<void> {
		const { idJahrgang, idFachklasse } = this.klasse;
		if (idJahrgang === null) {
			throw new DeveloperNotificationException("Ohne Jahrgang der Klasse kann keine Stundentafel erstellt werden.");
		}
		const schulform = useSchuleState().schulform;
		const hatFachklassen = (schulform === Schulform.BK) || (schulform === Schulform.SB) || (schulform === Schulform.HI);
		const faecher = new Stundentafel().faecher;
		eintraege.forEach(({ idFach, kursartAllg, wochenstunden, idLehrer, istEpochal, gewichtungAllgemeinbildend }, index) => {
			faecher.add(Object.assign(new StundentafelFach(), {
				idFach, kursartAllg, wochenstunden, istEpochal, gewichtungAllgemeinbildend, idLehrer: mitLehrkraeften ? idLehrer : null, sortierung: index + 1,
			}));
		});
		await api.server.addStundentafel({ bezeichnung, idJahrgang, idFachklasse: hatFachklassen ? idFachklasse : null, faecher }, api.schema);
	}

	protected override hasPermission(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
	}

	protected doPatch(): Promise<boolean> {
		throw new DeveloperNotificationException("Die Unterrichtsdaten können nicht direkt angepasst werden.");
	}

	/**
	 * Gibt an, ob beide Kursarten eine Fachleistungsdifferenzierung in E und G beschreiben.
	 *
	 * @param a   die erste Kursart
	 * @param b   die zweite Kursart
	 *
	 * @returns true, wenn beide Kursarten E oder G sind
	 */
	private static isLeistungsdifferenziert(a: string | null, b: string | null): boolean {
		return ((a === "E") || (a === "G")) && ((b === "E") || (b === "G"));
	}

	/**
	 * Ermittelt die Zeilen des Klassenunterrichts aus den Leistungsdaten ohne Kurs: eine Zeile je Fach, Kursart und Lehrkraft.
	 *
	 * @param daten   die Unterrichtsdaten
	 *
	 * @returns die sortierten Zeilen
	 */
	private createKlassenunterrichtRows(daten: KlassenUnterrichtsdaten): KlassenUnterrichtRow[] {
		const leistungenBySchuelerFach = new Map<string, KlassenUnterrichtLeistungsdaten[]>();
		const gruppen = new Map<string, KlassenUnterrichtLeistungsdaten[]>();
		const add = (map: Map<string, KlassenUnterrichtLeistungsdaten[]>, key: string, ld: KlassenUnterrichtLeistungsdaten) => {
			const liste = map.get(key);
			if (liste === undefined) {
				map.set(key, [ld]);
			} else {
				liste.push(ld);
			}
		};
		for (const ld of daten.leistungsdaten) {
			add(leistungenBySchuelerFach, `${ld.idSchueler}|${ld.idFach}`, ld);
			if (ld.idKurs === null) {
				add(gruppen, `${ld.idFach}|${ld.kursart ?? ""}|${ld.idLehrer ?? ""}`, ld);
			}
		}
		const rows = [...gruppen.values()].map(leistungen => KlassenUnterrichtsdatenState.createKlassenunterrichtRow(leistungen, this.schueler, leistungenBySchuelerFach));
		return rows.sort((a, b) => this.compareKlassenunterricht(a, b));
	}

	/**
	 * Vergleicht zwei Zeilen des Klassenunterrichts nach Fach, Kursart und Lehrkraft. Zeilen ohne Lehrkraft stehen am Ende.
	 *
	 * @param a   die erste Zeile
	 * @param b   die zweite Zeile
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private compareKlassenunterricht(a: KlassenUnterrichtRow, b: KlassenUnterrichtRow): number {
		let cmp = KlassenUnterrichtsdatenState.getSortierungFach(a.idFach) - KlassenUnterrichtsdatenState.getSortierungFach(b.idFach);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = a.idFach - b.idFach;
		if (cmp !== 0) {
			return cmp;
		}
		cmp = (a.kursart ?? "").localeCompare(b.kursart ?? "", "de-DE");
		if (cmp !== 0) {
			return cmp;
		}
		if ((a.idLehrer === null) !== (b.idLehrer === null)) {
			return (a.idLehrer === null) ? 1 : -1;
		}
		return this.getKuerzelLehrer(a.idLehrer).localeCompare(this.getKuerzelLehrer(b.idLehrer), "de-DE");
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
	 * Erstellt die Zeile des Klassenunterrichts zu den Leistungsdaten mit gleichem Fach, gleicher Kursart und gleicher Lehrkraft.
	 *
	 * @param leistungen                 die Leistungsdaten des Unterrichts
	 * @param alleSchueler               die Schüler der Klasse, nach Namen sortiert
	 * @param leistungenBySchuelerFach   alle Leistungsdaten der Klasse zu Schüler und Fach, auch die in Kursen
	 *
	 * @returns die Zeile
	 */
	private static createKlassenunterrichtRow(leistungen: KlassenUnterrichtLeistungsdaten[], alleSchueler: Schueler[],
		leistungenBySchuelerFach: Map<string, KlassenUnterrichtLeistungsdaten[]>): KlassenUnterrichtRow {
		const { idFach, kursart, idLehrer } = leistungen[0];
		const eigene = new Map(leistungen.map(ld => [ld.idSchueler, ld]));
		const mitUnterricht: KlassenUnterrichtSchueler[] = [];
		const schuelerAbweichend: KlassenUnterrichtSchueler[] = [];
		const schuelerOhneFach: KlassenUnterrichtSchueler[] = [];
		for (const schueler of alleSchueler) {
			const leistungsdaten = eigene.get(schueler.id);
			if (leistungsdaten !== undefined) {
				mitUnterricht.push({ schueler, leistungsdaten });
				continue;
			}
			if (!UnterrichtUtils.needsUnterricht(schueler.status)) {
				continue;
			}
			const imFach = leistungenBySchuelerFach.get(`${schueler.id}|${idFach}`) ?? [];
			const abweichend = imFach.find(ld => ld.idKurs === null);
			if (imFach.length === 0) {
				schuelerOhneFach.push({ schueler, leistungsdaten: null });
			} else if ((abweichend !== undefined)
				&& !((abweichend.idLehrer === idLehrer) && KlassenUnterrichtsdatenState.isLeistungsdifferenziert(abweichend.kursart, kursart))) {
				// E und G bei derselben Lehrkraft sind eine gewollte Fachleistungsdifferenzierung im Klassenverband
				schuelerAbweichend.push({ schueler, leistungsdaten: abweichend });
			}
		}
		return {
			idFach, kursart, idLehrer,
			idsZusatzkraefte: [...new Set(leistungen.map(ld => ld.idZusatzkraft).filter(id => id !== null))],
			wochenstunden: Math.max(...leistungen.map(ld => ld.wochenstunden)),
			schueler: mitUnterricht, schuelerAbweichend, schuelerOhneFach,
			validation: new ValidationResult(new ValidatorKlassenUnterricht(() => schuelerOhneFach.length, () => schuelerAbweichend.length).getFehler()),
		};
	}

	/**
	 * Ermittelt die Zeilen des Kursunterrichts: eine Zeile je Kurs, in dem Schüler der Klasse Leistungsdaten haben.
	 *
	 * @param daten          die Unterrichtsdaten
	 * @param alleSchueler   die Schüler der Klasse, nach Namen sortiert
	 *
	 * @returns die sortierten Zeilen
	 */
	private static createKursunterrichtRows(daten: KlassenUnterrichtsdaten, alleSchueler: Schueler[]): KlassenKursunterrichtRow[] {
		const idsKlasse = new Set(alleSchueler.map(s => s.id));
		const leistungenByKurs = new Map<number, Map<number, KlassenUnterrichtLeistungsdaten>>();
		for (const ld of daten.leistungsdaten) {
			if (ld.idKurs !== null) {
				const bySchueler = leistungenByKurs.get(ld.idKurs) ?? new Map<number, KlassenUnterrichtLeistungsdaten>();
				leistungenByKurs.set(ld.idKurs, bySchueler.set(ld.idSchueler, ld));
			}
		}
		const comparatorKurse = UnterrichtUtils.createComparatorKurse(useJahrgaengeState().jahrgaenge.list);
		return [...daten.kurse].sort((a, b) => comparatorKurse.compare(a, b)).map(kurs => {
			const bySchueler = leistungenByKurs.get(kurs.id);
			const schueler = alleSchueler.filter(s => bySchueler?.has(s.id) === true).map(s => ({ schueler: s, leistungsdaten: bySchueler?.get(s.id) ?? null }));
			const schuelerAbweichend = schueler.filter(s => s.leistungsdaten?.idLehrer !== kurs.idLehrer);
			const schuelerAndereKlassen = [...kurs.schueler].filter(s => !idsKlasse.has(s.id)).sort((a, b) => UnterrichtUtils.comparatorSchueler.compare(a, b));
			const schuelerAbweichendeAngaben = schueler.map(s => ({ ...s, abweichung: KlassenUnterrichtsdatenState.getAbweichung(s.leistungsdaten, kurs) }))
				.filter(s => s.abweichung !== "");
			const validation = new ValidationResult(new ValidatorKlassenKursunterricht(() => schuelerAbweichend.length, () => schuelerAbweichendeAngaben.length).getFehler());
			return { kurs, schueler, schuelerAbweichend, schuelerAbweichendeAngaben, schuelerAndereKlassen, validation };
		});
	}

	/**
	 * Beschreibt, inwieweit Kursart und Wochenstunden in den Leistungsdaten vom Kurs abweichen.
	 *
	 * @param ld     die Leistungsdaten des Schülers in dem Kurs oder null
	 * @param kurs   der Kurs
	 *
	 * @returns die Beschreibung oder ein leerer Text, wenn die Angaben übereinstimmen
	 */
	private static getAbweichung(ld: KlassenUnterrichtLeistungsdaten | null, kurs: KursDaten): string {
		if (ld === null) {
			return "";
		}
		const result: string[] = [];
		if (!KlassenUnterrichtsdatenState.isKursartPassend(ld, kurs.kursartAllg)) {
			result.push(`${ld.kursart ?? ld.kursartAllg ?? "—"} statt ${kurs.kursartAllg}`);
		}
		if (ld.wochenstunden !== kurs.wochenstunden) {
			result.push(`${ld.wochenstunden} statt ${kurs.wochenstunden} Std.`);
		}
		return result.join(", ");
	}

	/**
	 * Gibt an, ob die Kursart der Leistungsdaten zu der allgemeinen Kursart des Kurses passt. E und G werden sowohl als allgemeine
	 * Kursarten als auch als spezielle Kursarten von DK verwendet, daher gelten beide Schreibweisen.
	 *
	 * @param ld            die Leistungsdaten
	 * @param kursartKurs   die allgemeine Kursart des Kurses, leer, falls keine eingetragen ist
	 *
	 * @returns true, wenn die Kursart passt oder beim Kurs keine eingetragen ist
	 */
	private static isKursartPassend(ld: KlassenUnterrichtLeistungsdaten, kursartKurs: string): boolean {
		if ((kursartKurs === "") || (ld.kursartAllg === kursartKurs)) {
			return true;
		}
		return (kursartKurs === "DK") ? ((ld.kursartAllg === "E") || (ld.kursartAllg === "G"))
			: ((ld.kursartAllg === "DK") && (ld.kursart === kursartKurs));
	}

}
