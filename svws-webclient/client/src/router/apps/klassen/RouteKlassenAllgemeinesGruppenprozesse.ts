import type { RouteLocationRaw, RouteParams, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKlassen } from "~/router/apps/klassen/RouteKlassen";
import { RouteNode } from "~/router/RouteNode";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
import { KlassenDatenBereich } from "~/states/klassen/KlassenDatenBereich";

const KlassenGruppenprozesse = () => import("~/components/klassen/gruppenprozesse/KlassenGruppenprozesse.vue");

export class RouteKlassenAllgemeinesGruppenprozesse extends RouteNode<any, RouteKlassen> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "klassen.gruppenprozesse", "gruppenprozesse",
			KlassenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Allgemeines";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const klassenState = useKlassenAuswahlState();
		await klassenState.gruppenprozesse.register(KlassenDatenBereich.SCHLUESSEL, () => new KlassenDatenBereich());
		// Die Stundentafeln werden neu geladen, damit Änderungen im Katalog berücksichtigt werden. Dies erfolgt unabhängig von isEntering,
		// da der Wechsel in die Gruppenprozesse umgeleitet wird und die Route danach nicht mehr als neu betreten gilt.
		await klassenState.stundentafeln.update();
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKlassenAllgemeinesGruppenprozesse = new RouteKlassenAllgemeinesGruppenprozesse();

