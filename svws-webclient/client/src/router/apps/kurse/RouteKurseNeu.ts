import type { RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import { RouteNode } from "~/router/RouteNode";

import { type RouteKurse } from "./RouteKurse";

const KurseNeu = () => import("~/components/kurse/KurseNeu.vue");

export class RouteKurseNeu extends RouteNode<any, RouteKurse> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN], "kurse.neu", "neu", KurseNeu);
		super.types = new Set([ViewType.HINZUFUEGEN]);
		super.mode = ServerMode.STABLE;
		super.text = "Kurs Neu";
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}
}

export const routeKurseNeu = new RouteKurseNeu();
