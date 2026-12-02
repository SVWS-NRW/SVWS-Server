import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteSchueler } from "~/router/apps/schueler/RouteSchueler";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

const SchuelerErziehungsberechtigte = () => import("~/components/schueler/erziehungsberechtigte/SchuelerErziehungsberechtigte.vue");

export class RouteSchuelerErziehungsberechtigte extends RouteNode<any, RouteSchueler> {

	public constructor() {
		super(
			Schulform.values(),
			[BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN, BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN],
			"schueler.erziehungsberechtigte",
			"erziehungsberechtigte",
			SchuelerErziehungsberechtigte
		);
		super.mode = ServerMode.STABLE;
		super.text = "Erziehungsberechtigte";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		try {
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			const schuelerAuswahlState = useSchuelerAuswahlState();
			const erziehungsberechtigte = schuelerAuswahlState.erziehungsberechtigte;
			// Bei einem Wechsel der Auswahl lädt der State die Erziehungsberechtigten bereits selbst nach
			if ((id !== undefined) && (isEntering || (erziehungsberechtigte.id !== id))) {
				await schuelerAuswahlState.loadErziehungsberechtigte();
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	protected async leaveBefore(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		// Die Erziehungsberechtigten werden verworfen, bevor die Zielroute aktualisiert wird, damit sie beim Wechsel der Auswahl nicht mitgeladen werden
		await useSchuelerAuswahlState().unloadErziehungsberechtigte();
	}

}

export const routeSchuelerErziehungsberechtigte = new RouteSchuelerErziehungsberechtigte();

