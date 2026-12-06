import type { SchuleSchulgliederung } from "@core/asd/data/schule/SchuleSchulgliederung";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ModelProxy } from "@ui/model/ModelProxy";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

/**
 * Der ModelProxy für das Hinzufügen und Bearbeiten einer Schulgliederung der Schule.
 */
export class SchuleSchulgliederungModelProxy extends ModelProxy<SchuleSchulgliederung> {

	/**
	 * Erstellt einen neuen ModelProxy.
	 *
	 * @param data    die Schulgliederung der Schule
	 * @param patch   die Methode zum Patchen, nur beim Bearbeiten einer vorhandenen Schulgliederung
	 */
	public constructor(data: () => SchuleSchulgliederung, patch?: (data: Partial<SchuleSchulgliederung>) => Promise<boolean>) {
		super({ data, patch });
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
		this.validate();
	}

}
