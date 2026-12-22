import type { RouteLocationRaw, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKlassen } from "~/router/apps/klassen/RouteKlassen";
import { RouteNode } from "~/router/RouteNode";
import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
import { KlassenDatenBereich } from "~/states/klassen/KlassenDatenBereich";

const KlassenDatenGruppenprozesse = () => import("~/components/klassen/daten/KlassenDatenGruppenprozesse.vue");

export class RouteKlassenDatenGruppenprozesse extends RouteNode<any, RouteKlassen> {

	public constructor() {
		// Der Name darf nicht mit dem des Tabs "klassen.gruppenprozesse" beginnen, da die Tabs über den Anfang des Namens bestimmt werden
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "klassen.klassendaten.gruppenprozesse", "gruppenprozesse/klassendaten",
			KlassenDatenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Klassendaten";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useKlassenAuswahlState().gruppenprozesse.register(KlassenDatenBereich.SCHLUESSEL, () => new KlassenDatenBereich());
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKlassenDatenGruppenprozesse = new RouteKlassenDatenGruppenprozesse();
