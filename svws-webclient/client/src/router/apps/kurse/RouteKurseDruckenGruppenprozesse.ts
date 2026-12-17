import type { RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKurse } from "~/router/apps/kurse/RouteKurse";
import { RouteNode } from "~/router/RouteNode";

const KurseDruckenGruppenprozesse = () => import("~/components/kurse/drucken/KurseDruckenGruppenprozesse.vue");

export class RouteKurseDruckenGruppenprozesse extends RouteNode<any, RouteKurse> {

	public constructor() {
		// Der Name darf nicht mit dem des Tabs "kurse.gruppenprozesse" beginnen, da die Tabs über den Anfang des Namens bestimmt werden
		super(Schulform.values(), [BenutzerKompetenz.BERICHTE_ALLE_FORMULARE_DRUCKEN], "kurse.drucken.gruppenprozesse", "gruppenprozesse/drucken", KurseDruckenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Drucken";
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKurseDruckenGruppenprozesse = new RouteKurseDruckenGruppenprozesse();
