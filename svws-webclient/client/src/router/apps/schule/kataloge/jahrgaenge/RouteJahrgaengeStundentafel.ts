import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteJahrgaenge, routeJahrgaenge } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaenge";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useJahrgaengeAuswahlState } from "~/states/jahrgaenge/JahrgaengeAuswahlState";

const JahrgaengeStundentafel = () => import("~/components/schule/kataloge/jahrgaenge/stundentafel/JahrgaengeStundentafel.vue");

export class RouteJahrgaengeStundentafel extends RouteNode<any, RouteJahrgaenge> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN],
			"schule.jahrgaenge.stundentafel", "stundentafel", JahrgaengeStundentafel);
		super.mode = ServerMode.DEV;
		super.text = "Stundentafel";
	}

	public async update(to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const state = useJahrgaengeAuswahlState();
		try {
			if (!state.stammdaten.hasDaten) {
				return routeJahrgaenge.getRoute();
			}
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			if (!state.stundentafel.hasDaten || (id !== state.stundentafel.idJahrgang)) {
				await state.loadStundentafel();
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(): Promise<void> {
		useJahrgaengeAuswahlState().unloadStundentafel();
	}

}

export const routeJahrgaengeStundentafel = new RouteJahrgaengeStundentafel();
