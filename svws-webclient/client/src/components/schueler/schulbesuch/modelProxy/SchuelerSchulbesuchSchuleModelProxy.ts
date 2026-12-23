import { computed } from "vue";

import type { JahrgaengeKatalogEintrag } from "@core/asd/data/jahrgang/JahrgaengeKatalogEintrag";
import type { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { AdressenUtils } from "@core/core/utils/AdressenUtils";
import { DateUtils } from "@core/core/utils/DateUtils";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { ValidatorDateStartEnd } from "@ui/validation/common/ValidatorDateStartEnd";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";

export class SchuelerSchulbesuchSchuleModelProxy extends ModelProxy<SchuelerSchulbesuchSchule> {

	private readonly schuljahr: () => number;
	private readonly herkunftschulenState = useHerkunftschulenState();

	constructor(
		data: () => SchuelerSchulbesuchSchule,
		schuljahr: () => number) {
		super({ data });
		this.schuljahr = schuljahr;
		this.addValidatoren();
		this.validate();
	}

	private addValidatoren() {
		// Schule
		this.addBlockingValidator(new ValidatorInputRequired(() => this.schule.value), "idSchule");

		// Ende des Schulbesuchs
		this.addBlockingValidator(new ValidatorDateStartEnd(
			() => this.proxy.datumVon,
			() => this.proxy.datumBis), "datumBis", "datumVon");
	}

	schule = computed<SchulEintrag | null>({
		get: () => this.herkunftschulenState.herkunftschulen.byId.get(this.proxy.idSchule ?? -1) ?? null,
		set: (v: SchulEintrag | null) => this.proxy.idSchule = v?.id ?? null,
	});

	adresseSchule = computed<string>(() => {
		if (!this.schule.value) {
			return '';
		}
		const strasse = AdressenUtils.combineStrasse(
			this.schule.value.strassenname,
			this.schule.value.hausnummer,
			this.schule.value.zusatzHausnummer
		);
		return strasse + ', ' + this.schule.value.plz + ' ' + this.schule.value.ort;
	});

	schulform = computed<Schulform | null>(() => this.herkunftschulenState.getSchulform(this.schule.value));

	/** Der Start des Schulbesuchs. Ohne Start oder wenn es ihn im Schuljahr des neuen Starts nicht gibt, wird der Jahrgang verworfen */
	datumVon = computed<string | null>({
		get: () => this.proxy.datumVon,
		set: (v: string | null) => {
			this.proxy.datumVon = v;
			const schuljahr = SchuelerSchulbesuchSchuleModelProxy.getSchuljahr(v);
			if ((this.proxy.jahrgangVon !== null) && ((schuljahr === null) || (Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(schuljahr, this.proxy.jahrgangVon) === null))) {
				this.proxy.jahrgangVon = null;
			}
		},
	});

	/**
	 * Das Ende des Schulbesuchs. Ohne Ende oder wenn es sie im Schuljahr des neuen Endes nicht gibt, werden der Jahrgang und die
	 * Schulgliederung verworfen
	 */
	datumBis = computed<string | null>({
		get: () => this.proxy.datumBis,
		set: (v: string | null) => {
			this.proxy.datumBis = v;
			const schuljahr = SchuelerSchulbesuchSchuleModelProxy.getSchuljahr(v);
			if ((this.proxy.jahrgangBis !== null) && ((schuljahr === null) || (Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(schuljahr, this.proxy.jahrgangBis) === null))) {
				this.proxy.jahrgangBis = null;
			}
			if ((this.proxy.schluesselSchulgliederung !== null)
				&& ((schuljahr === null) || (Schulgliederung.data().getEintragBySchuljahrUndSchluessel(schuljahr, this.proxy.schluesselSchulgliederung) === null))) {
				this.proxy.schluesselSchulgliederung = null;
			}
		},
	});

	/** Die Kataloge richten sich nach dem Schuljahr des Datums */
	private static getSchuljahr(datum: string | null): number | null {
		return (datum === null) ? null : DateUtils.getSchuljahrFromDateISO8601(datum);
	}

	jahrgangVon = computed<JahrgaengeKatalogEintrag | null>({
		get: () => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.jahrgangVon ?? '') ?? null,
		set: (v: JahrgaengeKatalogEintrag | null) => this.proxy.jahrgangVon = v?.schluessel ?? null,
	});

	jahrgangBis = computed<JahrgaengeKatalogEintrag | null>({
		get: () => Jahrgaenge.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.jahrgangBis ?? '') ?? null,
		set: (v: JahrgaengeKatalogEintrag | null) => this.proxy.jahrgangBis = v?.schluessel ?? null,
	});

	schulgliederung = computed<SchulgliederungKatalogEintrag | null>({
		get: () => Schulgliederung.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.schluesselSchulgliederung ?? '') ?? null,
		set: (v: SchulgliederungKatalogEintrag | null) => this.proxy.schluesselSchulgliederung = v?.schluessel ?? null,
	});


}
