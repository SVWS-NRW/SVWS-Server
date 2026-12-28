import type { ShallowRef, WritableComputedRef } from "vue";
import { computed, shallowRef } from "vue";

import type { JahrgaengeKatalogEintrag } from "@core/asd/data/jahrgang/JahrgaengeKatalogEintrag";
import type { PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag } from "@core/asd/data/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag";
import type { EinschulungsartKatalogEintrag } from "@core/asd/data/schueler/EinschulungsartKatalogEintrag";
import type { HerkunftBildungsgangKatalogEintrag } from "@core/asd/data/schueler/HerkunftBildungsgangKatalogEintrag";
import type { HerkunftsartenKatalogEintrag } from "@core/asd/data/schueler/HerkunftsartenKatalogEintrag";
import type { HerkunftSchulformKatalogEintrag } from "@core/asd/data/schueler/HerkunftSchulformKatalogEintrag";
import type { HerkunftSonstigeKatalogEintrag } from "@core/asd/data/schueler/HerkunftSonstigeKatalogEintrag";
import type { HochschulabschlussKatalogEintrag } from "@core/asd/data/schueler/HochschulabschlussKatalogEintrag";
import type { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import type { UebergangsempfehlungKatalogEintrag } from "@core/asd/data/schueler/UebergangsempfehlungKatalogEintrag";
import type { FachklasseKatalogEintrag } from "@core/asd/data/schule/FachklasseKatalogEintrag";
import type { KindergartenbesuchKatalogEintrag } from "@core/asd/data/schule/KindergartenbesuchKatalogEintrag";
import type { SchulabschlussAllgemeinbildendKatalogEintrag } from "@core/asd/data/schule/SchulabschlussAllgemeinbildendKatalogEintrag";
import type { SchulabschlussBerufsbildendKatalogEintrag } from "@core/asd/data/schule/SchulabschlussBerufsbildendKatalogEintrag";
import type { SchulformKatalogEintrag } from "@core/asd/data/schule/SchulformKatalogEintrag";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { PrimarstufeSchuleingangsphaseBesuchsjahre } from "@core/asd/types/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahre";
import { Einschulungsart } from "@core/asd/types/schueler/Einschulungsart";
import { HerkunftBildungsgang } from "@core/asd/types/schueler/HerkunftBildungsgang";
import { Herkunftsarten } from "@core/asd/types/schueler/Herkunftsarten";
import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { HerkunftSonstige } from "@core/asd/types/schueler/HerkunftSonstige";
import { Hochschulabschluss } from "@core/asd/types/schueler/Hochschulabschluss";
import { Uebergangsempfehlung } from "@core/asd/types/schueler/Uebergangsempfehlung";
import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
import { Kindergartenbesuch } from "@core/asd/types/schule/Kindergartenbesuch";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { SchulabschlussBerufsbildend } from "@core/asd/types/schule/SchulabschlussBerufsbildend";
import { Schulform } from "@core/asd/types/schule/Schulform";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { KatalogEntlassgrund } from "@core/core/data/kataloge/KatalogEntlassgrund";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { Kindergarten } from "@core/core/data/schule/Kindergarten";
import { DateUtils } from "@core/core/utils/DateUtils";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useEntlassgruendeState } from "@ui/states/kataloge/EntlassgruendeState";
import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { useKindergaertenState } from "@ui/states/kataloge/KindergaertenState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";

import type { SchulbesuchHerkunftsart } from "~/states/schueler/SchuelerSchulbesuchMultiModelProxy";
import { SchuelerSchulbesuchMultiModelProxy } from "~/states/schueler/SchuelerSchulbesuchMultiModelProxy";

export class SchuelerSchulbesuchModelProxy extends ModelProxy<SchuelerSchulbesuchsdaten> {

	private readonly _entlassgruendeState = useEntlassgruendeState();
	private readonly _jahrgaengeState = useJahrgaengeState();
	private readonly _herkunftschulenState = useHerkunftschulenState();
	private readonly _kindergaertenState = useKindergaertenState();

	private readonly schuljahr: () => number;

	/** Die Attribute, deren Validierung im Konstruktor deaktiviert wurde, z.B. weil eine Ansicht sie nicht anzeigt */
	private readonly _disabledPropValidations: ReadonlySet<keyof SchuelerSchulbesuchsdaten>;

	/** Die vom Benutzer gewählte Art der Herkunft oder null, wenn sie sich aus der vorherigen Schule ergibt */
	private readonly _selectedHerkunftsart: ShallowRef<SchulbesuchHerkunftsart | null> = shallowRef(null);

	constructor(
		data: () => SchuelerSchulbesuchsdaten,
		schuljahr: () => number,
		patch?: (data: Partial<SchuelerSchulbesuchsdaten>) => Promise<boolean>,
		listOfDisabledPropValidations: Iterable<keyof SchuelerSchulbesuchsdaten> = []
	) {
		const listOfAutopatchProps: Iterable<keyof SchuelerSchulbesuchsdaten> =
			["idVorherigeSchule", "entlassdatumVorherigeSchule", "kuerzelEntlassjahrgangVorherigeSchule", "idEntlassgrundVorherigeSchule",
				"idHerkunftsartVersetzungVorherigeSchule", "entlassdatumDieseSchule", "idEntlassjahrgangDieseSchule",
				"idEntlassgrundDieseSchule", "idKindergarten", "idDauerKindergartenbesuch", "verpflichtungSprachfoerderkurs",
				"teilnahmeSprachfoerderkurs", "wechselBestaetigtAufnehmendeSchule", "idAufnehmendeSchule", "wechseldatumAufnehmendeSchule",
				"idEinschulungsartGrundschule", "idEingangsphaseGrundschule", "idUebergangsempfehlungGrundschule", "kuerzelErsteSchulformSek1",
				"berufsabschlussVorhandenVorherigeSchule", "schluesselAbschlussartAllgemeinbildendDieseSchule", "schluesselAbschlussartBerufsbildendDieseSchule",
				"idSchulgliederungVorherigeSchule", "schluesselCoreTypeFachklasseVorherigeSchule", "idHerkunftSchulformVorherigeSchule",
				"schluesselAbschlussartAllgemeinbildendVorherigeSchule", "idHerkunftSonstigeVorherigeSchule", "idHochschulabschluss"];
		super({ data, patch, listOfAutopatchProps, listOfDisabledPropValidations });
		this.schuljahr = schuljahr;
		this._disabledPropValidations = new Set(listOfDisabledPropValidations);
		this.addValidatoren();
		this.setInactiveValidators();
		this.validate();
	}

	public override reset(): void {
		this._selectedHerkunftsart.value = null;
		super.reset();
		this.setInactiveValidators();
	}

	private addValidatoren() {
		// Schulform, sie kann erst mit einer gewählten Schule angegeben werden. Der Validator ist nicht blockierend, da die Schulform
		// beim Wechsel der Schule oder des Entlassdatums automatisch geleert werden kann und dies auch gespeichert werden muss
		this.addValidator(new ValidatorInputRequired(
			() => (this.proxy.idVorherigeSchule === null) ? true : this.proxy.idHerkunftSchulformVorherigeSchule),
		"idHerkunftSchulformVorherigeSchule", "idVorherigeSchule");

		// Vorherige Tätigkeit / Herkunft
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idHerkunftSonstigeVorherigeSchule), "idHerkunftSonstigeVorherigeSchule");

		// Bemerkung
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.bemerkungVorherigeSchule, null, 255), "bemerkungVorherigeSchule");

		// Einschulung
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.einschulungsjahrGrundschule, 1900, 2100), "einschulungsjahrGrundschule");

		// Jahr Wechsel Sek I
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wechseljahrSekI, 1900, 2100), "wechseljahrSekI");

		// Jahr Wechsel Sek II
		this.addBlockingValidator(new ValidatorNumberRange(() => this.proxy.wechseljahrSekII, 1900, 2100), "wechseljahrSekII");
	}

	/** Aktiviert bzw. deaktiviert die Validierungen, die nur unter bestimmten Bedingungen gelten */
	private setInactiveValidators(): void {
		// Pflichtfelder je Art der Herkunft
		this.setValidationActive("idHerkunftSchulformVorherigeSchule", this.herkunftsart.value === "SONSTIGE_SCHULE");
		this.setValidationActive("idHerkunftSonstigeVorherigeSchule", this.herkunftsart.value === "KEIN_SCHULBESUCH");
	}

	/** Aktiviert bzw. deaktiviert die Validierung eines Attributes. Eine im Konstruktor deaktivierte Validierung bleibt deaktiviert */
	private setValidationActive(prop: keyof SchuelerSchulbesuchsdaten, isActive: boolean): void {
		if (isActive && !this._disabledPropValidations.has(prop)) {
			this.enableValidation(prop);
		} else {
			this.disableValidation(prop);
		}
	}

	/** Die Art der Herkunft: die gewählte oder die aus der vorherigen Schule abgeleitete. Beim Wechsel werden die vorherige Schule und Tätigkeit geleert */
	public readonly herkunftsart: WritableComputedRef<SchulbesuchHerkunftsart> = computed({
		get: () => this._selectedHerkunftsart.value ?? SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(this.vorherigeSchule.value),
		set: (art: SchulbesuchHerkunftsart) => {
			if (art === this.herkunftsart.value) {
				return;
			}
			this._selectedHerkunftsart.value = art;
			this.vorherigeSchule.value = null;
		},
	});

	vorherigeSchule = computed<SchulEintrag | null>({
		get: () => this._herkunftschulenState.herkunftschulen.byId.get(this.proxy.idVorherigeSchule ?? -1) ?? null,
		// Beim Entfernen der Auswahl liefert das Select undefined, daher wird der Wert auf null normalisiert
		set: (v: SchulEintrag | null | undefined) => {
			const schule = v ?? null;
			// Bei derselben Schule bleibt eine abweichend gewählte Schulform erhalten
			if ((schule !== null) && (schule.id === this.proxy.idVorherigeSchule)) {
				return;
			}
			this.proxy.idVorherigeSchule = schule?.id ?? null;
			this.setInactiveValidators();
			// Die vorherige Tätigkeit wird erst nach der Schule geleert, damit jeder Patch die Schule enthält
			this.proxy.idHerkunftSonstigeVorherigeSchule = null;
			if (SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(schule) === "SONSTIGE_SCHULE") {
				this.herkunftSchulformVorherigeSchule.value = HerkunftSchulform.data().getEintragByID(schule?.idSchulform ?? -1) ?? null;
			} else {
				this.herkunftSchulformVorherigeSchule.value = null;
			}
		},
	});

	herkunftSchulformVorherigeSchule = computed<HerkunftSchulformKatalogEintrag | null>({
		get: () => HerkunftSchulform.data().getEintragByID(this.proxy.idHerkunftSchulformVorherigeSchule ?? -1) ?? null,
		set: (v: HerkunftSchulformKatalogEintrag | null) => {
			this.proxy.idHerkunftSchulformVorherigeSchule = v?.id ?? null;
		},
	});

	herkunftSonstigeKeinSchulbesuch = computed<HerkunftSonstigeKatalogEintrag | null>({
		get: () => HerkunftSonstige.data().getEintragByID(this.proxy.idHerkunftSonstigeVorherigeSchule ?? -1) ?? null,
		set: (v: HerkunftSonstigeKatalogEintrag | null) => {
			this.proxy.idHerkunftSonstigeVorherigeSchule = v?.id ?? null;
			this.proxy.idVorherigeSchule = null;
		},
	});

	schulformVorherigeSchule = computed<Schulform | null>(() => {
		const herkunftsart = SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(this.vorherigeSchule.value);
		if (herkunftsart === "SCHULE_IN_NRW") {
			return Schulform.data().getWertByIDOrNull(this.vorherigeSchule.value?.idSchulform ?? -1);
		}
		if (herkunftsart === "SONSTIGE_SCHULE") {
			return Schulform.data().getWertByKuerzel(this.herkunftSchulformVorherigeSchule.value?.kuerzel ?? '');
		}
		return null;
	});

	schulgliederungVorherigeSchule = computed<HerkunftBildungsgangKatalogEintrag | null>({
		get: () => HerkunftBildungsgang.data().getEintragByID(this.proxy.idSchulgliederungVorherigeSchule ?? -1) ?? null,
		set: (v: HerkunftBildungsgangKatalogEintrag | null) => this.proxy.idSchulgliederungVorherigeSchule = v?.id ?? null,
	});

	fachklasseVorherigeSchule = computed<FachklasseKatalogEintrag | null>({
		get: () => Fachklasse.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.schluesselCoreTypeFachklasseVorherigeSchule ?? '') ?? null,
		set: (v: FachklasseKatalogEintrag | null) => this.proxy.schluesselCoreTypeFachklasseVorherigeSchule = v?.schluessel ?? null,
	});

	bezeichnungSchulformVorherigeSchule = computed<string | null>(
		() => Schulform.data().getEintragByID(this.vorherigeSchule.value?.idSchulform ?? -1)?.text ?? null);

	schulnummerStatistik = computed<string | null>(() => this.vorherigeSchule.value?.schulnummerStatistik ?? null);

	/**
	 * Das Schuljahr, nach dem die Kataloge der vorherigen Schule ausgewählt werden: wie im Server das Schuljahr der Entlassung,
	 * ohne Entlassdatum das Schuljahr des Abschnitts.
	 */
	schuljahrEntlassung = computed<number>(() => (this.proxy.entlassdatumVorherigeSchule === null)
		? this.schuljahr() : DateUtils.getSchuljahrFromDateISO8601(this.proxy.entlassdatumVorherigeSchule));

	/**
	 * Das Entlassdatum der vorherigen Schule. Gespeicherte Angaben, die der Server nach dem Schuljahr der Entlassung auflöst
	 * und die es im Schuljahr eines neuen Datums nicht gibt, werden mit geleert, da der Server sie sonst behält, aber nicht
	 * mehr liefert.
	 */
	entlassdatumVorherigeSchule = computed<string | null>({
		get: () => this.proxy.entlassdatumVorherigeSchule,
		set: (v: string | null) => {
			this.proxy.entlassdatumVorherigeSchule = v;
			if (v === null) {
				return;
			}
			const schuljahr = DateUtils.getSchuljahrFromDateISO8601(v);
			const { idHerkunftSchulformVorherigeSchule: idSchulform, idSchulgliederungVorherigeSchule: idGliederung, kuerzelEntlassjahrgangVorherigeSchule: jahrgang } = this.proxy;
			if ((idSchulform !== null) && (HerkunftSchulform.data().getWertByIDOrNull(idSchulform)?.daten(schuljahr) === null)) {
				this.proxy.idHerkunftSchulformVorherigeSchule = null;
			}
			if ((idGliederung !== null) && (HerkunftBildungsgang.data().getWertByIDOrNull(idGliederung)?.daten(schuljahr) === null)) {
				this.proxy.idSchulgliederungVorherigeSchule = null;
			}
			if ((jahrgang !== null) && (Jahrgaenge.data().getWertBySchluessel(jahrgang)?.daten(schuljahr) === null)) {
				this.proxy.kuerzelEntlassjahrgangVorherigeSchule = null;
			}
		},
	});

	kuerzelEntlassjahrgangVorherigeSchule = computed<JahrgaengeKatalogEintrag | null>({
		get: () => Jahrgaenge.data().getWertBySchluessel(this.proxy.kuerzelEntlassjahrgangVorherigeSchule ?? '')?.daten(this.schuljahrEntlassung.value) ?? null,
		set: (v: JahrgaengeKatalogEintrag | null) => this.proxy.kuerzelEntlassjahrgangVorherigeSchule = v?.schluessel ?? null,
	});

	idEntlassgrundVorherigeSchule = computed<KatalogEntlassgrund | null>({
		get: () => this._entlassgruendeState.entlassgruende.byId.get(this.proxy.idEntlassgrundVorherigeSchule ?? -1) ?? null,
		set: (v: KatalogEntlassgrund | null) => this.proxy.idEntlassgrundVorherigeSchule = v?.id ?? null,
	});

	idHochschulabschluss = computed<HochschulabschlussKatalogEintrag | null>({
		get: () => Hochschulabschluss.data().getEintragByID(this.proxy.idHochschulabschluss ?? -1),
		set: (v: HochschulabschlussKatalogEintrag | null) => this.proxy.idHochschulabschluss = v?.id ?? null,
	});

	idHerkunftsartVersetzungVorherigeSchule = computed<HerkunftsartenKatalogEintrag | null>({
		get: () => Herkunftsarten.data().getEintragByID(Number(this.proxy.idHerkunftsartVersetzungVorherigeSchule ?? -1)),
		set: (v: HerkunftsartenKatalogEintrag | null) => this.proxy.idHerkunftsartVersetzungVorherigeSchule = v?.id.toString() ?? null,
	});

	abschlussartAllgemeinbildendVorherigeSchule = computed<SchulabschlussAllgemeinbildendKatalogEintrag | null>({
		get: () => {
			const abschluss = SchulabschlussAllgemeinbildend.data().getWertBySchluessel(this.proxy.schluesselAbschlussartAllgemeinbildendVorherigeSchule ?? '');
			if (abschluss === null) {
				return null;
			}
			return abschluss.historie().getLast();
		},
		set: (v: SchulabschlussAllgemeinbildendKatalogEintrag | null) => this.proxy.schluesselAbschlussartAllgemeinbildendVorherigeSchule = v?.schluessel ?? null,
	});

	idEntlassjahrgangDieseSchule = computed<JahrgangsDaten | null>({
		get: () => this._jahrgaengeState.jahrgaenge.byId.get(this.proxy.idEntlassjahrgangDieseSchule ?? -1) ?? null,
		set: (v: JahrgangsDaten | null) => this.proxy.idEntlassjahrgangDieseSchule = v?.id ?? null,
	});

	idEntlassgrundDieseSchule = computed<KatalogEntlassgrund | null>({
		get: () => this._entlassgruendeState.entlassgruende.byId.get(this.proxy.idEntlassgrundDieseSchule ?? -1) ?? null,
		set: (v: KatalogEntlassgrund | null) => this.proxy.idEntlassgrundDieseSchule = v?.id ?? null,
	});

	abschlussartAllgemeinbildendDieseSchule = computed<SchulabschlussAllgemeinbildendKatalogEintrag | null>({
		get: () => SchulabschlussAllgemeinbildend.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.schluesselAbschlussartAllgemeinbildendDieseSchule ?? ''),
		set: (v: SchulabschlussAllgemeinbildendKatalogEintrag | null) => this.proxy.schluesselAbschlussartAllgemeinbildendDieseSchule = v?.schluessel ?? null,
	});

	abschlussartBerufsbildendDieseSchule = computed<SchulabschlussAllgemeinbildendKatalogEintrag | null>({
		get: () => SchulabschlussBerufsbildend.data().getEintragBySchuljahrUndSchluessel(this.schuljahr(), this.proxy.schluesselAbschlussartBerufsbildendDieseSchule ?? ''),
		set: (v: SchulabschlussBerufsbildendKatalogEintrag | null) => this.proxy.schluesselAbschlussartBerufsbildendDieseSchule = v?.schluessel ?? null,
	});

	idKindergarten = computed<Kindergarten | null>({
		get: () => this._kindergaertenState.kindergaerten.byId.get(this.proxy.idKindergarten ?? -1) ?? null,
		set: (v: Kindergarten | null) => this.proxy.idKindergarten = v?.id ?? null,
	});

	idDauerKindergartenbesuch = computed<KindergartenbesuchKatalogEintrag | null>({
		get: () => Kindergartenbesuch.data().getEintragByID(this.proxy.idDauerKindergartenbesuch ?? -1),
		set: (v: KindergartenbesuchKatalogEintrag | null) => this.proxy.idDauerKindergartenbesuch = v?.id ?? null,
	});

	idAufnehmendeSchule = computed<SchulEintrag | null>({
		get: () => this._herkunftschulenState.herkunftschulen.byId.get(this.proxy.idAufnehmendeSchule ?? -1) ?? null,
		set: (v: SchulEintrag | null) => this.proxy.idAufnehmendeSchule = v?.id ?? null,
	});

	idEinschulungsartGrundschule = computed<EinschulungsartKatalogEintrag | null>({
		get: () => Einschulungsart.data().getEintragByID(this.proxy.idEinschulungsartGrundschule ?? -1),
		set: (v: EinschulungsartKatalogEintrag | null) => this.proxy.idEinschulungsartGrundschule = v?.id ?? null,
	});

	idEingangsphaseGrundschule = computed<PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag | null>({
		get: () => PrimarstufeSchuleingangsphaseBesuchsjahre.data().getEintragByID(this.proxy.idEingangsphaseGrundschule ?? -1),
		set: (v: PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag | null) => this.proxy.idEingangsphaseGrundschule = v?.id ?? null,
	});

	idUebergangsempfehlungGrundschule = computed<UebergangsempfehlungKatalogEintrag | null>({
		get: () => Uebergangsempfehlung.data().getEintragByID(this.proxy.idUebergangsempfehlungGrundschule ?? -1),
		set: (v: UebergangsempfehlungKatalogEintrag | null) => this.proxy.idUebergangsempfehlungGrundschule = v?.id ?? null,
	});

	kuerzelErsteSchulformSek1 = computed<SchulformKatalogEintrag | null>({
		get: () => Schulform.data().getWertByKuerzel(this.proxy.kuerzelErsteSchulformSek1 ?? '')?.daten(this.schuljahr()) ?? null,
		set: (v: SchulformKatalogEintrag | null) => this.proxy.kuerzelErsteSchulformSek1 = v?.kuerzel ?? null,
	});

}
