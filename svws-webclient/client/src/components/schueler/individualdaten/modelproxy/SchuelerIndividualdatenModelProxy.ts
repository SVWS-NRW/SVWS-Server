import { computed } from "vue";

import type { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import type { SchuelerStatusKatalogEintrag } from "@core/asd/data/schueler/SchuelerStatusKatalogEintrag";
import type { NationalitaetenKatalogEintrag } from "@core/asd/data/schule/NationalitaetenKatalogEintrag";
import type { VerkehrsspracheKatalogEintrag } from "@core/asd/data/schule/VerkehrsspracheKatalogEintrag";
import { Geschlecht } from "@core/asd/types/Geschlecht";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import { Verkehrssprache } from "@core/asd/types/schule/Verkehrssprache";
import { ValidatorSsdSchuelerStammdatenGeburtsdatum } from "@core/asd/validate/schueler/ValidatorSsdSchuelerStammdatenGeburtsdatum";
import { ValidatorSsesSchuelerStammdatenErsteStaatsangehoerigkeit } from "@core/asd/validate/schueler/ValidatorSsesSchuelerStammdatenErsteStaatsangehoerigkeit";
import { ValidatorSsgSchuelerStammdatenGeschlecht } from "@core/asd/validate/schueler/ValidatorSsgSchuelerStammdatenGeschlecht";
import { ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination } from "@core/asd/validate/schueler/ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination";
import { ValidatorSsmlSchuelerStammdatenMigrationshintergrundGeburtsland } from "@core/asd/validate/schueler/ValidatorSsmlSchuelerStammdatenMigrationshintergrundGeburtsland";
import { ValidatorSsmmSchuelerStammdatenMigrationshintergrundGeburtslandMutter } from "@core/asd/validate/schueler/ValidatorSsmmSchuelerStammdatenMigrationshintergrundGeburtslandMutter";
import { ValidatorSsmsSchuelerStammdatenMigrationshintergrundVerkehrsspracheFamilie } from "@core/asd/validate/schueler/ValidatorSsmsSchuelerStammdatenMigrationshintergrundVerkehrsspracheFamilie";
import { ValidatorSsmvSchuelerStammdatenMigrationshintergrundGeburtslandVater } from "@core/asd/validate/schueler/ValidatorSsmvSchuelerStammdatenMigrationshintergrundGeburtslandVater";
import { ValidatorSsmzSchuelerStammdatenMigrationshintergrundZuzugsjahr } from "@core/asd/validate/schueler/ValidatorSsmzSchuelerStammdatenMigrationshintergrundZuzugsjahr";
import { ValidatorSsnSchuelerStammdatenNachname } from "@core/asd/validate/schueler/ValidatorSsnSchuelerStammdatenNachname";
import { ValidatorSsvSchuelerStammdatenVorname } from "@core/asd/validate/schueler/ValidatorSsvSchuelerStammdatenVorname";
import { ValidatorSszsSchuelerStammdatenZweiteStaatsangehoerigkeit } from "@core/asd/validate/schueler/ValidatorSszsSchuelerStammdatenZweiteStaatsangehoerigkeit";
import type { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { OrtsteilKatalogEintrag } from "@core/core/data/kataloge/OrtsteilKatalogEintrag";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { Fahrschuelerart } from "@core/core/data/schule/Fahrschuelerart";
import type { Haltestelle } from "@core/core/data/schule/Haltestelle";
import type { ReligionEintrag } from "@core/core/data/schule/ReligionEintrag";
import { AdressenUtils } from "@core/core/utils/AdressenUtils";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useFahrschuelerartenState } from "@ui/states/kataloge/FahrschuelerartenState";
import { useHaltestellenState } from "@ui/states/kataloge/HaltestellenState";
import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { useOrteState } from "@ui/states/kataloge/OrteState";
import { useReligionenState } from "@ui/states/kataloge/ReligionenState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorStrasse } from "@ui/validation/common/ValidatorStrasse";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";
import { ValidatorSchuelerGeburtsdatum } from "@ui/validation/ValidatorSchuelerGeburtsdatum";

import { ValidatorSchuelerAlleVornamen } from "./validation/ValidatorSchuelerAlleVornamen";
import { ValidatorSchuelerNachname } from "./validation/ValidatorSchuelerNachname";
import { ValidatorSchuelerVorname } from "./validation/ValidatorSchuelerVorname";

export class SchuelerIndividualdatenModelProxy extends ModelProxy<SchuelerStammdaten> {

	private readonly _orteState = useOrteState();
	private readonly _fahrschuelerartenState = useFahrschuelerartenState();
	private readonly _religionenState = useReligionenState();
	private readonly _haltestellenState = useHaltestellenState();
	private readonly _herkunftsstellenState = useHerkunftschulenState();

	private readonly schuljahr: () => number;

	constructor(
		data: () => SchuelerStammdaten,
		validatorKontext: () => ValidatorKontext,
		schuljahr: () => number,
		patch?: (data: Partial<SchuelerStammdaten>) => Promise<boolean>,
		listOfDisabledPropValidations: Iterable<keyof SchuelerStammdaten> = []
	) {
		const listOfAutopatchProps: Iterable<keyof SchuelerStammdaten> = ["geschlecht", "status", "fahrschuelerArtID",
			"haltestelleID", "idStaatsangehoerigkeit", "idStaatsangehoerigkeit2", "religionID", "idGeburtsland",
			"idVerkehrspracheFamilie", "idGeburtslandMutter", "idGeburtslandVater", "istDuplikat", "istVolljaehrig",
			"keineAuskunftAnDritte", "istSchulpflichtErfuellt", "istBerufsschulpflichtErfuellt", "hatMasernimpfnachweis",
			"erhaeltSchuelerBAFOEG", "druckeKonfessionAufZeugnisse", "hatMigrationshintergrund", "externeSchulNr", "istJva",
		];
		super({ data, patch, listOfAutopatchProps, listOfDisabledPropValidations });

		this.schuljahr = schuljahr;
		this.addAsdValidatoren(validatorKontext());
		this.addUiValidatoren();
		this.setInactiveValidators();
		this.validate();
	}

	/**
	 * Setzt das Proxy-Objekt zurück und aktiviert bzw. deaktiviert anschließend die Validierung der
	 * Migrationsfelder. Wird beim Wechsel auf einen anderen Schüler aufgerufen.
	 */
	public override reset(): void {
		super.reset();
		this.setInactiveValidators();
	}

	/** Die Migrationsfelder werden nur bei vorhandenem Migrationshintergrund validiert. */
	private setInactiveValidators(): void {
		const props: Array<keyof SchuelerStammdaten> = ["zuzugsjahr", "idGeburtsland", "idGeburtslandMutter", "idGeburtslandVater", "idVerkehrspracheFamilie"];
		for (const prop of props) {
			if (this.proxy.hatMigrationshintergrund) {
				this.enableValidation(prop);
			} else {
				this.disableValidation(prop);
			}
		}
	}

	private addAsdValidatoren(vk: ValidatorKontext) {
		// Nachname
		this.addValidator(new ValidatorSsnSchuelerStammdatenNachname({ get: () => this.proxy.nachname }, vk), "nachname");

		// Rufname (vorname)
		this.addValidator(new ValidatorSsvSchuelerStammdatenVorname({ get: () => this.proxy.vorname }, vk), "vorname");

		// Geschlecht
		this.addValidator(new ValidatorSsgSchuelerStammdatenGeschlecht({ get: () => this.proxy.geschlecht }, vk), "geschlecht");

		// Geburtsdatum
		this.addValidator(new ValidatorSsdSchuelerStammdatenGeburtsdatum({ get: () => this.proxy.geburtsdatum }, vk), "geburtsdatum");

		// 1. Staatsangehörigkeit
		this.addValidator(new ValidatorSsesSchuelerStammdatenErsteStaatsangehoerigkeit(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.proxy.idStaatsangehoerigkeit },
			vk), "idStaatsangehoerigkeit");

		// 2. Staatsangehörigkeit
		this.addValidator(new ValidatorSszsSchuelerStammdatenZweiteStaatsangehoerigkeit(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.proxy.idStaatsangehoerigkeit2 },
			{ get: () => this.proxy.idStaatsangehoerigkeit },
			vk), "idStaatsangehoerigkeit2", "idStaatsangehoerigkeit");

		// Geburtsland
		this.addValidator(new ValidatorSsmlSchuelerStammdatenMigrationshintergrundGeburtsland(
			{ get: () => this.proxy.idGeburtsland },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "idGeburtsland");

		// Geburtsland Mutter
		this.addValidator(new ValidatorSsmmSchuelerStammdatenMigrationshintergrundGeburtslandMutter(
			{ get: () => this.proxy.idGeburtslandMutter },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "idGeburtslandMutter");

		// Geburtsland Vater
		this.addValidator(new ValidatorSsmvSchuelerStammdatenMigrationshintergrundGeburtslandVater(
			{ get: () => this.proxy.idGeburtslandVater },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "idGeburtslandVater");

		// Verkehrssprache
		this.addValidator(new ValidatorSsmsSchuelerStammdatenMigrationshintergrundVerkehrsspracheFamilie(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.proxy.idVerkehrspracheFamilie },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "idVerkehrspracheFamilie");

		// Migrationshintergrund-Kombination (Geburtsland, Mutter, Vater, Verkehrssprache)
		// Läuft bei Änderung jedes der vier Felder, die Meldung erscheint aber immer am Geburtsland.
		this.addValidator(new ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination(
			{ get: () => this.proxy.idGeburtsland },
			{ get: () => this.proxy.idGeburtslandMutter },
			{ get: () => this.proxy.idGeburtslandVater },
			{ get: () => this.proxy.idVerkehrspracheFamilie },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "idGeburtsland", "idGeburtslandMutter", "idGeburtslandVater", "idVerkehrspracheFamilie");

		// Zuzugsjahr
		this.addValidator(new ValidatorSsmzSchuelerStammdatenMigrationshintergrundZuzugsjahr(
			{ get: () => this.proxy.idSchuljahresabschnitt },
			{ get: () => this.proxy.zuzugsjahr },
			{ get: () => this.proxy.geburtsdatum },
			{ get: () => this.proxy.hatMigrationshintergrund },
			vk), "zuzugsjahr", "geburtsdatum");
	}

	private addUiValidatoren() {
		// Nachname
		this.addBlockingValidator(new ValidatorSchuelerNachname(() => this.proxy), "nachname");

		// Rufname (vorname)
		this.addBlockingValidator(new ValidatorSchuelerVorname(() => this.proxy), "vorname");

		// Alle Vornamen
		this.addBlockingValidator(new ValidatorSchuelerAlleVornamen(() => this.proxy), "alleVornamen");

		// Geschlecht
		this.addBlockingValidator(new ValidatorInputRequired(() => this.geschlecht.value), "geschlecht");

		// Geburtsdatum
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.geburtsdatum), "geburtsdatum");
		this.addBlockingValidator(new ValidatorSchuelerGeburtsdatum(() => this.proxy.geburtsdatum, () => null, false), "geburtsdatum");

		// Geburtsort
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.geburtsort, null, 100), "geburtsort");

		// Geburtsname
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.geburtsname, null, 120), "geburtsname");

		// Straße
		this.addBlockingValidator(new ValidatorStrasse(() => this.strasse.value, 55, 10, 30), "strassenname", "hausnummer", "hausnummerZusatz");

		// Telefon
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.telefon, null, 20), "telefon");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.telefon, StringPattern.IS_PHONE_NUMBER), "telefon");

		// Mobil / Fax
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.telefonMobil, null, 20), "telefonMobil");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.telefonMobil, StringPattern.IS_PHONE_NUMBER), "telefonMobil");

		// Private E-Mail
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.emailPrivat, null, 100), "emailPrivat");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.emailPrivat, StringPattern.IS_EMAIL), "emailPrivat");

		// Schulische E-Mail
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.emailSchule, null, 100), "emailSchule");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.emailSchule, StringPattern.IS_EMAIL), "emailSchule");

		// Status
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.status), "status");

		// Schülerausweis-Nummer
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.idSchuelerausweis, null, 30), "idSchuelerausweis");

		// Beruf
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.beruf, null, 100), "beruf");

		// 1. Staatsangehörigkeit
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idStaatsangehoerigkeit), "idStaatsangehoerigkeit");

		// Konfession
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.religionID), "religionID");

		// Geburtsland
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idGeburtsland), "idGeburtsland");

		// Geburtsland Mutter
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idGeburtslandMutter), "idGeburtslandMutter");

		// Geburtsland Vater
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idGeburtslandVater), "idGeburtslandVater");

		// Verkehrssprache
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.idVerkehrspracheFamilie), "idVerkehrspracheFamilie");

		// Zuzugsjahr
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.zuzugsjahr), "zuzugsjahr");
	}

	geschlecht = computed<Geschlecht | null>({
		get: () => Geschlecht.fromValue(this.proxy.geschlecht),
		set: (v: Geschlecht | null) => this.proxy.geschlecht = v?.id ?? Geschlecht.X.id,
	});

	hatMigrationshintergrund = computed<boolean>({
		get: () => this.proxy.hatMigrationshintergrund,
		set: (v: boolean) => {
			this.proxy.hatMigrationshintergrund = v;
			this.setInactiveValidators();
		},
	});

	status = computed<SchuelerStatusKatalogEintrag | null>({
		get: () => {
			for (const s of SchuelerStatus.values()) {
				const d = s.daten(this.schuljahr());
				if (d?.id === this.proxy.status) {
					return d;
				}
			}
			return null;
		},
		set: (v: SchuelerStatusKatalogEintrag | null) => {
			if (v !== null) {
				this.proxy.status = v.id;
			}
		},
	});

	religion = computed<ReligionEintrag | null>({
		get: () => this.proxy.religionID === null ? null : this._religionenState.religionen.byId.get(this.proxy.religionID) ?? null,
		set: (v: ReligionEintrag | null) => this.proxy.religionID = v?.id ?? null,
	});

	fahrschuelerArt = computed<Fahrschuelerart | null>({
		get: () => this.proxy.fahrschuelerArtID === null ? null : this._fahrschuelerartenState.fahrschuelerarten.byId.get(this.proxy.fahrschuelerArtID) ?? null,
		set: (v: Fahrschuelerart | null) => this.proxy.fahrschuelerArtID = v?.id ?? null,
	});

	haltestelle = computed<Haltestelle | null>({
		get: () => this.proxy.haltestelleID === null ? null : this._haltestellenState.haltestellen.byId.get(this.proxy.haltestelleID) ?? null,
		set: (v: Haltestelle | null) => this.proxy.haltestelleID = v?.id ?? null,
	});

	staatsangehoerigkeit1 = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getWertByIDOrNull(this.proxy.idStaatsangehoerigkeit)?.daten(this.schuljahr()) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idStaatsangehoerigkeit = v?.id ?? null,
	});

	staatsangehoerigkeit2 = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getWertByIDOrNull(this.proxy.idStaatsangehoerigkeit2)?.daten(this.schuljahr()) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idStaatsangehoerigkeit2 = v?.id ?? null,
	});

	geburtsland = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getWertByIDOrNull(this.proxy.idGeburtsland)?.daten(this.schuljahr()) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idGeburtsland = v?.id ?? null,
	});

	geburtslandMutter = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getWertByIDOrNull(this.proxy.idGeburtslandMutter)?.daten(this.schuljahr()) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idGeburtslandMutter = v?.id ?? null,
	});

	geburtslandVater = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getWertByIDOrNull(this.proxy.idGeburtslandVater)?.daten(this.schuljahr()) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idGeburtslandVater = v?.id ?? null,
	});

	verkehrspracheFamilie = computed<VerkehrsspracheKatalogEintrag | null>({
		get: () => Verkehrssprache.data().getWertByIDOrNull(this.proxy.idVerkehrspracheFamilie)?.daten(this.schuljahr()) ?? null,
		set: (v: VerkehrsspracheKatalogEintrag | null) => this.proxy.idVerkehrspracheFamilie = v?.id ?? null,
	});

	wohnort = computed<OrtKatalogEintrag | null>({
		get: () => this._orteState.orte.byId.get(this.proxy.wohnortID ?? -1) ?? null,
		set: (value: OrtKatalogEintrag | null) => this.setAndPatchOrtAndOrtsteil(value?.id ?? null, null),
	});

	ortsteil = computed<OrtsteilKatalogEintrag | null>({
		get: () => this._orteState.ortsteile.byId.get(this.proxy.ortsteilID ?? -1) ?? null,
		set: (value: OrtsteilKatalogEintrag | null) => {
			const v = value;
			const wohnortId = (v === null) ? this.proxy.wohnortID : (this._orteState.orte.byId.get(v.idOrt ?? -1)?.id ?? null);
			const ortsteilId = (v === null || wohnortId === null) ? null : v.id;
			this.setAndPatchOrtAndOrtsteil(wohnortId, ortsteilId);
		},
	});

	externeSchulNr = computed<SchulEintrag | null>({
		get: () => this._herkunftsstellenState.herkunftschulen.bySchulnummerStatistikFilteredByEigeneSchulform.get(this.proxy.externeSchulNr ?? "") ?? null,
		set: (v: SchulEintrag | null) => this.proxy.externeSchulNr = v?.schulnummerStatistik ?? null,
	});

	private setAndPatchOrtAndOrtsteil(wohnortID: number | null, ortsteilID: number | null): void {
		this.pending = { ...this.pending, wohnortID, ortsteilID };
		void this.patch();
	}

	strasse = computed<string | null>({
		get: () => AdressenUtils.combineStrasse(this.proxy.strassenname, this.proxy.hausnummer ?? '', this.proxy.hausnummerZusatz ?? ''),
		set: (adresse) => {
			const [strassenname, hausnummer, hausnummerZusatz] = AdressenUtils.splitStrasse(adresse);
			if (strassenname === '' && hausnummer === '' && hausnummerZusatz === '') {
				this.proxy.strassenname = null;
				this.proxy.hausnummer = null;
				this.proxy.hausnummerZusatz = null;
			} else {
				this.proxy.strassenname = strassenname;
				this.proxy.hausnummer = hausnummer;
				this.proxy.hausnummerZusatz = hausnummerZusatz;
			}
		},
	});
}
