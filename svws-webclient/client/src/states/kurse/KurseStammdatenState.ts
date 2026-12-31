import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";

import { KursFolgeaenderungenQuery } from "./KursFolgeaenderungenQuery";

/**
 * Der State für die Stammdaten der Kurse. Die Stammdaten eines Kurses sind vollständig in der Auswahlliste
 * enthalten, d.h. der Eintrag der Liste und die Stammdaten sind dasselbe Objekt.
 */
export class KurseStammdatenState extends GenericDatenStateImpl<KursDaten, KursDaten> {

	/** Die Abfrage vor Änderungen an einem oder mehreren Kursen, die der Server auch in die Leistungsdaten der Schüler übernimmt */
	public readonly query = new KursFolgeaenderungenQuery();

	/**
	 * Erzeugt einen neuen State für die Stammdaten der Kurse.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<KursDaten>) {
		super(daten => daten.id, auswahl);
	}

	/**
	 * Gibt den Schuljahresabschnitt des Kurses der Einzelauswahl zurück. Dieser kann vom Schuljahresabschnitt der Auswahlliste abweichen.
	 *
	 * @returns der Schuljahresabschnitt
	 *
	 * @throws DeveloperNotificationException   wenn keine Daten der Einzelauswahl vorliegen oder der Schuljahresabschnitt fehlt
	 */
	public get schuljahresabschnitt(): Schuljahresabschnitt {
		return useAbschnittState().get(this.datenOrException().idSchuljahresabschnitt);
	}

	public async ladeDaten(id: number): Promise<KursDaten> {
		// Die Daten sind vollständig in der Liste enthalten, kein Aufruf der API notwendig
		return this.getEintragOrException(id);
	}

	public override setDaten(daten: KursDaten | null): void {
		// Eine offene Abfrage gilt nur für den Kurs, zu dem sie gestellt wurde
		if (daten?.id !== this.daten?.id) {
			this.query.reply(false);
		}
		super.setDaten(daten);
	}

	public override reset(): void {
		this.query.reply(false);
		super.reset();
	}

	/**
	 * Patcht die Daten des Kurses. Werden dadurch auch Leistungsdaten geändert, so wird zuvor der Benutzer gefragt.
	 *
	 * @param data   die Änderungen
	 *
	 * @returns true, wenn gepatcht wurde, und false, wenn der Benutzer abgelehnt hat oder die Auswahl inzwischen gewechselt wurde
	 */
	public override async patch(data: Partial<KursDaten>): Promise<boolean> {
		return (await this.query.confirm([this.datenOrException()], data)) && (await super.patch(data));
	}

	protected async doPatch(data: Partial<KursDaten>, id: number): Promise<boolean> {
		await api.server.patchKurs(data, api.schema, id);
		return true;
	}

	protected override uebernehmeInEintrag(eintrag: KursDaten, daten: KursDaten): void {
		if (eintrag.kuerzel !== daten.kuerzel) {
			eintrag.kuerzel = daten.kuerzel;
		}
	}


	/**
	 * Fügt dem Kurs einen weiteren Lehrer hinzu.
	 *
	 * @param data     die Daten des Lehrers beim Kurs
	 * @param idKurs   die ID des Kurses
	 */
	public async addLehrer(data: Partial<KursLehrer>, idKurs: number): Promise<void> {
		await useApiStatusState().call(async () => {
			const result = await api.server.addKursLehrer(data, api.schema, idKurs);
			this.datenOrException().weitereLehrer.add(result);
			this.commit();
		});
	}

	/**
	 * Passt die Daten eines weiteren Lehrers beim Kurs an.
	 *
	 * @param data       die Änderungen
	 * @param idKurs     die ID des Kurses
	 * @param idLehrer   die ID des Lehrers
	 */
	public async patchLehrer(data: Partial<KursLehrer>, idKurs: number, idLehrer: number): Promise<void> {
		await useApiStatusState().call(async () => {
			await api.server.patchKursLehrer(data, api.schema, idKurs, idLehrer);
			for (const k of this.datenOrException().weitereLehrer) {
				if (k.idLehrer === idLehrer) {
					Object.assign(k, data);
				}
			}
			this.commit();
		});
	}

	/**
	 * Entfernt weitere Lehrer vom Kurs. Lokal entfernt werden nur die Lehrer, die laut Antwort des Servers
	 * erfolgreich gelöscht wurden. Die Zuordnung erfolgt über die ID in der Antwort, nicht über die Reihenfolge.
	 *
	 * @param lehrerIds   die IDs der Lehrer
	 * @param idKurs      die ID des Kurses
	 */
	public async removeLehrer(lehrerIds: List<number>, idKurs: number): Promise<void> {
		await useApiStatusState().call(async () => {
			const responses = await api.server.deleteKursLehrer(lehrerIds, api.schema, idKurs);
			const idsGeloescht = new Set<number>();
			for (const response of responses) {
				if (response.success && (response.id !== null)) {
					idsGeloescht.add(response.id);
				}
			}
			const weitereLehrer = this.datenOrException().weitereLehrer;
			for (let i = weitereLehrer.size() - 1; i >= 0; i--) {
				if (idsGeloescht.has(weitereLehrer.get(i).idLehrer)) {
					weitereLehrer.removeElementAt(i);
				}
			}
			this.commit();
		});
	}
}
