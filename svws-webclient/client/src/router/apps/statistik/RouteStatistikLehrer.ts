import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteNode } from "~/router/RouteNode";
import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

import { type RouteStatistik } from "./RouteStatistik";

const StatistikLehrer = () => import("~/components/statistik/StatistikLehrer.vue");

export class RouteStatistikLehrer extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik.lehrer", "lehrer", StatistikLehrer);
		super.mode = ServerMode.STABLE;
		super.text = "Lehrer";
	}

	protected async leaveBefore(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		// Die Personal- und Unterrichtsdaten werden in der Statistik nur für die Reiter Personaldaten und Unterricht geladen. Sie werden
		// verworfen, bevor die Zielroute aktualisiert wird, damit diese sie bei Bedarf selbst lädt und sie nicht beim Wechsel der Auswahl
		// mitgeladen werden.
		const lehrerAuswahlState = useLehrerAuswahlState();
		await lehrerAuswahlState.unloadUnterrichtsdaten();
		await lehrerAuswahlState.unloadPersonaldaten();
	}

}

export const routeStatistikLehrer = new RouteStatistikLehrer();
