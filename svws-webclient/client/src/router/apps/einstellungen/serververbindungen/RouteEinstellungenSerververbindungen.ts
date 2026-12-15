import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import { RouteEinstellungenMenuGroup } from "~/router/apps/einstellungen/RouteEinstellungenMenuGroup";
import type { RouteApp } from "~/router/apps/RouteApp";
import { RouteNode } from "~/router/RouteNode";
import { serververbindungenStateImpl } from "~/states/serververbindungen/SerververbindungenStateImpl";

export const SerververbindungenApp = () => import("~/components/einstellungen/serververbindungen/SerververbindungenApp.vue");

export class RouteEinstellungenSerververbindungen extends RouteNode<any, RouteApp> {

	public constructor() {
		super(Schulform.values(),
			[BenutzerKompetenz.ADMIN, BenutzerKompetenz.IT_NRW_ADMINISTRIEREN, BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE],
			"einstellungen.serververbindungen",
			"einstellungen/serververbindungen",
			SerververbindungenApp);
		super.propHandler = (route) => this.getNoProps(route);
		super.mode = ServerMode.DEV;
		super.text = "Serververbindungen";
		super.children = [];
		super.menugroup = RouteEinstellungenMenuGroup.ALLGEMEIN;
	}

	protected async update(): Promise<void> {
		await serververbindungenStateImpl.loadCredentials();
	}

}

export const routeEinstellungenSerververbindungen = new RouteEinstellungenSerververbindungen();
