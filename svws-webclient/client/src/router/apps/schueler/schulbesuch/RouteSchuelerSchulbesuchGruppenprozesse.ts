import type { RouteLocationRaw } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteSchueler } from "~/router/apps/schueler/RouteSchueler";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";
import { SchuelerSchulbesuchBereich } from "~/states/schueler/SchuelerSchulbesuchBereich";

const SchuelerSchulbesuchGruppenprozesse = () => import("~/components/schueler/schulbesuch/SchuelerSchulbesuchGruppenprozesse.vue");

export class RouteSchuelerSchulbesuchGruppenprozesse extends RouteNode<any, RouteSchueler> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN], "schueler.gruppenprozesse.schulbesuch", "gruppenprozesse/schulbesuch", SchuelerSchulbesuchGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Schulbesuch";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		await useSchuelerAuswahlState().gruppenprozesse.register(SchuelerSchulbesuchBereich.SCHLUESSEL, () => new SchuelerSchulbesuchBereich());
	}

}

export const routeSchuelerSchulbesuchGruppenprozesse = new RouteSchuelerSchulbesuchGruppenprozesse();
