import type { ComputedRef } from "vue";
import { computed, watch } from "vue";

import type { LehrerFunktion } from "@core/asd/data/lehrer/LehrerFunktion";
import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import type { LehrerPersonalabschnittsdatenAnrechnungsstunden } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdatenAnrechnungsstunden";
import type { LehrerPersonaldaten } from "@core/asd/data/lehrer/LehrerPersonaldaten";
import { LehrerAnrechnungsgrund } from "@core/asd/types/lehrer/LehrerAnrechnungsgrund";
import { LehrerMehrleistungsarten } from "@core/asd/types/lehrer/LehrerMehrleistungsarten";
import { LehrerMinderleistungsarten } from "@core/asd/types/lehrer/LehrerMinderleistungsarten";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { MultiModelProxy, MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useApiStatusState } from "@ui/states/ApiStatusState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useSchulinterneFunktionenState } from "@ui/states/kataloge/SchulinterneFunktionenState";

import type { GenericAuswahlGruppenprozessHost } from "../GenericAuswahlState";
import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { GruppenprozessListe } from "../GruppenprozessListe";
import { api } from "~/router/Api";

import { LehrerPersonalabschnittsdatenMultiModelProxy } from "./LehrerPersonalabschnittsdatenMultiModelProxy";
import { LehrerPersonaldatenMultiModelProxy } from "./LehrerPersonaldatenMultiModelProxy";
import type { LehrerStammdatenBereich } from "./LehrerStammdatenBereich";

/** Eine Liste von Mehrleistungen, Minderleistungen oder Anrechnungen */
export type LehrerStundenListe = GruppenprozessListe<LehrerPersonalabschnittsdatenAnrechnungsstunden, "anzahl">;

/** Die Konfiguration einer {@link LehrerStundenListe} */
interface LehrerStundenListeConfiguration {

	/** Die Bezeichnung der Liste */
	bezeichnung: string;

	/** Das Attribut der Abschnittsdaten mit der Liste */
	attr: "mehrleistung" | "minderleistung" | "anrechnungen";

	/** Bestimmt den Katalogeintrag des Grundes */
	getGrund: (id: number) => { kuerzel: string, text: string } | null;

	/** Legt Einträge auf dem Server an */
	create: (data: List<Partial<LehrerPersonalabschnittsdatenAnrechnungsstunden>>) => Promise<List<LehrerPersonalabschnittsdatenAnrechnungsstunden>>;

	/** Ändert Einträge auf dem Server */
	patch: (data: List<Partial<LehrerPersonalabschnittsdatenAnrechnungsstunden>>) => Promise<unknown>;

	/** Löscht Einträge auf dem Server */
	remove: (ids: List<number>) => Promise<unknown>;

}

/**
 * Der Bereich der Gruppenprozesse für die Personaldaten der Lehrer der Mehrfachauswahl. Neben den Personaldaten enthält er
 * als weitere Modelle die Personalabschnittsdaten des aktuellen Schuljahresabschnittes und deren Listen. Hat ein Lehrer dort noch keine
 * Abschnittsdaten, so werden diese erst beim Speichern angelegt. Die Validierung benötigt den Bereich der Stammdaten.
 */
export class LehrerPersonaldatenBereich extends GruppenprozessBereich<LehrerListeEintrag, LehrerPersonaldaten, LehrerPersonaldatenMultiModelProxy> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<LehrerPersonaldatenBereich>("Gruppenprozesse der Lehrer: Personaldaten");

	/** Die ID der Abschnittsdaten von Lehrern, bei denen diese noch nicht angelegt sind */
	private static readonly ID_NICHT_ANGELEGT = -1;

	/** Der Bereich der Stammdaten, dessen Daten und ausstehende Änderungen die Validierung benötigt */
	private readonly _stammdaten: LehrerStammdatenBereich;

	/** Beendet das Beobachten der Stammdaten */
	private _stopWatch: (() => void) | null = null;

	/** Die Abschnittsdaten der Lehrer im aktuellen Schuljahresabschnitt, ggf. noch nicht angelegte */
	private readonly _abschnittsdaten: ComputedRef<LehrerPersonalabschnittsdaten[]>;

	/** Der Proxy mit den ausstehenden Änderungen der Personalabschnittsdaten */
	public readonly abschnittsdaten: LehrerPersonalabschnittsdatenMultiModelProxy;

	/** Die ausstehenden Änderungen der schulinternen Funktionen */
	public readonly funktionen = new GruppenprozessListe<LehrerFunktion>({
		bezeichnung: "Schulinterne Funktionen",
		data: () => new Map(this._abschnittsdaten.value.map(abschnittsdaten => [abschnittsdaten.idLehrer, abschnittsdaten.funktionen])),
		commit: () => this.commit(),
		getIdDatensatz: funktion => this.getIdLehrer(funktion.idAbschnittsdaten),
		getIdKatalog: funktion => funktion.idFunktion,
		getText: id => useSchulinterneFunktionenState().schulinterneFunktionen.byId.get(id)?.bezeichnung ?? "—",
		defaultValues: {},
		bezeichnungDatensatz: id => this.abschnittsdaten.bezeichnung(id),
		remove: async eintraege => await api.server.deleteLehrerFunktionen(ArrayList.of(...eintraege.map(eintrag => eintrag.id)), api.schema),
		create: async creates => {
			const ids = await this.getOrCreateIdsAbschnittsdaten(creates.map(create => create.idDatensatz));
			const data = creates.map(({ idDatensatz, idKatalog }) => ({ idAbschnittsdaten: ids.get(idDatensatz), idFunktion: idKatalog }));
			return await api.server.createLehrerFunktionen(ArrayList.of(...data), api.schema);
		},
	});

	/** Die ausstehenden Änderungen der Mehrleistungen */
	public readonly mehrleistungen = this.createStundenListe({
		bezeichnung: "Mehrleistungen",
		attr: "mehrleistung",
		getGrund: id => LehrerMehrleistungsarten.data().getEintragByID(id),
		create: async data => await api.server.addLehrerPersonalabschnittsdatenMehrleistungen(data, api.schema),
		patch: async data => await api.server.patchLehrerPersonalabschnittsdatenMehrleistungen(data, api.schema),
		remove: async ids => await api.server.deleteLehrerPersonalabschnittsdatenMehrleistungen(ids, api.schema),
	});

	/** Die ausstehenden Änderungen der Minderleistungen */
	public readonly minderleistungen = this.createStundenListe({
		bezeichnung: "Minderleistungen",
		attr: "minderleistung",
		getGrund: id => LehrerMinderleistungsarten.data().getEintragByID(id),
		create: async data => await api.server.addLehrerPersonalabschnittsdatenMinderleistungen(data, api.schema),
		patch: async data => await api.server.patchLehrerPersonalabschnittsdatenMinderleistungen(data, api.schema),
		remove: async ids => await api.server.deleteLehrerPersonalabschnittsdatenMinderleistungen(ids, api.schema),
	});

	/** Die ausstehenden Änderungen der allgemeinen Anrechnungen */
	public readonly anrechnungen = this.createStundenListe({
		bezeichnung: "Anrechnungen",
		attr: "anrechnungen",
		getGrund: id => LehrerAnrechnungsgrund.data().getEintragByID(id),
		create: async data => await api.server.addLehrerPersonalabschnittsdatenAllgemeineAnrechnungen(data, api.schema),
		patch: async data => await api.server.patchLehrerPersonalabschnittsdatenAllgemeineAnrechnungen(data, api.schema),
		remove: async ids => await api.server.deleteLehrerPersonalabschnittsdatenAllgemeineAnrechnungen(ids, api.schema),
	});

	/**
	 * Erzeugt einen neuen Bereich für die Personaldaten der Lehrer der Mehrfachauswahl.
	 *
	 * @param stammdaten   der Bereich der Stammdaten, er muss zuvor angemeldet werden
	 * @param mapSchulen   liefert die Schulen mit Kürzel, zugeordnet zu deren Statistik-Schulnummer
	 */
	public constructor(stammdaten: LehrerStammdatenBereich, mapSchulen: () => Map<string, SchulEintrag>) {
		super(daten => daten.id);
		this._stammdaten = stammdaten;
		this._abschnittsdaten = computed(() => [...this.mapDaten.values()].map(daten => this.getAbschnittsdaten(daten)));
		this.abschnittsdaten = new LehrerPersonalabschnittsdatenMultiModelProxy({
			data: () => this._abschnittsdaten.value,
			getId: abschnittsdaten => abschnittsdaten.idLehrer,
			idField: "idLehrer",
			patchMultiple: async partials => await this.patchAbschnittsdaten(partials),
			bezeichnung: id => this.bezeichnungDatensatz(id),
		}, {
			idStaatsangehoerigkeit: id => {
				const { model, mapDaten } = stammdaten;
				return (model.isPending("idStaatsangehoerigkeit") ? model.pending.idStaatsangehoerigkeit : mapDaten.get(id)?.idStaatsangehoerigkeit) ?? null;
			},
			isStaatsangehoerigkeitPending: () => stammdaten.model.isPending("idStaatsangehoerigkeit"),
			geburtsdatum: id => stammdaten.mapDaten.get(id)?.geburtsdatum ?? null,
			lehraemter: id => {
				const result = new ArrayList<number>();
				for (const lehramt of this.mapDaten.get(id)?.lehraemter ?? []) {
					result.add(lehramt.idKatalogLehramt);
				}
				return result;
			},
			mapSchulen,
		});
	}

	public get schluessel(): GruppenprozessBereichSchluessel<LehrerPersonaldatenBereich> {
		return LehrerPersonaldatenBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Personaldaten";

	public override istBerechtigt(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
	}

	protected override createModel(config: MultiModelProxyConfiguration<LehrerPersonaldaten>): LehrerPersonaldatenMultiModelProxy {
		return new LehrerPersonaldatenMultiModelProxy(config);
	}

	protected override get models(): (MultiModelProxy<any> | GruppenprozessListe<any, any>)[] {
		return [this.model, this.abschnittsdaten, this.funktionen, this.mehrleistungen, this.minderleistungen, this.anrechnungen];
	}

	protected override createValidators(): void {
		super.createValidators();
		this.abschnittsdaten.createValidators();
	}

	public override async anmelden(auswahl: GenericAuswahlGruppenprozessHost<LehrerListeEintrag>, idsAuswahl: List<number>): Promise<void> {
		await super.anmelden(auswahl, idsAuswahl);
		// Die Prüfung des Rechtsverhältnisses hängt von der Staatsangehörigkeit ab, die im Bereich der Stammdaten geändert wird
		this._stopWatch = watch(() => this._stammdaten.model.pending.idStaatsangehoerigkeit, () => this.abschnittsdaten.validate(), { flush: "sync" });
	}

	public override abmelden(): void {
		this._stopWatch?.();
		this._stopWatch = null;
		super.abmelden();
	}

	protected override bezeichnungDatensatz(id: number): string | null {
		const eintrag = this.istAngemeldet ? this.auswahlOrException.getEntry(id) : null;
		return (eintrag === null) ? null : `${eintrag.nachname}, ${eintrag.vorname}`;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<LehrerPersonaldaten> | null> {
		if (ids.isEmpty()) {
			return null;
		}
		return await api.server.getLehrerPersonaldatenMultiple(ids, api.schema);
	}

	protected override async doPatch(partials: List<Partial<LehrerPersonaldaten>>): Promise<void> {
		await useApiStatusState().call(async () => {
			await api.server.patchLehrerPersonaldatenMultiple(partials, api.schema);
		});
	}

	/**
	 * Gibt die Abschnittsdaten eines Lehrers im aktuellen Schuljahresabschnitt zurück. Sind keine vorhanden, so werden
	 * leere Abschnittsdaten ohne gültige ID zurückgegeben.
	 *
	 * @param daten   die Personaldaten des Lehrers
	 *
	 * @returns die Abschnittsdaten
	 */
	private getAbschnittsdaten(daten: LehrerPersonaldaten): LehrerPersonalabschnittsdaten {
		const idSchuljahresabschnitt = useAbschnittState().auswahl.id;
		for (const abschnittsdaten of daten.abschnittsdaten) {
			if (abschnittsdaten.idSchuljahresabschnitt === idSchuljahresabschnitt) {
				return abschnittsdaten;
			}
		}
		const result = new LehrerPersonalabschnittsdaten();
		result.id = LehrerPersonaldatenBereich.ID_NICHT_ANGELEGT;
		result.idLehrer = daten.id;
		result.idSchuljahresabschnitt = idSchuljahresabschnitt;
		return result;
	}

	/**
	 * Speichert die Änderungen an den Abschnittsdaten. Fehlende Abschnittsdaten werden mit den neuen Werten angelegt.
	 *
	 * @param partials   die Teilobjekte, je Lehrer eines mit dessen ID
	 */
	private async patchAbschnittsdaten(partials: List<Partial<LehrerPersonalabschnittsdaten>>): Promise<void> {
		const vorhandene = new Map(this._abschnittsdaten.value.map(abschnittsdaten => [abschnittsdaten.idLehrer, abschnittsdaten]));
		const create = new ArrayList<Partial<LehrerPersonalabschnittsdaten>>();
		const patch = new ArrayList<Partial<LehrerPersonalabschnittsdaten>>();
		for (const { idLehrer, ...werte } of partials) {
			const abschnittsdaten = vorhandene.get(idLehrer!)!;
			if (abschnittsdaten.id === LehrerPersonaldatenBereich.ID_NICHT_ANGELEGT) {
				create.add({ idLehrer, idSchuljahresabschnitt: abschnittsdaten.idSchuljahresabschnitt, ...werte });
			} else {
				patch.add({ id: abschnittsdaten.id, ...werte });
			}
		}
		await useApiStatusState().call(async () => {
			// Angelegte Abschnittsdaten werden sofort übernommen, damit sie nach einem Fehler beim Patchen nicht erneut angelegt werden
			if (!create.isEmpty()) {
				this.applyAbschnittsdaten(await api.server.createLehrerPersonalabschnittsdatenMultiple(create, api.schema));
			}
			if (!patch.isEmpty()) {
				this.applyAbschnittsdaten(await api.server.patchLehrerPersonalabschnittsdatenMultiple(patch, api.schema));
			}
		});
	}

	/**
	 * Übernimmt neue oder geänderte Abschnittsdaten vom Server in die Personaldaten der Lehrer.
	 *
	 * @param liste   die Abschnittsdaten
	 */
	private applyAbschnittsdaten(liste: Iterable<LehrerPersonalabschnittsdaten>): void {
		for (const neu of liste) {
			const abschnittsdaten = this.mapDaten.get(neu.idLehrer)?.abschnittsdaten;
			if (abschnittsdaten === undefined) {
				continue;
			}
			const index = [...abschnittsdaten].findIndex(a => a.id === neu.id);
			if (index < 0) {
				abschnittsdaten.add(neu);
			} else {
				abschnittsdaten.set(index, neu);
			}
		}
		this.commit();
	}

	/**
	 * Erzeugt die Liste für Mehrleistungen, Minderleistungen oder Anrechnungen. Wie in der Einzelansicht wird zunächst eine
	 * Stunde eingetragen.
	 *
	 * @param config   die Konfiguration
	 *
	 * @returns die Liste
	 */
	private createStundenListe(config: LehrerStundenListeConfiguration): LehrerStundenListe {
		return new GruppenprozessListe<LehrerPersonalabschnittsdatenAnrechnungsstunden, "anzahl">({
			bezeichnung: config.bezeichnung,
			data: () => new Map(this._abschnittsdaten.value.map(abschnittsdaten => [abschnittsdaten.idLehrer, abschnittsdaten[config.attr]])),
			commit: () => this.commit(),
			getIdDatensatz: eintrag => this.getIdLehrer(eintrag.idAbschnittsdaten),
			getIdKatalog: eintrag => eintrag.idGrund,
			getText: id => {
				const grund = config.getGrund(id);
				return (grund === null) ? "???" : `${grund.kuerzel} - ${grund.text}`;
			},
			defaultValues: { anzahl: 1 },
			bezeichnungDatensatz: id => this.abschnittsdaten.bezeichnung(id),
			validateValues: ({ anzahl }) => {
				if (anzahl === null) {
					return "Die Anzahl der Stunden fehlt.";
				}
				return ((anzahl !== undefined) && (anzahl < 0)) ? "Die Anzahl der Stunden darf nicht negativ sein." : null;
			},
			remove: async eintraege => await config.remove(ArrayList.of(...eintraege.map(eintrag => eintrag.id))),
			patch: async patches => await config.patch(ArrayList.of(...patches.map(({ eintrag, values }) => ({ id: eintrag.id, ...values })))),
			create: async creates => {
				const ids = await this.getOrCreateIdsAbschnittsdaten(creates.map(create => create.idDatensatz));
				const data = creates.map(({ idDatensatz, idKatalog, values }) => ({ idAbschnittsdaten: ids.get(idDatensatz), idGrund: idKatalog, ...values }));
				return await config.create(ArrayList.of(...data));
			},
		});
	}

	/**
	 * Bestimmt die IDs der Abschnittsdaten von Lehrern im aktuellen Schuljahresabschnitt. Fehlende Abschnittsdaten werden
	 * angelegt.
	 *
	 * @param idsLehrer   die IDs der Lehrer
	 *
	 * @returns die IDs der Abschnittsdaten, zugeordnet zur ID des Lehrers
	 */
	private async getOrCreateIdsAbschnittsdaten(idsLehrer: number[]): Promise<Map<number, number>> {
		const ids = new Set(idsLehrer);
		const create = new ArrayList<Partial<LehrerPersonalabschnittsdaten>>();
		for (const { id, idLehrer, idSchuljahresabschnitt } of this._abschnittsdaten.value) {
			if (ids.has(idLehrer) && (id === LehrerPersonaldatenBereich.ID_NICHT_ANGELEGT)) {
				create.add({ idLehrer, idSchuljahresabschnitt });
			}
		}
		if (!create.isEmpty()) {
			this.applyAbschnittsdaten(await api.server.createLehrerPersonalabschnittsdatenMultiple(create, api.schema));
		}
		return new Map(this._abschnittsdaten.value.map(abschnittsdaten => [abschnittsdaten.idLehrer, abschnittsdaten.id]));
	}

	/** Bestimmt die ID des Lehrers zu Abschnittsdaten des aktuellen Schuljahresabschnittes */
	private getIdLehrer(idAbschnittsdaten: number): number | undefined {
		return this._abschnittsdaten.value.find(abschnittsdaten => abschnittsdaten.id === idAbschnittsdaten)?.idLehrer;
	}

}
