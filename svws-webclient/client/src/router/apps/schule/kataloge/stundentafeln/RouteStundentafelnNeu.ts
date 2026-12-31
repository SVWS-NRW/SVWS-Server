import type { RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln";
import { RouteNode } from "~/router/RouteNode";

const StundentafelnNeu = () => import("~/components/schule/kataloge/stundentafeln/StundentafelnNeu.vue");

export class RouteStundentafelnNeu extends RouteNode<any, RouteStundentafeln> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN], "schule.stundentafeln.neu", "neu", StundentafelnNeu);
		super.types = new Set([ViewType.HINZUFUEGEN]);
		super.mode = ServerMode.DEV;
		super.text = "Stundentafel Neu";
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeStundentafelnNeu = new RouteStundentafelnNeu();
