import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";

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

	/**
	 * Gibt zu einem Jahrgang des schuleigenen Katalogs den Schlüssel des zugehörigen Statistik-Jahrgangs zurück, z.B. 85 bei der
	 * Berufspraxisstufe. Mit diesem werden neue Sprachbelegungen und Sprachprüfungen vorbelegt.
	 *
	 * @param idJahrgang   die ID des Jahrgangs im schuleigenen Katalog
	 *
	 * @returns der Schlüssel oder null, wenn der Jahrgang nicht existiert oder keinem Statistik-Jahrgang zugeordnet ist
	 */
	public getSchluesselStatistikJahrgang(idJahrgang: number): string | null {
		const jahrgang = useJahrgaengeState().jahrgaenge.byId.get(idJahrgang);
		if ((jahrgang === undefined) || (jahrgang.idJahrgangStatistik === null)) {
			return null;
		}
		return Jahrgaenge.data().getEintragByID(jahrgang.idJahrgangStatistik)?.schluessel ?? null;
	}

}
