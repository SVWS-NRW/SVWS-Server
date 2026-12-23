import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useServerState } from "@ui/states/ServerState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";

interface StundentafelnListeReactiveState {
	stundentafeln: List<Stundentafel>;
	lehrerById: Map<number, LehrerListeEintrag> | null;
}

/**
 * Der Teil-State für die Stundentafeln, welche beim Zuweisen von Stundentafeln zur Auswahl stehen. Er wird von den
 * Auswahl-States der Klassen und dem State der Lernabschnitte der Schüler genutzt.
 */
export class StundentafelnListeState extends StateManager<StundentafelnListeReactiveState> {

	public constructor() {
		super(() => ({
			stundentafeln: new ArrayList<Stundentafel>(),
			lehrerById: null,
		}));
	}

	/**
	 * Gibt an, ob das Zuweisen zur Verfügung steht, d.h. der Server im DEV-Modus läuft und der Benutzer Leistungsdaten ändern darf.
	 *
	 * @returns true, wenn das Zuweisen zur Verfügung steht
	 */
	public get isAvailable(): boolean {
		const benutzerState = useBenutzerState();
		return useServerState().hasDev && (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
			|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN));
	}

	/**
	 * Gibt an, ob der Benutzer die Leistungsdaten der Schüler der Klasse ändern und ihr damit eine Stundentafel zuweisen darf.
	 *
	 * @param idKlasse   die ID der Klasse oder null
	 *
	 * @returns true, wenn der Benutzer die Kompetenz für die Klasse hat
	 */
	public hatKompetenzKlasse(idKlasse: number | null): boolean {
		return StundentafelnListeState.hatKompetenzKlasse(idKlasse);
	}

	/**
	 * Gibt wie der Server an, ob der Benutzer die Leistungsdaten der Schüler der Klasse ändern darf: mit der Kompetenz
	 * für alle Leistungsdaten immer, mit der funktionsbezogenen Kompetenz nur bei einer Klasse, für die er zuständig ist.
	 *
	 * @param idKlasse   die ID der Klasse oder null
	 *
	 * @returns true, wenn der Benutzer die Kompetenz für die Klasse hat
	 */
	public static hatKompetenzKlasse(idKlasse: number | null): boolean {
		const benutzerState = useBenutzerState();
		if (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)) {
			return true;
		}
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)
			&& (idKlasse !== null) && benutzerState.kompetenzenKlasse.has(idKlasse);
	}

	/**
	 * Lädt die Stundentafeln neu, damit Änderungen im Katalog berücksichtigt werden, sowie einmalig die Kataloge für die Vorschau
	 * der Fächer. Steht das Zuweisen nicht zur Verfügung, so wird nichts geladen.
	 */
	public async update(): Promise<void> {
		if (!this.isAvailable) {
			return;
		}
		const [stundentafeln, lehrer] = await Promise.all([
			api.server.getStundentafeln(api.schema),
			(this._state.value.lehrerById === null) ? api.server.getLehrer(api.schema) : null,
			useFaecherState().init(),
		]);
		this.setPatchedState({
			stundentafeln,
			lehrerById: (lehrer === null) ? this._state.value.lehrerById : new Map([...lehrer].map(l => [l.id, l])),
		});
	}

	/**
	 * Gibt die sichtbaren Stundentafeln zurück, die zu dem Jahrgang, der Schulgliederung und der Fachklasse passen.
	 *
	 * @param idJahrgang          die ID des Jahrgangs oder null
	 * @param idSchulgliederung   die ID der Schulgliederung oder null
	 * @param idFachklasse        die ID der Fachklasse oder null
	 *
	 * @returns die Stundentafeln, eine leere Liste, wenn keine geladen sind
	 */
	public getStundentafeln(idJahrgang: number | null, idSchulgliederung: number | null, idFachklasse: number | null): Stundentafel[] {
		return [...StundentafelUtils.getMatchingStundentafeln(this._state.value.stundentafeln, idJahrgang, idSchulgliederung, idFachklasse)];
	}

	/**
	 * Gibt den Text für das Fach eines Stundentafel-Eintrags zurück (Kürzel und Bezeichnung).
	 *
	 * @param fach   der Eintrag der Stundentafel
	 *
	 * @returns der Text
	 */
	public getFachText(fach: StundentafelFach): string {
		const daten = useFaecherState().faecher.byId.get(fach.idFach);
		return (daten === undefined) ? "—" : `${daten.kuerzel} - ${daten.bezeichnung}`;
	}

	/**
	 * Gibt das Kürzel der Lehrkraft eines Stundentafel-Eintrags zurück.
	 *
	 * @param fach   der Eintrag der Stundentafel
	 *
	 * @returns das Kürzel oder ein leerer String
	 */
	public getLehrerKuerzel(fach: StundentafelFach): string {
		return (fach.idLehrer === null) ? "" : (this._state.value.lehrerById?.get(fach.idLehrer)?.kuerzel ?? "");
	}

}
