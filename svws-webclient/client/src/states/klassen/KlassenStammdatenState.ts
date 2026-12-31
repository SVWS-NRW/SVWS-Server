import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDatenStateImpl } from "../GenericDatenStateImpl";
import { api } from "~/router/Api";

import { KlassenFolgeaenderungenQuery } from "./KlassenFolgeaenderungenQuery";


/**
 * Der State für die Stammdaten der Klassen
 */
export class KlassenStammdatenState extends GenericDatenStateImpl<KlassenListeEintrag, KlassenDaten> {

	/** Die Abfrage vor Änderungen an einer oder mehreren Klassen, die der Server auch in die Lernabschnitte der Schüler übernimmt */
	public readonly query = new KlassenFolgeaenderungenQuery();

	/**
	 * Erzeugt einen neuen State für die Stammdaten der Klassen.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<KlassenListeEintrag>) {
		super(daten => daten.id, auswahl);
	}

	/**
	 * Gibt den Schuljahresabschnitt der Klasse der Einzelauswahl zurück. Dieser kann vom Schuljahresabschnitt der Auswahlliste abweichen.
	 *
	 * @returns der Schuljahresabschnitt
	 *
	 * @throws DeveloperNotificationException   wenn keine Daten der Einzelauswahl vorliegen oder der Schuljahresabschnitt fehlt
	 */
	public get schuljahresabschnitt(): Schuljahresabschnitt {
		return useAbschnittState().get(this.datenOrException().idSchuljahresabschnitt);
	}

	public async ladeDaten(id: number): Promise<KlassenDaten> {
		return await api.server.getKlasse(api.schema, id);
	}

	public override setDaten(daten: KlassenDaten | null): void {
		// Eine offene Abfrage gilt nur für die Klasse, zu der sie gestellt wurde
		if (daten?.id !== this.daten?.id) {
			this.query.reply(false);
		}
		super.setDaten(daten);
	}

	public override reset(): void {
		this.query.reply(false);
		super.reset();
	}

	/**
	 * Patcht die Daten der Klasse. Werden dadurch auch Lernabschnitte geändert, so wird zuvor der Benutzer gefragt.
	 *
	 * @param data   die Änderungen
	 *
	 * @returns true, wenn gepatcht wurde, und false, wenn der Benutzer abgelehnt hat oder die Auswahl inzwischen gewechselt wurde
	 */
	public override async patch(data: Partial<KlassenDaten>): Promise<boolean> {
		return (await this.query.confirm([this.datenOrException()], data)) && (await super.patch(data));
	}

	protected async doPatch(data: Partial<KlassenDaten>, id: number): Promise<boolean> {
		await api.server.patchKlasse(data, api.schema, id);
		return true;
	}

	protected override uebernehmeInEintrag(eintrag: KlassenListeEintrag, daten: KlassenDaten): void {
		if (eintrag.kuerzel !== daten.kuerzel) {
			eintrag.kuerzel = daten.kuerzel;
		}
		// Jahrgang und Parallelität werden für die Prüfung der Kombination bei den anderen Klassen benötigt
		eintrag.idJahrgang = daten.idJahrgang;
		eintrag.parallelitaet = daten.parallelitaet;
		eintrag.idsKlassenleitungen = new ArrayList<number>(daten.klassenLeitungen);
	}

	/**
	 * Erhöht, bzw. senkt die Position der Klassenleitung mit der angegebenen Lehrer-ID auf der lokalen Klassenleitungs-Liste.
	 * Dabei wird der Reihenfolgen-Wert zwischen dem nächstgrößeren (bzw. nächskleineren) Eintrag
	 * und dem angegebenen Eintrag getauscht.
	 *
	 * @param klassenleitungen   die Liste der Klassenleitungen
	 * @param lehrerId           Lehrer-ID der zu höher- bzw. tieferstellenden Klassenleitung
	 * @param erhoehe            true, falls die Klassenleitung eine höhere Position auf der Klassenleitungs-Liste haben soll,
	 *                           false, wenn sie eine tiefere Position auf der Klassenleitungs-Liste haben soll.
	 *
	 * @return true, falls Änderungen durchgeführt wurden und ansonsten false
	 *
	 * @throws DeveloperNotificationException wenn die Klassen-Daten oder die übergebene Lehrer-ID ungültig sind
	 */
	public static updateReihenfolge(klassenleitungen: List<number>, lehrerId: number, erhoehe: boolean): boolean {
		if (klassenleitungen.size() === 1) {
			return false;
		}
		const posLehrer: number = klassenleitungen.indexOf(lehrerId);
		if (posLehrer < 0) {
			throw new DeveloperNotificationException("Es wurde keine Klassenleitung mit der angegebenen Klassen- und Lehrer-ID gefunden.");
		}
		if (erhoehe) {
			if (posLehrer === 0) {
				return false;
			}
			const lehrerIdVorgaenger: number = klassenleitungen.get(posLehrer - 1).valueOf();
			klassenleitungen.set(posLehrer, lehrerIdVorgaenger);
			klassenleitungen.set(posLehrer - 1, lehrerId);
			return true;
		}
		if ((posLehrer + 1) >= klassenleitungen.size()) {
			return false;
		}
		const lehrerIdNachfolger: number = klassenleitungen.get(posLehrer + 1).valueOf();
		klassenleitungen.set(posLehrer, lehrerIdNachfolger);
		klassenleitungen.set(posLehrer + 1, lehrerId);
		return true;
	}
}
