import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteNode } from "~/router/RouteNode";

import { type RouteStatistik } from "./RouteStatistik";

const StatistikKlassen = () => import("~/components/statistik/StatistikKlassen.vue");

export class RouteStatistikKlassen extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik.klassen", "klassen", StatistikKlassen);
		super.mode = ServerMode.STABLE;
		super.text = "Klassen";
	}

}

export const routeStatistikKlassen = new RouteStatistikKlassen();
