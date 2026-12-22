import type { RouteLocationRaw } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { useStatistikState } from "@ui/states/statistik/StatistikState";

import { getAbiturienten } from "~/components/statistik/StatistikAbiturUtils";
import { RouteNode } from "~/router/RouteNode";

import type { RouteStatistik } from "./RouteStatistik";
import { routeStatistikUebersicht } from "./RouteStatistikUebersicht";

const StatistikAbitur = () => import("~/components/statistik/StatistikAbitur.vue");

export class RouteStatistikAbitur extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super([Schulform.GY, Schulform.GE, Schulform.SG, Schulform.WB, Schulform.BK, Schulform.SB, Schulform.FW, Schulform.WF, Schulform.HI],
			[BenutzerKompetenz.ADMIN], "statistik.abitur", "abitur", StatistikAbitur);
		super.mode = ServerMode.STABLE;
		super.text = "Abitur";
		this.isHidden = () => this.checkHidden();
	}

	/**
	 * Der Reiter wird nur angezeigt, wenn in den Statistikdaten für mindestens einen Schüler Abiturfächer vorliegen.
	 *
	 * @returns false, wenn der Reiter angezeigt wird, und ansonsten die Route, zu der umgeleitet wird
	 */
	protected checkHidden(): RouteLocationRaw | false {
		const statistikState = useStatistikState();
		return (getAbiturienten(statistikState.statistikGesamt).length === 0) ? routeStatistikUebersicht.getRoute() : false;
	}

}

export const routeStatistikAbitur = new RouteStatistikAbitur();
