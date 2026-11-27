import { shallowRef, triggerRef } from "vue";

import type { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { SchuelerSchulbesuchManager } from "@ui/ui/manager/schueler/SchuelerSchulbesuchManager";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";
import { routeSchulen } from "~/router/apps/schule/kataloge/schulen/RouteSchulen";
import { RouteManager } from "~/router/RouteManager";

import { useSchuelerAuswahlState } from "./SchuelerAuswahlState";
import { SchuelerSchulbesuchMerkmaleOperationen } from "./SchuelerSchulbesuchMerkmaleOperationen";
import { SchuelerSchulbesuchSchulenOperationen } from "./SchuelerSchulbesuchSchulenOperationen";

/**
 * Der State für die Schulbesuchsdaten des ausgewählten Schülers. Die Schulbesuchsdaten gehören parallel zu den Stammdaten zum
 * Schüler, werden aber im Lazy-Modus betrieben: Sie werden nur geladen, solange die zugehörige Ansicht aktiv ist
 * (siehe {@link activate}). Dann werden sie beim Wechsel der Auswahl mit neu geladen.
 */
export class SchuelerSchulbesuchState extends GenericDatenStateImpl<SchuelerListeEintrag, SchuelerSchulbesuchsdaten> {

	/** Der Manager für die Schulbesuchsdaten */
	private readonly _manager = shallowRef<SchuelerSchulbesuchManager | undefined>();

	/** Die Operationen für die Merkmale */
	public readonly merkmale = new SchuelerSchulbesuchMerkmaleOperationen(this);

	/** Die Operationen für die Schulen */
	public readonly schulen = new SchuelerSchulbesuchSchulenOperationen(this);

	/**
	 * Erzeugt einen neuen State für die Schulbesuchsdaten.
	 *
	 * @param auswahl                  der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 * @param idSchuljahresabschnitt   die Funktion, welche die ID des aktuellen Schuljahresabschnittes liefert
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(daten => daten.id, auswahl, true);
	}

	private mapSchuljahresabschnitte() {
		const abschnitteById = new Map();
		for (const abschnitt of useAbschnittState().alle) {
			abschnitteById.set(abschnitt.id, abschnitt);
		}
		return abschnitteById;
	}


	get manager(): SchuelerSchulbesuchManager {
		if (this._manager.value === undefined) {
			throw new DeveloperNotificationException("SchuelerSchulbesuchManager nicht initialisiert.");
		}
		return this._manager.value;
	}

	/**
	 * Lädt die SchuelerSchulbesuchsdaten des Schülers. Ist die Liste der
	 * Abschnittsdaten leer, so werden Abschnittsdaten für den aktuellen Schuljahresabschnitt angelegt.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @returns die SchuelerSchulbesuchsdaten
	 */
	public async ladeDaten(): Promise<SchuelerSchulbesuchsdaten> {
		const schuelerAuswahlState = useSchuelerAuswahlState();
		const idSchueler = schuelerAuswahlState.idSelected ?? -1;
		const idSchuljahresabschnitt = schuelerAuswahlState.selected.idSchuljahresabschnitt;
		const data: SchuelerSchulbesuchsdaten = await api.server.getSchuelerSchulbesuch(api.schema, idSchueler);
		this._manager.value = new SchuelerSchulbesuchManager(data, idSchueler, idSchuljahresabschnitt, { abschnitteById: this.mapSchuljahresabschnitte() });
		return data;
	}

	protected override hasPermission(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
	}

	protected async doPatch(data: Partial<SchuelerSchulbesuchsdaten>, id: number): Promise<boolean> {
		await api.server.patchSchuelerSchulbesuch(data, api.schema, id);
		this.manager.patchData(data);
		this.commit();
		return true;
	}

	/**
	 * Löst die Reaktivität nach einer Änderung an den Schulbesuchsdaten aus.
	 */
	public commit(): void {
		super.commit();
		triggerRef(this._manager);
	}

	public goToSchule = async (id: number) => {
		await RouteManager.doRoute(routeSchulen.getRoute({ id }));
	};

}
