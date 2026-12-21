import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteSchuleStammdaten } from "~/router/apps/schule/stammdaten/RouteSchuleStammdaten";
import { RouteNode } from "~/router/RouteNode";

const SchuleGliederungen = () => import("~/components/schule/stammdaten/gliederungen/SchuleGliederungen.vue");

/**
 * Die Route für die an der Schule vorhandenen Gliederungen. Die Gliederungen werden mit den Stammdaten
 * der Schule geladen und im SchuleState verwaltet.
 */
export class RouteSchuleGliederungen extends RouteNode<any, RouteSchuleStammdaten> {

	public constructor() {
		super(Schulform.values(),
			[BenutzerKompetenz.SCHULBEZOGENE_DATEN_ANSEHEN],
			"schule.stammdaten.gliederungen",
			"gliederungen",
			SchuleGliederungen
		);
		super.mode = ServerMode.STABLE;
		super.text = "Gliederungen";
	}

}

export const routeSchuleGliederungen = new RouteSchuleGliederungen();
