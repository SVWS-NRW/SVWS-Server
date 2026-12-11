import type { RouteLocationRaw, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKurse } from "~/router/apps/kurse/RouteKurse";
import { RouteNode } from "~/router/RouteNode";
import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";
import { KurseDatenBereich } from "~/states/kurse/KurseDatenBereich";

const KurseDatenGruppenprozesse = () => import("~/components/kurse/daten/KurseDatenGruppenprozesse.vue");

export class RouteKursDatenGruppenprozesse extends RouteNode<any, RouteKurse> {

	public constructor() {
		// Der Name darf nicht mit dem des Tabs "kurse.gruppenprozesse" beginnen, da die Tabs über den Anfang des Namens bestimmt werden
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "kurse.kursdaten.gruppenprozesse", "gruppenprozesse/kursdaten", KurseDatenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.DEV;
		super.text = "Kursdaten";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useKurseAuswahlState().gruppenprozesse.register(KurseDatenBereich.SCHLUESSEL, () => new KurseDatenBereich());
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKursDatenGruppenprozesse = new RouteKursDatenGruppenprozesse();
