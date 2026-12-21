import type { RouteLocationNormalized, RouteLocationRaw } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { FaecherDruckenGruppenprozesseProps } from "~/components/schule/kataloge/faecher/drucken/FaecherDruckenGruppenprozesseProps";
import { RouteNode } from "~/router/RouteNode";
import { abschnittStateImpl } from "~/states/AbschnittStateImpl";

import { type RouteFaecher, routeFaecher } from "./RouteFaecher";

const FaecherDruckenGruppenprozesse = () => import("~/components/schule/kataloge/faecher/drucken/FaecherDruckenGruppenprozesse.vue");

export class RouteFaecherDruckenGruppenprozesse extends RouteNode<any, RouteFaecher> {

	public constructor() {
		super(Schulform.values(),
			[BenutzerKompetenz.BERICHTE_ALLE_FORMULARE_DRUCKEN, BenutzerKompetenz.BERICHTE_STANDARDFORMULARE_DRUCKEN],
			"schule.faecher.drucken.gruppenprozesse",
			"gruppenprozesse/drucken",
			FaecherDruckenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.propHandler = (route) => this.getProps(route);
		super.text = "Drucken";
	}

	public getRoute(): RouteLocationRaw {
		return { name: this.name, params: { idSchuljahresabschnitt: abschnittStateImpl.auswahl.id, id: "" } };
	}

	public getProps(_: RouteLocationNormalized): FaecherDruckenGruppenprozesseProps {
		return {
			manager: () => routeFaecher.data.manager,
		};
	}

}

export const routeFaecherDruckenGruppenprozesse = new RouteFaecherDruckenGruppenprozesse();
