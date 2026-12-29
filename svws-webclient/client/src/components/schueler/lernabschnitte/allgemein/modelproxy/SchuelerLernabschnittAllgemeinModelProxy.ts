import { computed, watch } from "vue";

import type { BilingualeSpracheKatalogEintrag } from "@core/asd/data/fach/BilingualeSpracheKatalogEintrag";
import type { PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag } from "@core/asd/data/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag";
import type { KlassenartKatalogEintrag } from "@core/asd/data/klassen/KlassenartKatalogEintrag";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { BetreuungsartKatalogEintrag } from "@core/asd/data/schueler/BetreuungsartKatalogEintrag";
import type { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import type { OrganisationsformKatalogEintrag } from "@core/asd/data/schule/OrganisationsformKatalogEintrag";
import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { BilingualeSprache } from "@core/asd/types/fach/BilingualeSprache";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { PrimarstufeSchuleingangsphaseBesuchsjahre } from "@core/asd/types/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahre";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { Note } from "@core/asd/types/Note";
import { Betreuungsart } from "@core/asd/types/schueler/Betreuungsart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
import { Pruefungsordnung } from "@core/asd/types/schule/Pruefungsordnung";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import { ValidatorKk20KlassenKlassenart } from "@core/asd/validate/klassen/ValidatorKk20KlassenKlassenart";
import { ValidatorSlbSchuelerLernabschnittsdatenFachklassen } from "@core/asd/validate/schueler/ValidatorSlbSchuelerLernabschnittsdatenFachklassen";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import type { FoerderschwerpunktEintrag } from "@core/core/data/schule/FoerderschwerpunktEintrag";
import { PruefungsordnungUtils } from "@core/core/utils/schule/PruefungsordnungUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorDateStartEnd } from "@ui/validation/common/ValidatorDateStartEnd";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorPruefungsordnung } from "@ui/validation/ValidatorPruefungsordnung";

import { ValidatorSchuelerLernabschnittKlasseUndJahrgang } from "~/components/schueler/lernabschnitte/allgemein/modelproxy/validation/ValidatorSchuelerLernabschnittKlasseUndJahrgang";

export class SchuelerLernabschnittAllgemeinModelProxy extends ModelProxy<SchuelerLernabschnittsdaten> {

	private readonly lehrer: () => LehrerListeEintrag[];
	private readonly klassen: () => KlassenDaten[];
	private readonly jahrgaenge: () => JahrgangsDaten[];
	private readonly foerderschwerpunkte: () => FoerderschwerpunktEintrag[];
	private readonly fachklassen: () => FachklasseEintrag[];
	private readonly schuleState = useSchuleState();
	private readonly abschnittState = useAbschnittState();

	constructor(
		data: () => SchuelerLernabschnittsdaten,
		lehrer: () => LehrerListeEintrag[],
		klassen: () => KlassenDaten[],
		jahrgaenge: () => JahrgangsDaten[],
		foerderschwerpunkte: () => FoerderschwerpunktEintrag[],
		fachklassen: () => FachklasseEintrag[],
		patch?: (data: Partial<SchuelerLernabschnittsdaten>) => Promise<boolean>,
		listOfDisabledPropValidations: Iterable<keyof SchuelerLernabschnittsdaten> = []
	) {
		const listOfAutopatchProps: Iterable<keyof SchuelerLernabschnittsdaten> = [
			"klassenID", "jahrgangID", "tutorID", "sonderpaedagogeID",
			"idSchulgliederung", "idOrganisationsform", "idKlassenart",
			"bilingualerZweig", "foerderschwerpunkt1ID", "foerderschwerpunkt2ID",
			"hatAOSF", "hatAutismus", "hatSchwerbehinderungsNachweis",
			"hatZieldifferentenUnterricht", "datumAnfang", "datumEnde", "idEpJahre",
			"noteLernbereichNW", "noteLernbereichGSbzwAL", "idBetreuung", "pruefungsOrdnung", "fachklasseID",
		];
		super({ data, patch, listOfAutopatchProps, listOfDisabledPropValidations });
		this.lehrer = lehrer;
		this.klassen = klassen;
		this.jahrgaenge = jahrgaenge;
		this.foerderschwerpunkte = foerderschwerpunkte;
		this.fachklassen = fachklassen;

		this.addValidatoren();

		this.validate();

		// Nach dem Speichern der Fachklasse wird die statistische Fachklasse neu geladen, sodass erneut geprüft werden muss
		watch(this.idFachklasseStatistik, () => this.validate());
	}

	private addValidatoren() {
		this.addBlockingValidator(new ValidatorSchuelerLernabschnittKlasseUndJahrgang(
			() => this.proxy.klassenID,
			() => this.proxy.jahrgangID,
			this.klassen,
			this.jahrgaenge),
		"klassenID", "jahrgangID");
		this.addBlockingValidator(new ValidatorSchuelerLernabschnittKlasseUndJahrgang(
			() => this.proxy.klassenID,
			() => this.proxy.jahrgangID,
			this.klassen,
			this.jahrgaenge),
		"jahrgangID", "klassenID");
		this.addBlockingValidator(new ValidatorDateStartEnd(
			() => this.proxy.datumAnfang,
			() => this.proxy.datumEnde),
		"datumAnfang", "datumEnde");
		this.addBlockingValidator(new ValidatorDateStartEnd(
			() => this.proxy.datumAnfang,
			() => this.proxy.datumEnde),
		"datumEnde", "datumAnfang");
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idEpJahre), "idEpJahre");
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idSchulgliederung), "idSchulgliederung");
		// Die Prüfung der Prüfungsordnung hängt auch von Schulgliederung und Jahrgang ab und wird auch bei deren Änderung ausgeführt
		this.addValidator(new ValidatorPruefungsordnung(() => this.proxy.pruefungsOrdnung, () => this.schuljahr,
			() => this.schuleState.schulform, () => this.statistikGliederung.value, () => this.statistikJahrgang.value),
		"pruefungsOrdnung", "idSchulgliederung", "jahrgangID");
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idOrganisationsform), "idOrganisationsform");
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idKlassenart), "idKlassenart");
		// Ist der Schüler in einer Profilklasse, so muss auch die Klasse eine Profilklasse sein. Die Prüfung hängt daher auch von der Klasse ab
		// und erfolgt nur, wenn dem Schüler eine Klasse zugeordnet ist.
		this.addValidator(new ValidatorKk20KlassenKlassenart(
			{ get: () => this.klasse.value?.idKlassenart ?? null },
			{ get: () => ((this.klasse.value === null) || (this.proxy.idKlassenart === null)) ? null : ArrayList.of(this.proxy.idKlassenart) },
			this.schuleState.validatorKontext
		), "idKlassenart", "klassenID");
		// Die ASD-Prüfung der Fachklasse (SLB) erfolgt anhand der statistischen Fachklasse
		this.addValidator(new ValidatorSlbSchuelerLernabschnittsdatenFachklassen(
			{ get: () => this.proxy.schuljahresabschnitt },
			{ get: () => this.idFachklasseStatistik.value },
			this.schuleState.validatorKontext
		), "fachklasseID");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.noteLernbereichNW, 0, null), "noteLernbereichNW");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.noteLernbereichGSbzwAL, 0, null), "noteLernbereichGSbzwAL");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.fehlstundenGrenzwert, 0, null), "fehlstundenGrenzwert");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.fehlstundenGesamt, 0, null), "fehlstundenGesamt");
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.fehlstundenUnentschuldigt, 0, null), "fehlstundenUnentschuldigt");
	}

	/**
	 * Die Fachklasse wird bei einem Klassenwechsel zusammen mit der Klasse gespeichert. Ist der Wechsel gesperrt, so wird auch die
	 * Fachklasse zurückgehalten, damit nicht die bisherige Klasse mit der Fachklasse der neuen Klasse gespeichert wird.
	 *
	 * @param prop   das zu prüfende Attribut
	 *
	 * @returns true, wenn das Attribut gepatcht werden darf, und ansonsten false
	 */
	public override isValidForPatch(prop: keyof SchuelerLernabschnittsdaten): boolean {
		if ((prop === "fachklasseID") && this.istKlassenwechselGesperrt()) {
			return false;
		}
		return super.isValidForPatch(prop);
	}

	/**
	 * Gibt an, ob ein Klassenwechsel aussteht, der wegen eines blockierenden Fehlers nicht gespeichert werden kann. Passen Klasse und
	 * Jahrgang bereits im gespeicherten Lernabschnitt nicht zusammen, so ist dies kein Klassenwechsel.
	 *
	 * @returns true, wenn ein gesperrter Klassenwechsel aussteht, und ansonsten false
	 */
	private istKlassenwechselGesperrt(): boolean {
		return (this.pending.klassenID !== undefined) && !this.getBlockierendeFehler("klassenID").isEmpty();
	}

	/** Verwirft die ausstehende Fachklasse, wenn sie von der Klasse des ausstehenden Klassenwechsels stammt. */
	private verwerfeFachklasseDesKlassenwechsels(): void {
		const { fachklasseID, ...pending } = this.pending;
		if ((fachklasseID !== undefined) && (fachklasseID === this.klasse.value?.idFachklasse)) {
			this.pending = pending;
		}
	}

	/**
	 * Das Schuljahr des Lernabschnitts. Ist dessen Schuljahresabschnitt nicht bekannt, so wird das aktuelle Schuljahr der Schule verwendet.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return this.abschnittState.getOrNull(this.proxy.schuljahresabschnitt)?.schuljahr ?? this.schuleState.abschnitt.schuljahr;
	}

	/** Die Schulgliederung des Lernabschnitts als Core-Type-Wert. */
	private readonly statistikGliederung = computed<Schulgliederung | null>(() => Schulgliederung.data().getWertByIDOrNull(this.proxy.idSchulgliederung));

	/** Der Statistik-Jahrgang des Jahrgangs des Lernabschnitts als Core-Type-Wert. */
	private readonly statistikJahrgang = computed<Jahrgaenge | null>(() => {
		const idJahrgangStatistik = this.jahrgaenge().find(j => j.id === this.proxy.jahrgangID)?.idJahrgangStatistik ?? null;
		return Jahrgaenge.data().getWertByIDOrNull(idJahrgangStatistik);
	});

	/**
	 * Die Kürzel der Prüfungsordnungen für die Auswahl, passend zu Schulform, Schulgliederung, Jahrgang, Klassenart und Fachklasse
	 * des Lernabschnitts (siehe PruefungsordnungUtils.getAuswahl). Ein davon abweichender Bestandswert wird ergänzt, damit er
	 * angezeigt werden kann. Er wird von der Validierung als unzulässig markiert.
	 */
	pruefungsordnungen = computed<string[]>(() => {
		const schuljahr = this.schuljahr;
		const klassenart = Klassenart.data().getWertByIDOrNull(this.proxy.idKlassenart);
		const fachklasse = Fachklasse.data().getWertByIDOrNull(this.idFachklasseStatistik.value)?.daten(schuljahr) ?? null;
		const result = [...PruefungsordnungUtils.getAuswahl(schuljahr, this.schuleState.schulform, this.statistikGliederung.value,
			this.statistikJahrgang.value, klassenart, fachklasse)];
		const aktuell = this.proxy.pruefungsOrdnung;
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
		const text = Pruefungsordnung.getEintragByKuerzelSchild(kuerzel)?.text;
		return (text === undefined) ? kuerzel : `${kuerzel} (${text})`;
	}

	klasse = computed<KlassenDaten | null>({
		get: () => this.klassen().find(k => k.id === this.proxy.klassenID) ?? null,
		set: (v: KlassenDaten | null) => {
			const istGesperrt = this.istKlassenwechselGesperrt();
			if (istGesperrt) {
				this.verwerfeFachklasseDesKlassenwechsels();
			}
			const istRueckkehr = istGesperrt && (v?.id === this.data.klassenID);
			// Hat die neue Klasse eine Fachklasse, so wird diese im selben Patch übernommen, ansonsten bleibt die bisherige erhalten
			if ((v === null) || (v.idFachklasse === null) || istRueckkehr) {
				this.proxy.klassenID = v?.id ?? null;
				return;
			}
			void this.applyToPending({ klassenID: v.id, fachklasseID: v.idFachklasse });
		},
	});

	jahrgang = computed<JahrgangsDaten | null>({
		get: () => this.jahrgaenge().find(j => j.id === this.proxy.jahrgangID) ?? null,
		set: (v: JahrgangsDaten | null) => this.proxy.jahrgangID = v?.id ?? null,
	});

	epJahre = computed<PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag | null>({
		get: () => (this.proxy.idEpJahre === null) ?
			null
			: PrimarstufeSchuleingangsphaseBesuchsjahre.data().getWertByIDOrNull(this.proxy.idEpJahre)?.daten(this.schuljahr) ?? null,
		set: (v: PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag | null) => this.proxy.idEpJahre = v?.id ?? null,
	});

	tutor = computed<LehrerListeEintrag | null>({
		get: () => this.lehrer().find(l => l.id === this.proxy.tutorID) ?? null,
		set: (v: LehrerListeEintrag | null) => this.proxy.tutorID = v?.id ?? null,
	});

	fachklasse = computed<FachklasseEintrag | null>({
		get: () => this.fachklassen().find(fk => fk.id === this.proxy.fachklasseID) ?? null,
		set: (v: FachklasseEintrag | null) => this.proxy.fachklasseID = v?.id ?? null,
	});

	/**
	 * Die ID der statistischen Fachklasse. Bei der gespeicherten Fachklasse ist dies der Wert des Lernabschnitts, da er zu dessen Schuljahr
	 * passt. Der Katalog der Schule bezieht sich auf das aktuelle Schuljahr und wird nur bei einer noch nicht gespeicherten Fachklasse
	 * verwendet, damit die Auswahl der Prüfungsordnung nicht erst nach dem Speichern passt.
	 */
	private readonly idFachklasseStatistik = computed<number | null>(() => (this.proxy.fachklasseID === this.data.fachklasseID)
		? this.data.idFachklasseStatistik : (this.fachklasse.value?.idFachklasse ?? null));

	/**
	 * Die Fachklassen zur Auswahl: die sichtbaren Fachklassen, deren Schulgliederung der Schulgliederung des Lernabschnitts entspricht.
	 * Verglichen wird wie bei den Klassen über das Kürzel, da die Historieneinträge abweichen können. Eine bereits gesetzte Fachklasse
	 * bleibt auswählbar, auch wenn sie nicht passt.
	 */
	selectableFachklassen = computed<FachklasseEintrag[]>(() => {
		const kuerzel = Schulgliederung.data().getEintragByID(this.proxy.idSchulgliederung)?.kuerzel ?? null;
		return this.fachklassen().filter(fk => (fk.id === this.proxy.fachklasseID)
			|| (fk.istSichtbar && (kuerzel !== null) && (Schulgliederung.data().getEintragByID(fk.idSchulgliederung)?.kuerzel === kuerzel)));
	});

	sonderpaedagoge = computed<LehrerListeEintrag | null>({
		get: () => this.lehrer().find(l => l.id === this.proxy.sonderpaedagogeID) ?? null,
		set: (v: LehrerListeEintrag | null) => this.proxy.sonderpaedagogeID = v?.id ?? null,
	});

	foerderschwerpunkt = computed<FoerderschwerpunktEintrag | null>({
		get: () => this.foerderschwerpunkte().find(f => f.id === this.proxy.foerderschwerpunkt1ID) ?? null,
		set: (v: FoerderschwerpunktEintrag | null) => this.proxy.foerderschwerpunkt1ID = v?.id ?? null,
	});

	foerderschwerpunkt2 = computed<FoerderschwerpunktEintrag | null>({
		get: () => this.foerderschwerpunkte().find(f => f.id === this.proxy.foerderschwerpunkt2ID) ?? null,
		set: (v: FoerderschwerpunktEintrag | null) => this.proxy.foerderschwerpunkt2ID = v?.id ?? null,
	});

	klassenart = computed<KlassenartKatalogEintrag | null>({
		get: () => {
			const klassenart = Klassenart.data().getWertByIDOrNull(this.proxy.idKlassenart);
			if (klassenart?.hatSchulform(this.schuljahr, this.schuleState.schulform) !== true) {
				return null;
			}
			return Klassenart.data().getEintragBySchuljahrUndWert(this.schuljahr, klassenart);
		},
		set: (v: KlassenartKatalogEintrag | null) => this.proxy.idKlassenart = v?.id ?? null,
	});

	gliederung = computed<SchulgliederungKatalogEintrag | null>({
		get: () => {
			const schulgliederung = Schulgliederung.data().getWertByIDOrNull(this.proxy.idSchulgliederung);
			if (schulgliederung?.hatSchulform(this.schuljahr, this.schuleState.schulform) !== true) {
				return null;
			}
			return Schulgliederung.data().getEintragBySchuljahrUndWert(this.schuljahr, schulgliederung);
		},
		set: (v: SchulgliederungKatalogEintrag | null) => this.proxy.idSchulgliederung = v?.id ?? null,
	});

	betreuungsart = computed({
		get: () => {
			return Betreuungsart.data().getEintragByID(this.proxy.idBetreuung);
		},
		set: (v) => this.proxy.idBetreuung = v?.id ?? 1,
	});

	organisationsform = computed<OrganisationsformKatalogEintrag | null>({
		get: () => {
			const idOrga = this.proxy.idOrganisationsform;
			if (idOrga === null) {
				return null;
			}
			if (this.schuleState.schulform === Schulform.WB) {
				return WeiterbildungskollegOrganisationsformen.data().getWertByIDOrNull(idOrga)?.daten(this.schuljahr) ?? null;
			}
			if ((this.schuleState.schulform === Schulform.BK) || (this.schuleState.schulform === Schulform.SB)) {
				return BerufskollegOrganisationsformen.data().getWertByIDOrNull(idOrga)?.daten(this.schuljahr) ?? null;
			}
			return AllgemeinbildendOrganisationsformen.data().getWertByIDOrNull(idOrga)?.daten(this.schuljahr) ?? null;
		},
		set: (v: OrganisationsformKatalogEintrag | null) => this.proxy.idOrganisationsform = v?.id ?? null,
	});

	bilingualerZweig = computed<BilingualeSpracheKatalogEintrag | null>({
		get: () => {
			const sprache = BilingualeSprache.data().getWertByKuerzel(this.proxy.bilingualerZweig ?? "");
			if (sprache?.hatSchulform(this.schuljahr, this.schuleState.schulform) !== true) {
				return null;
			}
			return BilingualeSprache.data().getEintragBySchuljahrUndWert(this.schuljahr, sprache);
		},
		set: (v: BilingualeSpracheKatalogEintrag | null) => this.proxy.bilingualerZweig = v?.kuerzel ?? null,
	});

	betreuungsarten = computed<Iterable<BetreuungsartKatalogEintrag>>(() => {
		return [...Betreuungsart.data().getWerteBySchulform(this.schuleState.schulform)]
			.map(e => e.daten(this.schuljahr))
			.filter(e => e !== null);
	});

	organisationsformen = computed<Iterable<OrganisationsformKatalogEintrag>>(() => {
		if (this.schuleState.schulform === Schulform.WB) {
			return [...WeiterbildungskollegOrganisationsformen.data().getWerteBySchulform(this.schuleState.schulform)]
				.map(e => e.daten(this.schuljahr))
				.filter(e => e !== null);
		}

		if ((this.schuleState.schulform === Schulform.BK) || (this.schuleState.schulform === Schulform.SB)) {
			return [...BerufskollegOrganisationsformen.data().getWerteBySchulform(this.schuleState.schulform)]
				.map(e => e.daten(this.schuljahr))
				.filter(e => e !== null);
		}

		return [...AllgemeinbildendOrganisationsformen.data().getWerteBySchulform(this.schuleState.schulform)]
			.map(e => e.daten(this.schuljahr))
			.filter(e => e !== null);
	});

	lernbereichsnoteGSbzwAL = computed<Note | undefined>({
		get: () => {
			const note = Note.fromNoteSekI(this.proxy.noteLernbereichGSbzwAL);
			return ((note === null) || (note === Note.KEINE)) ? undefined : note;
		},
		set: (value: Note | undefined) => this.proxy.noteLernbereichGSbzwAL = value?.getNoteSekI(this.schuljahr) ?? null,
	});

	lernbereichsnoteNW = computed<Note | undefined>({
		get: () => {
			const note = Note.fromNoteSekI(this.proxy.noteLernbereichNW);
			return ((note === null) || (note === Note.KEINE)) ? undefined : note;
		},
		set: (value: Note | undefined) => this.proxy.noteLernbereichNW = value?.getNoteSekI(this.schuljahr) ?? null,
	});

}
