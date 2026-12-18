import { computed } from "vue";

import type { LaenderKatalogEintrag } from "@core/asd/data/schule/LaenderKatalogEintrag";
import { Laender } from "@core/asd/types/schule/Laender";
import { ValidatorIolIntKatalogOrteLand } from "@core/asd/validate/intKataloge/ValidatorIolIntKatalogOrteLand";
import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

import { ValidatorOrtOrtsname } from "~/components/schule/kataloge/orte/modelproxy/validation/ValidatorOrtOrtsname";
import { ValidatorOrtPlz } from "~/components/schule/kataloge/orte/modelproxy/validation/ValidatorOrtPlz";
import { ValidatorOrtPlzOrtsnameUnique } from "~/components/schule/kataloge/orte/modelproxy/validation/ValidatorOrtPlzOrtsnameUnique";

export class OrtModelProxy extends ModelProxy<OrtKatalogEintrag> {

	private readonly _schuleState = useSchuleState();

	/**
	 * Modelproxy für Orte
	 *
	 * @param data  			Lambda für den Zugriff auf Original-Daten
	 * @param alleOrte  		Lambda zur Liste aller orte
	 * @param patch 			Methode zum Patchen einzelner Attribute
	 */
	constructor(
		data: () => OrtKatalogEintrag,
		alleOrte: () => Iterable<OrtKatalogEintrag>,
		patch?: (data: Partial<OrtKatalogEintrag>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof OrtKatalogEintrag> = ['istSichtbar', 'idBundesland'];
		super({ data, patch, listOfAutopatchProps });

		this.addValidatoren(alleOrte);
		this.validate();
	}

	private addValidatoren(liste: () => Iterable<OrtKatalogEintrag>) {
		const kontext = this._schuleState.validatorKontext;

		// ortsname & plz
		this.addBlockingValidator(new ValidatorOrtOrtsname(() => this.proxy), "ortsname");
		this.addBlockingValidator(new ValidatorOrtPlzOrtsnameUnique(() => this.proxy, liste), "ortsname", "plz");
		this.addBlockingValidator(new ValidatorOrtPlz(() => this.proxy), "plz");

		// kreis
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.kreis, null, 3), "kreis");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.kreis, StringPattern.NO_WHITESPACES), "kreis");

		// idBundesland
		this.addValidator(new ValidatorIolIntKatalogOrteLand({ get: () => this.proxy.idBundesland }, kontext), "idBundesland");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
	}

	bundesland = computed<LaenderKatalogEintrag | null>({
		get: () => Laender.data().getEintragByID(this.proxy.idBundesland ?? -1) ?? null,
		set: (v: LaenderKatalogEintrag | null) => this.proxy.idBundesland = v?.id ?? null,
	});

}
