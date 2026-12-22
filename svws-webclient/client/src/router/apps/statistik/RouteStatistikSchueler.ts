import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { useStatistikState } from "@ui/states/statistik/StatistikState";

import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

import { type RouteStatistik } from "./RouteStatistik";

const StatistikSchueler = () => import("~/components/statistik/StatistikSchueler.vue");

export class RouteStatistikSchueler extends RouteNode<any, RouteStatistik> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik.schueler", "schueler", StatistikSchueler);
		super.mode = ServerMode.STABLE;
		super.text = "Schüler";
	}

	protected async leaveBefore(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		// Die Schulbesuchsdaten, die Betriebe und die Lernabschnitte werden in der Statistik nur für ihren Reiter geladen. Sie werden
		// verworfen, bevor die Zielroute aktualisiert wird, damit diese sie bei Bedarf selbst lädt und sie nicht beim Wechsel der
		// Auswahl mitgeladen werden.
		await useSchuelerAuswahlState().unloadSchulbesuchsdaten();
		await useSchuelerAuswahlState().unloadBetriebe();
		await useStatistikState().unloadSchuelerLernabschnitte();
	}

}

export const routeStatistikSchueler = new RouteStatistikSchueler();
