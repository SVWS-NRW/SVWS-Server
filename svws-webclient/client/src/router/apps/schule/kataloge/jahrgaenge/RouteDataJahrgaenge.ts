import { routeJahrgaengeDaten } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeDaten";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";

export class RouteDataJahrgaenge extends RouteData<RouteStateInterface> {

	public constructor() {
		super(() => ({
			view: routeJahrgaengeDaten,
		}));
	}

}
