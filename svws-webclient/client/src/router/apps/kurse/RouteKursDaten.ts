import type { RouteLocationNormalized } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { KurseDatenProps } from "~/components/kurse/daten/KurseDatenProps";
import { type RouteKurse } from "~/router/apps/kurse/RouteKurse";
import { RouteNode } from "~/router/RouteNode";

const KurseDaten = () => import("~/components/kurse/daten/KurseDaten.vue");

export class RouteKursDaten extends RouteNode<any, RouteKurse> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN], "kurse.daten", "daten", KurseDaten);
		super.mode = ServerMode.STABLE;
		super.propHandler = (route) => this.getProps(route);
		super.text = "Kurs";
	}

	public getProps(to: RouteLocationNormalized): KurseDatenProps {
		return {
			zeigeAlles: true,
		};
	}

}

export const routeKursDaten = new RouteKursDaten();

