import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteKlassen, routeKlassen } from "~/router/apps/klassen/RouteKlassen";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

const KlassenUnterrichte = () => import("~/components/klassen/unterrichte/KlassenUnterrichte.vue");

export class RouteKlassenUnterrichte extends RouteNode<any, RouteKlassen> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "klassen.unterrichte", "unterrichte", KlassenUnterrichte);
		super.mode = ServerMode.DEV;
		super.text = "Unterrichte";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams,
		isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		const klassenState = useKlassenAuswahlState();
		try {
			if (!klassenState.stammdaten.hasDaten) {
				return routeKlassen.getRoute();
			}
			const loads: Promise<void>[] = [];
			// Die Stundentafeln werden beim Betreten neu geladen, damit Änderungen im Katalog berücksichtigt werden
			if (isEntering) {
				loads.push(klassenState.stundentafeln.update());
			}
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			if (!klassenState.unterrichtsdaten.hasDaten || (id !== klassenState.unterrichtsdaten.id)) {
				loads.push(klassenState.loadUnterrichtsdaten());
			}
			await Promise.all(loads);
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(): Promise<void> {
		useKlassenAuswahlState().unloadUnterrichtsdaten();
	}

}

export const routeKlassenUnterrichte = new RouteKlassenUnterrichte();
