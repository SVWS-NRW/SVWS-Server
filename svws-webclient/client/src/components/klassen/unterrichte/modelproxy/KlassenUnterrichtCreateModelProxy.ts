import { computed } from "vue";

import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

/**
 * Der ModelProxy für die Eingaben beim Anlegen eines Klassenunterrichts einer Klasse. Die Lehrkraft ist optional. Die Daten werden nicht
 * gepatcht, sondern gesammelt über {@link proxy} abgerufen.
 */
export class KlassenUnterrichtCreateModelProxy extends ModelProxy<LehrerUnterrichtCreateRequest> {

	/** Die Funktion, welche das Schuljahr liefert, für das die Kursart bestimmt wird */
	private readonly _schuljahr: () => number;

	/**
	 * Erstellt einen neuen ModelProxy.
	 *
	 * @param data                     Zugriff auf die Ausgangsdaten
	 * @param schuljahr                die Funktion, welche das Schuljahr liefert
	 * @param istKursartErforderlich   true, wenn eine Kursart angegeben werden muss
	 */
	public constructor(data: () => LehrerUnterrichtCreateRequest, schuljahr: () => number, istKursartErforderlich: boolean) {
		super({ data });
		this._schuljahr = schuljahr;
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.idFach < 0) ? null : this.proxy.idFach), "idFach");
		if (istKursartErforderlich) {
			this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.kursart), "kursart");
		}
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wochenstunden, 0, 40), "wochenstunden");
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
