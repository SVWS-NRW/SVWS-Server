import { computed } from "vue";

import type { KlassenartKatalogEintrag } from "@core/asd/data/klassen/KlassenartKatalogEintrag";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { OrganisationsformKatalogEintrag } from "@core/asd/data/schule/OrganisationsformKatalogEintrag";
import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { KlassenStatistikGesamt } from "@core/asd/data/statistik/KlassenStatistikGesamt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
import { Pruefungsordnung } from "@core/asd/types/schule/Pruefungsordnung";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import { ValidatorKa00KlassenAbkuerzung } from "@core/asd/validate/klassen/ValidatorKa00KlassenAbkuerzung";
import { ValidatorKa10KlassenAbkuerzung } from "@core/asd/validate/klassen/ValidatorKa10KlassenAbkuerzung";
import { ValidatorKa11KlassenAbkuerzung } from "@core/asd/validate/klassen/ValidatorKa11KlassenAbkuerzung";
import { ValidatorKaKlassenAbkuerzung } from "@core/asd/validate/klassen/ValidatorKaKlassenAbkuerzung";
import { ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet } from "@core/asd/validate/klassen/ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet";
import { ValidatorKkKlassenKlassenart } from "@core/asd/validate/klassen/ValidatorKkKlassenKlassenart";
import { ValidatorKl10KlassenKlassenleitung } from "@core/asd/validate/klassen/ValidatorKl10KlassenKlassenleitung";
import { ValidatorKllKlassenKlassenleitungslisteLehrkraft } from "@core/asd/validate/klassen/ValidatorKllKlassenKlassenleitungslisteLehrkraft";
import { ValidatorKoaKlassenOrganisationsformAllgemeinbildend } from "@core/asd/validate/klassen/ValidatorKoaKlassenOrganisationsformAllgemeinbildend";
import { ValidatorKobKlassenOrganisationsformBerufsbildend } from "@core/asd/validate/klassen/ValidatorKobKlassenOrganisationsformBerufsbildend";
import { ValidatorKowKlassenOrganisationsformWeiterbildung } from "@core/asd/validate/klassen/ValidatorKowKlassenOrganisationsformWeiterbildung";
import { ValidatorKsKlassenSchulgliederung } from "@core/asd/validate/klassen/ValidatorKsKlassenSchulgliederung";
import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { PruefungsordnungUtils } from "@core/core/utils/schule/PruefungsordnungUtils";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringIsUniqueInList } from "@ui/validation/common/ValidatorStringIsUniqueInList";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { ValidatorPruefungsordnung } from "@ui/validation/ValidatorPruefungsordnung";

import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

/**
 * Der spezielle ModelProxy für die Klassen-Daten
 */
export class KlassenDatenModelProxy extends ModelProxy<KlassenDaten> {

	/** Die Auswahl für jahrgangsübergreifende Klassen (JU), bei denen kein Jahrgang gesetzt ist */
	private static readonly JAHRGANGSUEBERGREIFEND: JahrgangsDaten = Object.assign(new JahrgangsDaten(), { id: -1, sortierung: -1 });

	private readonly _klassenState = useKlassenAuswahlState();
	private readonly _abschnittState = useAbschnittState();
	private readonly _schuleState = useSchuleState();

	/**
	 * Erstellt einen ModelProxy für das Core-DTO KlassenDaten.
	 *
	 * @param data                   Lambda für den Zugriff auf die Original-Daten
	 * @param klassen                Lambda für die Liste aller Klassen des Abschnitts, ggf. inklusive der eigenen Klasse
	 * @param patch                  ggf. die Methode zum Patchen einzelner Attribute, sofern das automatische Patchen
	 *                               bei Änderungen gewünscht ist
	 */
	constructor(
		data: () => KlassenDaten,
		klassen: () => Iterable<KlassenListeEintrag>,
		patch?: (data: Partial<KlassenDaten>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof KlassenDaten> = ["idJahrgang", "parallelitaet", "teilstandort", "idVorgaengerklasse",
			"idFolgeklasse", "idSchulgliederung", "idFachklasse", "idKlassenart", "idBerufsbildendOrganisationsform", "idAllgemeinbildendOrganisationsform",
			"idWeiterbildungOrganisationsform", "noteneingabeGesperrt", "verwendungAnkreuzkompetenzen", "beginnSommersemester",
			"istReformpaedagogik", "istJva", "pruefungsordnung", "klassenLeitungen"];
		super({ data, patch: (patch === undefined) ? undefined : async (patchData) => {
			const isPatched = await patch(patchData);
			if (!isPatched) {
				this.discardFolgeaenderungen();
			}
			return isPatched;
		}, listOfAutopatchProps });

		this.addValidatoren(klassen);
		this.addAsdValidatoren(klassen);

		this.validate();
	}

	private addValidatoren(klassen: () => Iterable<KlassenListeEintrag>) {
		// kuerzel
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.kuerzel),
			[ValidatorKa00KlassenAbkuerzung], "kuerzel");
		this.addBlockingValidatorAsd(new ValidatorStringLength(() => this.proxy.kuerzel, null, 15),
			[ValidatorKa11KlassenAbkuerzung], "kuerzel");
		this.addBlockingValidatorAsd(new ValidatorStringIsUniqueInList<KlassenDaten | KlassenListeEintrag>(
			() => this.proxy,
			(data) => data.id,
			(data) => data.kuerzel,
			klassen,
			true
		),
		[ValidatorKa10KlassenAbkuerzung], "kuerzel");

		// beschreibung
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.beschreibung, 1, 150), "beschreibung");

		// sortierung
		this.addBlockingValidator(new ValidatorInputRequired((): number => this.proxy.sortierung), "sortierung");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");

		// pruefungsordnung
		this.addBlockingValidator(new ValidatorPruefungsordnung(
			() => this.proxy.pruefungsordnung,
			() => this._abschnittState.auswahl.schuljahr,
			() => this._schuleState.schulform,
			() => this.statistikGliederung.value,
			() => this.statistikJahrgang.value
		), "pruefungsordnung", "idSchulgliederung", "idJahrgang");
	}

	private addAsdValidatoren(klassen: () => Iterable<KlassenListeEintrag>) {
		const kontext = this._schuleState.validatorKontext;

		// kuerzel
		this.addValidator(new ValidatorKaKlassenAbkuerzung(
			{ get: () => this.proxy.kuerzel },
			{ get: () => this.getKuerzelAllerKlassen(klassen) },
			kontext
		), "kuerzel");

		// idSchulgliederung
		this.addValidator(new ValidatorKsKlassenSchulgliederung(
			{ get: () => this.proxy.idSchulgliederung },
			kontext
		), "idSchulgliederung");

		// idJahrgang und parallelitaet: Die Kombination aus Jahrgang und Parallelität der Klasse darf nur einmal vorkommen.
		// Bei Schulformen ohne Parallelität (BK und SB) entfällt die Prüfung.
		if (this._klassenState.mitParallelitaet) {
			this.addValidator(new ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet(
				{ get: () => this.getStatistikdatenAllerKlassen(klassen) },
				{ get: () => this.proxy.id },
				kontext
			), "idJahrgang", "parallelitaet");
			this.addValidator(new ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet(
				{ get: () => this.getStatistikdatenAllerKlassen(klassen) },
				{ get: () => this.proxy.id },
				kontext
			), "parallelitaet", "idJahrgang");
		}

		// idKlassenart: nur bei Schulformen, bei denen die Klassenart in der Oberfläche angezeigt wird
		// Die Prüfung gegen die Klassenarten der Schüler (KK20) erfolgt bei der Klassenart in den Lernabschnittsdaten der Schüler
		if (this.hatSchulformKlassenart()) {
			this.addValidator(new ValidatorKkKlassenKlassenart(
				{ get: () => this.proxy.idKlassenart },
				{ get: () => null },
				kontext
			), "idKlassenart");
		}

		// klassenLeitungen: mindestens eine Klassenleitung (KL) und nur statistikrelevante Lehrkräfte (KLL)
		this.addValidator(new ValidatorKl10KlassenKlassenleitung(
			{ get: () => this.proxy.klassenLeitungen },
			kontext
		), "klassenLeitungen");
		this.addValidator(this.createValidatorKlassenleitungLehrkraft(() => this.proxy.klassenLeitungen), "klassenLeitungen");

		// Organisationsformen
		this.addValidator(new ValidatorKoaKlassenOrganisationsformAllgemeinbildend(
			{ get: () => this.proxy.idAllgemeinbildendOrganisationsform },
			kontext
		), "idAllgemeinbildendOrganisationsform");
		this.addValidator(new ValidatorKobKlassenOrganisationsformBerufsbildend(
			{ get: () => this.proxy.idBerufsbildendOrganisationsform },
			kontext
		), "idBerufsbildendOrganisationsform");
		this.addValidator(new ValidatorKowKlassenOrganisationsformWeiterbildung(
			{ get: () => this.proxy.idWeiterbildungOrganisationsform },
			kontext
		), "idWeiterbildungOrganisationsform");
	}

	/**
	 * Prüft, ob die Klassenart bei der Schulform der Schule gepflegt wird. Nur dann wird sie in der Oberfläche angezeigt.
	 *
	 * @returns true, falls die Schule allgemeinbildend oder ein Weiterbildungskolleg ist
	 */
	private hatSchulformKlassenart(): boolean {
		return this._schuleState.schulform.istAllgemeinbildend() || this._schuleState.schulform.istWeiterbildung();
	}

	/**
	 * Liefert die Kürzel aller Klassen, wobei für die zu prüfende Klasse das aktuell eingegebene Kürzel statt des
	 * gespeicherten verwendet wird. Der ASD-Validator erwartet die Liste aller Klassen inklusive der geprüften.
	 *
	 * @param liste   die Liste der Klassen, ggf. inklusive der zu prüfenden Klasse
	 *
	 * @returns die Liste der Kürzel
	 */
	private getKuerzelAllerKlassen(liste: () => Iterable<KlassenListeEintrag>): List<string> {
		const kuerzel = new ArrayList<string>();
		for (const eintrag of liste()) {
			if (eintrag.id !== this.proxy.id) {
				kuerzel.add(eintrag.kuerzel);
			}
		}
		kuerzel.add(this.proxy.kuerzel);
		return kuerzel;
	}

	// Die Statistikdaten aller Klassen des Abschnitts mit Jahrgang und Parallelität, wobei für die eigene Klasse die aktuellen Daten verwendet werden
	private getStatistikdatenAllerKlassen(liste: () => Iterable<KlassenListeEintrag>): List<KlassenStatistikGesamt> {
		const statistikdaten = new ArrayList<KlassenStatistikGesamt>();
		for (const eintrag of liste()) {
			if (eintrag.id !== this.proxy.id) {
				statistikdaten.add(KlassenDatenModelProxy.toKlassenStatistikGesamt(eintrag.id, eintrag.idJahrgang, eintrag.parallelitaet));
			}
		}
		statistikdaten.add(KlassenDatenModelProxy.toKlassenStatistikGesamt(this.proxy.id, this.proxy.idJahrgang, this.proxy.parallelitaet));
		return statistikdaten;
	}

	private static toKlassenStatistikGesamt(id: number, idJahrgang: number | null, parallelitaet: string | null): KlassenStatistikGesamt {
		const daten = new KlassenStatistikGesamt();
		daten.id = id;
		daten.idJahrgang = idJahrgang;
		daten.parallelitaet = parallelitaet;
		return daten;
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
		get: () => (this.proxy.idFachklasse === null) ? null : this._klassenState.fachklassen.get(this.proxy.idFachklasse),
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
		for (const fk of this._klassenState.fachklassen.list()) {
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
		const idJahrgangStatistik = (id === null) ? null : (this._klassenState.jahrgaenge.get(id)?.idJahrgangStatistik ?? null);
		return Jahrgaenge.data().getWertByIDOrNull(idJahrgangStatistik);
	});

	/**
	 * Die Kürzel der Prüfungsordnungen für die Auswahl, passend zu Schulform, Schulgliederung, Jahrgang, Klassenart und Fachklasse
	 * der Klasse (siehe PruefungsordnungUtils.getAuswahl). Ein davon abweichender Bestandswert wird ergänzt, damit er angezeigt
	 * werden kann. Er wird von der Validierung als unzulässig markiert.
	 */
	pruefungsordnungen = computed<string[]>(() => {
		const schuljahr = this._abschnittState.auswahl.schuljahr;
		const klassenart = Klassenart.data().getWertByIDOrNull(this.proxy.idKlassenart);
		const idFachklasseStatistik = (this.proxy.idFachklasse === null) ? null : (this._klassenState.fachklassen.get(this.proxy.idFachklasse)?.idFachklasse ?? null);
		const fachklasse = Fachklasse.data().getWertByIDOrNull(idFachklasseStatistik)?.daten(schuljahr) ?? null;
		const result = [...PruefungsordnungUtils.getAuswahl(schuljahr, this._schuleState.schulform, this.statistikGliederung.value,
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

	/**
	 * Prüft eine einzelne Klassenleitung mit dem ASD-Validator KLL, damit dessen Fehler in der Zeile der Lehrkraft angezeigt
	 * werden können. Die Prüfung aller Klassenleitungen erfolgt am Attribut klassenLeitungen.
	 *
	 * @param idLehrer   die ID der Lehrkraft der Klassenleitung
	 *
	 * @returns die Fehler zu der Klassenleitung
	 */
	public getFehlerKlassenleitung(idLehrer: number): List<ValidatorFehler> {
		const validator = this.createValidatorKlassenleitungLehrkraft(() => ArrayList.of(idLehrer));
		validator.run();
		return validator.getFehler();
	}

	/**
	 * Erzeugt den ASD-Validator KLL, der prüft, ob die Lehrkräfte der Klassenleitungen für die Statistik relevant sind. Da die
	 * Statistikrelevanz nur den heutigen Stand der Lehrkraft wiedergibt, wird nur im aktuellen Schuljahresabschnitt der Schule
	 * geprüft.
	 *
	 * @param klassenLeitungen   die Funktion für den Zugriff auf die IDs der zu prüfenden Lehrkräfte
	 *
	 * @returns der Validator
	 */
	private createValidatorKlassenleitungLehrkraft(klassenLeitungen: () => List<number>): ValidatorKllKlassenKlassenleitungslisteLehrkraft {
		return new ValidatorKllKlassenKlassenleitungslisteLehrkraft(
			{ get: () => this._abschnittState.istSchuljahresabschnittAktuell() ? klassenLeitungen() : new ArrayList<number>() },
			{ get: () => this.getIdsStatistikrelevanteLehrer() },
			this._schuleState.validatorKontext
		);
	}

	/**
	 * Liefert die IDs der Lehrkräfte der Schule, die für die Statistik relevant sind.
	 *
	 * @returns die Liste der IDs
	 */
	private getIdsStatistikrelevanteLehrer(): List<number> {
		const ids = new ArrayList<number>();
		for (const lehrer of this._klassenState.lehrer.list()) {
			if (lehrer.istRelevantFuerStatistik) {
				ids.add(lehrer.id);
			}
		}
		return ids;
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
			return (id === null) ? KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND : this._klassenState.jahrgaenge.get(id);
		},
		set: (value) => this.proxy.idJahrgang = (value === KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND) ? null : (value?.id ?? null),
	});
	jahrgaenge = computed<List<JahrgangsDaten>>(() => {
		const result = ArrayList.of(KlassenDatenModelProxy.JAHRGANGSUEBERGREIFEND);
		for (const jg of this._klassenState.jahrgaenge.list()) {
			if (jg.kuerzel !== "E3") { // Das dritte Jahr der Schuleingangsphase sollte nicht für einen Jahrgang einer Klasse verwendet werden, da es Schüler-spezifisch ist
				result.add(jg);
			}
		}
		return result;
	});

	vorgaengerklasse = computed<KlassenDatenMinimal | null>({
		get: () => {
			const id = this.proxy.idVorgaengerklasse;
			return (id === null) ? null : this._klassenState.klassenByIdVorabschnitt.get(id);
		},
		set: (value) => this.proxy.idVorgaengerklasse = value?.id ?? null,
	});

	folgeklasse = computed<KlassenDatenMinimal | null>({
		get: () => {
			const id = this.proxy.idFolgeklasse;
			return (id === null) ? null : this._klassenState.klassenByIdFolgeAbschnitt.get(id);
		},
		set: (value) => this.proxy.idFolgeklasse = value?.id ?? null,
	});

	kuerzelVorgaengerklasse = computed<string | null>(() => this.proxy.kuerzelVorgaengerklasse ?? '&nbsp;');
	kuerzelFolgeklasse = computed<string | null>(() => this.proxy.kuerzelFolgeklasse ?? '&nbsp;');

	listeFolgeklassen = computed<List<KlassenDatenMinimal>>(() => {
		const result = new ArrayList<KlassenDatenMinimal>();
		const idJahrgang = this.proxy.idJahrgang;
		if (idJahrgang === null) {
			for (const kl of this._klassenState.klassenByIdFolgeAbschnitt.list()) {
				result.add(kl);
			}
			return result;
		}
		const jg = this._klassenState.jahrgaenge.get(idJahrgang);
		if (jg === null) {
			return result;
		}
		const tmpJg = (jg.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jg.idJahrgangStatistik);
		if (tmpJg === null) {
			return result;
		}
		let schulgliederung: Schulgliederung | null;
		if (jg.idSchulgliederung === null) {
			schulgliederung = Schulgliederung.getDefault(this._schuleState.schulform);
		} else {
			schulgliederung = Schulgliederung.data().getWertByIDOrNull(jg.idSchulgliederung);
		}
		for (const kl of this._klassenState.klassenByIdFolgeAbschnitt.list()) {
			if (kl.idJahrgang === null) {
				result.add(kl); // Jahrgangunabhängige Klassen können als Vorgängerklassen vorkommen
			} else {
				const jgKl = this._klassenState.jahrgaenge.get(kl.idJahrgang);
				const tmpJgKl = (jgKl === null) || (jgKl.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jgKl.idJahrgangStatistik);
				if (tmpJgKl === null) {
					continue;
				}
				if (tmpJgKl.isNachfolgerVon(this._abschnittState.auswahl.schuljahr, tmpJg, this._schuleState.schulform, schulgliederung)) {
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
			for (const kl of this._klassenState.klassenByIdVorabschnitt.list()) {
				result.add(kl);
			}
			return result;
		}
		const jg = this._klassenState.jahrgaenge.get(idJahrgang);
		if (jg === null) {
			return result;
		}
		const tmpJg = (jg.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jg.idJahrgangStatistik);
		if (tmpJg === null) {
			return result;
		}
		let schulgliederung: Schulgliederung | null;
		if (jg.idSchulgliederung === null) {
			schulgliederung = Schulgliederung.getDefault(this._schuleState.schulform);
		} else {
			schulgliederung = Schulgliederung.data().getWertByIDOrNull(jg.idSchulgliederung);
		}
		for (const kl of this._klassenState.klassenByIdVorabschnitt.list()) {
			if (kl.idJahrgang === null) {
				result.add(kl); // Jahrgangunabhängige Klassen können als Vorgängerklassen vorkommen
			} else {
				const jgKl = this._klassenState.jahrgaenge.get(kl.idJahrgang);
				const tmpJgKl = (jgKl === null) || (jgKl.idJahrgangStatistik === null) ? null : Jahrgaenge.data().getWertByIDOrNull(jgKl.idJahrgangStatistik);
				if (tmpJgKl === null) {
					continue;
				}
				if (tmpJgKl.isVorgaengerVon(this._abschnittState.auswahl.schuljahr, tmpJg, this._schuleState.schulform, schulgliederung)) {
					result.add(kl);
				}
			}
		}
		return result;
	});
}
