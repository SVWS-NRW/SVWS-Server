import { computed } from "vue";

import type { FoerderschwerpunktKatalogEintrag } from "@core/asd/data/schule/FoerderschwerpunktKatalogEintrag";
import { Foerderschwerpunkt } from "@core/asd/types/schule/Foerderschwerpunkt";
import { ValidatorIfa00IntKatalogFoerderschwerpunkteAsdKatalog } from "@core/asd/validate/intKataloge/ValidatorIfa00IntKatalogFoerderschwerpunkteAsdKatalog";
import { ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog } from "@core/asd/validate/intKataloge/ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog";
import type { FoerderschwerpunktEintrag } from "@core/core/data/schule/FoerderschwerpunktEintrag";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useSchuleState } from "@ui/states/SchuleState";
import type { FoerderschwerpunkteListeManager } from "@ui/ui/manager/kataloge/FoerderschwerpunkteListeManager";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringIsUniqueInList } from "@ui/validation/common/ValidatorStringIsUniqueInList";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

/**
 * ModelProxy für Foerderschwerpunkte
 */
export class FoerderschwerpunkteModelProxy extends ModelProxy<FoerderschwerpunktEintrag> {

	private readonly _schuleState = useSchuleState();

	private readonly manager: () => FoerderschwerpunkteListeManager;

	/**
	 * ModelProxy für Foerderschwerpunkte
	 *
	 * @param data 				Lambda für den Zugriff auf die Original-Daten
	 * @param manager 			Manager
	 * @param patch 			Methode zum Patchen einzelner Attribute
	 */
	constructor(
		data: () => FoerderschwerpunktEintrag,
		manager: () => FoerderschwerpunkteListeManager,
		patch?: (data: Partial<FoerderschwerpunktEintrag>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof FoerderschwerpunktEintrag> = ['istSichtbar', 'kuerzelStatistik'];
		super({ data, patch, listOfAutopatchProps });
		this.manager = manager;
		this.addValidatoren();
		this.validate();
	}

	private addValidatoren() {
		const kontext = this._schuleState.validatorKontext;

		this.addBlockingValidator(new ValidatorStringIsUniqueInList(
			() => this.proxy,
			(data: FoerderschwerpunktEintrag) => data.id,
			(data: FoerderschwerpunktEintrag) => data.bezeichnung,
			() => this.manager().liste.list(),
			false
		), 'bezeichnung');
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.bezeichnung, null, 50), 'bezeichnung');
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.bezeichnung), 'bezeichnung');
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.bezeichnung, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), 'bezeichnung');

		// asd
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.kuerzelStatistik),
			[ValidatorIfa00IntKatalogFoerderschwerpunkteAsdKatalog], "kuerzelStatistik");
		this.addValidator(new ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog(
			{ get: () => this.getIdFoerderschwerpunktStatistik(kontext.getSchuljahr()) },
			kontext
		), "kuerzelStatistik");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
	}

	/**
	 * Ermittelt die ID des Statistik-Eintrags zum Kürzel. Bevorzugt wird der im Schuljahr gültige Eintrag,
	 * damit der Validator auch einen im Schuljahr ungültigen Eintrag erkennen kann, wird ansonsten der letzte Eintrag verwendet.
	 *
	 * @param schuljahr   das Schuljahr, in dem der Eintrag gültig sein soll
	 *
	 * @returns die ID oder null, wenn das Kürzel unbekannt ist
	 */
	private getIdFoerderschwerpunktStatistik(schuljahr: number): number | null {
		const eintrag = Foerderschwerpunkt.data().getEintragBySchuljahrUndSchluessel(schuljahr, this.proxy.kuerzelStatistik)
			?? Foerderschwerpunkt.data().getLastEintragBySchluesselOrNull(this.proxy.kuerzelStatistik);
		return eintrag?.id ?? null;
	}

	foerderschwerpunkt = computed<FoerderschwerpunktKatalogEintrag | null>({
		get: () => Foerderschwerpunkt.data().getEintragBySchuljahrUndSchluessel(this._schuleState.schuljahr, this.proxy.kuerzelStatistik),
		set: (v: FoerderschwerpunktKatalogEintrag | null) => this.proxy.kuerzelStatistik = v?.kuerzel ?? '',
	});

}
