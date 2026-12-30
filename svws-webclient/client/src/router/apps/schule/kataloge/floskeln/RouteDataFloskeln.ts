import type { RouteParamsRawGeneric } from "vue-router";

import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { Floskel } from "@core/core/data/schule/Floskel";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { FloskelnListeManager } from "@ui/ui/manager/kataloge/FloskelnListeManager";
import { ViewType } from "@ui/ui/nav/ViewType";

import { api } from "~/router/Api";
import { routeFloskelnDaten } from "~/router/apps/schule/kataloge/floskeln/RouteFloskelnDaten";
import { routeFloskelnGruppenprozesse } from "~/router/apps/schule/kataloge/floskeln/RouteFloskelnGruppenprozesse";
import { routeFloskelnNeu } from "~/router/apps/schule/kataloge/floskeln/RouteFloskelnNeu";
import type { RouteStateAuswahlInterface } from "~/router/RouteDataAuswahl";
import { RouteDataAuswahl } from "~/router/RouteDataAuswahl";
import { abschnittStateImpl } from "~/states/AbschnittStateImpl";
import { faecherStateImpl } from "~/states/kataloge/FaecherStateImpl";
import { floskelgruppenStateImpl } from "~/states/kataloge/FloskelgruppenStateImpl";
import { jahrgaengeStateImpl } from "~/states/kataloge/JahrgaengeStateImpl";
import { schuleStateImpl } from "~/states/SchuleStateImpl";

const createDefaultState = () => ({
	idSchuljahresabschnitt: -1,
	manager: new FloskelnListeManager(-1, -1, new ArrayList(), null, new ArrayList()),
	view: routeFloskelnDaten,
	activeViewType: ViewType.DEFAULT,
	oldView: undefined,
});

export class RouteDataFloskeln extends RouteDataAuswahl<FloskelnListeManager, RouteStateAuswahlInterface<FloskelnListeManager>> {

	public constructor() {
		super(createDefaultState, { gruppenprozesse: routeFloskelnGruppenprozesse, hinzufuegen: routeFloskelnNeu });
	}

	protected async createManager(_: number): Promise<Partial<RouteStateAuswahlInterface<FloskelnListeManager>>> {
		const [floskeln] = await Promise.all([
			api.server.getFloskeln(api.schema),
			faecherStateImpl.init(),
			floskelgruppenStateImpl.init(),
			jahrgaengeStateImpl.init(),
		]);

		const manager = new FloskelnListeManager(
			schuleStateImpl.abschnitt.id,
			schuleStateImpl.abschnitt.id,
			abschnittStateImpl.alle,
			schuleStateImpl.schulform,
			floskeln
		);
		return { manager };
	}

	public addID(param: RouteParamsRawGeneric, id: number): void {
		param.id = id;
	}

	public ladeDaten(auswahl: Promise<Floskel>): Promise<Floskel> {
		return auswahl;
	}

	protected async doPatch(data: Partial<Floskel>, id: number): Promise<boolean> {
		await api.server.patchFloskeln(data, api.schema, id);
		return true;
	}

	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return api.server.deleteFloskeln(ids, api.schema);
	}

	protected deleteMessage(id: number, floskel: Floskel | null): string {
		return `Die Floskel ${floskel?.kuerzel ?? '???'} (ID: ${id}) wurde erfolgreich gelöscht.`;
	}

	add = async (data: Partial<Floskel>): Promise<void> => {
		const result = await api.server.addFloskel(data, api.schema);
		this.manager.liste.add(result);
		this.commit();
		await this.gotoDefaultView(result.id);
	};

}
