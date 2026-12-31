import { routeStundentafelnDaten } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnDaten";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";

export class RouteDataStundentafeln extends RouteData<RouteStateInterface> {

	public constructor() {
		super(() => ({
			view: routeStundentafelnDaten,
		}));
	}

}
