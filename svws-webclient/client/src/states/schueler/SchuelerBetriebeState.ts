import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";
import { RouteManager } from "~/router/RouteManager";
import { RouteNode } from "~/router/RouteNode";

import { SchuelerBetriebeAnsprechpartnerListState } from "./SchuelerBetriebeAnsprechpartnerListState";
import { SchuelerBetriebeListState } from "./SchuelerBetriebeListState";

/**
 * Der State für die Betriebe des ausgewählten Schülers, zusammen mit den Ansprechpartnern der Betriebe. Beide werden nur
 * geladen, solange die zugehörige Ansicht aktiv ist (siehe {@link activate}). Die Lehrer für die betreuende Lehrkraft
 * kommen aus dem Auswahl-State der Schüler.
 */
export class SchuelerBetriebeState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Betriebe des Schülers */
	public readonly liste = new SchuelerBetriebeListState();

	/** Die Ansprechpartner der Betriebe */
	public readonly ansprechpartner = new SchuelerBetriebeAnsprechpartnerListState();

	/** Die Lehrer der Schule, die als betreuende Lehrkraft ausgewählt werden können */
	public readonly lehrer: AuswahlKatalog<LehrerListeEintrag>;

	/**
	 * Erzeugt einen neuen State für die Betriebe.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 * @param lehrer    die Lehrer der Schule aus dem Auswahl-State
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>, lehrer: AuswahlKatalog<LehrerListeEintrag>) {
		super(auswahl);
		this.lehrer = lehrer;
		this.registerChild(this.liste);
		this.registerChild(this.ansprechpartner);
	}

	/**
	 * Wechselt zu dem Betrieb im Katalog der Betriebe.
	 *
	 * @param idBetrieb   die ID des Betriebes
	 */
	public goToBetrieb = async (idBetrieb: number): Promise<void> => {
		await RouteManager.doRoute(RouteNode.getNodeByName("schule.betriebe")!.getRoute({ id: idBetrieb }));
	};

}
