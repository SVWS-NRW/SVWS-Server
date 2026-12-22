import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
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
		// Fach, Kursart und Fortschreibungsart
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.idFach), "idFach");
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.kursartAllg), "kursartAllg");
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.idKursFortschreibungsart), "idKursFortschreibungsart");

		// Wochenstunden
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.wochenstunden), "wochenstunden");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.wochenstunden, 0, 40), "wochenstunden");
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.wochenstundenLehrer), "wochenstundenLehrer");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.wochenstundenLehrer, 0, null), "wochenstundenLehrer");

		// Sortierung
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.sortierung), "sortierung");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");

		// Zeugnisbezeichnung
		record.addBlockingValidator(new ValidatorStringLength(() => record.proxy.bezeichnungZeugnis, null, 130), "bezeichnungZeugnis");
		record.addBlockingValidator(new ValidatorStringMatchesPattern(() => record.proxy.bezeichnungZeugnis, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "bezeichnungZeugnis");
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
