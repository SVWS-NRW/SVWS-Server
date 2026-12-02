import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteSchueler, routeSchueler } from "~/router/apps/schueler/RouteSchueler";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

const SchuelerSprachen = () => import("~/components/schueler/sprachen/SchuelerSprachen.vue");

export class RouteSchuelerSprachen extends RouteNode<any, RouteSchueler> {

	public constructor() {
		super(Schulform.values().filter(f => !f.equals(Schulform.G)), [BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN], "schueler.sprachen", "sprachen", SchuelerSprachen);
		super.mode = ServerMode.STABLE;
		super.text = "Sprachen";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		try {
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			if (this.parent === undefined) {
				throw new DeveloperNotificationException("Fehler: Die Route ist ungültig - Parent ist nicht definiert");
			}
			const schuelerAuswahlState = useSchuelerAuswahlState();
			const sprachen = schuelerAuswahlState.sprachen;
			// Bei einem Wechsel der Auswahl lädt der State die Sprachen bereits selbst nach
			if ((id !== undefined) && (isEntering || (sprachen.id !== id))) {
				try {
					await schuelerAuswahlState.loadSprachen();
				} catch {
					return routeSchueler.getRouteDefaultChild({ id });
				}
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	protected async leaveBefore(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		// Die Sprachen werden verworfen, bevor die Zielroute aktualisiert wird, damit sie beim Wechsel der Auswahl nicht mitgeladen werden
		await useSchuelerAuswahlState().unloadSprachen();
	}

}

export const routeSchuelerSprachen = new RouteSchuelerSprachen();
