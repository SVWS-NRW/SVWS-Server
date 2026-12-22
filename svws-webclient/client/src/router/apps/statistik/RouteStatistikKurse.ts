import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteNode } from "~/router/RouteNode";

import { type RouteStatistik } from "./RouteStatistik";

const StatistikKurse = () => import("~/components/statistik/StatistikKurse.vue");

export class RouteStatistikKurse extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik.kurse", "kurse", StatistikKurse);
		super.mode = ServerMode.STABLE;
		super.text = "Kurse";
	}

}

export const routeStatistikKurse = new RouteStatistikKurse();
