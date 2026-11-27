import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteNode } from "~/router/RouteNode";

import { type RouteStatistik } from "./RouteStatistik";

const StatistikLehrer = () => import("~/components/statistik/StatistikLehrer.vue");

export class RouteStatistikLehrer extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik.lehrer", "lehrer", StatistikLehrer);
		super.mode = ServerMode.DEV;
		super.text = "Lehrer";
	}
}

export const routeStatistikLehrer = new RouteStatistikLehrer();
