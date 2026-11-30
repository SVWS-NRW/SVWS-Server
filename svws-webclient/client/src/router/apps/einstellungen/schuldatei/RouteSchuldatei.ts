import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteEinstellungenMenuGroup } from "~/router/apps/einstellungen/RouteEinstellungenMenuGroup";
import type { RouteApp } from "~/router/apps/RouteApp";
import { RouteNode } from "~/router/RouteNode";
import { schuldateiStateImpl } from "~/states/SchuldateiStateImpl";

export const SchuldateiVerwaltung = () => import("~/components/einstellungen/schuldatei/SchuldateiVerwaltung.vue");

export class RouteSchuldatei extends RouteNode<any, RouteApp> {

	public constructor() {
		super(Schulform.values(),
			[BenutzerKompetenz.ADMIN],
			"einstellungen.schuldatei",
			"einstellungen/schuldatei",
			SchuldateiVerwaltung);
		super.mode = ServerMode.STABLE;
		super.text = "Schuldatei";
		super.children = [];
		super.menugroup = RouteEinstellungenMenuGroup.ALLGEMEIN;
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		// Der Datenstand wird bei jedem Betreten neu geladen, da er sich z.B. durch einen Abruf anderer Administratoren geändert haben kann
		if (isEntering) {
			await schuldateiStateImpl.updateInfo();
		}
	}

}

export const routeSchuldatei = new RouteSchuldatei();
