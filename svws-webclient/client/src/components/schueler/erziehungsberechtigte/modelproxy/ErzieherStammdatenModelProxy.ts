import { computed } from "vue";

import type { NationalitaetenKatalogEintrag } from "@core/asd/data/schule/NationalitaetenKatalogEintrag";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import type { Erzieherart } from "@core/core/data/erzieher/Erzieherart";
import type { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { OrtsteilKatalogEintrag } from "@core/core/data/kataloge/OrtsteilKatalogEintrag";
import { AdressenUtils } from "@core/core/utils/AdressenUtils";
import { ModelProxy } from "@ui/model/ModelProxy";
import type { ErzieherartenState } from "@ui/states/kataloge/ErzieherartenState";
import { useErzieherartenState } from "@ui/states/kataloge/ErzieherartenState";
import type { OrteState } from "@ui/states/kataloge/OrteState";
import { useOrteState } from "@ui/states/kataloge/OrteState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorStrasse } from "@ui/validation/common/ValidatorStrasse";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

export class ErzieherStammdatenModelProxy extends ModelProxy<ErzieherStammdaten> {

	private readonly _orteState: OrteState = useOrteState();
	private readonly _erzieherartenState: ErzieherartenState = useErzieherartenState();

	constructor(
		data: () => ErzieherStammdaten,
		patch?: (data: Partial<ErzieherStammdaten>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof ErzieherStammdaten> = [
			'idErzieherArt', 'idStaatsangehoerigkeit', 'wohnortID', 'ortsteilID', 'erhaeltAnschreiben'];
		super({ data, patch, listOfAutopatchProps });

		this.addValidatoren();
		this.validate();
	}

	private addValidatoren() {

		// Erzieherart
		this.addBlockingValidator(new ValidatorInputRequired(() => this.erzieherart.value), "idErzieherArt");

		// Anrede
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.anrede, null, 20), "anrede");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.anrede, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "anrede");

		// Titel
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.titel, null, 10), "titel");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.titel, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "titel");

		// Nachname
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.nachname), "nachname");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.nachname, null, 120), "nachname");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.nachname, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "nachname");

		// Rufname
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.vorname), "vorname");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.vorname, null, 80), "vorname");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.vorname, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "vorname");

		// E-Mail
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.eMail, null, 100), "eMail");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.eMail, StringPattern.IS_EMAIL), "eMail");

		// Adresse
		// Der Validator wird je Attribut registriert, damit ein Fehler alle Teile der Straße für das Patchen sperrt
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "strassenname", "hausnummer", "hausnummerZusatz");
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "hausnummer", "strassenname", "hausnummerZusatz");
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "hausnummerZusatz", "strassenname", "hausnummer");

		// Bemerkungen
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.bemerkungen, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "bemerkungen");

	}

	erzieherart = computed<Erzieherart | null>({
		get: () => this._erzieherartenState.erzieherarten.byId.get(this.proxy.idErzieherArt ?? -1) ?? null,
		set: (v: Erzieherart | null) => this.proxy.idErzieherArt = v?.id ?? null,
	});

	staatsangehoerigkeit = computed<NationalitaetenKatalogEintrag | null>({
		get: () => Nationalitaeten.data().getEintragByID(this.proxy.idStaatsangehoerigkeit) ?? null,
		set: (v: NationalitaetenKatalogEintrag | null) => this.proxy.idStaatsangehoerigkeit = v?.id ?? null,
	});

	wohnort = computed<OrtKatalogEintrag | null>({
		get: () => this._orteState.orte.byId.get(this.proxy.wohnortID ?? -1) ?? null,
		set: (v: OrtKatalogEintrag | null) => {
			this.proxy.wohnortID = v?.id ?? null;
			this.proxy.ortsteilID = null;
		},
	});

	ortsteil = computed<OrtsteilKatalogEintrag | null>({
		get: () => this._orteState.ortsteile.byId.get(this.proxy.ortsteilID ?? -1) ?? null,
		set: (v: OrtsteilKatalogEintrag | null) => this.proxy.ortsteilID = v?.id ?? null,
	});

	adresse = computed({
		get: () => AdressenUtils.combineStrasse(this.proxy.strassenname, this.proxy.hausnummer, this.proxy.hausnummerZusatz),
		set: (adresse: string | null) => {
			const [strassenname, hausnummer, hausnummerZusatz] = AdressenUtils.splitStrasse(adresse);
			this.proxy.strassenname = strassenname;
			this.proxy.hausnummer = hausnummer;
			this.proxy.hausnummerZusatz = hausnummerZusatz;
		},
	});
}
