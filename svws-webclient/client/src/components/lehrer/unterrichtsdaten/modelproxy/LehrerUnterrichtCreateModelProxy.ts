import { computed } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

/**
 * Der ModelProxy für die Eingaben beim Anlegen eines Unterrichts einer Lehrkraft für mehrere Schüler. Bei
 * Klassenunterricht sind Fach und in der Regel Kursart erforderlich, bei Kursunterricht bestimmt der Kurs Fach, Kursart und
 * Wochenstunden. Die Daten werden nicht gepatcht, sondern gesammelt über {@link proxy} abgerufen.
 */
export class LehrerUnterrichtCreateModelProxy extends ModelProxy<LehrerUnterrichtCreateRequest> {

	/** Die Funktion, welche das Schuljahr liefert, für das die Kursart bestimmt wird */
	private readonly _schuljahr: () => number;

	/**
	 * Erstellt einen neuen ModelProxy.
	 *
	 * @param data                     Zugriff auf die Ausgangsdaten
	 * @param schuljahr                die Funktion, welche das Schuljahr liefert
	 * @param istKursartErforderlich   true, wenn bei Klassenunterricht eine Kursart angegeben werden muss
	 */
	public constructor(data: () => LehrerUnterrichtCreateRequest, schuljahr: () => number, istKursartErforderlich: boolean = true) {
		super({ data });
		this._schuljahr = schuljahr;
		this.addValidatoren(istKursartErforderlich);
		this.setInactiveValidators();
		this.validate();
	}

	private addValidatoren(istKursartErforderlich: boolean): void {
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.idFach < 0) ? null : this.proxy.idFach), "idFach");
		if (istKursartErforderlich) {
			this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.kursart), "kursart");
		}
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wochenstunden, 0, 40), "wochenstunden");
	}

	// Bei Kursunterricht bestimmt der Kurs die Kursart, sie wird daher nicht geprüft
	private setInactiveValidators(): void {
		if (this.proxy.idKurs === null) {
			this.enableValidation("kursart");
		} else {
			this.disableValidation("kursart");
		}
	}

	/**
	 * Setzt den Kurs für Kursunterricht oder entfernt ihn. Der Kurs bestimmt Fach und Wochenstunden, die Kursart wird
	 * aus dem Kurs übernommen.
	 *
	 * @param kurs   der Kurs oder null für Klassenunterricht
	 */
	public setKurs(kurs: KursDaten | null): void {
		this.proxy.idKurs = kurs?.id ?? null;
		this.proxy.idFach = kurs?.idFach ?? -1;
		this.proxy.kursart = null;
		this.proxy.wochenstunden = kurs?.wochenstunden ?? 0;
		this.setInactiveValidators();
		this.validate();
	}

	/** Das Fach aus dem Fächerkatalog der Schule */
	public fach = computed<FachDaten | null>({
		get: () => useFaecherState().faecher.byId.get(this.proxy.idFach) ?? null,
		set: (value) => this.proxy.idFach = value?.id ?? -1,
	});

	/** Die Kursart, gespeichert wird ihr Kürzel im Schuljahr */
	public kursart = computed<ZulaessigeKursart | null>({
		get: () => (this.proxy.kursart === null) ? null : ZulaessigeKursart.data().getWertByKuerzel(this.proxy.kursart),
		set: (value) => this.proxy.kursart = value?.daten(this._schuljahr())?.kuerzel ?? null,
	});

}
