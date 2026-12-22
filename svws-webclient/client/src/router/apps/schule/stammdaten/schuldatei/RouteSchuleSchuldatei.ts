import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteSchuleStammdaten } from "~/router/apps/schule/stammdaten/RouteSchuleStammdaten";
import { RouteNode } from "~/router/RouteNode";
import { useSchuldateiState } from "~/states/SchuldateiState";

const SchuleSchuldatei = () => import("~/components/schule/stammdaten/schuldatei/SchuleSchuldatei.vue");

export class RouteSchuleSchuldatei extends RouteNode<any, RouteSchuleStammdaten> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.SCHULBEZOGENE_DATEN_ANSEHEN], "schule.stammdaten.schuldatei", "schuldatei", SchuleSchuldatei);
		super.mode = ServerMode.STABLE;
		super.text = "Schuldatei";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean): Promise<void | Error | RouteLocationRaw> {
		if (isEntering) {
			await useSchuldateiState().loadSchuldateiManager();
		}
	}

	public async leave(): Promise<void> {
		useSchuldateiState().unloadSchuldateiManager();
	}
}

export const routeSchuleSchuldatei = new RouteSchuleSchuldatei();
