import type { RouteLocationRaw, RouteParamsRawGeneric } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteKurse } from "~/router/apps/kurse/RouteKurse";
import { RouteNode } from "~/router/RouteNode";
import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";
import { KurseSchuelerZuordnungBereich } from "~/states/kurse/KurseSchuelerZuordnungBereich";

const KurseSchuelerzuordnungGruppenprozesse = () => import("~/components/kurse/schuelerzuordnung/KurseSchuelerzuordnungGruppenprozesse.vue");

export class RouteKursSchuelerzuordnungGruppenprozesse extends RouteNode<any, RouteKurse> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "kurse.gruppenprozesse.schuelerzuordnung", "gruppenprozesse/schuelerzuordnung",
			KurseSchuelerzuordnungGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Schülerzuordnung";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useKurseAuswahlState().gruppenprozesse.register(KurseSchuelerZuordnungBereich.SCHLUESSEL, () => new KurseSchuelerZuordnungBereich());
	}

	public addRouteParamsFromState(): RouteParamsRawGeneric {
		return { id: "" };
	}

}

export const routeKursSchuelerzuordnungGruppenprozesse = new RouteKursSchuelerzuordnungGruppenprozesse();
