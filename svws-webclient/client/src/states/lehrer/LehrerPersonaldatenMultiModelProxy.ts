import type { LehrerAbgangsgrundKatalogEintrag } from "@core/asd/data/lehrer/LehrerAbgangsgrundKatalogEintrag";
import type { LehrerPersonaldaten } from "@core/asd/data/lehrer/LehrerPersonaldaten";
import type { LehrerZugangsgrundKatalogEintrag } from "@core/asd/data/lehrer/LehrerZugangsgrundKatalogEintrag";
import { LehrerAbgangsgrund } from "@core/asd/types/lehrer/LehrerAbgangsgrund";
import { LehrerZugangsgrund } from "@core/asd/types/lehrer/LehrerZugangsgrund";
import type { MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { MultiModelProxy } from "@ui/model/MultiModelProxy";
import { useSchuleState } from "@ui/states/SchuleState";

/**
 * Der {@link MultiModelProxy} für die Personaldaten der Lehrer der Mehrfachauswahl, die nicht von einem
 * Schuljahresabschnitt abhängen (Zugang und Abgang).
 */
export class LehrerPersonaldatenMultiModelProxy extends MultiModelProxy<LehrerPersonaldaten> {

	/** Die Mapper für Attribute, die eine individuelle Aufbereitung in der UI benötigen */
	private static readonly DISPLAY_MAPPERS = new Map<keyof LehrerPersonaldaten, (value: any) => any>([
		["zugangsdatum", MultiModelProxy.dateDisplayMapper],
		["abgangsdatum", MultiModelProxy.dateDisplayMapper],
		["zugangsgrund", (value: string) => LehrerPersonaldatenMultiModelProxy.getZugangsgrund(value)?.text ?? value],
		["abgangsgrund", (value: string) => LehrerPersonaldatenMultiModelProxy.getAbgangsgrund(value)?.text ?? value],
	]);

	/** Die Bezeichnungen der Attribute, z.B. für die Zusammenfassung der ausstehenden Änderungen */
	private static readonly ATTRIBUT_BEZEICHNUNGEN = new Map<keyof LehrerPersonaldaten, string>([
		["zugangsdatum", "Zugangsdatum"],
		["abgangsdatum", "Abgangsdatum"],
		["zugangsgrund", "Zugangsgrund"],
		["abgangsgrund", "Abgangsgrund"],
	]);

	/** Bestimmt den Katalogeintrag des Zugangsgrundes im Schuljahr der Schule */
	private static getZugangsgrund(kuerzel: string | null): LehrerZugangsgrundKatalogEintrag | null {
		return LehrerZugangsgrund.data().getWertByKuerzel(kuerzel ?? "")?.daten(useSchuleState().schuljahr) ?? null;
	}

	/** Bestimmt den Katalogeintrag des Abgangsgrundes im Schuljahr der Schule */
	private static getAbgangsgrund(kuerzel: string | null): LehrerAbgangsgrundKatalogEintrag | null {
		return LehrerAbgangsgrund.data().getWertByKuerzel(kuerzel ?? "")?.daten(useSchuleState().schuljahr) ?? null;
	}

	/**
	 * Erzeugt einen neuen Proxy.
	 *
	 * @param config   die Konfiguration des Proxies
	 */
	public constructor(config: MultiModelProxyConfiguration<LehrerPersonaldaten>) {
		super({ ...config, displayMappers: LehrerPersonaldatenMultiModelProxy.DISPLAY_MAPPERS, attributBezeichnungen: LehrerPersonaldatenMultiModelProxy.ATTRIBUT_BEZEICHNUNGEN });
	}

	/** Der Zugangsgrund als Katalogeintrag */
	public zugangsgrund = this.attribute({
		attr: "zugangsgrund", defaultValue: null,
		fromPending: (value: string | null): LehrerZugangsgrundKatalogEintrag | null => LehrerPersonaldatenMultiModelProxy.getZugangsgrund(value),
		toPending: value => value?.kuerzel,
	});

	/** Der Abgangsgrund als Katalogeintrag */
	public abgangsgrund = this.attribute({
		attr: "abgangsgrund", defaultValue: null,
		fromPending: (value: string | null): LehrerAbgangsgrundKatalogEintrag | null => LehrerPersonaldatenMultiModelProxy.getAbgangsgrund(value),
		toPending: value => value?.kuerzel,
	});

	public zugangsdatum = this.attribute({ attr: "zugangsdatum", defaultValue: null, emptyRemovesPending: true });

	public abgangsdatum = this.attribute({ attr: "abgangsdatum", defaultValue: null, emptyRemovesPending: true });

}
