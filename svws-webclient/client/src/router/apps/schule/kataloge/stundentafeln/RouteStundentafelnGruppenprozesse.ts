import type { RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln";
import { RouteNode } from "~/router/RouteNode";

const StundentafelnGruppenprozesse = () => import("~/components/schule/kataloge/stundentafeln/gruppenprozesse/StundentafelnGruppenprozesse.vue");

export class RouteStundentafelnGruppenprozesse extends RouteNode<any, RouteStundentafeln> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN], "schule.stundentafeln.gruppenprozesse", "gruppenprozesse", StundentafelnGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.DEV;
		super.text = "Gruppenprozesse";
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeStundentafelnGruppenprozesse = new RouteStundentafelnGruppenprozesse();
