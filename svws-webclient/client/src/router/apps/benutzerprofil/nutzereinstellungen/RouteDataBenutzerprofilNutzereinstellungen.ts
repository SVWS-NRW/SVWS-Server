import { RouteData, type RouteStateInterface } from "~/router/RouteData";

interface RouteStateBenutzerprofil extends RouteStateInterface { }

const createDefaultState = (): RouteStateBenutzerprofil => ({ });

export class RouteDataBenutzerprofilNutzereinstellungen extends RouteData<RouteStateBenutzerprofil> {

	public constructor() {
		super(createDefaultState);
	}

}
