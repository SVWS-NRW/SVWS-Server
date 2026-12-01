import { shallowRef, triggerRef } from "vue";

import type { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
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

import { SchuelerSchulbesuchMerkmaleOperationen } from "./SchuelerSchulbesuchMerkmaleOperationen";
import { SchuelerSchulbesuchSchulenOperationen } from "./SchuelerSchulbesuchSchulenOperationen";

/**
 * Der State für die Schulbesuchsdaten des ausgewählten Schülers. Die Schulbesuchsdaten gehören parallel zu den Stammdaten zum
 * Schüler, werden aber im Lazy-Modus betrieben: Sie werden nur geladen, solange die zugehörige Ansicht aktiv ist
 * (siehe {@link activate}). Dann werden sie beim Wechsel der Auswahl mit neu geladen.
 */
export class SchuelerSchulbesuchState extends GenericDatenStateImpl<SchuelerListeEintrag, SchuelerSchulbesuchsdaten> {

	/** Der Manager für die Schulbesuchsdaten, er wird zusammen mit den Daten gesetzt */
	private readonly _manager = shallowRef<SchuelerSchulbesuchManager | undefined>();

	/** Die Operationen für die Merkmale */
	public readonly merkmale = new SchuelerSchulbesuchMerkmaleOperationen(this);

	/** Die Operationen für die Schulen */
	public readonly schulen = new SchuelerSchulbesuchSchulenOperationen(this);

	/**
	 * Erzeugt einen neuen State für die Schulbesuchsdaten.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(daten => daten.id, auswahl, true);
	}

	private mapSchuljahresabschnitte(): Map<number, Schuljahresabschnitt> {
		const abschnitteById = new Map<number, Schuljahresabschnitt>();
		for (const abschnitt of useAbschnittState().alle) {
			abschnitteById.set(abschnitt.id, abschnitt);
		}
		return abschnitteById;
	}

	/**
	 * Gibt den Manager für die Schulbesuchsdaten zurück.
	 *
	 * @returns der Manager
	 *
	 * @throws DeveloperNotificationException   wenn keine Schulbesuchsdaten geladen sind
	 */
	public get manager(): SchuelerSchulbesuchManager {
		if (this._manager.value === undefined) {
			throw new DeveloperNotificationException("SchuelerSchulbesuchManager nicht initialisiert.");
		}
		return this._manager.value;
	}

	/**
	 * Lädt die Schulbesuchsdaten des Schülers.
	 *
	 * @param id   die ID des Schülers
	 *
	 * @returns die Schulbesuchsdaten
	 */
	public async ladeDaten(id: number): Promise<SchuelerSchulbesuchsdaten> {
		return await api.server.getSchuelerSchulbesuch(api.schema, id);
	}

	/**
	 * Setzt die Schulbesuchsdaten und erzeugt dazu den Manager, sofern es sich um andere Daten handelt.
	 *
	 * @param daten   die Schulbesuchsdaten oder null
	 */
	public override setDaten(daten: SchuelerSchulbesuchsdaten | null): void {
		if (daten === null) {
			this._manager.value = undefined;
		} else if (daten === this._manager.value?.daten) {
			triggerRef(this._manager);
		} else {
			this._manager.value = new SchuelerSchulbesuchManager(daten, daten.id, this.getEintragOrException(daten.id).idSchuljahresabschnitt,
				{ abschnitteById: this.mapSchuljahresabschnitte() });
		}
		super.setDaten(daten);
	}

	public override reset(): void {
		this._manager.value = undefined;
		super.reset();
	}

	protected override hasPermission(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}

	protected async doPatch(data: Partial<SchuelerSchulbesuchsdaten>, id: number): Promise<boolean> {
		await api.server.patchSchuelerSchulbesuch(data, api.schema, id);
		return true;
	}

	/**
	 * Löst die Reaktivität nach einer Änderung an den Schulbesuchsdaten aus.
	 */
	public override commit(): void {
		super.commit();
		triggerRef(this._manager);
	}

	/**
	 * Wechselt zu der Schule im Schulen-Katalog.
	 *
	 * @param id   die ID der Schule
	 */
	public goToSchule = async (id: number): Promise<void> => {
		await RouteManager.doRoute(routeSchulen.getRoute({ id }));
	};

}
