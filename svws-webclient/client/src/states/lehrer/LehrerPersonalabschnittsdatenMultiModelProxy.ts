import type { LehrerBeschaeftigungsartKatalogEintrag } from "@core/asd/data/lehrer/LehrerBeschaeftigungsartKatalogEintrag";
import type { LehrerEinsatzstatusKatalogEintrag } from "@core/asd/data/lehrer/LehrerEinsatzstatusKatalogEintrag";
import type { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import type { LehrerRechtsverhaeltnisKatalogEintrag } from "@core/asd/data/lehrer/LehrerRechtsverhaeltnisKatalogEintrag";
import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
import { LehrerEinsatzstatus } from "@core/asd/types/lehrer/LehrerEinsatzstatus";
import { LehrerRechtsverhaeltnis } from "@core/asd/types/lehrer/LehrerRechtsverhaeltnis";
import { ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart } from "@core/asd/validate/lehrer/ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart";
import { ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart } from "@core/asd/validate/lehrer/ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart";
import { ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll } from "@core/asd/validate/lehrer/ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll";
import { ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll } from "@core/asd/validate/lehrer/ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll";
import { ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis } from "@core/asd/validate/lehrer/ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis";
import { ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis } from "@core/asd/validate/lehrer/ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { List } from "@core/java/util/List";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";

/**
 * Die Daten außerhalb der Personalabschnittsdaten, welche der {@link LehrerPersonalabschnittsdatenMultiModelProxy} benötigt.
 * Die Funktionen erhalten die ID des Lehrers und liefern die Werte einschließlich der ausstehenden Änderungen.
 */
export interface LehrerPersonalabschnittsdatenUmgebung {

	/** Die Staatsangehörigkeit aus den Stammdaten */
	idStaatsangehoerigkeit: (idLehrer: number) => number | null;

	/** Gibt an, ob für die Staatsangehörigkeit eine Änderung aussteht */
	isStaatsangehoerigkeitPending: () => boolean;

	/** Das Geburtsdatum aus den Stammdaten */
	geburtsdatum: (idLehrer: number) => string | null;

	/** Die Katalog-IDs der Lehrämter */
	lehraemter: (idLehrer: number) => List<number>;

	/** Die Schulen mit Kürzel aus dem Schulen-Katalog, zugeordnet zu deren Statistik-Schulnummer */
	mapSchulen: () => Map<string, SchulEintrag>;

}

/**
 * Der {@link MultiModelProxy} für die Personalabschnittsdaten (Beschäftigungsdaten) der Lehrer der Mehrfachauswahl im
 * aktuellen Schuljahresabschnitt. Die Datensätze werden über die ID des Lehrers identifiziert, da zu einem Lehrer noch
 * keine Abschnittsdaten vorhanden sein können. Es gelten die Validatoren der Einzelansicht.
 */
export class LehrerPersonalabschnittsdatenMultiModelProxy extends MultiModelProxy<LehrerPersonalabschnittsdaten> {

	/** Die Bezeichnungen der Attribute, z.B. für die Hinweise zu Fehlern der Validierung */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof LehrerPersonalabschnittsdaten, string>([
		["idRechtsverhaeltnis", "Rechtsverhältnis"],
		["idBeschaeftigungsart", "Beschäftigungsart"],
		["pflichtstundensoll", "Pflichtstundensoll"],
		["idEinsatzstatus", "Einsatzstatus"],
		["stammschulnummer", "Stammschule"],
	]);

	/** Die Daten außerhalb der Personalabschnittsdaten */
	private readonly _umgebung: LehrerPersonalabschnittsdatenUmgebung;

	/** Gibt den Anzeigetext für eine Stammschule zurück */
	private static getSchulnummerText(schulnummer: string, mapSchulen: Map<string, SchulEintrag>): string {
		const praefix = (`${useSchuleState().validatorKontext.getSchulnummer()}` === schulnummer) ? "Eigene Schule - " : "";
		const eintrag = mapSchulen.get(schulnummer);
		return `${praefix}${(eintrag === undefined) ? "" : `${eintrag.kuerzel} - `}${schulnummer}`;
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config     die Konfiguration des Proxies
	 * @param umgebung   die Daten außerhalb der Personalabschnittsdaten
	 */
	public constructor(config: MultiModelProxyConfiguration<LehrerPersonalabschnittsdaten>, umgebung: LehrerPersonalabschnittsdatenUmgebung) {
		super({
			...config,
			displayMappers: new Map<keyof LehrerPersonalabschnittsdaten, (value: any) => any>([
				["idRechtsverhaeltnis", (id: number) => LehrerRechtsverhaeltnis.data().getEintragByID(id)?.text],
				["idBeschaeftigungsart", (id: number) => LehrerBeschaeftigungsart.data().getEintragByID(id)?.text],
				["idEinsatzstatus", (id: number) => LehrerEinsatzstatus.data().getEintragByID(id)?.text],
				["stammschulnummer", (schulnummer: string) => LehrerPersonalabschnittsdatenMultiModelProxy.getSchulnummerText(schulnummer, umgebung.mapSchulen())],
			]),
			attributBezeichnungen: LehrerPersonalabschnittsdatenMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN,
		});
		this._umgebung = umgebung;
	}

	protected override addValidatoren(record: MultiModelProxyRecord<LehrerPersonalabschnittsdaten>): void {
		const kontext = useSchuleState().validatorKontext;

		// Rechtsverhältnis: Die Prüfung hängt auch von der Staatsangehörigkeit ab, die sich im Bereich der Stammdaten ändern kann
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.idRechtsverhaeltnis),
			[ValidatorLppr00LehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis], "idRechtsverhaeltnis");
		record.addConfiguredValidator(new ValidatorLpprLehrerPersonaldatenPersonalabschnittsdatenRechtsverhaeltnis(
			{ get: () => record.proxy.idSchuljahresabschnitt },
			{ get: () => this._umgebung.idStaatsangehoerigkeit(record.id) },
			{ get: () => record.proxy.idRechtsverhaeltnis },
			{ get: () => this._umgebung.geburtsdatum(record.id) },
			{ get: () => this._umgebung.lehraemter(record.id) },
			kontext), { isBlocking: false, props: ["idRechtsverhaeltnis"], isActive: () => this._umgebung.isStaatsangehoerigkeitPending() });

		// Beschäftigungsart
		record.addBlockingValidatorAsd(new ValidatorInputRequired(() => record.proxy.idBeschaeftigungsart),
			[ValidatorLppb00LehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart], "idBeschaeftigungsart");
		record.addValidator(new ValidatorLppbLehrerPersonaldatenPersonalabschnittsdatenBeschaeftigungsart(
			{ get: () => record.proxy.idSchuljahresabschnitt },
			{ get: () => record.proxy.idBeschaeftigungsart },
			{ get: () => record.proxy.idEinsatzstatus ?? -1 },
			{ get: () => record.proxy.pflichtstundensoll },
			kontext), "idBeschaeftigungsart", "idEinsatzstatus", "pflichtstundensoll");

		// Pflichtstundensoll
		record.addBlockingValidatorAsd(new ValidatorNumberRange(() => record.proxy.pflichtstundensoll, 0, null),
			[ValidatorLppp10LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll], "pflichtstundensoll");
		record.addValidator(new ValidatorLpppLehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(
			{ get: () => record.proxy.pflichtstundensoll },
			{ get: () => record.proxy.idEinsatzstatus },
			{ get: () => record.proxy.idBeschaeftigungsart },
			kontext), "pflichtstundensoll", "idEinsatzstatus", "idBeschaeftigungsart");

		// Einsatzstatus
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.idEinsatzstatus), "idEinsatzstatus");

		// Stammschule
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.stammschulnummer), "stammschulnummer");
	}

	/** Das Rechtsverhältnis als Katalogeintrag */
	public rechtsverhaeltnis = this.attribute({
		attr: "idRechtsverhaeltnis", defaultValue: null,
		fromPending: (id: number | null): LehrerRechtsverhaeltnisKatalogEintrag | null => LehrerRechtsverhaeltnis.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Die Beschäftigungsart als Katalogeintrag */
	public beschaeftigungsart = this.attribute({
		attr: "idBeschaeftigungsart", defaultValue: null,
		fromPending: (id: number | null): LehrerBeschaeftigungsartKatalogEintrag | null => LehrerBeschaeftigungsart.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Der Einsatzstatus als Katalogeintrag */
	public einsatzstatus = this.attribute({
		attr: "idEinsatzstatus", defaultValue: null,
		fromPending: (id: number | null): LehrerEinsatzstatusKatalogEintrag | null => LehrerEinsatzstatus.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	public stammschulnummer = this.attribute({ attr: "stammschulnummer", defaultValue: null });

	public pflichtstundensoll = this.attribute({ attr: "pflichtstundensoll", defaultValue: null, emptyRemovesPending: true });

}
