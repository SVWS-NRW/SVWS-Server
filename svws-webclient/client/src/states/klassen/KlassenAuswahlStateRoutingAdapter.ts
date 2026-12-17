import { GenericAuswahlStateRoutingAdapter } from "../GenericAuswahlStateRoutingAdapter";
import { routeKlassen } from "~/router/apps/klassen/RouteKlassen";
import { routeKlassenAllgemeinesGruppenprozesse } from "~/router/apps/klassen/RouteKlassenAllgemeinesGruppenprozesse";
import { routeKlassenNeu } from "~/router/apps/klassen/RouteKlassenNeu";

export const klassenAuswahlStateRoutingAdapter = new GenericAuswahlStateRoutingAdapter({
	route: routeKlassen.data,
	gruppenprozesse: routeKlassenAllgemeinesGruppenprozesse,
	hinzufuegen: routeKlassenNeu,
	addID: (param, id) => param.id = id,
});
