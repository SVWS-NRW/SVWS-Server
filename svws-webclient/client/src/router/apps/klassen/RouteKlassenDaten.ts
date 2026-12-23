import type { RouteLocationNormalizedGeneric, RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { type RouteKlassen } from "~/router/apps/klassen/RouteKlassen";
import { RouteNode } from "~/router/RouteNode";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

const KlassenDaten = () => import("~/components/klassen/daten/KlassenDaten.vue");

export class RouteKlassenDaten extends RouteNode<any, RouteKlassen> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "klassen.daten", "daten", KlassenDaten);
		super.mode = ServerMode.STABLE;
		super.propHandler = (route) => <RouteLocationNormalizedGeneric>{};
		super.text = "Klasse";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams,
		isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		// Die Stundentafeln werden beim Betreten neu geladen, damit Änderungen im Katalog berücksichtigt werden
		if (isEntering) {
			await useKlassenAuswahlState().stundentafeln.update();
		}
	}

}

export const routeKlassenDaten = new RouteKlassenDaten();
