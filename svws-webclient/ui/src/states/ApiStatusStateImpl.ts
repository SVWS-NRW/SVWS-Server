import type { ApiStatusState } from "@ui/states/ApiStatusState";
import { StateManager } from "@ui/ui/StateManager";

/**
 * Der interne reaktive Zustand des API-Status
 */
interface ApiStatusReactiveState {

	/** Gibt an, ob die API derzeit einen laufenden Befehl hat */
	pending: boolean;

	/** Die Namen der derzeit laufenden Vorgänge */
	operations: ReadonlySet<string>;

}

/**
 * Die Implementierung des reaktiven API-Status. Jeder Client erzeugt davon bei der Registrierung der States eine
 * Instanz und registriert sie als globalen State. Zugegriffen wird darauf nur über useApiStatusState().
 */
export class ApiStatusStateImpl extends StateManager<ApiStatusReactiveState> implements ApiStatusState {

	public constructor() {
		super(() => ({
			pending: false,
			operations: new Set(),
		}));
	}

	public get pending(): boolean {
		return this.state.pending;
	}

	public start(name: string | null = null): boolean {
		if (name !== null) {
			if (this.state.operations.has(name)) {
				return false;
			}
			const operations = new Set(this.state.operations);
			operations.add(name);
			this.setPatchedState({ operations });
		} else {
			if (this.state.pending) {
				return false;
			}
			this.setPatchedState({ pending: true });
		}
		return true;
	}

	public stop(name: string | null = null): boolean {
		if (name !== null) {
			if (!this.state.operations.has(name)) {
				return false;
			}
			const operations = new Set(this.state.operations);
			operations.delete(name);
			this.setPatchedState({ operations });
		} else {
			if (!this.state.pending) {
				return false;
			}
			this.setPatchedState({ pending: false });
		}
		return true;
	}

	public async call<T>(func: () => Promise<T>, name: string | null = null): Promise<T> {
		// Beendet wird nur, was hier auch gestartet wurde, damit ein bereits laufender Vorgang bestehen bleibt
		const gestartet = this.start(name);
		try {
			return await func();
		} finally {
			if (gestartet) {
				this.stop(name);
			}
		}
	}

	public isPending(name: string): boolean {
		return this.state.operations.has(name);
	}

}
