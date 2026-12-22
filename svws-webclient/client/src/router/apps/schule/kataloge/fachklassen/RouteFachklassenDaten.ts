import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { FachklassenDatenProps } from "~/components/schule/kataloge/fachklassen/daten/FachklassenDatenProps";
import type { RouteFachklassen } from "~/router/apps/schule/kataloge/fachklassen/RouteFachklassen";
import { routeFachklassen } from "~/router/apps/schule/kataloge/fachklassen/RouteFachklassen";
import { RouteNode } from "~/router/RouteNode";

const FachklassenDaten = () => import("~/components/schule/kataloge/fachklassen/daten/FachklassenDaten.vue");

class RouteFachklassenDaten extends RouteNode<any, RouteFachklassen> {
	public constructor() {
		super([Schulform.BK, Schulform.SB, Schulform.HI],
			[BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN],
			"schule.fachklassen.daten",
			"daten",
			FachklassenDaten);
		super.mode = ServerMode.STABLE;
		super.propHandler = () => this.getProps();
		super.text = "Fachklassen";
	}

	public getProps(): FachklassenDatenProps {
		return {
			patch: routeFachklassen.data.patch,
			manager: () => routeFachklassen.data.manager,
		};
	}
}

export const routeFachklassenDaten = new RouteFachklassenDaten();
