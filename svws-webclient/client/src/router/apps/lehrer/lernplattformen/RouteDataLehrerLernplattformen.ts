import type { LehrerLernplattform } from "@core/core/data/lehrer/LehrerLernplattform";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { api } from "~/router/Api";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";


interface RouteStateLehrerLernplattformen extends RouteStateInterface {
	auswahl: LehrerListeEintrag | undefined;
	lehrerLernplattformen: List<LehrerLernplattform>;
}

const createDefaultState = (): RouteStateLehrerLernplattformen => ({
	auswahl: undefined,
	lehrerLernplattformen: new ArrayList(),
});

export class RouteDataLehrerLernplattformen extends RouteData<RouteStateLehrerLernplattformen> {

	public constructor() {
		super(createDefaultState);
	}

	get auswahl(): LehrerListeEintrag {
		if (this._state.value.auswahl === undefined) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Lehrerauswahl nicht festgelegt, es können keine Informationen zu Lernplattformen abgerufen oder eingegeben werden.");
		}
		return this._state.value.auswahl;
	}

	get lehrerLernplattformen(): List<LehrerLernplattform> {
		return this._state.value.lehrerLernplattformen;
	}

	patch = async (data: Partial<LehrerLernplattform> | undefined, idLernplattform: number) => {
		if (data === undefined) {
			throw new DeveloperNotificationException("Beim Aufruf der Patch-Methode sind keine gültigen Daten geladen.");
		}
		await useApiStatusState().call(async () => {

			await api.server.patchLehrerLernplattform(data, api.schema, this.auswahl.id, idLernplattform);

			for (const lernplattform of this.lehrerLernplattformen) {
				if (lernplattform.idLernplattform === idLernplattform) {
					Object.assign(lernplattform, data);
				}
			}
			this.commit();
		});
		return true;
	};

	public async ladeDaten(auswahl: LehrerListeEintrag | null | undefined) {
		if ((auswahl === null) || (auswahl === undefined)) {
			this.reset();
		} else {
			const lehrerLernplattformen = await api.server.getLehrerLernplattformen(api.schema, auswahl.id);
			this.setPatchedDefaultState({ auswahl, lehrerLernplattformen });
		}
	}

}

