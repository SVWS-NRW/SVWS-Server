import type { AppMenuManager } from "@ui/ui/nav/AppMenuManager";
import type { TabData } from "@ui/ui/nav/TabManager";
import type { TabManager } from "@ui/ui/nav/TabManager";


export interface AppProps {
	schemaname: string; // Der Name des DB-Schemas
	logout: () => Promise<void>;
	menu: AppMenuManager;
	benutzerprofilApp: TabData;
	tabManagerSchule: () => TabManager;
	tabManagerBenutzerprofil: () => TabManager;
	tabManagerNotenmodul: () => TabManager;
	tabManagerEinstellungen: () => TabManager;
}
