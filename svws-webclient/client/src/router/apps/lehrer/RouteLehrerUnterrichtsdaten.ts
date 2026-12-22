import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { useBenutzerState } from "@ui/states/BenutzerState";

import { type RouteLehrer, routeLehrer } from "~/router/apps/lehrer/RouteLehrer";
import { routeError } from "~/router/error/RouteError";
import { RouteNode } from "~/router/RouteNode";
import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

const LehrerUnterrichtsdaten = () => import("~/components/lehrer/unterrichtsdaten/LehrerUnterrichtsdaten.vue");

export class RouteLehrerUnterrichtsdaten extends RouteNode<any, RouteLehrer> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN],
			"lehrer.unterrichtsdaten", "unterrichtsdaten", LehrerUnterrichtsdaten);
		super.mode = ServerMode.STABLE;
		super.text = "Unterricht";
		// Die Kompetenzen am Knoten werden mit "oder" geprüft, die Unterrichtsdaten erfordern jedoch beide
		this.isHidden = (params?: RouteParams) => this.checkHidden(params);
	}

	protected checkHidden(params?: RouteParams): RouteLocationRaw | false {
		try {
			const benutzerState = useBenutzerState();
			if (benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN)
				&& benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN)) {
				return false;
			}
			const { id } = (params === undefined) ? { id: undefined } : RouteNode.getIntParams(params, ["id"]);
			return routeLehrer.getRouteDefaultChild({ id });
		} catch (e) {
			return routeError.getSimpleErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async update(to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const lehrerAuswahlState = useLehrerAuswahlState();
		try {
			if (!lehrerAuswahlState.stammdaten.hasDaten) {
				return routeLehrer.getRoute();
			}
			const { id } = RouteNode.getIntParams(to_params, ["id"]);
			// Die Personaldaten werden für die Bilanz und die Anrechnungen benötigt
			const loads: Promise<void>[] = [];
			if ((!lehrerAuswahlState.personaldaten.hasDaten) || (id !== lehrerAuswahlState.personaldaten.datenOrException().id)) {
				loads.push(lehrerAuswahlState.loadPersonaldaten());
			}
			if ((!lehrerAuswahlState.unterrichtsdaten.hasDaten) || (id !== lehrerAuswahlState.unterrichtsdaten.id)) {
				loads.push(lehrerAuswahlState.loadUnterrichtsdaten());
			}
			await Promise.all(loads);
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>): Promise<void> {
		const lehrerAuswahlState = useLehrerAuswahlState();
		await lehrerAuswahlState.unloadUnterrichtsdaten();
		if (to.name !== "lehrer.personaldaten") {
			await lehrerAuswahlState.unloadPersonaldaten();
		}
	}

}

export const routeLehrerUnterrichtsdaten = new RouteLehrerUnterrichtsdaten();
