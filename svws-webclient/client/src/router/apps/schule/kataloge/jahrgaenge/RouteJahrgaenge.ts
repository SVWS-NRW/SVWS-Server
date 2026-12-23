import type { RouteLocationRaw, RouteParams, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";
import { ConfigElement } from "@ui/utils/Config";

import { RouteSchuleMenuGroup } from "../../RouteSchuleMenuGroup";
import type { RouteApp } from "~/router/apps/RouteApp";
import { RouteDataJahrgaenge } from "~/router/apps/schule/kataloge/jahrgaenge/RouteDataJahrgaenge";
import { routeJahrgaengeDaten } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeDaten";
import { routeJahrgaengeGruppenprozesse } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeGruppenprozesse";
import { routeJahrgaengeNeu } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeNeu";
import { routeJahrgaengeStundentafel } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeStundentafel";
import { routeError } from "~/router/error/RouteError";
import { updateAuswahlRoute } from "~/router/RouteHelper";
import { RouteNode } from "~/router/RouteNode";
import { RouteTabNode } from "~/router/RouteTabNode";
import { configStateImpl } from "~/states/ConfigStateImpl";
import { useJahrgaengeAuswahlState } from "~/states/jahrgaenge/JahrgaengeAuswahlState";

const JahrgaengeAuswahl = () => import("~/components/schule/kataloge/jahrgaenge/JahrgaengeAuswahl.vue");
const JahrgaengeApp = () => import("~/components/schule/kataloge/jahrgaenge/JahrgaengeApp.vue");

export class RouteJahrgaenge extends RouteTabNode<RouteDataJahrgaenge, RouteApp> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN], "schule.jahrgaenge", String.raw`schule/jahrgaenge/:id(\d+)?`, JahrgaengeApp, new RouteDataJahrgaenge());
		super.setView("liste", JahrgaengeAuswahl, (_route) => <any>{});
		super.mode = ServerMode.STABLE;
		super.text = "Jahrgänge";
		super.menugroup = RouteSchuleMenuGroup.KATALOGE;
		super.children = [
			routeJahrgaengeDaten,
			routeJahrgaengeStundentafel,
			routeJahrgaengeNeu,
			routeJahrgaengeGruppenprozesse,
		];
		super.defaultChild = routeJahrgaengeDaten;
		configStateImpl.nonPersistentConfig.addElements([
			new ConfigElement(`${this.name}.auswahl.id`, "user", ""),
		]);
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean, redirected: RouteNode<any, any> | undefined): Promise<void | Error | RouteLocationRaw> {
		try {
			const redirect = await updateAuswahlRoute({
				route: this,
				state: useJahrgaengeAuswahlState(),
				to,
				ids: RouteNode.getIntParams(to_params, ["idSchuljahresabschnitt", "id"]),
				isEntering,
			});
			if (redirect !== undefined) {
				return redirect;
			}
			if (to.name === this.name) {
				if (!useJahrgaengeAuswahlState().stammdaten.hasDaten) {
					return;
				}
				return this.getRouteSelectedChild();
			}
			if (!to.name.startsWith(this.data.view.name)) {
				for (const child of this.children) {
					if (to.name.startsWith(child.name)) {
						this.data.setView(child, this.children);
					}
				}
			}
		} catch (e) {
			return await routeError.getErrorRoute(e as DeveloperNotificationException);
		}
	}

	public async leave(from: RouteNode<any, any>, from_params: RouteParams, to: RouteNode<any, any>, to_params: RouteParams): Promise<void> {
		// Wenn eine Route mit ViewType != Default verlassen wird, soll bei der Rückkehr zu dieser Route die Default View angezeigt werden
		const state = useJahrgaengeAuswahlState();
		if (state.navigator.activeViewType !== ViewType.DEFAULT) {
			this._selectedChild.value = undefined;
		}
		state.reset();
		this.data.reset();
		const { id } = RouteNode.getStringParams(from_params, ['id']);
		await configStateImpl.nonPersistentConfig.setValue(`${this.name}.auswahl.id`, id ?? "");
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		const params = <RouteParamsRawGeneric>{};
		const state = useJahrgaengeAuswahlState();
		if (!state.isAvailable) {
			return params;
		}
		const id = state.idSelected;
		if (id !== null) {
			params.id = id;
		}
		return params;
	}

}

export const routeJahrgaenge = new RouteJahrgaenge();
