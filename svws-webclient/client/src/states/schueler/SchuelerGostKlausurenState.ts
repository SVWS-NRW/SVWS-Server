import { shallowRef, triggerRef } from "vue";

import type { GostSchuelerklausur } from "@core/core/data/gost/klausuren/GostSchuelerklausur";
import type { GostSchuelerklausurtermin } from "@core/core/data/gost/klausuren/GostSchuelerklausurtermin";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { GostHalbjahr } from "@core/core/types/gost/GostHalbjahr";
import { GostKlausurplanManager } from "@core/core/utils/gost/klausuren/GostKlausurplanManager";

import { api } from "~/router/Api";
import { RouteManager } from "~/router/RouteManager";
import { RouteNode } from "~/router/RouteNode";

import type { SchuelerLernabschnitteState } from "./SchuelerLernabschnitteState";

/**
 * Der State für die Klausuren der gymnasialen Oberstufe zu dem ausgewählten Lernabschnitt eines Schülers. Die Klausuren gehören
 * zu dem ausgewählten Lernabschnitt (siehe {@link SchuelerLernabschnitteState}) und werden nur geladen, solange die zugehörige
 * Ansicht aktiv ist.
 */
export class SchuelerGostKlausurenState {

	/** Die ID des Lernabschnitts, zu dem die Klausuren geladen wurden, oder null */
	private _idLernabschnitt: number | null = null;

	/** Der Manager für die Klausuren oder null, falls keine Klausuren zu dem Lernabschnitt angezeigt werden können */
	private readonly _manager = shallowRef<GostKlausurplanManager | null>(null);

	/** Der State der Lernabschnitte mit dem ausgewählten Lernabschnitt */
	private readonly _lernabschnitte: SchuelerLernabschnitteState;

	/**
	 * Erzeugt einen neuen State für die Klausuren.
	 *
	 * @param lernabschnitte   der State der Lernabschnitte mit dem ausgewählten Lernabschnitt
	 */
	public constructor(lernabschnitte: SchuelerLernabschnitteState) {
		this._lernabschnitte = lernabschnitte;
	}

	/**
	 * Gibt an, ob ein Manager für die Klausuren vorhanden ist.
	 *
	 * @returns true, wenn der Manager vorhanden ist
	 */
	public get hatManager(): boolean {
		return this._manager.value !== null;
	}

	/**
	 * Gibt den Manager für die Klausuren zurück.
	 *
	 * @returns der Manager
	 *
	 * @throws DeveloperNotificationException   wenn kein Manager vorhanden ist
	 */
	public get manager(): GostKlausurplanManager {
		if (this._manager.value === null) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Schüler-Klausurmanager nicht initialisiert");
		}
		return this._manager.value;
	}

	/**
	 * Lädt die Klausuren zu dem ausgewählten Lernabschnitt, sofern der Schüler einem Abiturjahrgang zugeordnet ist und der
	 * Lernabschnitt in einem Halbjahr der gymnasialen Oberstufe liegt. Sind die Klausuren zu dem Lernabschnitt bereits geladen,
	 * so geschieht nichts.
	 */
	public async load(): Promise<void> {
		const lernabschnitte = this._lernabschnitte;
		const idLernabschnitt = lernabschnitte.lernabschnitt.id;
		if (idLernabschnitt === this._idLernabschnitt) {
			return;
		}
		let manager: GostKlausurplanManager | null = null;
		const schueler = lernabschnitte.schueler;
		const abiturjahrgang = schueler.abiturjahrgang;
		if (abiturjahrgang !== null) {
			const schuljahresabschnitt = lernabschnitte.schuljahresabschnitt;
			const halbjahr = GostHalbjahr.fromAbiturjahrSchuljahrUndHalbjahr(abiturjahrgang, schuljahresabschnitt.schuljahr, schuljahresabschnitt.abschnitt);
			if (halbjahr !== null) {
				const gostKlausurdaten = await api.server.getGostKlausurenKlausurdatenBySchuelerId(api.schema, schueler.id, abiturjahrgang, halbjahr.id);
				manager = new GostKlausurplanManager(gostKlausurdaten.vorgaben, gostKlausurdaten.kursklausuren, gostKlausurdaten.termine,
					gostKlausurdaten.schuelerklausuren, gostKlausurdaten.schuelerklausurtermine);
				manager.getKursManager().addAll(lernabschnitte.kurse);
				for (const l of lernabschnitte.lehrer) {
					manager.getLehrerMap().put(l.id, l);
				}
			}
		}
		this._idLernabschnitt = idLernabschnitt;
		this._manager.value = manager;
	}

	/**
	 * Verwirft die geladenen Klausuren.
	 */
	public reset(): void {
		this._idLernabschnitt = null;
		this._manager.value = null;
	}

	/**
	 * Erstellt einen Schülerklausurtermin.
	 *
	 * @param skt   die Daten des Termins
	 */
	public createSchuelerklausurtermin = async (skt: Partial<GostSchuelerklausurtermin>): Promise<void> => {
		delete skt.id;
		delete skt.folgeNr;
		const result = await api.server.createGostKlausurenSchuelerklausurtermin(skt, api.schema);
		// Dieser Manager enthält keine Raumdaten; die Raumlöschungen betreffen nur die vollständige Klausurplanung.
		this.manager.schuelerklausurterminAddAll(result.schuelerklausurterminePatched);
		triggerRef(this._manager);
	};

	/**
	 * Löscht einen Schülerklausurtermin.
	 *
	 * @param skt   der Termin
	 */
	public deleteSchuelerklausurtermin = async (skt: GostSchuelerklausurtermin): Promise<void> => {
		await api.server.deleteGostKlausurenSchuelerklausurtermin(api.schema, skt.id);
		this.manager.schuelerklausurterminRemoveById(skt.id);
		triggerRef(this._manager);
	};

	/**
	 * Passt einen Schülerklausurtermin an.
	 *
	 * @param id    die ID des Termins
	 * @param skt   die Änderungen
	 */
	public patchSchuelerklausurtermin = async (id: number, skt: Partial<GostSchuelerklausurtermin>): Promise<void> => {
		const sktAlt = this.manager.schuelerklausurterminGetByIdOrException(id);
		skt.id = id;
		await api.server.patchGostKlausurenSchuelerklausurtermin(skt, api.schema);
		this.manager.schuelerklausurterminPatchAttributes(Object.assign(sktAlt, skt));
	};

	/**
	 * Passt eine Schülerklausur an.
	 *
	 * @param id   die ID der Schülerklausur
	 * @param sk   die Änderungen
	 */
	public patchSchuelerklausur = async (id: number, sk: Partial<GostSchuelerklausur>): Promise<void> => {
		const skAlt = this.manager.schuelerklausurGetByIdOrException(id);
		sk.id = id;
		await api.server.patchGostKlausurenSchuelerklausur(sk, api.schema);
		this.manager.schuelerklausurPatchAttributes(Object.assign(skAlt, sk));
		triggerRef(this._manager);
	};

	/**
	 * Wechselt zu der Nachschreiber-Planung der Klausuren für das Halbjahr des ausgewählten Lernabschnitts.
	 */
	public gotoPlanung = async (): Promise<void> => {
		const lernabschnitte = this._lernabschnitte;
		const abiturjahr = lernabschnitte.schueler.abiturjahrgang;
		if (abiturjahr === null) {
			return;
		}
		const schuljahr = lernabschnitte.schuljahresabschnitt.schuljahr;
		const abschnitt = lernabschnitte.schuljahresabschnitt.abschnitt;
		const halbjahr = GostHalbjahr.fromAbiturjahrSchuljahrUndHalbjahr(abiturjahr, schuljahr, abschnitt);
		if (halbjahr === null) {
			return;
		}
		const dest = RouteNode.getNodeByName("gost.klausurplanung.nachschreiber")!.getRoute({ abiturjahr, halbjahr: halbjahr.id });
		await RouteManager.doRoute(dest);
	};

}
