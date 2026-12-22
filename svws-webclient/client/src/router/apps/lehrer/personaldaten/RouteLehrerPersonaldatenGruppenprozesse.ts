import type { RouteLocationRaw } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteLehrer } from "~/router/apps/lehrer/RouteLehrer";
import { RouteNode } from "~/router/RouteNode";
import { faecherStateImpl } from "~/states/kataloge/FaecherStateImpl";
import { herkunftschulenStateImpl } from "~/states/kataloge/HerkunftschulenStateImpl";
import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
import { LehrerPersonaldatenBereich } from "~/states/lehrer/LehrerPersonaldatenBereich";
import { LehrerStammdatenBereich } from "~/states/lehrer/LehrerStammdatenBereich";
import { LehrerUnterrichtsfaecherBereich } from "~/states/lehrer/LehrerUnterrichtsfaecherBereich";

const LehrerPersonaldatenGruppenprozesse = () => import("~/components/lehrer/personaldaten/LehrerPersonaldatenGruppenprozesse.vue");

export class RouteLehrerPersonaldatenGruppenprozesse extends RouteNode<any, RouteLehrer> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN], "lehrer.gruppenprozesse.personaldaten", "gruppenprozesse/personaldaten", LehrerPersonaldatenGruppenprozesse);
		super.types = new Set([ViewType.GRUPPENPROZESSE]);
		super.mode = ServerMode.STABLE;
		super.text = "Personaldaten";
	}

	protected async update(): Promise<void | Error | RouteLocationRaw> {
		const lehrerAuswahlState = useLehrerAuswahlState();
		await Promise.all([herkunftschulenStateImpl.init(), faecherStateImpl.init()]);
		// Die Validierung der Personaldaten benötigt die Stammdaten, daher wird deren Bereich zuerst angemeldet
		const stammdaten = await lehrerAuswahlState.gruppenprozesse.register(LehrerStammdatenBereich.SCHLUESSEL, () => new LehrerStammdatenBereich());
		await lehrerAuswahlState.gruppenprozesse.register(LehrerPersonaldatenBereich.SCHLUESSEL,
			() => new LehrerPersonaldatenBereich(stammdaten, () => lehrerAuswahlState.personaldaten.mapSchulen));
		await lehrerAuswahlState.gruppenprozesse.register(LehrerUnterrichtsfaecherBereich.SCHLUESSEL, () => new LehrerUnterrichtsfaecherBereich());
	}

}

export const routeLehrerPersonaldatenGruppenprozesse = new RouteLehrerPersonaldatenGruppenprozesse();
