import type { RouteLocationRaw, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKlassen } from "~/router/apps/klassen/RouteKlassen";
import { RouteNode } from "~/router/RouteNode";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

const KlassenDruckenGruppenprozesse = () => import("~/components/klassen/drucken/KlassenDruckenGruppenprozesse.vue");

export class RouteKlassenDruckenGruppenprozesse extends RouteNode<any, RouteKlassen> {

	public constructor() {
		// Der Name darf nicht mit dem des Tabs "klassen.gruppenprozesse" beginnen, da die Tabs über den Anfang des Namens bestimmt werden
		super(Schulform.values(),
			[BenutzerKompetenz.BERICHTE_ALLE_FORMULARE_DRUCKEN, BenutzerKompetenz.BERICHTE_STANDARDFORMULARE_DRUCKEN],
			"klassen.drucken.gruppenprozesse",
			"gruppenprozesse/drucken",
			KlassenDruckenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Drucken";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useKlassenAuswahlState().updateMapStundenplaene();
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKlassenDruckenGruppenprozesse = new RouteKlassenDruckenGruppenprozesse();
