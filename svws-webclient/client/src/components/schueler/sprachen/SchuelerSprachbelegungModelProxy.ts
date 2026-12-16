import { computed } from "vue";

import type { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { Sprachreferenzniveau } from "@core/asd/types/fach/Sprachreferenzniveau";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { ModelProxy } from "@ui/model/ModelProxy";


/**
 * Der spezielle ModelProxy für die Sprachbelegung
 */
export class SchuelerSprachbelegungModelProxy extends ModelProxy<Sprachbelegung> {

	private readonly _schuljahr: () => number;
	constructor(data: () => Sprachbelegung, schuljahr: () => number, patch: (data: Partial<Sprachbelegung>) => Promise<boolean>) {

		const listOfAutopatchProps: Iterable<keyof Sprachbelegung> = [
			"istNachweis",
			"belegungVonJahrgang", "belegungBisJahrgang",
			"hatGraecum", "hatHebraicum",
			"referenzniveau",
		];
		super({ data, patch, listOfAutopatchProps });

		this._schuljahr = schuljahr;

		this.validate();
	}

	belegungVonJahrgang = computed<Jahrgaenge | null>({
		get: () => {
			if (this.proxy.belegungVonJahrgang === null) {
				return null;
			} else {
				return Jahrgaenge.data().getWertBySchluessel(this.proxy.belegungVonJahrgang);
			}
		},
		set: (value) => {
			if (value === null) {
				this.proxy.belegungVonAbschnitt = null;
				this.proxy.belegungVonJahrgang = null;
				return;
			}

			const jahrgang = value.daten(this._schuljahr());
			if ((jahrgang?.schluessel === this.proxy.belegungBisJahrgang) && (this.proxy.belegungBisAbschnitt === 1)) {
				this.proxy.belegungVonAbschnitt = 1;
				void this.patch().then(_ => {
					this.proxy.belegungVonJahrgang = jahrgang.schluessel;
				});
			} else {
				this.proxy.belegungVonJahrgang = jahrgang?.schluessel ?? null;
			}
		},
	});

	belegungBisJahrgang = computed<Jahrgaenge | null>({
		get: () => {
			if (this.proxy.belegungBisJahrgang === null) {
				return null;
			} else {
				return Jahrgaenge.data().getWertBySchluessel(this.proxy.belegungBisJahrgang);
			}
		},
		set: (value) => {
			if (value === null) {
				this.proxy.belegungBisAbschnitt = null;
				this.proxy.belegungBisJahrgang = null;
				return;
			}

			const jahrgang = value.daten(this._schuljahr());
			if ((this.proxy.belegungVonJahrgang === jahrgang?.schluessel) && (this.proxy.belegungVonAbschnitt === 2)) {
				this.proxy.belegungBisAbschnitt = 2;
				void this.patch().then(_ => {
					this.proxy.belegungBisJahrgang = jahrgang.schluessel;
				});
			} else {
				this.proxy.belegungBisJahrgang = jahrgang?.schluessel ?? null;
			}
		},
	});

	referenzniveau = computed<Sprachreferenzniveau | null>({
		get: () => {
			if (this.proxy.referenzniveau === null) {
				return null;
			} else {
				return Sprachreferenzniveau.data().getWertBySchluessel(this.proxy.referenzniveau);
			}
		},
		set: (value) => {
			if (value === null) {
				this.proxy.referenzniveau = null;
				return;
			}
			const jahrgang = value.daten(this._schuljahr());
			this.proxy.referenzniveau = jahrgang?.schluessel ?? null;
		},
	});
}
