import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";

/**
 * Der State für die Daten des gewählten Jahrgangs. Die Daten sind die des Eintrags der Auswahlliste,
 * so dass beim Wechsel der Auswahl keine weitere Anfrage an den Server erfolgt. Änderungen werden auch in den
 * Eintrag der aktuellen Auswahlliste übernommen.
 */
export class JahrgaengeStammdatenState extends GenericDatenStateImpl<JahrgangsDaten, JahrgangsDaten> {

	/**
	 * Erzeugt einen neuen State für die Daten der Jahrgänge.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<JahrgangsDaten>) {
		super(daten => daten.id, auswahl);
	}

	public ladeDaten(id: number): Promise<JahrgangsDaten> {
		return Promise.resolve(this.getEintragOrException(id));
	}

	protected async doPatch(data: Partial<JahrgangsDaten>, id: number): Promise<boolean> {
		await api.server.patchJahrgang(data, api.schema, id);
		return true;
	}

	// Die Daten sind immer der Eintrag der aktuellen Auswahlliste. Nach einem erneuten Laden der Liste, z. B. beim Wechsel des
	// Schuljahresabschnitts, wären sie sonst noch der Eintrag der vorherigen Liste mit ggf. veralteten Werten.
	public override setDaten(daten: JahrgangsDaten | null): void {
		super.setDaten((daten === null) ? null : this.getEintragOrException(daten.id));
	}

}
