import { computed } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
import { ArrayList } from "@core/java/util/ArrayList";
import { Arrays } from "@core/java/util/Arrays";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringIsUniqueInList } from "@ui/validation/common/ValidatorStringIsUniqueInList";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

/**
 * Der ModelProxy für einen neuen Kurs, der beim Anlegen von Kursunterricht für eine Lehrkraft erstellt wird. Die
 * Prüfungen entsprechen denen beim Anlegen eines Kurses in der Kursverwaltung. Die Daten werden nicht gepatcht,
 * sondern gesammelt über {@link proxy} abgerufen.
 */
export class LehrerUnterrichtKursNeuModelProxy extends ModelProxy<KursDaten> {

	/** Die Funktion, welche die vorhandenen Kurse des Schuljahresabschnitts liefert */
	private readonly _kurse: () => Iterable<KursDaten>;

	/**
	 * Erstellt einen neuen ModelProxy.
	 *
	 * @param data    Zugriff auf die Ausgangsdaten
	 * @param kurse   die Funktion, welche die vorhandenen Kurse des Schuljahresabschnitts liefert
	 */
	public constructor(data: () => KursDaten, kurse: () => Iterable<KursDaten>) {
		super({ data });
		this._kurse = kurse;
		this.addValidatoren();
		this.validate();
	}

	// Bestimmt die Kurse, unter denen das Kürzel eindeutig sein muss. Ein Kurs ohne Jahrgang ist jahrgangsübergreifend und zählt zu allen Jahrgängen
	private getKurseMitGemeinsamemJahrgang(): KursDaten[] {
		const idJahrgaenge = this.proxy.idJahrgaenge;
		return [...this._kurse()].filter(kurs =>
			idJahrgaenge.isEmpty() || kurs.idJahrgaenge.isEmpty() || [...kurs.idJahrgaenge].some(id => idJahrgaenge.contains(id)));
	}

	private addValidatoren(): void {
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.kuerzel), "kuerzel");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.kuerzel, null, 20), "kuerzel");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.kuerzel, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "kuerzel");
		this.addBlockingValidator(new ValidatorStringIsUniqueInList<KursDaten>(
			() => this.proxy,
			(data: KursDaten) => data.id,
			(data: KursDaten) => data.kuerzel,
			() => this.getKurseMitGemeinsamemJahrgang(),
			false
		), "kuerzel", "idJahrgaenge");
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.idFach <= 0) ? null : this.proxy.idFach), "idFach");
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.kursartAllg === "") ? null : this.proxy.kursartAllg), "kursartAllg");
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.wochenstunden), "wochenstunden");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wochenstunden, 0, 40), "wochenstunden");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.bezeichnungZeugnis, null, 130), "bezeichnungZeugnis");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.bezeichnungZeugnis, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES),
			"bezeichnungZeugnis");
	}

	/** Das Fach aus dem Fächerkatalog der Schule */
	public fach = computed<FachDaten | null>({
		get: () => useFaecherState().faecher.byId.get(this.proxy.idFach) ?? null,
		set: (value) => this.proxy.idFach = value?.id ?? 0,
	});

	/** Die Jahrgänge aus dem Jahrgangskatalog der Schule */
	public jahrgaenge = computed<JahrgangsDaten[]>({
		get: () => Array.from(this.proxy.idJahrgaenge, id => useJahrgaengeState().jahrgaenge.byId.get(id)).filter(j => j !== undefined),
		set: (value) => {
			const liste = new ArrayList<number>();
			for (const j of value) {
				liste.add(j.id);
			}
			this.proxy.idJahrgaenge = liste;
		},
	});

	/** Die allgemeine Kursart, ein leerer Wert wird als null dargestellt */
	public kursartAllg = computed<string | null>({
		get: () => (this.proxy.kursartAllg === "") ? null : this.proxy.kursartAllg,
		set: (value) => this.proxy.kursartAllg = value ?? "",
	});

	/** Die Schienen des Kurses, sie werden sortiert gespeichert */
	public schienen = computed<number[]>({
		get: () => [...this.proxy.schienen],
		set: (value) => this.proxy.schienen = Arrays.asList([...value].sort((a, b) => a - b)),
	});

	/** Die Fortschreibungsart des Kurses */
	public fortschreibungsart = computed<KursFortschreibungsart | null>({
		get: () => KursFortschreibungsart.fromID(this.proxy.idKursFortschreibungsart),
		set: (value) => {
			if (value !== null) {
				this.proxy.idKursFortschreibungsart = value.id;
			}
		},
	});

}
