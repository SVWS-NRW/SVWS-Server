import type { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import type { NationalitaetenKatalogEintrag } from "@core/asd/data/schule/NationalitaetenKatalogEintrag";
import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
import { ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID } from "@core/asd/validate/lehrer/ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID";
import { ValidatorLssLehrerStammdatenStaatsangehoerigkeitID } from "@core/asd/validate/lehrer/ValidatorLssLehrerStammdatenStaatsangehoerigkeitID";
import { PersonalTyp } from "@core/core/types/PersonalTyp";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

/**
 * Der {@link MultiModelProxy} für die Stammdaten der Lehrer der Mehrfachauswahl. Er bereitet die ausstehenden Änderungen
 * für die Anzeige und die Bindung in der UI auf und meldet die Validatoren je Lehrer an. Diese entsprechen denen der
 * Einzelansicht.
 */
export class LehrerStammdatenMultiModelProxy extends MultiModelProxy<LehrerStammdaten> {

	/** Die Mapper für Attribute, die eine individuelle Aufbereitung in der UI benötigen */
	private static readonly DISPLAY_MAPPERS = new Map<keyof LehrerStammdaten, (value: any) => any>([
		["istSichtbar", MultiModelProxy.booleanDisplayMapper],
		["istRelevantFuerStatistik", MultiModelProxy.booleanDisplayMapper],
		["personalTyp", (value: string) => PersonalTyp.fromKuerzel(value)?.bezeichnung ?? "Keine Daten"],
		["idStaatsangehoerigkeit", (value: number | null) => LehrerStammdatenMultiModelProxy.getStaatsangehoerigkeit(value)?.staatsangehoerigkeit],
		["amtsbezeichnung", (value: string) => (value === "") ? "Keine Daten" : value],
	]);

	/** Die Bezeichnungen der Attribute, z.B. für die Hinweise zu Fehlern der Validierung */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof LehrerStammdaten, string>([
		["personalTyp", "Personal-Typ"],
		["idStaatsangehoerigkeit", "Staatsangehörigkeit"],
		["amtsbezeichnung", "Amtsbezeichnung"],
		["istSichtbar", "Ist sichtbar"],
		["istRelevantFuerStatistik", "Ist relevant für Statistik"],
	]);

	/** Bestimmt den Katalogeintrag der Staatsangehörigkeit im Schuljahr der Schule */
	private static getStaatsangehoerigkeit(id: number | null): NationalitaetenKatalogEintrag | null {
		return Nationalitaeten.data().getWertByIDOrNull(id)?.daten(useSchuleState().schuljahr) ?? null;
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config   die Konfiguration des Proxies
	 */
	public constructor(config: MultiModelProxyConfiguration<LehrerStammdaten>) {
		super({ ...config, displayMappers: LehrerStammdatenMultiModelProxy.DISPLAY_MAPPERS, attributBezeichnungen: LehrerStammdatenMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN });
	}

	protected override addValidatoren(record: MultiModelProxyRecord<LehrerStammdaten>): void {
		const kontext = useSchuleState().validatorKontext;

		// Personal-Typ
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.personalTyp), "personalTyp");

		// Staatsangehörigkeit
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.idStaatsangehoerigkeit), [ValidatorLss00LehrerStammdatenStaatsangehoerigkeitID],
			"idStaatsangehoerigkeit");
		record.addValidator(new ValidatorLssLehrerStammdatenStaatsangehoerigkeitID(
			{ get: () => record.proxy.idStaatsangehoerigkeit }, { get: () => kontext.getSchuljahresabschnitt()?.id ?? null }, kontext), "idStaatsangehoerigkeit");

		// Amtsbezeichnung
		record.addBlockingValidator(new ValidatorStringLength(() => record.proxy.amtsbezeichnung, null, 15), "amtsbezeichnung");
		record.addBlockingValidator(new ValidatorStringMatchesPattern(() => record.proxy.amtsbezeichnung, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES), "amtsbezeichnung");
	}

	public istSichtbar = this.attribute({ attr: "istSichtbar", defaultValue: false });

	public istRelevantFuerStatistik = this.attribute({ attr: "istRelevantFuerStatistik", defaultValue: false });

	/** Der Personal-Typ als Core-Type */
	public personalTyp = this.attribute({
		attr: "personalTyp", defaultValue: null,
		fromPending: (value: string): PersonalTyp | null => PersonalTyp.fromKuerzel(value),
		toPending: value => value?.kuerzel,
	});

	/** Die Staatsangehörigkeit als Katalogeintrag */
	public staatsangehoerigkeit = this.attribute({
		attr: "idStaatsangehoerigkeit", defaultValue: null,
		fromPending: (value: number | null): NationalitaetenKatalogEintrag | null => LehrerStammdatenMultiModelProxy.getStaatsangehoerigkeit(value),
		toPending: value => value?.id,
	});

	public amtsbezeichnung = this.attribute({ attr: "amtsbezeichnung", defaultValue: null, emptyRemovesPending: true });

}
