import type { RouteLocationRaw, RouteParams, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";
import { ConfigElement } from "@ui/utils/Config";

import { RouteSchuleMenuGroup } from "../../RouteSchuleMenuGroup";
import type { RouteApp } from "~/router/apps/RouteApp";
import { RouteDataStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteDataStundentafeln";
import { routeStundentafelnDaten } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnDaten";
import { routeStundentafelnGruppenprozesse } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnGruppenprozesse";
import { routeStundentafelnNeu } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnNeu";
import { routeError } from "~/router/error/RouteError";
import { updateAuswahlRoute } from "~/router/RouteHelper";
import { RouteNode } from "~/router/RouteNode";
import { RouteTabNode } from "~/router/RouteTabNode";
import { configStateImpl } from "~/states/ConfigStateImpl";
import { useStundentafelnAuswahlState } from "~/states/stundentafeln/StundentafelnAuswahlState";

const StundentafelnAuswahl = () => import("~/components/schule/kataloge/stundentafeln/StundentafelnAuswahl.vue");
const StundentafelnApp = () => import("~/components/schule/kataloge/stundentafeln/StundentafelnApp.vue");

export class RouteStundentafeln extends RouteTabNode<RouteDataStundentafeln, RouteApp> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN], "schule.stundentafeln", String.raw`schule/stundentafeln/:id(\d+)?`, StundentafelnApp, new RouteDataStundentafeln());
		super.setView("liste", StundentafelnAuswahl, (_route) => <any>{});
		super.mode = ServerMode.DEV;
		super.text = "Stundentafeln";
		super.menugroup = RouteSchuleMenuGroup.KATALOGE;
		super.children = [
			routeStundentafelnDaten,
			routeStundentafelnNeu,
			routeStundentafelnGruppenprozesse,
		];
		super.defaultChild = routeStundentafelnDaten;
		configStateImpl.nonPersistentConfig.addElements([
			new ConfigElement(`${this.name}.auswahl.id`, "user", ""),
		]);
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean, redirected: RouteNode<any, any> | undefined): Promise<void | Error | RouteLocationRaw> {
		try {
			const redirect = await updateAuswahlRoute({
				route: this,
				state: useStundentafelnAuswahlState(),
				to,
				ids: RouteNode.getIntParams(to_params, ["idSchuljahresabschnitt", "id"]),
				isEntering,
			});
			if (redirect !== undefined) {
				return redirect;
			}
			if (to.name === this.name) {
				if (!useStundentafelnAuswahlState().stammdaten.hasDaten) {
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
		const state = useStundentafelnAuswahlState();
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
		const state = useStundentafelnAuswahlState();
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

export const routeStundentafeln = new RouteStundentafeln();
