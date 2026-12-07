import { OpenApiError } from "@core/api/OpenApiError";
import { OperationResponse } from "@core/core/data/OperationResponse";

import { api } from "~/router/Api";
import { RouteData, type RouteStateInterface } from "~/router/RouteData";

import { routeSchuleDatenaustauschKurs42Blockung } from "./RouteSchuleDatenaustauschKurs42Blockung";


type RouteStateDatenaustauschKurs42 = RouteStateInterface;

const createDefaultState = (): RouteStateDatenaustauschKurs42 => ({
	view: routeSchuleDatenaustauschKurs42Blockung,
});


export class RouteDataSchuleDatenaustauschKurs42 extends RouteData<RouteStateDatenaustauschKurs42> {

	public constructor() {
		super(createDefaultState);
	}

	setGostKurs42ImportZip = async (formData: FormData): Promise<OperationResponse> => {
		try {
			return await api.server.importKurs42Blockung(formData, api.schema);
		} catch (e) {
			if ((e instanceof OpenApiError) && (e.response !== null) && ((e.response.status === 400) || (e.response.status === 404) || (e.response.status === 409) || (e.response.status === 500))) {
				const json: string = await e.response.text();
				return OperationResponse.transpilerFromJSON(json);
			}
			const result = new OperationResponse();
			result.log.add("Fehler bei der Server-Anfrage. ");
			if (e instanceof Error) {
				result.log.add("  " + e.message);
			}
			return result;
		}
	};

	setGostKurs42RaeumeTxt = async (formData: FormData): Promise<OperationResponse> => {
		try {
			return await api.server.importKurs42Raeume(formData, api.schema);
		} catch (e) {
			if ((e instanceof OpenApiError) && (e.response !== null) && ((e.response.status === 400) || (e.response.status === 404) || (e.response.status === 409) || (e.response.status === 500))) {
				const json: string = await e.response.text();
				return OperationResponse.transpilerFromJSON(json);
			}
			const result = new OperationResponse();
			result.log.add("Fehler bei der Server-Anfrage. ");
			if (e instanceof Error) {
				result.log.add("  " + e.message);
			}
			return result;
		}
	};

}

