import { GenericAuswahlStateRoutingAdapter } from "../GenericAuswahlStateRoutingAdapter";
import { routeJahrgaenge } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaenge";
import { routeJahrgaengeGruppenprozesse } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeGruppenprozesse";
import { routeJahrgaengeNeu } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeNeu";

export const jahrgaengeAuswahlStateRoutingAdapter = new GenericAuswahlStateRoutingAdapter({
	route: routeJahrgaenge.data,
	gruppenprozesse: routeJahrgaengeGruppenprozesse,
	hinzufuegen: routeJahrgaengeNeu,
	addID: (param, id) => param.id = id,
});
