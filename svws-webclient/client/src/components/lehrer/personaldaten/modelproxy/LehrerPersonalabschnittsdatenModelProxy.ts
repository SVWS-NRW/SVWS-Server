import { computed, watch } from "vue";

import type { LehrerBeschaeftigungsartKatalogEintrag } from "@core/asd/data/lehrer/LehrerBeschaeftigungsartKatalogEintrag";
import type { LehrerEinsatzstatusKatalogEintrag } from "@core/asd/data/lehrer/LehrerEinsatzstatusKatalogEintrag";
import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import type { LehrerRechtsverhaeltnisKatalogEintrag } from "@core/asd/data/lehrer/LehrerRechtsverhaeltnisKatalogEintrag";
import type { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
import { LehrerEinsatzstatus } from "@core/asd/types/lehrer/LehrerEinsatzstatus";
import { LehrerRechtsverhaeltnis } from "@core/asd/types/lehrer/LehrerRechtsverhaeltnis";
import { ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart } from "@core/asd/validate/lehrer/ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart";
import { ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart } from "@core/asd/validate/lehrer/ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart";
import { ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll } from "@core/asd/validate/lehrer/ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll";
import { ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll } from "@core/asd/validate/lehrer/ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll";
import { ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis } from "@core/asd/validate/lehrer/ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis";
import { ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis } from "@core/asd/validate/lehrer/ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis";
import type { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

import { abschnittStateImpl } from "~/states/AbschnittStateImpl";
import { schuleStateImpl } from "~/states/SchuleStateImpl";

/**
 * Der spezielle ModelProxy für die Lehrerpersonalabschnittsdaten
 */
export class LehrerPersonalabschnittsdatenModelProxy extends ModelProxy<LehrerPersonalabschnittsdaten> {

	protected readonly stammdaten: () => LehrerStammdaten;
	protected readonly lehraemter: () => List<number>;

	/**
	 * Erstellt einen ModelProxy für das Core-DTO LehrerIndividualdaten.
	 *
	 * @param data               Zugriff auf die "Original"-Daten
	 * @param validatorKontext   der Validator-Kontext für die Nutzung in den ASD-Validatoren
	 * @param stammdaten         Zugriff auf die Stammdaten des Lehrers, z.B. für das Geburtsdatum
	 * @param patch              ggf. die Methode zum Patchen der einzelnen Attribute, sofern das automatische Patchen
	 *                           bei Änderungen gewünscht ist
	 * @param lehraemter         ggf. Zugriff auf die Liste der Lehramts-Katalog-IDs des Lehrers
	 */
	constructor(data: () => LehrerPersonalabschnittsdaten | null, validatorKontext: () => ValidatorKontext, stammdaten: () => LehrerStammdaten,
		patch?: (data: Partial<LehrerPersonalabschnittsdaten>) => Promise<boolean>, lehraemter?: () => List<number>) {
		const daten = () => {
			const tmp = data();
			if (tmp !== null) {
				return tmp;
			}
			// Erstelle Pseudo-Daten, die für die Validierung genutzt werden
			const pseudo = new LehrerPersonalabschnittsdaten();
			pseudo.id = -1;
			pseudo.idLehrer = stammdaten().id;
			pseudo.idSchuljahresabschnitt = abschnittStateImpl.auswahl.id;
			return pseudo;
		};
		const listOfAutopatchProps: Iterable<keyof LehrerPersonalabschnittsdaten> = ["idRechtsverhaeltnis", "idBeschaeftigungsart", "idEinsatzstatus", "stammschulnummer"];
		super({ data: daten, patch, listOfAutopatchProps });

		this.stammdaten = stammdaten;
		this.lehraemter = lehraemter ?? (() => new ArrayList<number>());
		this.addValidatoren(validatorKontext);
		this.validate();

		// Die Lehrämter gehören nicht zu den Abschnittsdaten, daher wird bei einer Änderung neu validiert
		watch(this.lehraemter, () => this.validate());
	}

	private addValidatoren(validatorKontext: () => ValidatorKontext) {
		// Rechtsverhältnis
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.idRechtsverhaeltnis),
			[ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis], "idRechtsverhaeltnis");
		this.addValidator(new ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.stammdaten().idStaatsangehoerigkeit },
			{ get: () => this.proxy.idRechtsverhaeltnis },
			{ get: () => this.stammdaten().geburtsdatum },
			{ get: () => this.lehraemter() },
			validatorKontext()), "idRechtsverhaeltnis", "pflichtstundensoll");

		// Beschäftigungsart
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.idBeschaeftigungsart),
			[ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart], "idBeschaeftigungsart");
		this.addValidator(new ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.proxy.idBeschaeftigungsart },
			{ get: () => this.proxy.idEinsatzstatus ?? -1 },
			{ get: () => this.proxy.pflichtstundensoll },
			validatorKontext()), "idBeschaeftigungsart");

		// Pflichtstundensoll
		this.addBlockingValidatorAsd(new ValidatorNumberRange(() => this.proxy.pflichtstundensoll, 0, null),
			[ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll], "pflichtstundensoll");
		this.addValidator(new ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(
			{ get: () => this.proxy.pflichtstundensoll },
			{ get: () => this.proxy.idEinsatzstatus },
			{ get: () => this.proxy.idBeschaeftigungsart },
			validatorKontext()), "pflichtstundensoll");

		// Einsatzstatus
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idEinsatzstatus), "idEinsatzstatus");

		// Stammschule
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.stammschulnummer), "stammschulnummer");

	}

	rechtsverhaeltnis = computed<LehrerRechtsverhaeltnisKatalogEintrag | null>({
		get: () => LehrerRechtsverhaeltnis.values().map(r => r.daten(schuleStateImpl.schuljahr) ?? undefined)
			.find(d => d?.id === this.proxy.idRechtsverhaeltnis) ?? null,
		set: (value) => this.proxy.idRechtsverhaeltnis = value?.id ?? null,
	});

	einsatzstatus = computed<LehrerEinsatzstatusKatalogEintrag | null>({
		get: () => (this.proxy.idEinsatzstatus === null) ? null : LehrerEinsatzstatus.data().getEintragByID(this.proxy.idEinsatzstatus),
		set: (value: LehrerEinsatzstatusKatalogEintrag | null) => this.proxy.idEinsatzstatus = value?.id ?? null,
	});

	beschaeftigungsart = computed<LehrerBeschaeftigungsartKatalogEintrag | null>({
		get: () => (this.proxy.idBeschaeftigungsart === null) ? null : LehrerBeschaeftigungsart.data().getEintragByID(this.proxy.idBeschaeftigungsart),
		set: (value: LehrerBeschaeftigungsartKatalogEintrag | null) => this.proxy.idBeschaeftigungsart = value?.id ?? null,
	});

}
