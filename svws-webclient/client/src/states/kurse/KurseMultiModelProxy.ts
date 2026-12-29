import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { LehrerStatistikGesamt } from "@core/asd/data/statistik/LehrerStatistikGesamt";
import { Fach } from "@core/asd/types/fach/Fach";
import { ValidatorUf00UnterrichtsverteilungsdatenFach } from "@core/asd/validate/kurse/ValidatorUf00UnterrichtsverteilungsdatenFach";
import { ValidatorUfUnterrichtsverteilungsdatenFach } from "@core/asd/validate/kurse/ValidatorUfUnterrichtsverteilungsdatenFach";
import { ValidatorUk00UnterrichtsverteilungsdatenKursart } from "@core/asd/validate/kurse/ValidatorUk00UnterrichtsverteilungsdatenKursart";
import { ValidatorUkUnterrichtsverteilungsdatenKursart } from "@core/asd/validate/kurse/ValidatorUkUnterrichtsverteilungsdatenKursart";
import { ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft } from "@core/asd/validate/kurse/ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft";
import { ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden } from "@core/asd/validate/kurse/ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden";
import { ValidatorUw00UnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUw00UnterrichtsverteilungsdatenWochenstunden";
import { ValidatorUw10UnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUw10UnterrichtsverteilungsdatenWochenstunden";
import { ValidatorUwUnterrichtsverteilungsdatenWochenstunden } from "@core/asd/validate/kurse/ValidatorUwUnterrichtsverteilungsdatenWochenstunden";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

import { getKursarten } from "~/utils/helfer";

import { useKurseAuswahlState } from "./KurseAuswahlState";

/**
 * Der {@link MultiModelProxy} für die Daten der Kurse der Mehrfachauswahl. Es gelten die Validatoren der Einzelansicht.
 * Jahrgänge, Schienen und zusätzliche Lehrkräfte sind Listen und daher nicht enthalten.
 */
export class KurseMultiModelProxy extends MultiModelProxy<KursDaten> {

	/** Die ID für ein Fach, dessen Statistik-Kürzel keinem Fach des Core-Types zugeordnet werden kann. Der ASD-Validator UF meldet es als unzulässig. */
	private static readonly ID_FACH_STATISTIK_UNBEKANNT = -1;

	/** Die Mapper für Attribute, die eine individuelle Aufbereitung in der UI benötigen */
	private static readonly DISPLAY_MAPPERS = new Map<keyof KursDaten, (value: any) => any>([
		["istSichtbar", MultiModelProxy.booleanDisplayMapper],
		["istEpochalunterricht", MultiModelProxy.booleanDisplayMapper],
		["idFach", (id: number) => useKurseAuswahlState().faecher.get(id)?.kuerzel ?? "Keine Daten"],
		["kursartAllg", (kuerzel: string) => KurseMultiModelProxy.getKursartText(kuerzel)],
		["idKursFortschreibungsart", (id: number) => KursFortschreibungsart.fromID(id)?.beschreibung],
		["idLehrer", (id: number) => useKurseAuswahlState().lehrer.get(id)?.kuerzel ?? "Keine Daten"],
		["bezeichnungZeugnis", (value: string) => (value === "") ? "Keine Daten" : value],
		["schulnummer", (schulnummer: number) => KurseMultiModelProxy.getSchulnummerText(schulnummer)],
	]);

	/** Die Bezeichnungen der Attribute, z.B. für die Hinweise zu Fehlern der Validierung */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof KursDaten, string>([
		["idFach", "Fach"],
		["kursartAllg", "Kursart"],
		["wochenstunden", "Wochenstunden des Kurses"],
		["bezeichnungZeugnis", "Zeugnisbezeichnung"],
		["idKursFortschreibungsart", "Fortschreibungsart"],
		["sortierung", "Sortierung"],
		["wochenstundenLehrer", "Wochenstunden der Lehrkraft"],
		["istSichtbar", "Ist sichtbar"],
		["schulnummer", "Schulnummer (Kooperation)"],
		["istEpochalunterricht", "Epochalunterricht"],
		["idLehrer", "Lehrkraft"],
	]);

	/** Bestimmt den Anzeigetext zu der Schulnummer eines Kurses */
	private static getSchulnummerText(schulnummer: number): string {
		const schule = useKurseAuswahlState().schulen.get(schulnummer);
		return (schule === null) ? "Keine Daten" : useKurseAuswahlState().getSchuleText(schule);
	}

	/** Bestimmt den Anzeigetext zu dem Kürzel einer allgemeinen Kursart */
	private static getKursartText(kuerzel: string): string {
		return (kuerzel === "") ? "Keine Daten" : `${kuerzel} (${getKursarten(useSchuleState().schuljahr).get(kuerzel) ?? "???"})`;
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config   die Konfiguration des Proxies
	 */
	public constructor(config: MultiModelProxyConfiguration<KursDaten>) {
		super({ ...config, displayMappers: KurseMultiModelProxy.DISPLAY_MAPPERS, attributBezeichnungen: KurseMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN });
	}

	protected override addValidatoren(record: MultiModelProxyRecord<KursDaten>): void {
		this.addBlockingValidatoren(record);
		this.addAsdValidatoren(record);
	}

	// Die blockierenden Validatoren. Prüft ein ASD-Validator dieselbe Regel, so wird dessen Meldung angezeigt.
	private addBlockingValidatoren(record: MultiModelProxyRecord<KursDaten>): void {
		// Fach, Kursart und Fortschreibungsart
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => (record.proxy.idFach === 0) ? null : record.proxy.idFach),
			[ValidatorUf00UnterrichtsverteilungsdatenFach], "idFach");
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.kursartAllg),
			[ValidatorUk00UnterrichtsverteilungsdatenKursart], "kursartAllg");
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.idKursFortschreibungsart), "idKursFortschreibungsart");

		// Wochenstunden
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.wochenstunden),
			[ValidatorUw00UnterrichtsverteilungsdatenWochenstunden], "wochenstunden");
		record.addBlockingValidatorAsd(new ValidatorNumberRange(() => record.proxy.wochenstunden, 0, 40),
			[ValidatorUw10UnterrichtsverteilungsdatenWochenstunden], "wochenstunden");
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.getWochenstundenLehrer(record.proxy)),
			[ValidatorUlw00UnterrichtsverteilungsdatenLehrkraefteWochenstunden], "wochenstundenLehrer", "idLehrer");
		record.addBlockingValidatorAsd(new ValidatorNumberRange(() => this.getWochenstundenLehrer(record.proxy), 0, null),
			[ValidatorUlw10UnterrichtsverteilungsdatenLehrkraefteWochenstunden], "wochenstundenLehrer", "idLehrer");

		// Sortierung
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.sortierung), "sortierung");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");

		// Zeugnisbezeichnung
		record.addBlockingValidator(new ValidatorStringLength(() => record.proxy.bezeichnungZeugnis, null, 130), "bezeichnungZeugnis");
		record.addBlockingValidator(new ValidatorStringMatchesPattern(() => record.proxy.bezeichnungZeugnis, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "bezeichnungZeugnis");
	}

	// Die ASD-Validatoren der Unterrichtsverteilungsdaten. Sie blockieren das Speichern nicht.
	private addAsdValidatoren(record: MultiModelProxyRecord<KursDaten>): void {
		const kontext = useSchuleState().validatorKontext;

		record.addValidator(new ValidatorUfUnterrichtsverteilungsdatenFach(
			{ get: () => this.getIdFachStatistik(record.proxy) },
			kontext
		), "idFach");
		record.addValidator(new ValidatorUkUnterrichtsverteilungsdatenKursart(
			{ get: () => record.proxy.idSchuljahresabschnitt },
			{ get: () => record.proxy.kursartAllg },
			kontext
		), "kursartAllg");
		record.addValidator(new ValidatorUwUnterrichtsverteilungsdatenWochenstunden(
			{ get: () => record.proxy.wochenstunden },
			kontext
		), "wochenstunden");
		record.addValidator(new ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft(
			{ get: () => record.proxy.idLehrer },
			{ get: () => this.getZulaessigeLehrerUll(record.proxy) },
			kontext
		), "idLehrer");
		record.addValidator(new ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden(
			{ get: () => this.getWochenstundenLehrer(record.proxy) },
			kontext
		), "wochenstundenLehrer", "idLehrer");
	}

	/**
	 * Bestimmt die ID des Faches im Core-Type Fach anhand des Statistik-Kürzels des Faches der Schule, so wie sie der ASD-Validator UF
	 * erwartet. Verwendet wird der Eintrag, der im Schuljahr des Kurses gültig ist, sonst der letzte Eintrag, damit der ASD-Validator ein
	 * nicht mehr gültiges Fach erkennt.
	 *
	 * @param kurs   der Kurs einschließlich der ausstehenden Änderungen
	 *
	 * @returns die ID des Faches im Core-Type, null, wenn kein Fach gesetzt ist
	 */
	private getIdFachStatistik(kurs: Readonly<KursDaten>): number | null {
		const fach = useKurseAuswahlState().faecher.get(kurs.idFach);
		if (fach === null) {
			return null;
		}
		const schuljahr = useAbschnittState().get(kurs.idSchuljahresabschnitt).schuljahr;
		const eintrag = Fach.data().getEintragBySchuljahrUndSchluessel(schuljahr, fach.kuerzelStatistik)
			?? Fach.data().getLastEintragBySchluesselOrNull(fach.kuerzelStatistik);
		return eintrag?.id ?? KurseMultiModelProxy.ID_FACH_STATISTIK_UNBEKANNT;
	}

	/**
	 * Liefert die Lehrkräfte, gegen die der ASD-Validator ULL die Lehrkraft des Kurses prüft. Da die Statistikrelevanz nur den heutigen
	 * Stand der Lehrkraft wiedergibt, sind dies nur im aktuellen Schuljahresabschnitt der Schule die statistikrelevanten Lehrkräfte. In
	 * anderen Abschnitten gilt die Lehrkraft des Kurses als zulässig, geprüft wird dann nur, ob eine Lehrkraft eingetragen ist. Gesetzt
	 * ist jeweils nur die ID, da der Validator nur diese prüft.
	 *
	 * @param kurs   der Kurs einschließlich der ausstehenden Änderungen
	 *
	 * @returns die Liste der Lehrkräfte
	 */
	private getZulaessigeLehrerUll(kurs: Readonly<KursDaten>): List<LehrerStatistikGesamt> {
		const ids = useAbschnittState().istSchuljahresabschnittAktuell()
			? [...useKurseAuswahlState().getIdsStatistikrelevanteLehrer()]
			: [kurs.idLehrer];
		return ArrayList.of(...ids
			.filter(id => id !== null)
			.map(id => Object.assign(new LehrerStatistikGesamt(), { id })));
	}

	/** Bestimmt die zu prüfenden Wochenstunden der Lehrkraft. Ohne Lehrkraft werden sie nicht geändert (siehe getPatch) und gelten daher als zulässig */
	private getWochenstundenLehrer(kurs: Readonly<KursDaten>): number {
		return (kurs.idLehrer === null) ? 0 : kurs.wochenstundenLehrer;
	}

	/**
	 * Bestimmt die Änderungen für einen Kurs. Wie in der Einzelansicht gibt es Wochenstunden der Lehrkraft nur, wenn der
	 * Kurs eine Lehrkraft hat, und beim Entfernen der Lehrkraft werden sie auf 0 gesetzt.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns die Änderungen, ggf. leer
	 */
	public getPatch(kurs: KursDaten): Partial<KursDaten> {
		const { wochenstundenLehrer, ...patch } = this.pending;
		if (patch.idLehrer === null) {
			return { ...patch, wochenstundenLehrer: 0 };
		}
		const hatLehrkraft = (patch.idLehrer ?? kurs.idLehrer) !== null;
		return (hatLehrkraft && (wochenstundenLehrer !== undefined)) ? { ...patch, wochenstundenLehrer } : patch;
	}

	/**
	 * Gibt die Anzahl der Kurse zurück, die unter Berücksichtigung der ausstehenden Änderung eine Lehrkraft haben.
	 *
	 * @returns die Anzahl
	 */
	public get countMitLehrkraft(): number {
		if (this.isPending("idLehrer")) {
			return (this.pending.idLehrer === null) ? 0 : this.count;
		}
		return this.count - (this.valueCounts("idLehrer").get(null) ?? 0);
	}

	public istSichtbar = this.attribute({ attr: "istSichtbar", defaultValue: false });

	public istEpochalunterricht = this.attribute({ attr: "istEpochalunterricht", defaultValue: false });

	/** Das Fach als Katalogeintrag */
	public fach = this.attribute({
		attr: "idFach", defaultValue: null,
		fromPending: (id: number): FachDaten | null => useKurseAuswahlState().faecher.get(id),
		toPending: value => value?.id,
	});

	public kursartAllg = this.attribute({ attr: "kursartAllg", defaultValue: null, fromPending: (value: string): string | null => value, toPending: value => value ?? undefined });

	public wochenstunden = this.attribute({ attr: "wochenstunden", defaultValue: null, fromPending: (value: number): number | null => value, toPending: value => value ?? undefined, emptyRemovesPending: true });

	public bezeichnungZeugnis = this.attribute({ attr: "bezeichnungZeugnis", defaultValue: null, emptyRemovesPending: true });

	/** Die Fortschreibungsart als Core-Type */
	public fortschreibungsart = this.attribute({
		attr: "idKursFortschreibungsart", defaultValue: null,
		fromPending: (id: number): KursFortschreibungsart | null => KursFortschreibungsart.fromID(id),
		toPending: value => value?.id,
	});

	public sortierung = this.attribute({ attr: "sortierung", defaultValue: null, fromPending: (value: number): number | null => value, toPending: value => value ?? undefined, emptyRemovesPending: true });

	/** Die Schule, an der der Kurs stattfindet, als Katalogeintrag */
	public schule = this.attribute({
		attr: "schulnummer", defaultValue: null,
		fromPending: (schulnummer: number | null): SchulEintrag | null => (schulnummer === null) ? null : useKurseAuswahlState().schulen.get(schulnummer),
		toPending: value => (value === null) ? undefined : Number(value.schulnummerIntern),
	});

	/** Die Lehrkraft als Eintrag der Lehrerliste */
	public lehrer = this.attribute({
		attr: "idLehrer", defaultValue: null,
		fromPending: (id: number | null): LehrerListeEintrag | null => (id === null) ? null : useKurseAuswahlState().lehrer.get(id),
		toPending: value => value?.id,
	});

	public wochenstundenLehrer = this.attribute({ attr: "wochenstundenLehrer", defaultValue: null, fromPending: (value: number): number | null => value, toPending: value => value ?? undefined, emptyRemovesPending: true });

}
