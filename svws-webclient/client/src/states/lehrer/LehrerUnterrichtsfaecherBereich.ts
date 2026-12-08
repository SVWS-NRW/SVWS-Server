import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LehrerUnterrichtsfach } from "@core/core/data/lehrer/LehrerUnterrichtsfach";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { GruppenprozessListe } from "../GruppenprozessListe";
import { api } from "~/router/Api";

/** Die Unterrichtsfächer eines Lehrers */
export interface LehrerUnterrichtsfaecherDaten {

	/** Die ID des Lehrers */
	id: number;

	/** Die Unterrichtsfächer */
	faecher: List<LehrerUnterrichtsfach>;

}

/**
 * Der Bereich der Gruppenprozesse für die Unterrichtsfächer der Lehrer der Mehrfachauswahl. Er wird zusammen mit den
 * Personaldaten angezeigt, die Unterrichtsfächer werden aber getrennt von diesen geladen.
 */
export class LehrerUnterrichtsfaecherBereich extends GruppenprozessBereich<LehrerListeEintrag, LehrerUnterrichtsfaecherDaten, null> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<LehrerUnterrichtsfaecherBereich>("Gruppenprozesse der Lehrer: Unterrichtsfächer");

	/** Die ausstehenden Änderungen der Unterrichtsfächer. Die Bemerkung eines Faches bleibt individuell */
	public readonly faecher = new GruppenprozessListe<LehrerUnterrichtsfach, "istSek1" | "istSek2">({
		bezeichnung: "Unterrichtsfächer",
		data: () => new Map([...this.mapDaten.values()].map(daten => [daten.id, daten.faecher])),
		commit: () => this.commit(),
		getIdDatensatz: eintrag => eintrag.idLehrer,
		getIdKatalog: eintrag => eintrag.idFach,
		getText: id => {
			const fach = useFaecherState().faecher.byId.get(id);
			return (fach === undefined) ? "—" : `${fach.kuerzel} - ${fach.bezeichnung}`;
		},
		defaultValues: { istSek1: false, istSek2: false },
		bezeichnungDatensatz: id => {
			const { nachname, vorname } = this.getEintragOrException(id);
			return `${nachname}, ${vorname}`;
		},
		remove: async eintraege => await api.server.deleteLehrerUnterrichtsfaecher(ArrayList.of(...eintraege.map(eintrag => eintrag.id)), api.schema),
		patch: async patches => await api.server.patchLehrerUnterrichtsfaecher(ArrayList.of(...patches.map(({ eintrag, values }) => ({ id: eintrag.id, ...values }))), api.schema),
		create: async creates => {
			const data = creates.map(({ idDatensatz, idKatalog, values }) => ({ idLehrer: idDatensatz, idFach: idKatalog, ...values }));
			return await api.server.addLehrerUnterrichtsfaecher(ArrayList.of(...data), api.schema);
		},
	});

	/**
	 * Erzeugt einen neuen Bereich für die Unterrichtsfächer der Lehrer der Mehrfachauswahl.
	 */
	public constructor() {
		super(daten => daten.id);
	}

	public get schluessel(): GruppenprozessBereichSchluessel<LehrerUnterrichtsfaecherBereich> {
		return LehrerUnterrichtsfaecherBereich.SCHLUESSEL;
	}

	public readonly bezeichnung = "Unterrichtsfächer";

	public override istBerechtigt(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
	}

	protected override get models(): GruppenprozessListe<any, any>[] {
		return [this.faecher];
	}

	protected override createModel(): null {
		return null;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<LehrerUnterrichtsfaecherDaten> | null> {
		if (ids.isEmpty()) {
			return null;
		}
		const result = new Map<number, LehrerUnterrichtsfaecherDaten>();
		for (const id of ids) {
			result.set(id, { id, faecher: new ArrayList() });
		}
		for (const eintrag of await api.server.getLehrerUnterrichtsfaecherMultiple(ids, api.schema)) {
			result.get(eintrag.idLehrer)?.faecher.add(eintrag);
		}
		return result.values();
	}

}
