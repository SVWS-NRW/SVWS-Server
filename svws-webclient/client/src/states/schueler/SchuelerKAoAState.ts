import type { JahrgaengeKatalogEintrag } from "@core/asd/data/jahrgang/JahrgaengeKatalogEintrag";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { KAOAKategorie } from "@core/asd/types/kaoa/KAOAKategorie";
import type { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { HashSet } from "@core/java/util/HashSet";
import type { JavaSet } from "@core/java/util/JavaSet";

import { abschnittStateImpl } from "../AbschnittStateImpl";
import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";

import { SchuelerKAoADatenListState } from "./SchuelerKAoADatenListState";
import { SchuelerKAoALernabschnitteListState } from "./SchuelerKAoALernabschnitteListState";

/**
 * Der State für die KAoA-Daten des ausgewählten Schülers, zusammen mit seinen Lernabschnitten, aus denen sich die
 * auswählbaren Schuljahresabschnitte und die Jahrgänge ergeben. Beide werden nur geladen, solange die zugehörige
 * Ansicht aktiv ist (siehe {@link activate}).
 */
export class SchuelerKAoAState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die KAoA-Daten des Schülers */
	public readonly daten = new SchuelerKAoADatenListState(() => this.idOrException());

	/** Die Lernabschnitte des Schülers */
	public readonly lernabschnitte = new SchuelerKAoALernabschnitteListState();

	/**
	 * Erzeugt einen neuen State für die KAoA-Daten.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.daten);
		this.registerChild(this.lernabschnitte);
	}

	/**
	 * Das Schuljahr, mit dem die Jahrgänge der KAoA-Kategorien für die auswählbaren Schuljahresabschnitte bestimmt
	 * werden. Es wird bisher aus keiner Auswahl bestimmt und ist daher immer -1.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return -1;
	}

	/**
	 * Gibt die Schuljahresabschnitte der Schule nach ihrer ID zurück.
	 *
	 * @returns die Map der Schuljahresabschnitte
	 */
	public get schuljahresabschnitteById(): Map<number, Schuljahresabschnitt> {
		const result = new Map<number, Schuljahresabschnitt>();
		for (const schuljahresabschnitt of abschnittStateImpl.alle) {
			result.set(schuljahresabschnitt.id, schuljahresabschnitt);
		}
		return result;
	}

	/**
	 * Gibt den Jahrgang des Schülers im Schuljahresabschnitt zurück. Er wird aus dem Lernabschnitt des Schülers in diesem
	 * Abschnitt bestimmt, bei mehreren Lernabschnitten aus dem mit der WechselNr 0.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @returns der Katalog-Eintrag des Jahrgangs im Schuljahr des Abschnitts oder null, wenn es keinen gibt
	 */
	public getJahrgang(idSchuljahresabschnitt: number): JahrgaengeKatalogEintrag | null {
		const schuljahresabschnitt = this.schuljahresabschnitteById.get(idSchuljahresabschnitt);
		if (schuljahresabschnitt === undefined) {
			return null;
		}
		for (const lernabschnitt of this.lernabschnitte.entries) {
			if ((lernabschnitt.schuljahresabschnitt === idSchuljahresabschnitt) && (lernabschnitt.wechselNr === 0)) {
				return Jahrgaenge.data().getWertByKuerzel(lernabschnitt.jahrgang)?.daten(schuljahresabschnitt.schuljahr) ?? null;
			}
		}
		return null;
	}

	/**
	 * Gibt die Lernabschnitte des Schülers nach dem Schuljahr zurück. Bei mehreren Lernabschnitten in einem
	 * Schuljahr ist dies der zuletzt geladene.
	 *
	 * @returns die Map der Lernabschnitte
	 */
	public get lernabschnitteBySchuljahr(): Map<number, SchuelerLernabschnittListeEintrag> {
		const result = new Map<number, SchuelerLernabschnittListeEintrag>();
		for (const lernabschnitt of this.lernabschnitte.entries) {
			result.set(lernabschnitt.schuljahr, lernabschnitt);
		}
		return result;
	}

	/**
	 * Gibt die Schuljahresabschnitte zurück, die für einen KAoA-Eintrag ausgewählt werden können. Dies sind die
	 * Schuljahresabschnitte der Lernabschnitte, deren Jahrgang bei einer KAoA-Kategorie vorkommt.
	 *
	 * @returns die auswählbaren Schuljahresabschnitte
	 */
	public get schuljahresabschnitteFiltered(): JavaSet<Schuljahresabschnitt> {
		const result = new HashSet<Schuljahresabschnitt>();
		const availableJahrgaenge = this.getAvailableJahrgaenge();
		if (availableJahrgaenge.isEmpty()) {
			return result;
		}
		const idsSchuljahresabschnitte = new HashSet<number>();
		for (const lernabschnitt of this.lernabschnitteBySchuljahr.values()) {
			if (availableJahrgaenge.contains(lernabschnitt.jahrgang)) {
				idsSchuljahresabschnitte.add(lernabschnitt.schuljahresabschnitt);
			}
		}
		for (const schuljahresabschnitt of this.schuljahresabschnitteById.values()) {
			if (idsSchuljahresabschnitte.contains(schuljahresabschnitt.id)) {
				result.add(schuljahresabschnitt);
			}
		}
		return result;
	}

	/**
	 * Bestimmt die Kürzel der Jahrgänge, für welche es im Schuljahr KAoA-Kategorien gibt.
	 *
	 * @returns die Menge der Jahrgangskürzel
	 */
	private getAvailableJahrgaenge(): JavaSet<string> {
		const availableJahrgaenge = new HashSet<string>();
		for (const kategorie of KAOAKategorie.data().getWerteBySchuljahr(this.schuljahr)) {
			const kategorieEintrag = kategorie.daten(this.schuljahr);
			if (kategorieEintrag === null) {
				return availableJahrgaenge;
			}
			for (const jahrgang of kategorieEintrag.jahrgaenge) {
				availableJahrgaenge.add(jahrgang.substring(jahrgang.length - 2));
			}
		}
		return availableJahrgaenge;
	}

}
