import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteKurse, routeKurse } from "~/router/apps/kurse/RouteKurse";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";

const KursSchuelerzuordnung = () => import("~/components/kurse/schuelerzuordnung/KursSchuelerzuordnung.vue");

export class RouteKursSchuelerzuordnung extends RouteNode<any, RouteKurse> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "kurse.schuelerzuordnung", "schuelerzuordnung", KursSchuelerzuordnung);
		super.mode = ServerMode.STABLE;
		super.text = "Schülerzuordnung";
	}

	public async update(to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const kurseAuswahlState = useKurseAuswahlState();
		try {
			if (!kurseAuswahlState.stammdaten.hasDaten) {
				return routeKurse.getRoute();
			}
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			if ((!kurseAuswahlState.schuelerzuordnung.hasDaten) || (id !== kurseAuswahlState.schuelerzuordnung.id)) {
				await kurseAuswahlState.loadSchuelerzuordnung();
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(from: RouteNode<any, any>, from_params: RouteParams): Promise<void> {
		useKurseAuswahlState().unloadSchuelerzuordnung();
	}

}

export const routeKursSchuelerzuordnung = new RouteKursSchuelerzuordnung();
