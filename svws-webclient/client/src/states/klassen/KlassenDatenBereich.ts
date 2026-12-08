import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { MultiModelProxy, MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import type { GruppenprozessListe } from "../GruppenprozessListe";
import { GruppenprozessWerteListe } from "../GruppenprozessWerteListe";
import { api } from "~/router/Api";

import { useKlassenAuswahlState } from "./KlassenAuswahlState";
import { KlassenMultiModelProxy } from "./KlassenMultiModelProxy";

/**
 * Der Bereich der Gruppenprozesse für die Daten der Klassen der Mehrfachauswahl. Änderungen an den Daten und Klassenleitungen
 * werden mit einem Aufruf des Servers gespeichert.
 */
export class KlassenDatenBereich extends GruppenprozessBereich<KlassenListeEintrag, KlassenDaten, KlassenMultiModelProxy> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<KlassenDatenBereich>("Gruppenprozesse der Klassen: Daten");

	/** Die ausstehenden Änderungen der Klassenleitungen */
	public readonly klassenleitungen = new GruppenprozessWerteListe<KlassenDaten>({
		bezeichnung: "Klassenleitung",
		attr: "klassenLeitungen",
		getDaten: () => this.mapDaten.values(),
		getText: id => {
			const lehrer = useKlassenAuswahlState().lehrer.get(id);
			return (lehrer === null) ? "—" : `${lehrer.kuerzel} - ${lehrer.vorname} ${lehrer.nachname}`;
		},
		bezeichnungDatensatz: id => this.model.bezeichnung(id),
	});

	/**
	 * Erzeugt einen neuen Bereich für die Daten der Klassen der Mehrfachauswahl.
	 */
	public constructor() {
		super(daten => daten.id);
	}

	public get schluessel(): GruppenprozessBereichSchluessel<KlassenDatenBereich> {
		return KlassenDatenBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Klassendaten";

	protected override createModel(config: MultiModelProxyConfiguration<KlassenDaten>): KlassenMultiModelProxy {
		return new KlassenMultiModelProxy(config);
	}

	protected override get models(): (MultiModelProxy<any> | GruppenprozessListe<any, any>)[] {
		return [this.model, this.klassenleitungen];
	}

	protected override bezeichnungDatensatz(id: number): string | null {
		return this.mapDaten.get(id)?.kuerzel ?? null;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<KlassenDaten> | null> {
		if (ids.isEmpty()) {
			return null;
		}
		return await api.server.getKlassenMultiple(ids, api.schema);
	}

	protected override async doPatch(partials: List<Partial<KlassenDaten>>): Promise<void> {
		await useApiStatusState().call(async () => {
			await api.server.patchKlassen(partials, api.schema);
		});
	}

	protected override uebernehmeInEintrag(eintrag: KlassenListeEintrag, daten: KlassenDaten): void {
		eintrag.idJahrgang = daten.idJahrgang;
		eintrag.beschreibung = daten.beschreibung;
		eintrag.parallelitaet = daten.parallelitaet;
		eintrag.sortierung = daten.sortierung;
		eintrag.idsKlassenleitungen = daten.klassenLeitungen;
	}

	public override async confirmPatch(): Promise<boolean> {
		return await useKlassenAuswahlState().stammdaten.query.confirm(this.mapDaten.values(), this.model.pending);
	}

	public override async patchMultiple(): Promise<void> {
		if (!this.isPatchAllowed) {
			throw new DeveloperNotificationException("Die ausstehenden Änderungen dürfen wegen unzulässiger Werte nicht gespeichert werden.");
		}
		const partials = new ArrayList<Partial<KlassenDaten>>();
		for (const klasse of this.mapDaten.values()) {
			const patch = { ...this.model.pending, ...this.klassenleitungen.getPatch(klasse) };
			if (Object.keys(patch).length > 0) {
				partials.add({ id: klasse.id, ...patch });
			}
		}
		if (!partials.isEmpty()) {
			await this.patchAndMerge(partials);
		}
		this.model.clearPending();
		this.klassenleitungen.clearPending();
	}

	public override clearPending(): void {
		// Ohne ausstehende Änderungen ist auch eine offene Abfrage dazu hinfällig
		useKlassenAuswahlState().stammdaten.query.reply(false);
		super.clearPending();
	}

}
