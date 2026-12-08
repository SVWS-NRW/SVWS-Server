import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { MultiModelProxy, MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { GruppenprozessListe } from "../GruppenprozessListe";
import { GruppenprozessWerteListe } from "../GruppenprozessWerteListe";
import { api } from "~/router/Api";

import { useKurseAuswahlState } from "./KurseAuswahlState";
import { KurseMultiModelProxy } from "./KurseMultiModelProxy";

/**
 * Der Bereich der Gruppenprozesse für die Daten der Kurse der Mehrfachauswahl. Die Daten eines Kurses sind
 * vollständig in der Auswahlliste enthalten und werden nicht nachgeladen. Änderungen an den Daten, Jahrgängen und Schienen
 * der Kurse werden mit einem Aufruf des Servers gespeichert, danach folgen die zusätzlichen Lehrkräfte.
 */
export class KurseDatenBereich extends GruppenprozessBereich<KursDaten, KursDaten, KurseMultiModelProxy> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<KurseDatenBereich>("Gruppenprozesse der Kurse: Daten");

	/** Die ausstehenden Änderungen der Jahrgänge */
	public readonly jahrgaenge = new GruppenprozessWerteListe<KursDaten>({
		bezeichnung: "Jahrgänge",
		attr: "idJahrgaenge",
		getDaten: () => this.mapDaten.values(),
		getText: id => useKurseAuswahlState().jahrgaenge.get(id)?.kuerzel ?? "—",
		bezeichnungDatensatz: id => this.model.bezeichnung(id),
	});

	/** Die ausstehenden Änderungen der Schienen */
	public readonly schienen = new GruppenprozessWerteListe<KursDaten>({
		bezeichnung: "Schienen",
		attr: "schienen",
		getDaten: () => this.mapDaten.values(),
		getText: schiene => `Schiene ${schiene}`,
		compare: (a, b) => a - b,
		bezeichnungDatensatz: id => this.model.bezeichnung(id),
	});

	/** Die ausstehenden Änderungen der zusätzlichen Lehrkräfte */
	public readonly weitereLehrer = new GruppenprozessListe<KursLehrer, "wochenstundenLehrer">({
		bezeichnung: "Zusätzliche Lehrkräfte",
		data: () => new Map([...this.mapDaten.values()].map(kurs => [kurs.id, kurs.weitereLehrer])),
		commit: () => {
			this.commit();
			this.auswahlOrException.commit();
		},
		getIdDatensatz: eintrag => eintrag.idKurs,
		getIdKatalog: eintrag => eintrag.idLehrer,
		getText: id => {
			const lehrer = useKurseAuswahlState().lehrer.get(id);
			return (lehrer === null) ? "—" : `${lehrer.kuerzel} - ${lehrer.vorname} ${lehrer.nachname}`;
		},
		defaultValues: { wochenstundenLehrer: 0 },
		bezeichnungDatensatz: id => this.model.bezeichnung(id),
		validateValues: ({ wochenstundenLehrer }) => {
			if (wochenstundenLehrer === null) {
				return "Die Wochenstunden fehlen.";
			}
			return ((wochenstundenLehrer !== undefined) && (wochenstundenLehrer < 0)) ? "Die Wochenstunden dürfen nicht negativ sein." : null;
		},
		remove: async eintraege => await api.server.deleteKurseLehrer(ArrayList.of(...eintraege), api.schema),
		patch: async patches => await api.server.patchKurseLehrer(
			ArrayList.of(...patches.map(({ eintrag, values }) => ({ idKurs: eintrag.idKurs, idLehrer: eintrag.idLehrer, ...values }))), api.schema),
		create: async creates => await api.server.addKurseLehrer(
			ArrayList.of(...creates.map(({ idDatensatz, idKatalog, values }) => ({ idKurs: idDatensatz, idLehrer: idKatalog, ...values }))), api.schema),
	});

	/**
	 * Erzeugt einen neuen Bereich für die Daten der Kurse der Mehrfachauswahl.
	 */
	public constructor() {
		super(daten => daten.id);
	}

	public get schluessel(): GruppenprozessBereichSchluessel<KurseDatenBereich> {
		return KurseDatenBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Kursdaten";

	protected override createModel(config: MultiModelProxyConfiguration<KursDaten>): KurseMultiModelProxy {
		return new KurseMultiModelProxy(config);
	}

	protected override get models(): (MultiModelProxy<any> | GruppenprozessListe<any, any>)[] {
		return [this.model, this.jahrgaenge, this.schienen, this.weitereLehrer];
	}

	protected override bezeichnungDatensatz(id: number): string | null {
		return this.mapDaten.get(id)?.kuerzel ?? null;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<KursDaten> | null> {
		// Die Daten sind vollständig in der Liste enthalten, kein Aufruf der API notwendig
		const eintraege = new ArrayList<KursDaten>();
		for (const id of ids) {
			eintraege.add(this.getEintragOrException(id));
		}
		return eintraege;
	}

	protected override async doPatch(partials: List<Partial<KursDaten>>): Promise<void> {
		await useApiStatusState().call(async () => {
			await api.server.patchKurse(partials, api.schema);
		});
	}

	protected override uebernehmeInEintrag(eintrag: KursDaten, daten: KursDaten): void {
		Object.assign(eintrag, daten);
	}

	/** Bereitet das Kürzel eines Kurses für den Vergleich auf, Groß- und Kleinschreibung wird wie in der Einzelansicht nicht unterschieden */
	private static normalizeKuerzel(kurs: KursDaten): string {
		return kurs.kuerzel.trim().toLowerCase();
	}

	/** Gibt zurück, ob zwei Kurse einen Jahrgang gemeinsam haben. Ein Kurs ohne Jahrgang ist jahrgangsübergreifend und zählt zu allen Jahrgängen */
	private static hasCommonJahrgang(idJahrgaenge: List<number>, idJahrgaengeOther: List<number>): boolean {
		return idJahrgaenge.isEmpty() || idJahrgaengeOther.isEmpty() || [...idJahrgaengeOther].some(id => idJahrgaenge.contains(id));
	}

	/**
	 * Bestimmt die Kurse, deren Kürzel durch die ausstehende Änderung der Jahrgänge nicht mehr je Jahrgang eindeutig wäre. Kurse,
	 * deren Jahrgänge sich nicht ändern, werden nicht beanstandet.
	 *
	 * @returns die IDs der Kurse
	 */
	private getIdsKuerzelNotUnique(): number[] {
		if (!this.jahrgaenge.hasPending) {
			return [];
		}
		const changed = new Map<number, List<number>>();
		for (const kurs of this.mapDaten.values()) {
			const { idJahrgaenge } = this.jahrgaenge.getPatch(kurs);
			if (idJahrgaenge !== undefined) {
				changed.set(kurs.id, idJahrgaenge);
			}
		}
		const kurse = [...useKurseAuswahlState().liste.list()];
		return [...changed].filter(([id, idJahrgaenge]) => {
			const kuerzel = KurseDatenBereich.normalizeKuerzel(this.getEintragOrException(id));
			return kurse.some(other => (other.id !== id) && (KurseDatenBereich.normalizeKuerzel(other) === kuerzel)
				&& KurseDatenBereich.hasCommonJahrgang(idJahrgaenge, changed.get(other.id) ?? other.idJahrgaenge));
		}).map(([id]) => id);
	}

	public override get isPatchAllowed(): boolean {
		return super.isPatchAllowed && (this.getIdsKuerzelNotUnique().length === 0);
	}

	public override get patchHinweise(): string[] {
		const ids = this.getIdsKuerzelNotUnique();
		return (ids.length === 0) ? super.patchHinweise
			: [...super.patchHinweise, `Jahrgänge: Das Kürzel wäre in einem Jahrgang nicht mehr eindeutig (${this.jahrgaenge.getBezeichnungen(ids)})`];
	}

	public override async confirmPatch(): Promise<boolean> {
		return await useKurseAuswahlState().stammdaten.query.confirm(this.mapDaten.values(), this.model.pending);
	}

	public override async patchMultiple(): Promise<void> {
		if (!this.isPatchAllowed) {
			throw new DeveloperNotificationException("Die ausstehenden Änderungen dürfen wegen unzulässiger Werte nicht gespeichert werden.");
		}
		const partials = new ArrayList<Partial<KursDaten>>();
		for (const kurs of this.mapDaten.values()) {
			const patch = { ...this.model.getPatch(kurs), ...this.jahrgaenge.getPatch(kurs), ...this.schienen.getPatch(kurs) };
			if (Object.keys(patch).length > 0) {
				partials.add({ id: kurs.id, ...patch });
			}
		}
		if (!partials.isEmpty()) {
			await this.patchAndMerge(partials);
		}
		this.model.clearPending();
		this.jahrgaenge.clearPending();
		this.schienen.clearPending();
		await this.weitereLehrer.patchMultiple();
	}

	public override clearPending(): void {
		// Ohne ausstehende Änderungen ist auch eine offene Abfrage dazu hinfällig
		useKurseAuswahlState().stammdaten.query.reply(false);
		super.clearPending();
	}

}
