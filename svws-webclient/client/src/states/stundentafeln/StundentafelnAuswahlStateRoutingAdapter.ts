import { GenericAuswahlStateRoutingAdapter } from "../GenericAuswahlStateRoutingAdapter";
import { routeStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln";
import { routeStundentafelnGruppenprozesse } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnGruppenprozesse";
import { routeStundentafelnNeu } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafelnNeu";

export const stundentafelnAuswahlStateRoutingAdapter = new GenericAuswahlStateRoutingAdapter({
	route: routeStundentafeln.data,
	gruppenprozesse: routeStundentafelnGruppenprozesse,
	hinzufuegen: routeStundentafelnNeu,
	addID: (param, id) => param.id = id,
});
