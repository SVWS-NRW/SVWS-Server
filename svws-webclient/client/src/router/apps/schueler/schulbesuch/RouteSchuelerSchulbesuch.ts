import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteSchueler, routeSchueler } from "~/router/apps/schueler/RouteSchueler";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

const SchuelerSchulbesuch = () => import("~/components/schueler/schulbesuch/SchuelerSchulbesuch.vue");

export class RouteSchuelerSchulbesuch extends RouteNode<any, RouteSchueler> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN], "schueler.schulbesuch", "schulbesuch", SchuelerSchulbesuch);
		super.mode = ServerMode.STABLE;
		super.text = "Schulbesuch";
	}

	public async update(to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const schuelerAuswahlState = useSchuelerAuswahlState();
		try {
			if (!schuelerAuswahlState.stammdaten.hasDaten) {
				return routeSchueler.getRoute();
			}
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			if ((!schuelerAuswahlState.schulbesuchsdaten.hasDaten) || (id !== schuelerAuswahlState.schulbesuchsdaten.datenOrException().id)) {
				await schuelerAuswahlState.loadSchulbesuchsdaten();
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(from: RouteNode<any, any>, from_params: RouteParams): Promise<void> {
		const schuelerAuswahlState = useSchuelerAuswahlState();
		await schuelerAuswahlState.unloadSchulbesuchsdaten();
	}

}

export const routeSchuelerSchulbesuch = new RouteSchuelerSchulbesuch();
