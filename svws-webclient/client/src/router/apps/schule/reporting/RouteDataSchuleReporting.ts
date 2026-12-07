import { RouteData, type RouteStateInterface } from "~/router/RouteData";




const createDefaultState = (): RouteStateInterface => ({
});


export class RouteDataSchuleReporting extends RouteData<RouteStateInterface> {

	public constructor() {
		super(createDefaultState);
	}

}
