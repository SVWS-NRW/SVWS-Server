import { GenericAuswahlStateRoutingAdapter } from "../GenericAuswahlStateRoutingAdapter";
import { routeKurse } from "~/router/apps/kurse/RouteKurse";
import { routeKurseAllgemeinesGruppenprozesse } from "~/router/apps/kurse/RouteKurseAllgemeinesGruppenprozesse";
import { routeKurseNeu } from "~/router/apps/kurse/RouteKurseNeu";

export const kurseAuswahlStateRoutingAdapter = new GenericAuswahlStateRoutingAdapter({
	route: routeKurse.data,
	gruppenprozesse: routeKurseAllgemeinesGruppenprozesse,
	hinzufuegen: routeKurseNeu,
	addID: (param, id) => param.id = id,
});
