import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { Schulform } from "@core/asd/types/schule/Schulform";
import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { SchuldateiUtils } from "@core/schulen/v1/utils/SchuldateiUtils";
import type { HerkunftSchuleKatalogState, HerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
import { createKatalogState } from "@ui/states/kataloge/katalogStateUtils";
import { useSchuleState } from "@ui/states/SchuleState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";

interface HerkunftschulenReactiveState {
	schulen: List<SchulEintrag>;
	schulenById: Map<number, SchulEintrag>;
	bySchulnummerStatistikFilteredByEigeneSchulform: Map<string, SchulEintrag>,
}

const KATALOG_LABEL = "Schulen";

/** Implementierung des States für den Schulenkatalog */
export class HerkunftschulenStateImpl extends StateManager<HerkunftschulenReactiveState> implements HerkunftschulenState {

	private readonly _herkunftschulen: HerkunftSchuleKatalogState;

	public constructor() {
		super(() => ({
			schulen: new ArrayList(),
			schulenById: new Map(),
			// Die Map enthält nur Schulen der eigenen Schulform
			bySchulnummerStatistikFilteredByEigeneSchulform: new Map(),
		}));

		const katalogState = createKatalogState({
			katalogLabel: KATALOG_LABEL,
			getList: () => this.state.schulen,
			getById: () => this.state.schulenById,
			updateState: (list, byId) => {
				this.setPatchedState({
					schulen: list,
					schulenById: byId,
				});
			},
			updateDefaultState: (list, byId) => {
				this.setPatchedDefaultState({
					schulen: list,
					schulenById: byId,
				});
			},
			apiGet: () => api.server.getSchulen(api.schema),
			apiAdd: (data) => api.server.addSchuleZuKatalog(data, api.schema),
			apiPatch: (id, data) => api.server.patchSchuleAusKatalog(data, api.schema, id),
			apiDelete: async (id) => {
				const ids = new ArrayList<number>();
				ids.add(id);
				await api.server.deleteSchulenVonKatalog(
					ids,
					api.schema
				);
			},
		});

		Object.defineProperty(
			katalogState,
			"bySchulnummerStatistikFilteredByEigeneSchulform",
			{
				enumerable: true,
				configurable: true,
				get: () => this.state.bySchulnummerStatistikFilteredByEigeneSchulform,
			}
		);
		this._herkunftschulen = katalogState as HerkunftSchuleKatalogState;
	}

	/**
	 * Setzt den State zurück. Die Map der nach eigener Schulform gefilterten Schulen wird dabei
	 * geleert, da sie sonst als Teil des Default-States über Schemawechsel hinweg erhalten bleibt.
	 */
	override reset(): void {
		super.reset();
	}

	/** Initialisiert den State und lädt Daten der Kataloge */
	public async init(): Promise<void> {
		try {
			await this.herkunftschulen.update(true);
			this.initBySchulnummerStatikstikFilteredByEigeneSchuleSchulform();
		} catch {
			this.reset();
			throw new DeveloperNotificationException(
				`Das Laden des Katalogs '${KATALOG_LABEL}' ist fehlgeschlagen.`
			);
		}
	}

	public get herkunftschulen(): HerkunftSchuleKatalogState {
		return this._herkunftschulen;
	}

	public getSchulform(schule: SchulEintrag | null | undefined): Schulform | null {
		const idSchulform = schule?.idSchulform ?? -1;
		if (SchuldateiUtils.istSchulnummerSchuleNRW(schule?.schulnummerStatistik ?? null)) {
			return Schulform.data().getWertByIDOrNull(idSchulform);
		}
		if (SchuldateiUtils.istSchulnummerSonstigeSchule(schule?.schulnummerStatistik ?? null)) {
			return Schulform.data().getWertByKuerzel(HerkunftSchulform.data().getEintragByID(idSchulform)?.kuerzel ?? "");
		}
		return null;
	}

	private initBySchulnummerStatikstikFilteredByEigeneSchuleSchulform() {
		const schuleState = useSchuleState();
		const bySchulnummerStatistik = new Map<string, SchulEintrag>();

		for (const schule of this.state.schulen) {
			// Nur Schulen in NRW, da die Schulform-ID sonstiger Schulen auf die Herkunftsschulformen verweist
			if ((schule.schulnummerStatistik === null) || !SchuldateiUtils.istSchulnummerSchuleNRW(schule.schulnummerStatistik)) {
				continue;
			}
			if (this.getSchulform(schule) === schuleState.schulform) {
				bySchulnummerStatistik.set(schule.schulnummerStatistik, schule);
			}
		}

		// Neue Map per Patch setzen, damit der Default-State unverändert bleibt und die Reaktivität ausgelöst wird
		this.setPatchedState({ bySchulnummerStatistikFilteredByEigeneSchulform: bySchulnummerStatistik });
	}

}

export const herkunftschulenStateImpl = new HerkunftschulenStateImpl();
