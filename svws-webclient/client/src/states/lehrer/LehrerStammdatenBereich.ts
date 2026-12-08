import type { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { List } from "@core/java/util/List";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { api } from "~/router/Api";

import { LehrerStammdatenMultiModelProxy } from "./LehrerStammdatenMultiModelProxy";

/**
 * Der Bereich der Gruppenprozesse für die Stammdaten der Lehrer der Mehrfachauswahl.
 */
export class LehrerStammdatenBereich extends GruppenprozessBereich<LehrerListeEintrag, LehrerStammdaten, LehrerStammdatenMultiModelProxy> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<LehrerStammdatenBereich>("Gruppenprozesse der Lehrer: Stammdaten");

	/**
	 * Erzeugt einen neuen Bereich für die Stammdaten der Lehrer der Mehrfachauswahl.
	 */
	public constructor() {
		super(daten => daten.id);
	}

	public get schluessel(): GruppenprozessBereichSchluessel<LehrerStammdatenBereich> {
		return LehrerStammdatenBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Individualdaten";

	protected override createModel(config: MultiModelProxyConfiguration<LehrerStammdaten>): LehrerStammdatenMultiModelProxy {
		return new LehrerStammdatenMultiModelProxy(config);
	}

	protected override bezeichnungDatensatz(id: number): string | null {
		const daten = this.mapDaten.get(id);
		return (daten === null) ? null : `${daten.nachname}, ${daten.vorname}`;
	}

	protected override uebernehmeInEintrag(eintrag: LehrerListeEintrag, daten: LehrerStammdaten): void {
		eintrag.istSichtbar = daten.istSichtbar;
		eintrag.istRelevantFuerStatistik = daten.istRelevantFuerStatistik;
		eintrag.personTyp = daten.personalTyp;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<LehrerStammdaten> | null> {
		if (ids.isEmpty()) {
			return null;
		}
		return await api.server.getLehrerStammdatenMultiple(ids, api.schema);
	}

	protected override async doPatch(partials: List<Partial<LehrerStammdaten>>): Promise<void> {
		await useApiStatusState().call(async () => {
			await api.server.patchLehrerStammdatenMultiple(partials, api.schema);
		});
	}

}
