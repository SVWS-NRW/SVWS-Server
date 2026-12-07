import { routeSchuelerLernabschnittLeistungen } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";

/**
 * Die Daten der Route für die Lernabschnitte. Die Lernabschnitte selbst liegen im State der Schülerauswahl, hier wird nur die
 * gewählte Ansicht gehalten.
 */
export class RouteDataSchuelerLernabschnitte extends RouteData<RouteStateInterface> {

	public constructor() {
		super(() => ({
			view: routeSchuelerLernabschnittLeistungen,
		}));
	}

}
