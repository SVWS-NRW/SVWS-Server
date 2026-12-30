import { computed, watch } from "vue";

import type { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import type { NationalitaetenKatalogEintrag } from "@core/asd/data/schule/NationalitaetenKatalogEintrag";
import { Geschlecht } from "@core/asd/types/Geschlecht";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import { ValidatorIooIntKatalogOrteOrtsname } from "@core/asd/validate/intKataloge/ValidatorIooIntKatalogOrteOrtsname";
import { ValidatorIopIntKatalogOrtePlz } from "@core/asd/validate/intKataloge/ValidatorIopIntKatalogOrtePlz";
import { ValidatorLsdLehrerStammdatenGeburtsdatum } from "@core/asd/validate/lehrer/ValidatorLsdLehrerStammdatenGeburtsdatum";
import { ValidatorLsg00LehrerStammdatenGeschlecht } from "@core/asd/validate/lehrer/ValidatorLsg00LehrerStammdatenGeschlecht";
import { ValidatorLsgLehrerStammdatenGeschlecht } from "@core/asd/validate/lehrer/ValidatorLsgLehrerStammdatenGeschlecht";
import { ValidatorLskLehrerStammdatenKuerzel } from "@core/asd/validate/lehrer/ValidatorLskLehrerStammdatenKuerzel";
import { ValidatorLsn00LehrerStammdatenNachname } from "@core/asd/validate/lehrer/ValidatorLsn00LehrerStammdatenNachname";
import { ValidatorLsn10LehrerStammdatenNachname } from "@core/asd/validate/lehrer/ValidatorLsn10LehrerStammdatenNachname";
import { ValidatorLsn12LehrerStammdatenNachname } from "@core/asd/validate/lehrer/ValidatorLsn12LehrerStammdatenNachname";
import { ValidatorLsnLehrerStammdatenNachname } from "@core/asd/validate/lehrer/ValidatorLsnLehrerStammdatenNachname";
import { ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID } from "@core/asd/validate/lehrer/ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID";
import { ValidatorLssLehrerStammdatenStaatsangehoerigkeitID } from "@core/asd/validate/lehrer/ValidatorLssLehrerStammdatenStaatsangehoerigkeitID";
import { ValidatorLsv00LehrerStammdatenVorname } from "@core/asd/validate/lehrer/ValidatorLsv00LehrerStammdatenVorname";
import { ValidatorLsv10LehrerStammdatenVorname } from "@core/asd/validate/lehrer/ValidatorLsv10LehrerStammdatenVorname";
import { ValidatorLsv12LehrerStammdatenVorname } from "@core/asd/validate/lehrer/ValidatorLsv12LehrerStammdatenVorname";
import { ValidatorLsvLehrerStammdatenVorname } from "@core/asd/validate/lehrer/ValidatorLsvLehrerStammdatenVorname";
import type { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { OrtsteilKatalogEintrag } from "@core/core/data/kataloge/OrtsteilKatalogEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { PersonalTyp } from "@core/core/types/PersonalTyp";
import { AdressenUtils } from "@core/core/utils/AdressenUtils";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";
import { useOrteState } from "@ui/states/kataloge/OrteState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorStrasse } from "@ui/validation/common/ValidatorStrasse";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

import { ValidatorLehrerIndividualdatenKuerzel } from "./ValidatorLehrerIndividualdatenKuerzel";

/**
 * Der spezielle ModelProxy für die Lehrerstammdaten
 */
export class LehrerIndividualdatenModelProxy extends ModelProxy<LehrerStammdaten> {

	private static readonly MAX_LENGTH_NACHNAME = 120;
	private static readonly MAX_LENGTH_VORNAME = 60;

	private readonly _schuleState = useSchuleState();
	private readonly _orteState = useOrteState();

	protected readonly liste: () => List<LehrerListeEintrag>;

	/**
	 * Erstellt einen ModelProxy für das Core-DTO LehrerStammdaten.
	 *
	 * @param data               ein Lambda für den Zugriff auf die "Original"-Daten
	 * @param liste               ein Lambda für den Zugriff auf die Einträge der Lehrerliste, z.B. für die Prüfung des Kürzels
	 * @param patch              ggf. die Methode zum Patchen der einzelnen Attribute, sofern das automatische Patchen
	 *                           bei Änderungen gewünscht ist
	 */
	constructor(
		data: () => LehrerStammdaten,
		liste: () => List<LehrerListeEintrag>,
		patch?: (data: Partial<LehrerStammdaten>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof LehrerStammdaten> =
			["istSichtbar", "istRelevantFuerStatistik", "personalTyp", "geschlecht", "idStaatsangehoerigkeit", "wohnortID", "ortsteilID"];
		super({ data, patch, listOfAutopatchProps });
		this.liste = liste;

		this.addValidatoren();
		this.validate();

		// Das Geburtsdatum wird nur bei Lehrkräften geprüft, die für die Statistik relevant sind
		watch(() => this.proxy.istRelevantFuerStatistik, (istRelevant) => {
			if (istRelevant) {
				this.enableValidation("geburtsdatum");
			} else {
				this.disableValidation("geburtsdatum");
			}
		}, { immediate: true, flush: "sync" });
	}

	private addValidatoren() {
		const kontext = this._schuleState.validatorKontext;

		// Kürzel
		this.addBlockingValidator(new ValidatorLehrerIndividualdatenKuerzel(() => this.proxy, () => this.liste()), "kuerzel");

		// Kürzel Statistik
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.kuerzelStatistik, null, 4), "kuerzelStatistik");
		this.addValidator(new ValidatorLskLehrerStammdatenKuerzel({ get: () => this.proxy.kuerzelStatistik }, kontext), "kuerzelStatistik");

		// Personal-Typ
		this.addBlockingValidator(new ValidatorInputRequired(() => this.proxy.personalTyp), "personalTyp");

		// Nachname
		this.addValidator(new ValidatorLsnLehrerStammdatenNachname({ get: () => this.proxy.nachname }, kontext), "nachname");
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.nachname),
			[ValidatorLsn00LehrerStammdatenNachname, ValidatorLsn10LehrerStammdatenNachname], "nachname");
		this.addBlockingValidatorAsd(new ValidatorStringMatchesPattern(() => this.proxy.nachname, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES),
			[ValidatorLsn12LehrerStammdatenNachname], "nachname");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.nachname, null, LehrerIndividualdatenModelProxy.MAX_LENGTH_NACHNAME), "nachname");

		// Vorname
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.vorname),
			[ValidatorLsv00LehrerStammdatenVorname, ValidatorLsv10LehrerStammdatenVorname], "vorname");
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.vorname, null, LehrerIndividualdatenModelProxy.MAX_LENGTH_VORNAME), "vorname");
		this.addBlockingValidatorAsd(new ValidatorStringMatchesPattern(() => this.proxy.vorname, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES),
			[ValidatorLsv12LehrerStammdatenVorname], "vorname");
		this.addValidator(new ValidatorLsvLehrerStammdatenVorname({ get: () => this.proxy.vorname }, kontext), "vorname");

		// Geschlecht
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.geschlecht.value),
			[ValidatorLsg00LehrerStammdatenGeschlecht], "geschlecht");
		this.addValidator(new ValidatorLsgLehrerStammdatenGeschlecht({ get: () => this.geschlecht.value?.id ?? null }, kontext), "geschlecht");

		// Geburtsdatum
		this.addValidator(new ValidatorLsdLehrerStammdatenGeburtsdatum({ get: () => this.proxy.geburtsdatum }, kontext), "geburtsdatum");

		// Staatsangehörigkeit
		this.addBlockingValidatorAsd(new ValidatorInputRequired(() => this.proxy.idStaatsangehoerigkeit), [ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID],
			"idStaatsangehoerigkeit");
		this.addValidator(new ValidatorLssLehrerStammdatenStaatsangehoerigkeitID(
			{ get: () => this.proxy.idStaatsangehoerigkeit },
			{ get: () => kontext.getSchuljahresabschnitt()?.id ?? null },
			kontext
		), "idStaatsangehoerigkeit");

		// Akademischer Grad
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.titel, null, 20), "titel");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.titel, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "titel");

		// Amtsbezeichnung
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.amtsbezeichnung, null, 15), "amtsbezeichnung");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.amtsbezeichnung, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "amtsbezeichnung");

		// Straße
		// Der Validator wird je Attribut registriert, damit ein Fehler alle Teile der Straße für das Patchen sperrt
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "strassenname", "hausnummer", "hausnummerZusatz");
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "hausnummer", "strassenname", "hausnummerZusatz");
		this.addBlockingValidator(new ValidatorStrasse(() => this.adresse.value, 55, 10, 30), "hausnummerZusatz", "strassenname", "hausnummer");

		// Telefonnummer
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.telefon, null, 20), "telefon");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.telefon, StringPattern.IS_PHONE_NUMBER), "telefon");

		// Mobil oder Fax
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.telefonMobil, null, 20), "telefonMobil");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.telefonMobil, StringPattern.IS_PHONE_NUMBER), "telefonMobil");

		// Private E-Mail-Adresse
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.emailPrivat, null, 100), "emailPrivat");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.emailPrivat, StringPattern.IS_EMAIL), "emailPrivat");

		// Dienstliche E-Mail-Adresse
		this.addBlockingValidator(new ValidatorStringLength(() => this.proxy.emailDienstlich, null, 100), "emailDienstlich");
		this.addBlockingValidator(new ValidatorStringMatchesPattern(() => this.proxy.emailDienstlich, StringPattern.IS_EMAIL), "emailDienstlich");

		// Wohnort (plz, ortsname)
		this.addValidator(new ValidatorIooIntKatalogOrteOrtsname(
			{ get: () => this.wohnort.value?.plz ?? null },
			{ get: () => this.wohnort.value?.ortsname ?? null },
			{ get: () => this.wohnort.value?.idBundesland ?? null },
			kontext
		), "wohnortID");
		this.addValidator(new ValidatorIopIntKatalogOrtePlz(
			{ get: () => this.wohnort.value?.plz ?? null },
			{ get: () => this.wohnort.value?.ortsname ?? null },
			{ get: () => this.wohnort.value?.idBundesland ?? null },
			kontext
		), "wohnortID");
	}

	personalTyp = computed<PersonalTyp | null>({
		get: () => PersonalTyp.fromKuerzel(this.proxy.personalTyp) ?? null,
		set: (value) => this.proxy.personalTyp = value?.kuerzel ?? '',
	});

	geschlecht = computed<Geschlecht | null>({
		get: () => Geschlecht.fromValue(this.proxy.geschlecht) ?? null,
		set: (value) => this.proxy.geschlecht = value?.id ?? -1,
	});

	staatsangehoerigkeit = computed<NationalitaetenKatalogEintrag | null>({
		get: () => {
			const nationalitaet = Nationalitaeten.data().getWertByIDOrNull(this.proxy.idStaatsangehoerigkeit);
			return (nationalitaet === null) ? null : Nationalitaeten.data().getEintragBySchuljahrUndWert(this._schuleState.schuljahr, nationalitaet);
		},
		set: (value: NationalitaetenKatalogEintrag | null) => this.proxy.idStaatsangehoerigkeit = value?.id ?? null,
	});

	wohnort = computed<OrtKatalogEintrag | null>({
		get: () => this._orteState.orte.byId.get(this.proxy.wohnortID ?? -1) ?? null,
		set: (val) => this.proxy.wohnortID = val?.id ?? null,
	});

	ortsteil = computed<OrtsteilKatalogEintrag | null>({
		get: () => this._orteState.ortsteile.byId.get(this.proxy.ortsteilID ?? -1) ?? null,
		set: (val) => this.proxy.ortsteilID = val?.id ?? null,
	});

	adresse = computed<string | null>({
		get: () => AdressenUtils.combineStrasse(this.proxy.strassenname, this.proxy.hausnummer, this.proxy.hausnummerZusatz),
		set: (adresse: string | null) => {
			const [strassenname, hausnummer, hausnummerZusatz] = AdressenUtils.splitStrasse(adresse);
			this.proxy.strassenname = strassenname;
			this.proxy.hausnummer = hausnummer;
			this.proxy.hausnummerZusatz = hausnummerZusatz;
		},
	});
}
