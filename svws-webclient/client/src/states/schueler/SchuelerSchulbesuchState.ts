import type { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";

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

	/**
	 * Gibt das Schuljahr des Schuljahresabschnittes zurück, dem der Schüler mit den geladenen Schulbesuchsdaten zugeordnet ist.
	 *
	 * @returns das Schuljahr oder -1, falls der Schuljahresabschnitt nicht bekannt ist
	 *
	 * @throws DeveloperNotificationException   wenn keine Schulbesuchsdaten geladen sind
	 */
	public get schuljahr(): number {
		const idSchuljahresabschnitt = this.getEintragOrException(this.datenOrException().id).idSchuljahresabschnitt;
		return useAbschnittState().getOrNull(idSchuljahresabschnitt)?.schuljahr ?? -1;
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
