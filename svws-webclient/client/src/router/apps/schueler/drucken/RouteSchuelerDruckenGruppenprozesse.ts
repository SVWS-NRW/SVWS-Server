import type { RouteLocationRaw } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteSchueler } from "~/router/apps/schueler/RouteSchueler";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

const SchuelerDruckenGruppenprozesse = () => import("~/components/schueler/drucken/SchuelerDruckenGruppenprozesse.vue");

export class RouteSchuelerDruckenGruppenprozesse extends RouteNode<any, RouteSchueler> {

	public constructor() {
		super(Schulform.values(),
			[BenutzerKompetenz.BERICHTE_ALLE_FORMULARE_DRUCKEN, BenutzerKompetenz.BERICHTE_STANDARDFORMULARE_DRUCKEN],
			"schueler.gruppenprozesse.drucken",
			"gruppenprozesse/drucken",
			SchuelerDruckenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Drucken";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		const schuelerAuswahlState = useSchuelerAuswahlState();
		await schuelerAuswahlState.updateMapStundenplaene();
	}

}

export const routeSchuelerDruckenGruppenprozesse = new RouteSchuelerDruckenGruppenprozesse();
