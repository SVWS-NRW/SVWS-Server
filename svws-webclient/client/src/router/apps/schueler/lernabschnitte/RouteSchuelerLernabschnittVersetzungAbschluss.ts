import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";
import { useSchuleState } from "@ui/states/SchuleState";
import { useServerState } from "@ui/states/ServerState";

import type { RouteSchuelerLernabschnitte } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnitte";
import { RouteNode } from "~/router/RouteNode";
import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

const SchuelerLernabschnittAllgemein = () => import("~/components/schueler/lernabschnitte/versetzung/SchuelerLernabschnittVersetzungAbschluss.vue");

export class RouteSchuelerLernabschnittVersetzungAbschluss extends RouteNode<any, RouteSchuelerLernabschnitte> {

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN], "schueler.lernabschnitt.versetzung", "versetzung", SchuelerLernabschnittAllgemein);
		super.mode = ServerMode.DEV;
		super.text = "Versetzung/Abschluss";
		super.children = [
		];
	}

	/**
	 * Bei anderen Schulformen als der Realschule steht die Ansicht unabhängig von dem Modus der Route nur im Entwicklungsmodus zur Verfügung.
	 *
	 * @returns true, falls die Schulform erlaubt ist und ansonsten false
	 */
	public hatSchulform(): boolean {
		return super.hatSchulform() && ((useSchuleState().schulform === Schulform.R) || useServerState().hasDev);
	}

	protected async update(to: RouteNode<any, any>, to_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
		if (lernabschnitte.hatAuswahl) {
			await lernabschnitte.abschluss.load();
		}
	}

}

export const routeSchuelerLernabschnittVersetzungAbschluss = new RouteSchuelerLernabschnittVersetzungAbschluss();
