import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { ModelProxy } from "@ui/model/ModelProxy";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

/**
 * ModelProxy für ein Fach einer Stundentafel. Änderungen werden nicht automatisch, sondern erst über
 * {@link patch} gespeichert.
 */
export class StundentafelFachModelProxy extends ModelProxy<StundentafelFach> {

	/**
	 * ModelProxy für ein Fach einer Stundentafel.
	 *
	 * @param data    Lambda für den Zugriff auf die Original-Daten
	 * @param patch   Methode zum Patchen der geänderten Attribute
	 */
	public constructor(data: () => StundentafelFach, patch?: (data: Partial<StundentafelFach>) => Promise<boolean>) {
		super({ data, patch });
		this.addValidatoren();
		this.validate();
	}

	private addValidatoren(): void {
		// idFach: Ein neues Fach hat noch kein Fach (-1)
		this.addBlockingValidator(new ValidatorInputRequired(() => (this.proxy.idFach < 0) ? null : this.proxy.idFach), "idFach");

		// wochenstunden
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.wochenstunden), "wochenstunden");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wochenstunden, 0, 999), "wochenstunden");

		// gewichtungAllgemeinbildend
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.gewichtungAllgemeinbildend), "gewichtungAllgemeinbildend");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.gewichtungAllgemeinbildend, 0, 9), "gewichtungAllgemeinbildend");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, null), "sortierung");
	}

}
