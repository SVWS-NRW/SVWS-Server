import { AppContext } from "@ui/AppContext";
import { ApiStatusStateKey } from "@ui/states/ApiStatusState";
import { ApiStatusStateImpl } from "@ui/states/ApiStatusStateImpl";
import { AuskunftStateKey } from "@ui/states/AuskunftState";
import { StateRegistry } from "@ui/states/StateRegistry";

import { auskunftStateImpl } from "./AuskunftStateImpl";


export function registerStates(): void {
	const context = AppContext.instance;

	context.provide(AuskunftStateKey, auskunftStateImpl);
	StateRegistry.instance.addGlobalState(ApiStatusStateKey, new ApiStatusStateImpl());
}