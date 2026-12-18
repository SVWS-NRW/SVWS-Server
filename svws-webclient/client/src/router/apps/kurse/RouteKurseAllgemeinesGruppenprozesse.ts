import type { RouteLocationRaw, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import { RouteNode } from "~/router/RouteNode";
import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";
import { KurseDatenBereich } from "~/states/kurse/KurseDatenBereich";

import type { RouteKurse } from "./RouteKurse";

const KurseGruppenprozesse = () => import("~/components/kurse/gruppenprozesse/KurseGruppenprozesse.vue");

export class RouteKurseAllgemeinesGruppenprozesse extends RouteNode<any, RouteKurse> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "kurse.gruppenprozesse.allgemeines", "gruppenprozesse", KurseGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Allgemeines";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useKurseAuswahlState().gruppenprozesse.register(KurseDatenBereich.SCHLUESSEL, () => new KurseDatenBereich());
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKurseAllgemeinesGruppenprozesse = new RouteKurseAllgemeinesGruppenprozesse();

