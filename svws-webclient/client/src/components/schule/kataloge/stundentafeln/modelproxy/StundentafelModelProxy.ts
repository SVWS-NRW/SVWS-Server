import { computed } from "vue";

import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { ModelProxy } from "@ui/model/ModelProxy";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

import { ValidatorStundentafelBezeichnung } from "~/components/schule/kataloge/stundentafeln/modelproxy/validation/ValidatorStundentafelBezeichnung";
import { ValidatorStundentafelBezeichnungUnique } from "~/components/schule/kataloge/stundentafeln/modelproxy/validation/ValidatorStundentafelBezeichnungUnique";

/**
 * ModelProxy für eine Stundentafel.
 */
export class StundentafelModelProxy extends ModelProxy<Stundentafel> {

	/**
	 * ModelProxy für eine Stundentafel.
	 *
	 * @param data            Lambda für den Zugriff auf die Original-Daten
	 * @param stundentafeln   Lambda für die Stundentafeln, mit denen auf doppelte Bezeichnungen geprüft wird
	 * @param patch           Methode zum Patchen einzelner Attribute
	 */
	public constructor(data: () => Stundentafel, stundentafeln: () => Iterable<Stundentafel>, patch?: (data: Partial<Stundentafel>) => Promise<boolean>) {
		const listOfAutopatchProps: Iterable<keyof Stundentafel> = ["istSichtbar", "idSchulgliederung", "idFachklasse"];
		super({ data, patch, listOfAutopatchProps });
		this.addValidatoren(stundentafeln);
		this.validate();
	}

	private addValidatoren(stundentafeln: () => Iterable<Stundentafel>): void {
		// bezeichnung
		this.addBlockingValidator(new ValidatorStundentafelBezeichnung(() => this.proxy), "bezeichnung");
		this.addValidator(new ValidatorStundentafelBezeichnungUnique(() => this.proxy, stundentafeln), "bezeichnung", "idSchulgliederung", "idFachklasse");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, null), "sortierung");
	}

	/** Die Schulgliederung einer jahrgangsübergreifenden Stundentafel, null bei allen Schulgliederungen */
	public schulgliederung = computed<SchulgliederungKatalogEintrag | null>({
		get: () => (this.proxy.idSchulgliederung === null) ? null : Schulgliederung.data().getEintragByID(this.proxy.idSchulgliederung),
		set: (value: SchulgliederungKatalogEintrag | null) => this.proxy.idSchulgliederung = value?.id ?? null,
	});

}
