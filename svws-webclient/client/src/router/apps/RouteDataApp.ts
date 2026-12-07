import { routeSchueler } from "~/router/apps/schueler/RouteSchueler";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";

export interface RouteStateApp extends RouteStateInterface {
	view: any;
}

const createDefaultState = (): RouteStateApp => ({
	view: routeSchueler,
});

export class RouteDataApp extends RouteData<RouteStateApp> {

	public constructor() {
		super(createDefaultState);
	}

	public async leave() {
		this.reset();
	}

}
