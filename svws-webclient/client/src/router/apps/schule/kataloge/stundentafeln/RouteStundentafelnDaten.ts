import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln";
import { RouteNode } from "~/router/RouteNode";

const StundentafelnDaten = () => import("~/components/schule/kataloge/stundentafeln/daten/StundentafelnDaten.vue");

export class RouteStundentafelnDaten extends RouteNode<any, RouteStundentafeln> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN], "schule.stundentafeln.daten", "daten", StundentafelnDaten);
		super.mode = ServerMode.DEV;
		super.text = "Stundentafel";
	}

}

export const routeStundentafelnDaten = new RouteStundentafelnDaten();
