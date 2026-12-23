import { computed } from "vue";

import type { CoreTypeData } from "@core/asd/data/CoreTypeData";
import { Religion } from "@core/asd/types/schule/Religion";
import { ValidatorIka00IntKatalogKonfessionenAsdKatalog } from "@core/asd/validate/intKataloge/ValidatorIka00IntKatalogKonfessionenAsdKatalog";
import { ValidatorIkaIntKatalogKonfessionenAsdKatalog } from "@core/asd/validate/intKataloge/ValidatorIkaIntKatalogKonfessionenAsdKatalog";
import type { ReligionEintrag } from "@core/core/data/schule/ReligionEintrag";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

import { ValidatorKonfessionBezeichnung } from "~/components/schule/kataloge/konfessionen/modelproxy/validation/ValidatorKonfessionBezeichnung";

export class KonfessionModelProxy extends ModelProxy<ReligionEintrag> {

	private readonly _schuleState = useSchuleState();

	/**
	 * Modelproxy für Konfession
	 *
	 * @param data  			Lambda für den Zugriff auf Original-Daten
	 * @param alleKonfessionen 	Lambda zur Liste aller Konfessionen
	 * @param patch 			Methode zum Patchen einzelner Attribute
	 */
	constructor(
		data: () => ReligionEintrag,
		alleKonfessionen: () => Iterable<ReligionEintrag>,
		patch?: (data: Partial<ReligionEintrag>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof ReligionEintrag> = ["idReligion", "istSichtbar"];
		super({ data, patch, listOfAutopatchProps });

		this.addValidatoren(alleKonfessionen);
		this.validate();
	}

	private addValidatoren(liste: () => Iterable<ReligionEintrag>) {
		const kontext = this._schuleState.validatorKontext;

		// ASD-Religion
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.idReligion),
			[ValidatorIka00IntKatalogKonfessionenAsdKatalog], "idReligion");
		this.addValidator(new ValidatorIkaIntKatalogKonfessionenAsdKatalog(
			{ get: () => this.proxy.idReligion },
			kontext
		), "idReligion");

		// bezeichnung
		this.addBlockingValidator(new ValidatorKonfessionBezeichnung(() => this.proxy, liste), "bezeichnung");

		// bezeichnungZeugnis
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.bezeichnungZeugnis, null, 50), "bezeichnungZeugnis");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.bezeichnungZeugnis, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "bezeichnungZeugnis");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
	}

	selectedKonfession = computed<CoreTypeData | null>({
		get: () => Religion.data().getEintragByID(this.proxy.idReligion ?? -1),
		set: (value: CoreTypeData | null) => this.proxy.idReligion = value?.id ?? null,
	});

}
