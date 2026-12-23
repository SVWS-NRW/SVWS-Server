import type { ComputedRef, ShallowRef, WritableComputedRef } from "vue";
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
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { SchuldateiUtils } from "@core/schulen/v1/utils/SchuldateiUtils";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useEntlassgruendeState } from "@ui/states/kataloge/EntlassgruendeState";
import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { useKindergaertenState } from "@ui/states/kataloge/KindergaertenState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";

import { ValidatorSchuelerSchulbesuchAbschlussBerufsbildend } from "./validation/ValidatorSchuelerSchulbesuchAbschlussBerufsbildend";
import { ValidatorSchuelerSchulbesuchHerkunft } from "./validation/ValidatorSchuelerSchulbesuchHerkunft";
import { ValidatorSchuelerSchulbesuchSchuljahrEntlassung } from "./validation/ValidatorSchuelerSchulbesuchSchuljahrEntlassung";

/** Die Art der Herkunft im Schuljahr vor der Aufnahme */
export type SchulbesuchHerkunftsart = "SCHULE_IN_NRW" | "SONSTIGE_SCHULE" | "KEIN_SCHULBESUCH";

/** Die Herkunft eines Schülers im Schuljahr vor der Aufnahme */
interface SchulbesuchHerkunft {

	/** Die Art der Herkunft */
	art: SchulbesuchHerkunftsart;

	/** Das Kürzel der Schulform der vorherigen Schule oder null, wenn es keine gibt */
	schulform: string | null;

}

/** Die Attribute, die es nur bei einer bestimmten Herkunft gibt */
type HerkunftAttribut = "idHerkunftSchulformVorherigeSchule" | "idSchulgliederungVorherigeSchule" | "schluesselCoreTypeFachklasseVorherigeSchule"
	| "entlassdatumVorherigeSchule" | "kuerzelEntlassjahrgangVorherigeSchule" | "idEntlassgrundVorherigeSchule" | "idHochschulabschluss"
	| "schluesselAbschlussartAllgemeinbildendVorherigeSchule" | "berufsabschlussVorhandenVorherigeSchule" | "idHerkunftsartVersetzungVorherigeSchule";

/**
 * Der {@link MultiModelProxy} für die Schulbesuchsdaten der Schüler der Mehrfachauswahl. Die Merkmale und die bisher besuchten
 * Schulen sind Listen und daher nicht enthalten.
 */
export class SchuelerSchulbesuchMultiModelProxy extends MultiModelProxy<SchuelerSchulbesuchsdaten> {

	/** Die Mapper für Attribute, die eine individuelle Aufbereitung in der UI benötigen */
	private static readonly DISPLAY_MAPPERS = new Map<keyof SchuelerSchulbesuchsdaten, (value: any) => any>([
		["idVorherigeSchule", (id: number) => SchuelerSchulbesuchMultiModelProxy.getSchuleText(id)],
		["idHerkunftSchulformVorherigeSchule", (id: number) => SchuelerSchulbesuchMultiModelProxy.getEintragText(HerkunftSchulform.data().getEintragByID(id))],
		["idHerkunftSonstigeVorherigeSchule", (id: number) => SchuelerSchulbesuchMultiModelProxy.getEintragText(HerkunftSonstige.data().getEintragByID(id))],
		["entlassdatumVorherigeSchule", MultiModelProxy.dateDisplayMapper],
		["kuerzelEntlassjahrgangVorherigeSchule", (kuerzel: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(Jahrgaenge.data().getWertBySchluessel(kuerzel)?.historie().getLast())],
		["idHerkunftsartVersetzungVorherigeSchule", (id: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(Herkunftsarten.data().getEintragByID(Number(id)))],
		["bemerkungVorherigeSchule", (value: string) => (value === "") ? "Keine Daten" : value],
		["idEntlassgrundVorherigeSchule", (id: number) => useEntlassgruendeState().entlassgruende.byId.get(id)?.bezeichnung ?? "Keine Daten"],
		["schluesselAbschlussartAllgemeinbildendVorherigeSchule", (schluessel: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluessel)?.historie().getLast())],
		["berufsabschlussVorhandenVorherigeSchule", MultiModelProxy.booleanDisplayMapper],
		["idSchulgliederungVorherigeSchule", (id: number) => SchuelerSchulbesuchMultiModelProxy.getEintragText(HerkunftBildungsgang.data().getEintragByID(id))],
		["schluesselCoreTypeFachklasseVorherigeSchule", (schluessel: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(Fachklasse.data().getWertBySchluessel(schluessel)?.historie().getLast())],
		["idHochschulabschluss", (id: number) => SchuelerSchulbesuchMultiModelProxy.getEintragText(Hochschulabschluss.data().getEintragByID(id))],
		["entlassdatumDieseSchule", MultiModelProxy.dateDisplayMapper],
		["idEntlassjahrgangDieseSchule", (id: number) => useJahrgaengeState().jahrgaenge.byId.get(id)?.bezeichnung ?? "Keine Daten"],
		["idEntlassgrundDieseSchule", (id: number) => useEntlassgruendeState().entlassgruende.byId.get(id)?.bezeichnung ?? "Keine Daten"],
		["schluesselAbschlussartAllgemeinbildendDieseSchule", (schluessel: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluessel)?.historie().getLast())],
		["schluesselAbschlussartBerufsbildendDieseSchule", (schluessel: string) => SchuelerSchulbesuchMultiModelProxy.getEintragText(SchulabschlussBerufsbildend.data().getWertBySchluessel(schluessel)?.historie().getLast())],
		["idAufnehmendeSchule", (id: number) => SchuelerSchulbesuchMultiModelProxy.getSchuleText(id)],
		["wechseldatumAufnehmendeSchule", MultiModelProxy.dateDisplayMapper],
		["wechselBestaetigtAufnehmendeSchule", MultiModelProxy.booleanDisplayMapper],
		["idKindergarten", (id: number) => useKindergaertenState().kindergaerten.byId.get(id)?.bezeichnung ?? "Keine Daten"],
		["idDauerKindergartenbesuch", (id: number) => Kindergartenbesuch.data().getEintragByID(id)?.text ?? "Keine Daten"],
		["verpflichtungSprachfoerderkurs", MultiModelProxy.booleanDisplayMapper],
		["teilnahmeSprachfoerderkurs", MultiModelProxy.booleanDisplayMapper],
		["idEinschulungsartGrundschule", (id: number) => Einschulungsart.data().getEintragByID(id)?.text ?? "Keine Daten"],
		["idEingangsphaseGrundschule", (id: number) => PrimarstufeSchuleingangsphaseBesuchsjahre.data().getEintragByID(id)?.text ?? "Keine Daten"],
		["idUebergangsempfehlungGrundschule", (id: number) => Uebergangsempfehlung.data().getEintragByID(id)?.text ?? "Keine Daten"],
		["kuerzelErsteSchulformSek1", (kuerzel: string) => Schulform.data().getWertByKuerzel(kuerzel)?.historie().getLast().text ?? "Keine Daten"],
	]);

	/** Die Bezeichnungen der Attribute, z.B. für die Hinweise zu Fehlern der Validierung */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof SchuelerSchulbesuchsdaten, string>([
		["idHerkunftSchulformVorherigeSchule", "Schulform der vorherigen Schule"],
		["idSchulgliederungVorherigeSchule", "Schulgliederung der vorherigen Schule"],
		["schluesselCoreTypeFachklasseVorherigeSchule", "Fachklasse der vorherigen Schule"],
		["entlassdatumVorherigeSchule", "Entlassdatum der vorherigen Schule"],
		["kuerzelEntlassjahrgangVorherigeSchule", "Entlassjahrgang der vorherigen Schule"],
		["idEntlassgrundVorherigeSchule", "Entlassgrund der vorherigen Schule"],
		["idHochschulabschluss", "Hochschulabschluss"],
		["schluesselAbschlussartAllgemeinbildendVorherigeSchule", "Allgemeinbildender Abschluss der vorherigen Schule"],
		["berufsabschlussVorhandenVorherigeSchule", "Berufsabschluss vorhanden"],
		["idHerkunftsartVersetzungVorherigeSchule", "Versetzung"],
		["bemerkungVorherigeSchule", "Bemerkung"],
		["schluesselAbschlussartBerufsbildendDieseSchule", "Berufsbildender Abschluss der eigenen Schule"],
		["einschulungsjahrGrundschule", "Einschulung"],
		["wechseljahrSekI", "Jahr Wechsel Sek I"],
		["wechseljahrSekII", "Jahr Wechsel Sek II"],
		["idVorherigeSchule", "Vorherige Schule"],
		["idHerkunftSonstigeVorherigeSchule", "Vorherige Tätigkeit / Herkunft"],
		["entlassdatumDieseSchule", "Entlassdatum der eigenen Schule"],
		["idEntlassjahrgangDieseSchule", "Entlassjahrgang der eigenen Schule"],
		["idEntlassgrundDieseSchule", "Entlassgrund der eigenen Schule"],
		["schluesselAbschlussartAllgemeinbildendDieseSchule", "Allgemeinbildender Abschluss der eigenen Schule"],
		["idAufnehmendeSchule", "Aufnehmende Schule"],
		["wechseldatumAufnehmendeSchule", "Wechseldatum zur aufnehmenden Schule"],
		["wechselBestaetigtAufnehmendeSchule", "Aufnahme bestätigt"],
		["idKindergarten", "Kindergarten"],
		["idDauerKindergartenbesuch", "Dauer des Kindergartenbesuchs"],
		["verpflichtungSprachfoerderkurs", "Verpflichtung für Sprachförderkurs"],
		["teilnahmeSprachfoerderkurs", "Teilnahme an Sprachförderkurs"],
		["idEinschulungsartGrundschule", "Einschulungsart"],
		["idEingangsphaseGrundschule", "EP-Jahre"],
		["idUebergangsempfehlungGrundschule", "Übergangsempfehlung Jg. 5"],
		["kuerzelErsteSchulformSek1", "Erste Schulform Sek I"],
	]);

	/** Die Schulformen, bei denen es eine Schulgliederung der vorherigen Schule gibt */
	private static readonly SCHULFORMEN_BK_SB_WB = ["BK", "SB", "WB"];

	/** Die Bedingungen, unter denen es ein Attribut bei einer Herkunft gibt (wie in der Einzelansicht) */
	private static readonly HERKUNFT_BEDINGUNGEN: Record<HerkunftAttribut, (herkunft: SchulbesuchHerkunft) => boolean> = {
		idHerkunftSchulformVorherigeSchule: h => h.art === "SONSTIGE_SCHULE",
		idSchulgliederungVorherigeSchule: h => SchuelerSchulbesuchMultiModelProxy.isBKOrSBOrWB(h),
		schluesselCoreTypeFachklasseVorherigeSchule: h => SchuelerSchulbesuchMultiModelProxy.isBKOrSBOrWB(h) && (h.schulform !== "WB"),
		entlassdatumVorherigeSchule: h => h.art !== "KEIN_SCHULBESUCH",
		kuerzelEntlassjahrgangVorherigeSchule: h => h.art !== "KEIN_SCHULBESUCH",
		idEntlassgrundVorherigeSchule: h => h.art !== "KEIN_SCHULBESUCH",
		idHochschulabschluss: h => (h.art === "SONSTIGE_SCHULE") && [Schulform.BK, Schulform.SB, Schulform.WB].includes(useSchuleState().schulform),
		schluesselAbschlussartAllgemeinbildendVorherigeSchule: h => (h.schulform !== "G") && (useSchuleState().schulform !== Schulform.G),
		berufsabschlussVorhandenVorherigeSchule: h => ((h.art === "KEIN_SCHULBESUCH") || SchuelerSchulbesuchMultiModelProxy.isBKOrSBOrWB(h))
			&& (useSchuleState().schulform !== Schulform.G),
		idHerkunftsartVersetzungVorherigeSchule: h => h.art !== "KEIN_SCHULBESUCH",
	};

	/**
	 * Die Angaben zur vorherigen Schule, die der Server nach dem Schuljahr der Entlassung auflöst, mit der Prüfung, ob es
	 * einen Wert in einem Schuljahr gibt
	 */
	private static readonly ABHAENGIG_VOM_SCHULJAHR_ENTLASSUNG: [HerkunftAttribut, (value: any, schuljahr: number) => boolean][] = [
		["idHerkunftSchulformVorherigeSchule", (id: number, schuljahr) => HerkunftSchulform.data().getWertByIDOrNull(id)?.daten(schuljahr) !== null],
		["idSchulgliederungVorherigeSchule", (id: number, schuljahr) => HerkunftBildungsgang.data().getWertByIDOrNull(id)?.daten(schuljahr) !== null],
		["kuerzelEntlassjahrgangVorherigeSchule", (kuerzel: string, schuljahr) => Jahrgaenge.data().getWertBySchluessel(kuerzel)?.daten(schuljahr) !== null],
	];

	/** Die Attribute, deren Werte von der Schulform abhängen. Sie setzen dieselbe Art der Herkunft und Schulform bei allen Schülern voraus */
	private static readonly ATTRIBUTE_COMMON_HERKUNFT: HerkunftAttribut[] = ["idSchulgliederungVorherigeSchule", "schluesselCoreTypeFachklasseVorherigeSchule",
		"kuerzelEntlassjahrgangVorherigeSchule"];

	/** Die vom Benutzer gewählte Art der Herkunft oder null. Sie bestimmt nur die angebotenen Werte und ist selbst keine Änderung */
	private readonly _selectedHerkunftsart: ShallowRef<SchulbesuchHerkunftsart | null> = shallowRef(null);

	/** Die verschiedenen Herkünfte der Schüler unter Berücksichtigung der ausstehenden Änderungen */
	private readonly _herkuenfte: ComputedRef<SchulbesuchHerkunft[]>;

	/** Die Schulbesuchsdaten der Schüler */
	private readonly _getDaten: () => Iterable<SchuelerSchulbesuchsdaten>;

	/** Die Schulbesuchsdaten der Schüler nach deren ID, z.B. für die Validatoren der einzelnen Schüler */
	private readonly _schulbesuchsdatenById: ComputedRef<Map<number, SchuelerSchulbesuchsdaten>> = computed(() => new Map([...this._getDaten()].map(daten => [daten.id, daten])));

	/** Gibt zurück, ob die vorherige Schule ein Berufskolleg oder Weiterbildungskolleg ist */
	private static isBKOrSBOrWB(herkunft: SchulbesuchHerkunft): boolean {
		return (herkunft.schulform !== null) && SchuelerSchulbesuchMultiModelProxy.SCHULFORMEN_BK_SB_WB.includes(herkunft.schulform);
	}

	/** Bestimmt den Anzeigetext zu einer Schule */
	private static getSchuleText(id: number): string {
		const schule = SchuelerSchulbesuchMultiModelProxy.getSchule(id);
		return (schule === null) ? "Keine Daten" : `${schule.schulnummerStatistik}: ${schule.name}`;
	}

	/** Bestimmt den Anzeigetext zu dem Eintrag eines Core-Types */
	private static getEintragText(eintrag: { kuerzel: string, text: string } | null | undefined): string {
		return ((eintrag === null) || (eintrag === undefined)) ? "Keine Daten" : `${eintrag.kuerzel} - ${eintrag.text}`;
	}

	/** Bestimmt die Schule aus dem Katalog */
	private static getSchule(id: number | null): SchulEintrag | null {
		return (id === null) ? null : (useHerkunftschulenState().herkunftschulen.byId.get(id) ?? null);
	}

	/**
	 * Bestimmt die Art der Herkunft zu einer Schule anhand der Statistik-Schulnummer.
	 *
	 * @param schule   die Schule oder null
	 *
	 * @returns die Art der Herkunft
	 */
	public static getHerkunftsart(schule: SchulEintrag | null): SchulbesuchHerkunftsart {
		if (SchuldateiUtils.istSchulnummerSchuleNRW(schule?.schulnummerStatistik ?? null)) {
			return "SCHULE_IN_NRW";
		}
		return SchuldateiUtils.istSchulnummerSonstigeSchule(schule?.schulnummerStatistik ?? null) ? "SONSTIGE_SCHULE" : "KEIN_SCHULBESUCH";
	}

	/** Bestimmt das Schuljahr, dessen Katalogeinträge verwendet werden */
	private static get schuljahr(): number {
		return useAbschnittState().auswahl.schuljahr;
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config   die Konfiguration des Proxies
	 */
	public constructor(config: MultiModelProxyConfiguration<SchuelerSchulbesuchsdaten>) {
		super({ ...config, displayMappers: SchuelerSchulbesuchMultiModelProxy.DISPLAY_MAPPERS, attributBezeichnungen: SchuelerSchulbesuchMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN });
		this._getDaten = config.data;
		this._herkuenfte = computed(() => {
			const result = new Map<string, SchulbesuchHerkunft>();
			for (const daten of this._getDaten()) {
				const herkunft = this.getHerkunft(daten);
				result.set(`${herkunft.art}:${herkunft.schulform}`, herkunft);
			}
			return [...result.values()];
		});
	}

	protected override addValidatoren(record: MultiModelProxyRecord<SchuelerSchulbesuchsdaten>): void {
		record.addBlockingValidator(new ValidatorInputRequired(() => this.isSchulformMissingForSonstigeSchule(record.id) ? null : true), "idHerkunftSchulformVorherigeSchule", "idVorherigeSchule");
		record.addBlockingValidator(new ValidatorInputRequired(() => this.isTaetigkeitMissingForKeinSchulbesuch(record.id) ? null : true), "idHerkunftSonstigeVorherigeSchule", "idVorherigeSchule");
		record.addBlockingValidator(new ValidatorStringLength(() => record.proxy.bemerkungVorherigeSchule, null, 255), "bemerkungVorherigeSchule");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.einschulungsjahrGrundschule, 1900, 2100), "einschulungsjahrGrundschule");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.wechseljahrSekI, 1900, 2100), "wechseljahrSekI");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.wechseljahrSekII, 1900, 2100), "wechseljahrSekII");
		for (const [attr, gibtEs] of SchuelerSchulbesuchMultiModelProxy.ABHAENGIG_VOM_SCHULJAHR_ENTLASSUNG) {
			record.addBlockingValidator(new ValidatorSchuelerSchulbesuchSchuljahrEntlassung(() => record.proxy[attr], () => record.proxy.entlassdatumVorherigeSchule, gibtEs),
				attr, "entlassdatumVorherigeSchule");
		}
		for (const attr of Object.keys(SchuelerSchulbesuchMultiModelProxy.HERKUNFT_BEDINGUNGEN) as HerkunftAttribut[]) {
			const props = new Set<keyof SchuelerSchulbesuchsdaten>([attr, "idVorherigeSchule", "idHerkunftSonstigeVorherigeSchule", "idHerkunftSchulformVorherigeSchule"]);
			record.addBlockingValidator(new ValidatorSchuelerSchulbesuchHerkunft(() => this.isPendingValuePassendZurHerkunft(record.id, attr)), attr, ...props);
		}
		// Wie bisher wird nur ein ausstehender berufsbildender Abschluss geprüft, gespeicherte bleiben unberührt
		record.addBlockingValidator(new ValidatorSchuelerSchulbesuchAbschlussBerufsbildend(() => this.pending.schluesselAbschlussartBerufsbildendDieseSchule,
			() => record.proxy.schluesselAbschlussartAllgemeinbildendDieseSchule), "schluesselAbschlussartBerufsbildendDieseSchule", "schluesselAbschlussartAllgemeinbildendDieseSchule");
	}

	/** Gibt zurück, ob die vorherige Schule des Schülers eine sonstige Schule ist und die Angabe der Schulform fehlt */
	private isSchulformMissingForSonstigeSchule(id: number): boolean {
		const daten = this._schulbesuchsdatenById.value.get(id);
		if (daten === undefined) {
			return false;
		}
		const herkunft = this.getHerkunft(daten);
		return (herkunft.art === "SONSTIGE_SCHULE") && (herkunft.schulform === null);
	}

	/** Gibt zurück, ob der Schüler vorher keine Schule besucht hat und die Angabe der vorherigen Tätigkeit / Herkunft fehlt */
	private isTaetigkeitMissingForKeinSchulbesuch(id: number): boolean {
		const daten = this._schulbesuchsdatenById.value.get(id);
		if (daten === undefined) {
			return false;
		}
		const { idHerkunftSonstigeVorherigeSchule = daten.idHerkunftSonstigeVorherigeSchule } = this.pending;
		return (this.getHerkunft(daten).art === "KEIN_SCHULBESUCH") && (idHerkunftSonstigeVorherigeSchule === null);
	}

	/** Bestimmt das Schuljahr der Entlassung von der vorherigen Schule unter Berücksichtigung der ausstehenden Änderung, null ohne Entlassdatum */
	private getSchuljahrEntlassung(daten: SchuelerSchulbesuchsdaten): number | null {
		const { entlassdatumVorherigeSchule: datum = daten.entlassdatumVorherigeSchule } = this.pending;
		return (datum === null) ? null : DateUtils.getSchuljahrFromDateISO8601(datum);
	}

	/**
	 * Das Schuljahr, nach dem die Kataloge der vorherigen Schule ausgewählt werden: wie im Server das Schuljahr der Entlassung,
	 * wenn es für alle Schüler gleich ist, ansonsten das Schuljahr des Abschnitts.
	 */
	public readonly schuljahrEntlassung: ComputedRef<number> = computed(() => {
		const schuljahre = new Set([...this._getDaten()].map(daten => this.getSchuljahrEntlassung(daten)));
		const [schuljahr = null] = schuljahre;
		return ((schuljahre.size === 1) && (schuljahr !== null)) ? schuljahr : SchuelerSchulbesuchMultiModelProxy.schuljahr;
	});

	/** Bestimmt die Herkunft eines Schülers unter Berücksichtigung der ausstehenden Änderungen */
	private getHerkunft(daten: SchuelerSchulbesuchsdaten): SchulbesuchHerkunft {
		const { idVorherigeSchule = daten.idVorherigeSchule, idHerkunftSonstigeVorherigeSchule = null } = this.pending;
		const schule = (idHerkunftSonstigeVorherigeSchule === null) ? SchuelerSchulbesuchMultiModelProxy.getSchule(idVorherigeSchule) : null;
		const art = SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(schule);
		if ((schule === null) || (art === "KEIN_SCHULBESUCH")) {
			return { art, schulform: null };
		}
		if (art === "SCHULE_IN_NRW") {
			return { art, schulform: Schulform.data().getEintragByID(schule.idSchulform ?? -1)?.kuerzel ?? null };
		}
		// Bei einer neuen Schule übernimmt der Server deren Schulform aus dem Katalog der Schulen
		const idBisher = (schule.id === daten.idVorherigeSchule) ? daten.idHerkunftSchulformVorherigeSchule : schule.idSchulform;
		const { idHerkunftSchulformVorherigeSchule: idSchulform = idBisher } = this.pending;
		return { art, schulform: HerkunftSchulform.data().getEintragByID(idSchulform ?? -1)?.kuerzel ?? null };
	}

	/**
	 * Die angezeigte Art der Herkunft: die gewählte oder die gemeinsame Art aller Schüler, null bei verschiedenen. Das Wählen
	 * verwirft eine ausstehende Schule bzw. Tätigkeit, geändert wird die Herkunft erst durch deren Auswahl.
	 */
	public readonly herkunftsart: WritableComputedRef<SchulbesuchHerkunftsart | null> = computed({
		get: () => {
			if (this._selectedHerkunftsart.value !== null) {
				return this._selectedHerkunftsart.value;
			}
			const arten = new Set(this._herkuenfte.value.map(h => h.art));
			return (arten.size === 1) ? [...arten][0] : null;
		},
		set: art => {
			if (art === this.herkunftsart.value) {
				return;
			}
			this.removePending("idVorherigeSchule");
			this.removePending("idHerkunftSchulformVorherigeSchule");
			this.removePending("idHerkunftSonstigeVorherigeSchule");
			this._selectedHerkunftsart.value = art;
		},
	});

	/** Die Schulen zur Auswahl als vorherige Schule: die Schulen der angezeigten Art der Herkunft */
	public readonly schulen: ComputedRef<SchulEintrag[]> = computed(() => {
		const art = this.herkunftsart.value;
		return ((art === null) || (art === "KEIN_SCHULBESUCH")) ? []
			: [...useHerkunftschulenState().herkunftschulen.list].filter(schule => SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(schule) === art);
	});

	/** Die gemeinsame Schulform der vorherigen Schulen oder null, wenn es keine gibt */
	public readonly schulformVorherigeSchule: ComputedRef<Schulform | null> = computed(() =>
		(this._herkuenfte.value.length === 1) ? Schulform.data().getWertByKuerzel(this._herkuenfte.value[0].schulform ?? "") : null);

	/**
	 * Gibt zurück, ob ein Attribut der vorherigen Schule angezeigt wird. Das ist der Fall, wenn es dieses bei mindestens einem
	 * Schüler gibt oder eine Änderung aussteht, damit diese zurückgenommen werden kann.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns true, wenn das Attribut angezeigt wird
	 */
	public isHerkunftAttributVisible(attr: HerkunftAttribut): boolean {
		return this.isPending(attr) || this._herkuenfte.value.some(SchuelerSchulbesuchMultiModelProxy.HERKUNFT_BEDINGUNGEN[attr]);
	}

	/**
	 * Gibt zurück, ob ein Attribut der vorherigen Schule geändert werden kann. Das ist der Fall, wenn es dieses bei allen
	 * Schülern gibt. Hängen seine Werte von der Schulform ab, so muss auch diese bei allen gleich sein.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns true, wenn das Attribut geändert werden kann
	 */
	public isHerkunftAttributAllowed(attr: HerkunftAttribut): boolean {
		return this._herkuenfte.value.every(SchuelerSchulbesuchMultiModelProxy.HERKUNFT_BEDINGUNGEN[attr])
			&& ((this._herkuenfte.value.length === 1) || !SchuelerSchulbesuchMultiModelProxy.ATTRIBUTE_COMMON_HERKUNFT.includes(attr));
	}

	/** Gibt zurück, ob mindestens ein angezeigtes Attribut der vorherigen Schule gesperrt ist */
	public get hasLockedHerkunftAttribut(): boolean {
		return (Object.keys(SchuelerSchulbesuchMultiModelProxy.HERKUNFT_BEDINGUNGEN) as HerkunftAttribut[])
			.some(attr => this.isHerkunftAttributVisible(attr) && !this.isHerkunftAttributAllowed(attr));
	}

	/**
	 * Gibt zurück, ob der ausstehende Wert eines Attributes zur Herkunft eines Schülers passt: Es gibt das Attribut bei dieser
	 * Herkunft und Schulgliederung bzw. Entlassjahrgang gibt es an deren Schulform. Ohne ausstehenden Wert passt er immer.
	 */
	private isPendingValuePassendZurHerkunft(id: number, attr: HerkunftAttribut): boolean {
		const value = this.pending[attr];
		const daten = this._schulbesuchsdatenById.value.get(id);
		if ((value === undefined) || (daten === undefined)) {
			return true;
		}
		const herkunft = this.getHerkunft(daten);
		if (!SchuelerSchulbesuchMultiModelProxy.HERKUNFT_BEDINGUNGEN[attr](herkunft)) {
			return false;
		}
		const schulform = Schulform.data().getWertByKuerzel(herkunft.schulform ?? "");
		if ((value === null) || (schulform === null)) {
			return true;
		}
		if (attr === "idSchulgliederungVorherigeSchule") {
			return HerkunftBildungsgang.data().getWerteBySchulform(schulform).contains(HerkunftBildungsgang.data().getWertByIDOrNull(value as number));
		}
		if (attr === "kuerzelEntlassjahrgangVorherigeSchule") {
			return Jahrgaenge.data().getWerteBySchulform(schulform).contains(Jahrgaenge.data().getWertBySchluessel(value as string));
		}
		return true;
	}

	/**
	 * Gibt zurück, ob alle Schüler unter Berücksichtigung der ausstehenden Änderung einen allgemeinbildenden Abschluss der
	 * eigenen Schule haben. Nur dann kann ein berufsbildender gewählt werden.
	 *
	 * @returns true, wenn alle Schüler einen allgemeinbildenden Abschluss haben
	 */
	public get hasAbschlussAllgemeinbildendDieseSchule(): boolean {
		const { schluesselAbschlussartAllgemeinbildendDieseSchule: pending } = this.pending;
		return (pending === undefined) ? !this.valueCounts("schluesselAbschlussartAllgemeinbildendDieseSchule").has(null) : (pending !== null);
	}

	/** Bestimmt die Hinweise zu ausstehenden Änderungen, die wegen anderer Angaben nicht zulässig sind */
	private getDependencyHinweise(): string[] {
		// Die Herkunft der einzelnen Schüler prüfen die Validatoren, hier nur, ob sie bei allen Schülern dieselbe ist
		return (Object.keys(this.pending) as HerkunftAttribut[])
			.filter(attr => SchuelerSchulbesuchMultiModelProxy.ATTRIBUTE_COMMON_HERKUNFT.includes(attr) && (this._herkuenfte.value.length > 1))
			.map(attr => `${this.attributBezeichnung(attr)}: Die Angabe setzt dieselbe Herkunft bei allen Schülern voraus.`);
	}

	public override hatBlockierendeFehler(): boolean {
		return super.hatBlockierendeFehler() || (this.getDependencyHinweise().length > 0);
	}

	public override get patchHinweise(): string[] {
		return [...super.patchHinweise, ...this.getDependencyHinweise()];
	}

	public override clearPending(): void {
		this._selectedHerkunftsart.value = null;
		super.clearPending();
	}

	/**
	 * Erzeugt die Teilobjekte wie die Basisklasse. Haben Schüler die vorherige Schule oder deren Schulform bereits, so wird
	 * diese nicht gesendet, da der Server sonst ihre Schulgliederung bzw. Tätigkeit entfernt.
	 *
	 * @returns die Liste der Teilobjekte
	 */
	public override partials(): List<Partial<SchuelerSchulbesuchsdaten>> {
		const datenById = new Map([...this._getDaten()].map(daten => [daten.id, daten]));
		const result = new ArrayList<Partial<SchuelerSchulbesuchsdaten>>();
		for (const partial of super.partials()) {
			const daten = datenById.get(partial.id ?? -1);
			const isSameSchule = (partial.idVorherigeSchule === undefined) || (partial.idVorherigeSchule === daten?.idVorherigeSchule);
			if (isSameSchule) {
				delete partial.idVorherigeSchule;
			}
			if (isSameSchule && (partial.idHerkunftSchulformVorherigeSchule === daten?.idHerkunftSchulformVorherigeSchule)) {
				delete partial.idHerkunftSchulformVorherigeSchule;
			}
			result.add(partial);
		}
		return result;
	}

	/** Die vorherige Schule als Katalogeintrag. Ihre Schulform bestimmt der Server */
	public readonly vorherigeSchule: WritableComputedRef<SchulEintrag | null> = computed({
		get: () => SchuelerSchulbesuchMultiModelProxy.getSchule(this.pending.idVorherigeSchule ?? null),
		set: schule => {
			this.removePending("idHerkunftSonstigeVorherigeSchule");
			this.removePending("idHerkunftSchulformVorherigeSchule");
			this.setPending("idVorherigeSchule", schule?.id ?? null);
		},
	});

	/** Die vorherige Tätigkeit ohne Schulbesuch als Katalogeintrag. Eine vorherige Schule entfernt der Server */
	public readonly herkunftSonstige: WritableComputedRef<HerkunftSonstigeKatalogEintrag | null> = computed({
		get: () => HerkunftSonstige.data().getEintragByID(this.pending.idHerkunftSonstigeVorherigeSchule ?? -1),
		set: herkunft => {
			this.removePending("idVorherigeSchule");
			this.removePending("idHerkunftSchulformVorherigeSchule");
			this.setPending("idHerkunftSonstigeVorherigeSchule", herkunft?.id ?? null);
		},
	});

	/** Die Schulform einer sonstigen vorherigen Schule als Katalogeintrag */
	public herkunftSchulform = this.attribute({
		attr: "idHerkunftSchulformVorherigeSchule", defaultValue: null,
		fromPending: (id: number | null): HerkunftSchulformKatalogEintrag | null => HerkunftSchulform.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	/** Die Schulgliederung der vorherigen Schule als Katalogeintrag */
	public schulgliederungVorherigeSchule = this.attribute({
		attr: "idSchulgliederungVorherigeSchule", defaultValue: null,
		fromPending: (id: number | null): HerkunftBildungsgangKatalogEintrag | null => HerkunftBildungsgang.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	/** Die Fachklasse der vorherigen Schule als Katalogeintrag */
	public fachklasseVorherigeSchule = this.attribute({
		attr: "schluesselCoreTypeFachklasseVorherigeSchule", defaultValue: null,
		fromPending: (schluessel: string | null): FachklasseKatalogEintrag | null =>
			Fachklasse.data().getEintragBySchuljahrUndSchluessel(SchuelerSchulbesuchMultiModelProxy.schuljahr, schluessel ?? ""),
		toPending: value => value?.schluessel,
	});

	private readonly _entlassdatumVorherigeSchule = this.attribute({ attr: "entlassdatumVorherigeSchule", defaultValue: null, emptyRemovesPending: true });

	/** Das Entlassdatum der vorherigen Schule. Ein neues Datum verwirft ausstehende Angaben, die es in dessen Schuljahr nicht gibt */
	public readonly entlassdatumVorherigeSchule: WritableComputedRef<string | null> = computed({
		get: () => this._entlassdatumVorherigeSchule.value,
		set: datum => {
			this._entlassdatumVorherigeSchule.value = datum;
			const pendingDatum = this.pending.entlassdatumVorherigeSchule ?? null;
			if (pendingDatum === null) {
				return;
			}
			const schuljahr = DateUtils.getSchuljahrFromDateISO8601(pendingDatum);
			for (const [attr, gibtEs] of SchuelerSchulbesuchMultiModelProxy.ABHAENGIG_VOM_SCHULJAHR_ENTLASSUNG) {
				const value = this.pending[attr] ?? null;
				if ((value !== null) && !gibtEs(value, schuljahr)) {
					this.removePending(attr);
				}
			}
		},
	});

	/** Der Entlassjahrgang der vorherigen Schule als Katalogeintrag */
	public entlassjahrgangVorherigeSchule = this.attribute({
		attr: "kuerzelEntlassjahrgangVorherigeSchule", defaultValue: null,
		fromPending: (kuerzel: string | null): JahrgaengeKatalogEintrag | null =>
			Jahrgaenge.data().getWertBySchluessel(kuerzel ?? "")?.daten(this.schuljahrEntlassung.value) ?? null,
		toPending: value => value?.schluessel,
	});

	/** Der Entlassgrund der vorherigen Schule als Katalogeintrag */
	public entlassgrundVorherigeSchule = this.attribute({
		attr: "idEntlassgrundVorherigeSchule", defaultValue: null,
		fromPending: (id: number | null): KatalogEntlassgrund | null => useEntlassgruendeState().entlassgruende.byId.get(id ?? -1) ?? null,
		toPending: value => value?.id,
	});

	/** Der Hochschulabschluss als Katalogeintrag */
	public hochschulabschluss = this.attribute({
		attr: "idHochschulabschluss", defaultValue: null,
		fromPending: (id: number | null): HochschulabschlussKatalogEintrag | null => Hochschulabschluss.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	/** Der allgemeinbildende Abschluss der vorherigen Schule als Katalogeintrag. Er ist wie in der Einzelansicht unabhängig vom Schuljahr */
	public abschlussAllgemeinbildendVorherigeSchule = this.attribute({
		attr: "schluesselAbschlussartAllgemeinbildendVorherigeSchule", defaultValue: null,
		fromPending: (schluessel: string | null): SchulabschlussAllgemeinbildendKatalogEintrag | null =>
			SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluessel ?? "")?.historie().getLast() ?? null,
		toPending: value => value?.schluessel,
	});

	public berufsabschlussVorhanden = this.attribute({ attr: "berufsabschlussVorhandenVorherigeSchule", defaultValue: false });

	/** Die Versetzung als Katalogeintrag */
	public herkunftsartVersetzung = this.attribute({
		attr: "idHerkunftsartVersetzungVorherigeSchule", defaultValue: null,
		fromPending: (id: string | null): HerkunftsartenKatalogEintrag | null => Herkunftsarten.data().getEintragByID(Number(id ?? -1)),
		toPending: value => value?.id.toString(),
	});

	public bemerkungVorherigeSchule = this.attribute({ attr: "bemerkungVorherigeSchule", defaultValue: null, emptyRemovesPending: true });

	public entlassdatumDieseSchule = this.attribute({ attr: "entlassdatumDieseSchule", defaultValue: null, emptyRemovesPending: true });

	/** Der Entlassjahrgang der eigenen Schule als Katalogeintrag */
	public entlassjahrgangDieseSchule = this.attribute({
		attr: "idEntlassjahrgangDieseSchule", defaultValue: null,
		fromPending: (id: number | null): JahrgangsDaten | null => useJahrgaengeState().jahrgaenge.byId.get(id ?? -1) ?? null,
		toPending: value => value?.id,
	});

	/** Der Entlassgrund der eigenen Schule als Katalogeintrag */
	public entlassgrundDieseSchule = this.attribute({
		attr: "idEntlassgrundDieseSchule", defaultValue: null,
		fromPending: (id: number | null): KatalogEntlassgrund | null => useEntlassgruendeState().entlassgruende.byId.get(id ?? -1) ?? null,
		toPending: value => value?.id,
	});

	/** Der allgemeinbildende Abschluss der eigenen Schule als Katalogeintrag */
	public abschlussAllgemeinbildendDieseSchule = this.attribute({
		attr: "schluesselAbschlussartAllgemeinbildendDieseSchule", defaultValue: null,
		fromPending: (schluessel: string | null): SchulabschlussAllgemeinbildendKatalogEintrag | null =>
			SchulabschlussAllgemeinbildend.data().getEintragBySchuljahrUndSchluessel(SchuelerSchulbesuchMultiModelProxy.schuljahr, schluessel ?? ""),
		toPending: value => value?.schluessel,
	});

	/** Der berufsbildende Abschluss der eigenen Schule als Katalogeintrag */
	public abschlussBerufsbildendDieseSchule = this.attribute({
		attr: "schluesselAbschlussartBerufsbildendDieseSchule", defaultValue: null,
		fromPending: (schluessel: string | null): SchulabschlussBerufsbildendKatalogEintrag | null =>
			SchulabschlussBerufsbildend.data().getEintragBySchuljahrUndSchluessel(SchuelerSchulbesuchMultiModelProxy.schuljahr, schluessel ?? ""),
		toPending: value => value?.schluessel,
	});

	/** Die aufnehmende Schule als Katalogeintrag */
	public aufnehmendeSchule = this.attribute({
		attr: "idAufnehmendeSchule", defaultValue: null,
		fromPending: (id: number | null): SchulEintrag | null => SchuelerSchulbesuchMultiModelProxy.getSchule(id),
		toPending: value => value?.id,
	});

	public wechseldatum = this.attribute({ attr: "wechseldatumAufnehmendeSchule", defaultValue: null, emptyRemovesPending: true });

	public wechselBestaetigt = this.attribute({ attr: "wechselBestaetigtAufnehmendeSchule", defaultValue: false });

	/** Der Kindergarten als Katalogeintrag */
	public kindergarten = this.attribute({
		attr: "idKindergarten", defaultValue: null,
		fromPending: (id: number | null): Kindergarten | null => useKindergaertenState().kindergaerten.byId.get(id ?? -1) ?? null,
		toPending: value => value?.id,
	});

	/** Die Dauer des Kindergartenbesuchs als Katalogeintrag */
	public dauerKindergartenbesuch = this.attribute({
		attr: "idDauerKindergartenbesuch", defaultValue: null,
		fromPending: (id: number | null): KindergartenbesuchKatalogEintrag | null => Kindergartenbesuch.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	public verpflichtungSprachfoerderkurs = this.attribute({ attr: "verpflichtungSprachfoerderkurs", defaultValue: false });

	public teilnahmeSprachfoerderkurs = this.attribute({ attr: "teilnahmeSprachfoerderkurs", defaultValue: false });

	public einschulungsjahr = this.attribute({ attr: "einschulungsjahrGrundschule", defaultValue: null, emptyRemovesPending: true });

	/** Die Einschulungsart als Katalogeintrag */
	public einschulungsart = this.attribute({
		attr: "idEinschulungsartGrundschule", defaultValue: null,
		fromPending: (id: number | null): EinschulungsartKatalogEintrag | null => Einschulungsart.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	/** Die Jahre in der Eingangsphase als Katalogeintrag */
	public eingangsphase = this.attribute({
		attr: "idEingangsphaseGrundschule", defaultValue: null,
		fromPending: (id: number | null): PrimarstufeSchuleingangsphaseBesuchsjahreKatalogEintrag | null => PrimarstufeSchuleingangsphaseBesuchsjahre.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	/** Die Übergangsempfehlung als Katalogeintrag */
	public uebergangsempfehlung = this.attribute({
		attr: "idUebergangsempfehlungGrundschule", defaultValue: null,
		fromPending: (id: number | null): UebergangsempfehlungKatalogEintrag | null => Uebergangsempfehlung.data().getEintragByID(id ?? -1),
		toPending: value => value?.id,
	});

	public wechseljahrSekI = this.attribute({ attr: "wechseljahrSekI", defaultValue: null, emptyRemovesPending: true });

	/** Die erste Schulform der Sekundarstufe I als Katalogeintrag */
	public ersteSchulformSekI = this.attribute({
		attr: "kuerzelErsteSchulformSek1", defaultValue: null,
		fromPending: (kuerzel: string | null): SchulformKatalogEintrag | null =>
			Schulform.data().getWertByKuerzel(kuerzel ?? "")?.daten(SchuelerSchulbesuchMultiModelProxy.schuljahr) ?? null,
		toPending: value => value?.kuerzel,
	});

	public wechseljahrSekII = this.attribute({ attr: "wechseljahrSekII", defaultValue: null, emptyRemovesPending: true });

}
