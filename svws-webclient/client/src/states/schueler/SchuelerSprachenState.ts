import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";

import { SchuelerSprachbelegungenListState } from "./SchuelerSprachbelegungenListState";
import { SchuelerSprachpruefungenListState } from "./SchuelerSprachpruefungenListState";

/**
 * Der State für die Sprachen des ausgewählten Schülers, bestehend aus den Sprachbelegungen und den Sprachprüfungen. Beide
 * werden nur geladen, solange die zugehörige Ansicht aktiv ist (siehe {@link activate}).
 */
export class SchuelerSprachenState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Sprachbelegungen (Sprachenfolge) des Schülers */
	public readonly belegungen = new SchuelerSprachbelegungenListState(() => this.idOrException());

	/** Die Sprachprüfungen des Schülers */
	public readonly pruefungen = new SchuelerSprachpruefungenListState(() => this.idOrException());

	/**
	 * Erzeugt einen neuen State für die Sprachen.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.belegungen);
		this.registerChild(this.pruefungen);
	}

}
