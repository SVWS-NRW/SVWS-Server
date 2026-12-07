import type { RouteLocationNormalized, RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { AppMenuGroup } from "@ui/ui/nav/AppMenuGroup";
import type { TabData } from "@ui/ui/nav/TabManager";

import type { RouteApp } from "../RouteApp";
import type { StatistikAppProps } from "~/components/statistik/StatistikAppProps";
import type { RouteStateInterface } from "~/router/RouteData";
import { RouteData } from "~/router/RouteData";
import { RouteManager } from "~/router/RouteManager";
import { RouteNode } from "~/router/RouteNode";
import { beschaeftigungsartenStateImpl } from "~/states/kataloge/BeschaeftigungsartenStateImpl";
import { betriebeStateImpl } from "~/states/kataloge/BetriebeStateImpl";
import { entlassgruendeStateImpl } from "~/states/kataloge/EntlassgruendeStateImpl";
import { erzieherartenStateImpl } from "~/states/kataloge/ErzieherartenStateImpl";
import { fahrschuelerartenStateImpl } from "~/states/kataloge/FahrschuelerartenStateImpl";
import { foerderschwerpunkteStateImpl } from "~/states/kataloge/FoerderschwerpunkteStateImpl";
import { haltestellenStateImpl } from "~/states/kataloge/HaltestellenStateImpl";
import { herkunftschulenStateImpl } from "~/states/kataloge/HerkunftschulenStateImpl";
import { jahrgaengeStateImpl } from "~/states/kataloge/JahrgaengeStateImpl";
import { kindergaertenStateImpl } from "~/states/kataloge/KindergaertenStateImpl";
import { lernplattformenStateImpl } from "~/states/kataloge/LernplattformenStateImpl";
import { merkmaleStateImpl } from "~/states/kataloge/MerkmaleStateImpl";
import { orteStateImpl } from "~/states/kataloge/OrteStateImpl";
import { religionenStateImpl } from "~/states/kataloge/ReligionenStateImpl";
import { schulinterneFunktionenStateImpl } from "~/states/kataloge/SchulinterneFunktionenStateImpl";
import { telefonartenStateImpl } from "~/states/kataloge/TelefonartenStateImpl";
import { vermerkartenStateImpl } from "~/states/kataloge/VermerkartenStateImpl";
import { statistikStateImpl } from "~/states/statistik/StatistikStateImpl";

import { routeStatistikAbitur } from "./RouteStatistikAbitur";
import { routeStatistikKlassen } from "./RouteStatistikKlassen";
import { routeStatistikKurse } from "./RouteStatistikKurse";
import { routeStatistikLehrer } from "./RouteStatistikLehrer";
import { routeStatistikSchueler } from "./RouteStatistikSchueler";
import { routeStatistikUebersicht } from "./RouteStatistikUebersicht";
import { routeStatistikZusatzerhebungen } from "./RouteStatistikZusatzerhebungen";

const StatistikApp = () => import("~/components/statistik/StatistikApp.vue");

export class RouteDataStatistik extends RouteData<RouteStateInterface> {

	public constructor() {
		super(() => ({ view: routeStatistikUebersicht }));
	}

}

export class RouteStatistik extends RouteNode<any, RouteApp> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.ADMIN], "statistik", "statistik", StatistikApp, new RouteDataStatistik());
		super.mode = ServerMode.DEV;
		super.propHandler = (route) => this.getProps(route);
		super.text = "Statistik";
		super.menugroup = AppMenuGroup.MAIN;
		super.children = [
			routeStatistikUebersicht,
			routeStatistikSchueler,
			routeStatistikLehrer,
			routeStatistikKurse,
			routeStatistikKlassen,
			routeStatistikAbitur,
			routeStatistikZusatzerhebungen,
		];
		super.defaultChild = routeStatistikUebersicht;
		super.icon = "i-ri-bar-chart-2-line";
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams, isEntering: boolean, redirected: RouteNode<any, any> | undefined): Promise<void | Error | RouteLocationRaw> {
		if (isEntering) {
			await Promise.all([
				beschaeftigungsartenStateImpl.init(),
				betriebeStateImpl.init(),
				entlassgruendeStateImpl.init(),
				erzieherartenStateImpl.init(),
				fahrschuelerartenStateImpl.init(),
				foerderschwerpunkteStateImpl.init(),
				haltestellenStateImpl.init(),
				jahrgaengeStateImpl.init(),
				kindergaertenStateImpl.init(),
				schulinterneFunktionenStateImpl.init(),
				lernplattformenStateImpl.init(),
				merkmaleStateImpl.init(),
				orteStateImpl.init(),
				religionenStateImpl.init(),
				herkunftschulenStateImpl.init(),
				statistikStateImpl.init(),
				telefonartenStateImpl.init(),
				vermerkartenStateImpl.init(),
			]);
		}
		if (to === this) {
			return this.getRouteSelectedChild();
		}
		if (!to.name.startsWith(this.data.view.name)) {
			for (const child of this.children) {
				if (to.name.startsWith(child.name)) {
					this.data.setView(child, this.children);
				}
			}
		}
	}

	public getProps(to: RouteLocationNormalized): StatistikAppProps {
		return {
			tabManager: () => this.createTabManagerByChildren(this.data.view.name, this.setTab),
		};
	}

	private readonly setTab = async (value: TabData) => {
		if (value.name === this.data.view.name) {
			return;
		}
		const node = RouteNode.getNodeByName(value.name);
		if (node === undefined) {
			throw new DeveloperNotificationException("Unbekannte Route");
		}
		await RouteManager.doRoute(this.getRouteView(node));
		this.data.setView(node, this.children);
	};
}

export const routeStatistik = new RouteStatistik();
