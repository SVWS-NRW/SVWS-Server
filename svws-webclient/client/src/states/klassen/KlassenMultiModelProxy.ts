import type { ComputedRef } from "vue";
import { computed } from "vue";

import type { KlassenartKatalogEintrag } from "@core/asd/data/klassen/KlassenartKatalogEintrag";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { OrganisationsformKatalogEintrag } from "@core/asd/data/schule/OrganisationsformKatalogEintrag";
import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { Klassenart } from "@core/asd/types/klassen/Klassenart";
import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import type { MultiModelProxyRecord } from "@ui/model/MultiModelProxyRecord";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorNumberRange } from "@ui/validation/common/ValidatorNumberRange";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";

import { useKlassenAuswahlState } from "./KlassenAuswahlState";

/**
 * Der {@link MultiModelProxy} für die Daten der Klassen der Mehrfachauswahl. Die Klassenleitungen sind eine Liste und daher
 * nicht enthalten.
 */
export class KlassenMultiModelProxy extends MultiModelProxy<KlassenDaten> {

	/** Die Mapper für Attribute, die eine individuelle Aufbereitung in der UI benötigen */
	private static readonly DISPLAY_MAPPERS = new Map<keyof KlassenDaten, (value: any) => any>([
		["beschreibung", (value: string) => (value === "") ? "Keine Daten" : value],
		["idJahrgang", (id: number) => KlassenMultiModelProxy.getJahrgangText(useKlassenAuswahlState().jahrgaenge.get(id))],
		["teilstandort", (adrMerkmal: string) => useKlassenAuswahlState().getTeilstandortText(adrMerkmal)],
		["idSchulgliederung", (id: number) => KlassenMultiModelProxy.getEintragText(Schulgliederung.data().getEintragByID(id))],
		["idFachklasse", (id: number) => KlassenMultiModelProxy.getFachklasseText(useKlassenAuswahlState().fachklassen.get(id))],
		["idKlassenart", (id: number) => KlassenMultiModelProxy.getEintragText(Klassenart.data().getEintragByID(id))],
		["idAllgemeinbildendOrganisationsform", (id: number) => KlassenMultiModelProxy.getEintragText(AllgemeinbildendOrganisationsformen.data().getEintragByID(id))],
		["idBerufsbildendOrganisationsform", (id: number) => KlassenMultiModelProxy.getEintragText(BerufskollegOrganisationsformen.data().getEintragByID(id))],
		["idWeiterbildungOrganisationsform", (id: number) => KlassenMultiModelProxy.getEintragText(WeiterbildungskollegOrganisationsformen.data().getEintragByID(id))],
		["istJva", MultiModelProxy.booleanDisplayMapper],
		["istReformpaedagogik", MultiModelProxy.booleanDisplayMapper],
		["noteneingabeGesperrt", MultiModelProxy.booleanDisplayMapper],
		["verwendungAnkreuzkompetenzen", MultiModelProxy.booleanDisplayMapper],
		["beginnSommersemester", MultiModelProxy.booleanDisplayMapper],
	]);

	/** Ohne Jahrgang ist eine Klasse jahrgangsübergreifend, angezeigt wird dies wie in der Einzelansicht */
	private static readonly NULL_TEXTS = new Map<keyof KlassenDaten, string>([["idJahrgang", "JU - Jahrgangsübergreifend"]]);

	/** Die Bezeichnungen der Attribute, z.B. für die Hinweise zu Fehlern der Validierung */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof KlassenDaten, string>([
		["beschreibung", "Beschreibung"],
		["sortierung", "Sortierung"],
	]);

	/** Bestimmt den Anzeigetext zu einem Jahrgang wie in der Einzelansicht, die Jahrgänge E1 und E2 heißen bei Klassen 1E und 2E */
	private static getJahrgangText(jahrgang: JahrgangsDaten | null): string {
		if (jahrgang === null) {
			return "Keine Daten";
		}
		const kuerzel = ((jahrgang.kuerzel === "E1") || (jahrgang.kuerzel === "E2")) ? `${jahrgang.kuerzel.charAt(1)}E` : jahrgang.kuerzel;
		return `${kuerzel ?? "JU"} - ${jahrgang.bezeichnung ?? ""}`;
	}

	/** Bestimmt den Anzeigetext zu einer Fachklasse */
	private static getFachklasseText(fachklasse: FachklasseEintrag | null): string {
		return (fachklasse === null) ? "Keine Daten" : `${fachklasse.kuerzel ?? ""} - ${fachklasse.bezeichnung ?? ""}`;
	}

	/** Bestimmt den Anzeigetext zu dem Eintrag eines Core-Types */
	private static getEintragText(eintrag: { kuerzel: string, text: string } | null): string {
		return (eintrag === null) ? "Keine Daten" : `${eintrag.kuerzel} - ${eintrag.text}`;
	}

	/** Bestimmt das Kürzel zu der ID einer Schulgliederung. Verglichen wird über das Kürzel, da die Historieneinträge abweichen können */
	private static getKuerzelSchulgliederung(id: number | null): string | null {
		return (id === null) ? null : (Schulgliederung.data().getEintragByID(id)?.kuerzel ?? null);
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config   die Konfiguration des Proxies
	 */
	public constructor(config: MultiModelProxyConfiguration<KlassenDaten>) {
		super({ ...config, displayMappers: KlassenMultiModelProxy.DISPLAY_MAPPERS, nullTexts: KlassenMultiModelProxy.NULL_TEXTS, attributBezeichnungen: KlassenMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN });
	}

	protected override addValidatoren(record: MultiModelProxyRecord<KlassenDaten>): void {
		record.addBlockingValidator(new ValidatorStringLength(() => record.proxy.beschreibung, null, 150), "beschreibung");
		record.addBlockingValidator(new ValidatorInputRequired(() => record.proxy.sortierung), "sortierung");
		record.addBlockingValidator(new ValidatorNumberRange(() => record.proxy.sortierung, 0, JavaInteger.MAX_VALUE), "sortierung");
	}

	/** Das Kürzel der Schulgliederung, die alle Klassen unter Berücksichtigung der ausstehenden Änderung haben, oder null bei verschiedenen */
	private readonly _kuerzelSchulgliederung: ComputedRef<string | null> = computed(() => {
		const ids = this.isPending("idSchulgliederung") ? [this.pending.idSchulgliederung ?? null] : [...this.valueCounts("idSchulgliederung").keys()];
		const kuerzel = new Set(ids.map(id => KlassenMultiModelProxy.getKuerzelSchulgliederung(id)));
		return (kuerzel.size === 1) ? [...kuerzel][0] : null;
	});

	/**
	 * Gibt zurück, ob alle Klassen unter Berücksichtigung der ausstehenden Änderung dieselbe Schulgliederung haben. Nur dann
	 * kann eine Fachklasse gewählt werden.
	 *
	 * @returns true, wenn die Klassen dieselbe Schulgliederung haben
	 */
	public get hasCommonSchulgliederung(): boolean {
		return this._kuerzelSchulgliederung.value !== null;
	}

	/** Die Fachklassen zur Auswahl: die sichtbaren Fachklassen der gemeinsamen Schulgliederung der Klassen */
	public readonly fachklassen: ComputedRef<FachklasseEintrag[]> = computed(() => {
		const kuerzel = this._kuerzelSchulgliederung.value;
		return (kuerzel === null) ? []
			: [...useKlassenAuswahlState().fachklassen.list()].filter(f => f.istSichtbar && (KlassenMultiModelProxy.getKuerzelSchulgliederung(f.idSchulgliederung) === kuerzel));
	});

	/** Gibt zurück, ob eine ausstehende Fachklasse zur Schulgliederung der Klassen passt. Diese kann nach dem Wählen der Fachklasse geändert worden sein */
	private isFachklasseAllowed(): boolean {
		const idFachklasse = this.pending.idFachklasse ?? null;
		return (idFachklasse === null) || this.fachklassen.value.some(f => f.id === idFachklasse);
	}

	public override hatBlockierendeFehler(): boolean {
		return super.hatBlockierendeFehler() || !this.isFachklasseAllowed();
	}

	public override get patchHinweise(): string[] {
		return this.isFachklasseAllowed() ? super.patchHinweise : [...super.patchHinweise, "Fachklasse: Die Fachklasse passt nicht zur Schulgliederung der Klassen."];
	}

	public beschreibung = this.attribute({ attr: "beschreibung", defaultValue: null, fromPending: (value: string | null): string | null => value, emptyRemovesPending: true });

	/** Der Jahrgang als Katalogeintrag, null steht auch für jahrgangsübergreifende Klassen */
	public jahrgang = this.attribute({
		attr: "idJahrgang", defaultValue: null,
		fromPending: (id: number | null): JahrgangsDaten | null => (id === null) ? null : useKlassenAuswahlState().jahrgaenge.get(id),
		toPending: value => value?.id,
	});

	public parallelitaet = this.attribute({ attr: "parallelitaet", defaultValue: null });

	public sortierung = this.attribute({ attr: "sortierung", defaultValue: null, fromPending: (value: number): number | null => value, toPending: value => value ?? undefined, emptyRemovesPending: true });

	/** Das Adressmerkmal des Teilstandortes */
	public teilstandort = this.attribute({ attr: "teilstandort", defaultValue: null, fromPending: (value: string | null): string | null => value, toPending: value => value ?? undefined });

	/** Die Schulgliederung als Katalogeintrag */
	public schulgliederung = this.attribute({
		attr: "idSchulgliederung", defaultValue: null,
		fromPending: (id: number): SchulgliederungKatalogEintrag | null => Schulgliederung.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Die Fachklasse als Katalogeintrag */
	public fachklasse = this.attribute({
		attr: "idFachklasse", defaultValue: null,
		fromPending: (id: number | null): FachklasseEintrag | null => (id === null) ? null : useKlassenAuswahlState().fachklassen.get(id),
		toPending: value => value?.id,
	});

	/** Die Klassenart als Katalogeintrag */
	public klassenart = this.attribute({
		attr: "idKlassenart", defaultValue: null,
		fromPending: (id: number | null): KlassenartKatalogEintrag | null => Klassenart.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Die Organisationsform bei allgemeinbildenden Schulformen als Katalogeintrag */
	public organisationsformAllgemeinbildend = this.attribute({
		attr: "idAllgemeinbildendOrganisationsform", defaultValue: null,
		fromPending: (id: number | null): OrganisationsformKatalogEintrag | null => AllgemeinbildendOrganisationsformen.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Die Organisationsform bei berufsbildenden Schulformen als Katalogeintrag */
	public organisationsformBerufsbildend = this.attribute({
		attr: "idBerufsbildendOrganisationsform", defaultValue: null,
		fromPending: (id: number | null): OrganisationsformKatalogEintrag | null => BerufskollegOrganisationsformen.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	/** Die Organisationsform bei Schulformen der Weiterbildung als Katalogeintrag */
	public organisationsformWeiterbildend = this.attribute({
		attr: "idWeiterbildungOrganisationsform", defaultValue: null,
		fromPending: (id: number | null): OrganisationsformKatalogEintrag | null => WeiterbildungskollegOrganisationsformen.data().getEintragByID(id),
		toPending: value => value?.id,
	});

	public istJva = this.attribute({ attr: "istJva", defaultValue: false });

	public istReformpaedagogik = this.attribute({ attr: "istReformpaedagogik", defaultValue: false });

	public noteneingabeGesperrt = this.attribute({ attr: "noteneingabeGesperrt", defaultValue: false });

	public verwendungAnkreuzkompetenzen = this.attribute({ attr: "verwendungAnkreuzkompetenzen", defaultValue: false });

	public beginnSommersemester = this.attribute({ attr: "beginnSommersemester", defaultValue: false });

}
