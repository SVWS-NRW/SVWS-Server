import { computed } from "vue";

import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { ValidatorKlassenKuerzel } from "@ui/validation/ValidatorKlassenKuerzel";

import type { KlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
import { schuleStateImpl } from "~/states/SchuleStateImpl";

/**
 * Der spezielle ModelProxy für die Klassen-Daten
 */
export class KlassenDatenModelProxy extends ModelProxy<KlassenDaten> {

	protected klassenState: KlassenAuswahlState = useKlassenAuswahlState();

	constructor(
		data: () => KlassenDaten,
		vorhanden: () => Iterable<KlassenListeEintrag>,
		listOfAutopatchProps?: Iterable<keyof KlassenDaten>,
		patch?: (data: Partial<KlassenDaten>) => Promise<boolean>) {
		super({ data, patch, listOfAutopatchProps });

		this.addValidator(new ValidatorKlassenKuerzel(() => this.proxy.kuerzel ?? null, vorhanden), "kuerzel");
		this.addValidator(new ValidatorStringLength(() => this.proxy.beschreibung, 1, 150), "beschreibung");
		this.addBlockingValidator(new ValidatorInputRequired((): number => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
		this.validate();
	}

	parallelitaet = computed<string | null>({
		get: () => this.proxy.parallelitaet ?? '---',
		set: (value) => this.proxy.parallelitaet = value,
	});

	schulgliederung = computed<Schulgliederung | null>({
		get: () => (this.proxy.idSchulgliederung === -1) ? null : Schulgliederung.data().getWertByIDOrNull(this.proxy.idSchulgliederung),
		set: (value) => this.proxy.idSchulgliederung = value?.daten(schuleStateImpl.schuljahr)?.id ?? -1,
	});
	schulgliederungen = computed(() => Schulgliederung.getBySchuljahrAndSchulform(schuleStateImpl.schuljahr, schuleStateImpl.schulform));

	fachklasse = computed<FachklasseEintrag | null>({
		get: () => (this.proxy.idFachklasse === null) ? null : this.klassenState.fachklassen.get(this.proxy.idFachklasse),
		set: (value) => this.proxy.idFachklasse = value?.id ?? null,
	});

	/**
	 * Die Fachklassen zur Auswahl: die sichtbaren Fachklassen des Katalogs, deren Schulgliederung der Schulgliederung der Klasse
	 * entspricht. Verglichen wird über das Kürzel, da die Historieneinträge abweichen können. Eine bereits gesetzte Fachklasse
	 * bleibt auswählbar, auch wenn sie nicht passt.
	 */
	fachklassen = computed<List<FachklasseEintrag>>(() => {
		const kuerzel = Schulgliederung.data().getEintragByID(this.proxy.idSchulgliederung)?.kuerzel ?? null;
		const result = new ArrayList<FachklasseEintrag>();
		for (const fk of this.klassenState.fachklassen.list()) {
			const kuerzelFachklasse = Schulgliederung.data().getEintragByID(fk.idSchulgliederung)?.kuerzel ?? null;
			if ((fk.id === this.proxy.idFachklasse) || (fk.istSichtbar && (kuerzel !== null) && (kuerzelFachklasse === kuerzel))) {
				result.add(fk);
			}
		}
		return result;
	});

	klassenart = computed<Klassenart | null>({
		get: () => ((this.proxy.idKlassenart === null) || (this.proxy.idKlassenart === -1)) ? null : Klassenart.data().getWertByIDOrNull(this.proxy.idKlassenart),
		set: (value) => this.proxy.idKlassenart = value?.daten(schuleStateImpl.schuljahr)?.id ?? -1,
	});

	klassenarten = computed(() => Klassenart.getBySchuljahrAndSchulform(schuleStateImpl.schuljahr, schuleStateImpl.schulform));

	organisationsformAllgemeinbildend = computed<AllgemeinbildendOrganisationsformen | null>({
		get: () => {
			const id = this.proxy.idAllgemeinbildendOrganisationsform;
			return (id === null) ? null : AllgemeinbildendOrganisationsformen.data().getWertByIDOrNull(id);
		},
		set: (value) => this.proxy.idAllgemeinbildendOrganisationsform = value?.daten(schuleStateImpl.schuljahr)?.id ?? null,
	});
	organisationsformenAllgemeinbildend = computed(() => AllgemeinbildendOrganisationsformen.values());

	organisationsformBerufsbildend = computed<BerufskollegOrganisationsformen | null>({
		get: () => {
			const id = this.proxy.idBerufsbildendOrganisationsform;
			return (id === null) ? null : BerufskollegOrganisationsformen.data().getWertByIDOrNull(id);
		},
		set: (value) => this.proxy.idBerufsbildendOrganisationsform = value?.daten(schuleStateImpl.schuljahr)?.id ?? null,
	});
	organisationsformenBerufsbildend = computed(() => BerufskollegOrganisationsformen.values());

	organisationsformWeiterbildend = computed<WeiterbildungskollegOrganisationsformen | null>({
		get: () => {
			const id = this.proxy.idWeiterbildungOrganisationsform;
			return (id === null) ? null : WeiterbildungskollegOrganisationsformen.data().getWertByIDOrNull(id);
		},
		set: (value) => this.proxy.idWeiterbildungOrganisationsform = value?.daten(schuleStateImpl.schuljahr)?.id ?? null,
	});
	organisationsformenWeiterbildend = computed(() => WeiterbildungskollegOrganisationsformen.values());

	jahrgang = computed<JahrgangsDaten | null>({
		get: () => {
			const id = this.proxy.idJahrgang;
			return (id === null) ? null : this.klassenState.jahrgaenge.get(id);
		},
		set: (value) => (this.proxy.idJahrgang = value?.id ?? null),
	});
	jahrgaenge = computed<List<JahrgangsDaten>>(() => {
		const result = new ArrayList<JahrgangsDaten>();
		for (const jg of this.klassenState.jahrgaenge.list()) {
			if (jg.kuerzel !== "E3") { // Das dritte Jahr der Schuleingangsphase sollte nicht für einen Jahrgang einer Klasse verwendet werden, da es Schüler-spezifisch ist
				result.add(jg);
			}
		}
		return result;
	});

	vorgaengerklasse = computed<KlassenDatenMinimal | null>({
		get: () => {
			const id = this.proxy.idVorgaengerklasse;
			return (id === null) ? null : this.klassenState.klassenByIdVorabschnitt.get(id);
		},
		set: (value) => this.proxy.idVorgaengerklasse = value?.id ?? null,
	});

	folgeklasse = computed<KlassenDatenMinimal | null>({
		get: () => {
			const id = this.proxy.idFolgeklasse;
			return (id === null) ? null : this.klassenState.klassenByIdFolgeAbschnitt.get(id);
		},
		set: (value) => this.proxy.idFolgeklasse = value?.id ?? null,
	});

	kuerzelVorgaengerklasse = computed<string | null>(() => this.proxy.kuerzelVorgaengerklasse ?? '&nbsp;');
	kuerzelFolgeklasse = computed<string | null>(() => this.proxy.kuerzelFolgeklasse ?? '&nbsp;');

	listeFolgeklassen = computed<List<KlassenDatenMinimal>>(() => {
		const result = new ArrayList<KlassenDatenMinimal>();
		const idJahrgang = this.proxy.idJahrgang;
		if (idJahrgang === null) {
			for (const kl of this.klassenState.klassenByIdFolgeAbschnitt.list()) {
				result.add(kl);
			}
			return result;
		}
		const jg = this.klassenState.jahrgaenge.get(idJahrgang);
		if (jg === null) {
			return result;
		}
		const tmpJg = (jg.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jg.idJahrgangStatistik);
		if (tmpJg === null) {
			return result;
		}
		let schulgliederung: Schulgliederung | null;
		if (jg.idSchulgliederung === null) {
			schulgliederung = Schulgliederung.getDefault(schuleStateImpl.schulform);
		} else {
			schulgliederung = Schulgliederung.data().getWertByIDOrNull(jg.idSchulgliederung);
		}
		for (const kl of this.klassenState.klassenByIdFolgeAbschnitt.list()) {
			if (kl.idJahrgang === null) {
				result.add(kl); // Jahrgangunabhängige Klassen können als Vorgängerklassen vorkommen
			} else {
				const jgKl = this.klassenState.jahrgaenge.get(kl.idJahrgang);
				const tmpJgKl = (jgKl === null) || (jgKl.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jgKl.idJahrgangStatistik);
				if (tmpJgKl === null) {
					continue;
				}
				if (tmpJgKl.isNachfolgerVon(schuleStateImpl.schuljahr, tmpJg, schuleStateImpl.schulform, schulgliederung)) {
					result.add(kl);
				}
			}
		}
		return result;
	});

	listeVorgaengerklassen = computed<List<KlassenDatenMinimal>>(() => {
		const result = new ArrayList<KlassenDatenMinimal>();
		const idJahrgang = this.proxy.idJahrgang;
		if (idJahrgang === null) {
			for (const kl of this.klassenState.klassenByIdVorabschnitt.list()) {
				result.add(kl);
			}
			return result;
		}
		const jg = this.klassenState.jahrgaenge.get(idJahrgang);
		if (jg === null) {
			return result;
		}
		const tmpJg = (jg.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jg.idJahrgangStatistik);
		if (tmpJg === null) {
			return result;
		}
		let schulgliederung: Schulgliederung | null;
		if (jg.idSchulgliederung === null) {
			schulgliederung = Schulgliederung.getDefault(schuleStateImpl.schulform);
		} else {
			schulgliederung = Schulgliederung.data().getWertByIDOrNull(jg.idSchulgliederung);
		}
		for (const kl of this.klassenState.klassenByIdVorabschnitt.list()) {
			if (kl.idJahrgang === null) {
				result.add(kl); // Jahrgangunabhängige Klassen können als Vorgängerklassen vorkommen
			} else {
				const jgKl = this.klassenState.jahrgaenge.get(kl.idJahrgang);
				const tmpJgKl = (jgKl === null) || (jgKl.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jgKl.idJahrgangStatistik);
				if (tmpJgKl === null) {
					continue;
				}
				if (tmpJgKl.isVorgaengerVon(schuleStateImpl.schuljahr, tmpJg, schuleStateImpl.schulform, schulgliederung)) {
					result.add(kl);
				}
			}
		}
		return result;
	});
}
