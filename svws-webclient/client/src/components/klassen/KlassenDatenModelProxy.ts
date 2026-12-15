import { computed } from "vue";

import type { KlassenartKatalogEintrag } from "@core/asd/data/klassen/KlassenartKatalogEintrag";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { OrganisationsformKatalogEintrag } from "@core/asd/data/schule/OrganisationsformKatalogEintrag";
import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
import { Pruefungsordnung } from "@core/asd/types/schule/Pruefungsordnung";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { PruefungsordnungUtils } from "@core/core/utils/schule/PruefungsordnungUtils";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import type { AbschnittState } from "@ui/states/AbschnittState";
import { useAbschnittState } from "@ui/states/AbschnittState";
import type { SchuleState } from "@ui/states/SchuleState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { ValidatorKlassenKuerzel } from "@ui/validation/ValidatorKlassenKuerzel";
import { ValidatorPruefungsordnung } from "@ui/validation/ValidatorPruefungsordnung";

import type { KlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

/**
 * Der spezielle ModelProxy für die Klassen-Daten
 */
export class KlassenDatenModelProxy extends ModelProxy<KlassenDaten> {

	/** Die Auswahl für jahrgangsübergreifende Klassen (JU), bei denen kein Jahrgang gesetzt ist */
	private static readonly JAHRGANGSUEBERGREIFEND: JahrgangsDaten = Object.assign(new JahrgangsDaten(), { id: -1, sortierung: -1 });

	protected klassenState: KlassenAuswahlState = useKlassenAuswahlState();

	/** Maßgeblich ist das Schuljahr des ausgewählten Abschnitts, in dem die Klassen definiert sind */
	protected abschnittState: AbschnittState = useAbschnittState();

	protected schuleState: SchuleState = useSchuleState();

	constructor(
		data: () => KlassenDaten,
		vorhanden: () => Iterable<KlassenListeEintrag>,
		listOfAutopatchProps?: Iterable<keyof KlassenDaten>,
		patch?: (data: Partial<KlassenDaten>) => Promise<boolean>) {
		super({ data, patch: (patch === undefined) ? undefined : async (patchData) => {
			const isPatched = await patch(patchData);
			if (!isPatched) {
				this.discardFolgeaenderungen();
			}
			return isPatched;
		}, listOfAutopatchProps });

		this.addValidator(new ValidatorKlassenKuerzel(() => this.proxy.kuerzel ?? null, vorhanden), "kuerzel");
		this.addValidator(new ValidatorStringLength(() => this.proxy.beschreibung, 1, 150), "beschreibung");
		this.addBlockingValidator(new ValidatorInputRequired((): number => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
		this.addValidator(new ValidatorPruefungsordnung(() => this.proxy.pruefungsordnung, () => this.abschnittState.auswahl.schuljahr,
			() => this.schuleState.schulform, () => this.statistikGliederung.value, () => this.statistikJahrgang.value), "pruefungsordnung");
		this.validate();
	}

	// Nimmt die Änderungen zurück, deren Übernahme in die Lernabschnitte abgelehnt wurde. Andere ausstehende Änderungen bleiben erhalten
	private discardFolgeaenderungen(): void {
		const { idJahrgang, idSchulgliederung, idFachklasse, idKlassenart, idAllgemeinbildendOrganisationsform, idBerufsbildendOrganisationsform,
			idWeiterbildungOrganisationsform, istReformpaedagogik, pruefungsordnung, ...pending } = this.pending;
		this.pending = pending;
	}

	parallelitaet = computed<string | null>({
		get: () => this.proxy.parallelitaet ?? '---',
		set: (value) => this.proxy.parallelitaet = (value === '---') ? null : value,
	});

	/** Das Adressmerkmal des Teilstandortes */
	teilstandort = computed<string | null>({
		get: () => (this.proxy.teilstandort === "") ? null : this.proxy.teilstandort,
		set: (value) => this.proxy.teilstandort = value ?? "",
	});

	schulgliederung = computed<SchulgliederungKatalogEintrag | null>({
		get: () => Schulgliederung.data().getEintragByID(this.proxy.idSchulgliederung),
		set: (value) => this.proxy.idSchulgliederung = value?.id ?? -1,
	});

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

	/** Die Schulgliederung der Klasse als Core-Type-Wert */
	private readonly statistikGliederung = computed<Schulgliederung | null>(() => Schulgliederung.data().getWertByIDOrNull(this.proxy.idSchulgliederung));

	/** Der Statistik-Jahrgang des Jahrgangs der Klasse als Core-Type-Wert oder null bei einer jahrgangsübergreifenden Klasse */
	private readonly statistikJahrgang = computed<Jahrgaenge | null>(() => {
		const id = this.proxy.idJahrgang;
		const idJahrgangStatistik = (id === null) ? null : (this.klassenState.jahrgaenge.get(id)?.idJahrgangStatistik ?? null);
		return Jahrgaenge.data().getWertByIDOrNull(idJahrgangStatistik);
	});

	/**
	 * Die Kürzel der Prüfungsordnungen für die Auswahl, passend zu Schulform, Schulgliederung, Jahrgang, Klassenart und Fachklasse
	 * der Klasse (siehe PruefungsordnungUtils.getAuswahl). Ein davon abweichender Bestandswert wird ergänzt, damit er angezeigt
	 * werden kann. Er wird von der Validierung als unzulässig markiert.
	 */
	pruefungsordnungen = computed<string[]>(() => {
		const schuljahr = this.abschnittState.auswahl.schuljahr;
		const klassenart = Klassenart.data().getWertByIDOrNull(this.proxy.idKlassenart);
		const idFachklasseStatistik = (this.proxy.idFachklasse === null) ? null : (this.klassenState.fachklassen.get(this.proxy.idFachklasse)?.idFachklasse ?? null);
		const fachklasse = Fachklasse.data().getWertByIDOrNull(idFachklasseStatistik)?.daten(schuljahr) ?? null;
		const result = [...PruefungsordnungUtils.getAuswahl(schuljahr, this.schuleState.schulform, this.statistikGliederung.value,
			this.statistikJahrgang.value, klassenart, fachklasse)];
		const aktuell = this.proxy.pruefungsordnung;
		if ((aktuell !== null) && !result.includes(aktuell)) {
			result.push(aktuell);
		}
		return result;
	});

	/**
	 * Gibt den Anzeigetext zu dem Kürzel einer Prüfungsordnung zurück: das Kürzel und, sofern es einem Eintrag des Core-Types
	 * zugeordnet werden kann, dessen Text.
	 *
	 * @param kuerzel   das Kürzel der Prüfungsordnung
	 *
	 * @returns der Anzeigetext
	 */
	public getPruefungsordnungText(kuerzel: string): string {
		const eintrag = Pruefungsordnung.getEintragByKuerzelSchild(kuerzel);
		return (eintrag === null) ? kuerzel : `${kuerzel} (${eintrag.text})`;
	}

	klassenart = computed<KlassenartKatalogEintrag | null>({
		get: () => Klassenart.data().getEintragByID(this.proxy.idKlassenart),
		set: (value) => this.proxy.idKlassenart = value?.id ?? -1,
	});

	organisationsformAllgemeinbildend = computed<OrganisationsformKatalogEintrag | null>({
		get: () => AllgemeinbildendOrganisationsformen.data().getEintragByID(this.proxy.idAllgemeinbildendOrganisationsform),
		set: (value) => this.proxy.idAllgemeinbildendOrganisationsform = value?.id ?? null,
	});

	organisationsformBerufsbildend = computed<OrganisationsformKatalogEintrag | null>({
		get: () => BerufskollegOrganisationsformen.data().getEintragByID(this.proxy.idBerufsbildendOrganisationsform),
		set: (value) => this.proxy.idBerufsbildendOrganisationsform = value?.id ?? null,
	});

	organisationsformWeiterbildend = computed<OrganisationsformKatalogEintrag | null>({
		get: () => WeiterbildungskollegOrganisationsformen.data().getEintragByID(this.proxy.idWeiterbildungOrganisationsform),
		set: (value) => this.proxy.idWeiterbildungOrganisationsform = value?.id ?? null,
	});

	jahrgang = computed<JahrgangsDaten | null>({
		get: () => {
			const id = this.proxy.idJahrgang;
			return (id === null) ? KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND : this.klassenState.jahrgaenge.get(id);
		},
		set: (value) => this.proxy.idJahrgang = (value === KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND) ? null : (value?.id ?? null),
	});
	jahrgaenge = computed<List<JahrgangsDaten>>(() => {
		const result = ArrayList.of(KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND);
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
			schulgliederung = Schulgliederung.getDefault(this.schuleState.schulform);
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
				if (tmpJgKl.isNachfolgerVon(this.abschnittState.auswahl.schuljahr, tmpJg, this.schuleState.schulform, schulgliederung)) {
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
			schulgliederung = Schulgliederung.getDefault(this.schuleState.schulform);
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
				if (tmpJgKl.isVorgaengerVon(this.abschnittState.auswahl.schuljahr, tmpJg, this.schuleState.schulform, schulgliederung)) {
					result.add(kl);
				}
			}
		}
		return result;
	});
}
