import { ref } from "vue";
import type { RouteLocationRaw, RouteParams } from "vue-router";

import { Schulform } from "@core/asd/types/schule/Schulform";
import type { DBSchemaListeEintrag } from "@core/core/data/db/DBSchemaListeEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import SLogin from "~/components/SLogin.vue";
import type { LoginProps } from "~/components/SLoginProps";
import { api } from "~/router/Api";
import { routeInit } from "~/router/init/RouteInit";
import { RouteManager } from "~/router/RouteManager";
import { RouteNode } from "~/router/RouteNode";
import { RoutingStatus } from "~/router/RoutingStatus";
import { benutzerStateImpl } from "~/states/BenutzerStateImpl";
import { schuleStateImpl } from "~/states/SchuleStateImpl";
import { serverStateImpl } from "~/states/ServerStateImpl";
import { wiedervorlageStateImpl } from "~/states/wiedervorlage/WiedervorlageStateImpl";

export class RouteLogin extends RouteNode<any, any> {

	protected defaultChildNode = undefined;

	// Der Pfad, zu welchem weitergeleitet wird
	public routepath = "/";
	protected schema = ref<string | null>(null);

	// Markiert, dass der letzte Wechsel zu dieser Route durch einen aktiven Logout ausgelöst wurde
	private loggedOut = false;

	public constructor() {
		super(Schulform.values(), [BenutzerKompetenz.KEINE], "login", "/login/:schema?", SLogin);
		super.mode = ServerMode.STABLE;
		super.propHandler = (route) => this.getProps();
		super.text = "Login";
	}

	public async update(to: RouteNode<any, any>, to_params: RouteParams, from: RouteNode<any, any> | undefined, from_params: RouteParams): Promise<void | Error | RouteLocationRaw> {
		try {
			const { schema } = RouteNode.getStringParams(to_params, ["schema"]);
			this.schema.value = schema ?? null;
		} catch (e) {
			console.log('Es wurde ein falscher Schema-Parameter übergeben, Login trotzdem fortsetzen: ', e);
		}
	}

	public login = async (schema: string, username: string, password: string): Promise<void> => {
		await api.login(schema, username, password);
		if (benutzerStateImpl.authenticated) {
			try {
				await Promise.all([schuleStateImpl.init(), serverStateImpl.init(), wiedervorlageStateImpl.init()]);
				// Überprüfe das Schema, falls ein redirect nach dem Login geplant ist
				if (this.routepath !== "/") {
					if (!this.routepath.startsWith("/" + encodeURIComponent(schema))) {
						this.routepath = "/";
					}
				}
				const status = await RouteManager.doRoute(this.routepath);
				if ((status === RoutingStatus.ERROR) && (this.routepath !== "/")) {
					this.routepath = "/";
					await RouteManager.doRoute(this.routepath);
				}
				return;
			} catch {
				if (benutzerStateImpl.istAdmin) {
					await RouteManager.doRoute(routeInit.name);
				}
			}
		}
	};

	public logout = async () => {
		this.routepath = "/";
		this.schema.value = api.schema;
		this.loggedOut = true;
		await RouteManager.doRoute(this.getRoute());
		await api.logout();
		RouteManager.resetRouteState();
	};

	public setSchema = async (schema: DBSchemaListeEintrag) => {
		this.schema.value = schema.name;
	};

	public getProps(): LoginProps {
		const loggedOut = this.loggedOut;
		this.loggedOut = false;
		return {
			setSchema: this.setSchema,
			login: this.login,
			connectTo: api.connectTo,
			schemaPrevious: this.schema.value,
			loggedOut,
		};
	}

}

export const routeLogin = new RouteLogin();
