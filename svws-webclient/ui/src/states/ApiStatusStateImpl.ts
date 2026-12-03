import type { ApiStatusState } from "@ui/states/ApiStatusState";
import { StateManager } from "@ui/ui/StateManager";

/**
 * Der interne reaktive Zustand des API-Status
 */
interface ApiStatusReactiveState {

	/** Gibt an, ob die API derzeit einen laufenden Befehl hat */
	pending: boolean;

	/** Der zuletzt gemeldete Fehler, falls ein API-Aufruf fehlgeschlagen ist */
	error: Error | undefined;

	/** Die Namen der derzeit laufenden Vorgänge */
	operations: ReadonlySet<string>;

}

/**
 * Die Implementierung des reaktiven API-Status. Jeder Client erzeugt davon bei der Registrierung der States eine
 * Instanz und registriert sie als globalen State. Zugegriffen wird darauf nur über useApiStatusState().
 */
export class ApiStatusStateImpl extends StateManager<ApiStatusReactiveState> implements ApiStatusState {

	public constructor() {
		super({
			pending: false,
			error: undefined,
			operations: new Set(),
		});
	}

	public get pending(): boolean {
		return this.state.pending;
	}

	public get hasError(): boolean {
		return this.state.error !== undefined;
	}

	public get error(): Error | undefined {
		return this.state.error;
	}

	public start(): boolean {
		if (this.state.pending) {
			return false;
		}
		this.setPatchedState({ pending: true, error: undefined });
		return true;
	}

	public stop(error?: Error): boolean {
		if (!this.state.pending) {
			return false;
		}
		this.setPatchedState({ pending: false, error });
		return true;
	}

	public async call<T>(func: () => Promise<T>): Promise<T> {
		this.start();
		try {
			return await func();
		} finally {
			this.stop();
		}
	}

	public startOperation(name: string): boolean {
		if (this.state.operations.has(name)) {
			return false;
		}
		const operations = new Set(this.state.operations);
		operations.add(name);
		this.setPatchedState({ operations });
		return true;
	}

	public stopOperation(name: string): boolean {
		if (!this.state.operations.has(name)) {
			return false;
		}
		const operations = new Set(this.state.operations);
		operations.delete(name);
		this.setPatchedState({ operations });
		return true;
	}

	public isOperationPending(name: string): boolean {
		return this.state.operations.has(name);
	}

}
