import { computed } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { Fach } from "@core/asd/types/fach/Fach";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { Note } from "@core/asd/types/Note";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { List } from "@core/java/util/List";
import { ModelProxy } from "@ui/model/ModelProxy";

import type { SchuelerLernabschnitteState } from "~/states/schueler/SchuelerLernabschnitteState";

export class SchuelerLeistungsdatenModelProxy extends ModelProxy<SchuelerLeistungsdaten> {

	private readonly lernabschnitte: () => SchuelerLernabschnitteState;
	private readonly schuljahr: () => number;

	constructor(
		data: () => SchuelerLeistungsdaten,
		lernabschnitte: () => SchuelerLernabschnitteState,
		schuljahr: () => number,
		patchLeistung?: (data: Partial<SchuelerLeistungsdaten>) => Promise<boolean>
	) {
		const listOfAutopatchProps: Iterable<keyof SchuelerLeistungsdaten> = ['lehrerID', 'note', 'noteQuartal', 'wochenstunden'];
		super({ data, patch: patchLeistung, listOfAutopatchProps });
		this.lernabschnitte = lernabschnitte;
		this.schuljahr = schuljahr;

		this.validate();
	}

	fach = computed<FachDaten | undefined>({
		get: () => this.lernabschnitte().getFachByLeistung(this.proxy.id) ?? undefined,
		set: (value: FachDaten | undefined) => void this.patchFach(value, this.proxy),
	});

	kurs = computed<KursDaten | undefined>({
		get: () => this.lernabschnitte().getKursByLeistungOrNull(this.proxy.id) ?? undefined,
		set: (value: KursDaten | undefined) => void this.patchKurs(value, this.proxy),
	});

	kursart = computed<ZulaessigeKursart | undefined>({
		get: () => (this.proxy.kursart === null) ? ZulaessigeKursart.PUK : ZulaessigeKursart.data().getWertByKuerzel(this.proxy.kursart) ?? undefined,
		set: (value: ZulaessigeKursart | undefined) => void this.patchKursart(value, this.proxy),
	});

	lehrer = computed<LehrerListeEintrag | undefined>({
		get: () => this.lernabschnitte().getLehrerByLeistungOrNull(this.proxy.id) ?? undefined,
		set: (value: LehrerListeEintrag | undefined) => this.proxy.lehrerID = value?.id ?? null,
	});

	noteQuartal = computed<Note | undefined>({
		get: () => {
			const note = Note.fromKuerzel(this.proxy.noteQuartal);
			return (note !== Note.KEINE) ? note : undefined;
		},
		set: (value: Note | undefined) => this.proxy.noteQuartal = value?.daten(this.schuljahr())?.kuerzel ?? null,
	});

	noteHalbjahr = computed<Note | undefined>({
		get: () => {
			const note = Note.fromKuerzel(this.proxy.note);
			return (note !== Note.KEINE) ? note : undefined;
		},
		set: (value: Note | undefined) => this.proxy.note = value?.daten(this.schuljahr())?.kuerzel ?? null,
	});

	patchFach = async (fach: FachDaten | undefined, leistung: SchuelerLeistungsdaten) => {
		// Fach-Eintrag bei den Leistungsdaten wird entfernt
		if (fach === undefined) {
			this.proxy.fachID = -1;
			this.proxy.kursID = null;
			await this.patch();
			return;
		}

		// Spezialfälle
		const asdFach: Fach = Fach.getBySchluesselOrDefault(fach.kuerzelStatistik);
		if (asdFach === Fach.VX) { // Speziallfall Gymnasiale Oberstufe - Vertiefungsfach
			this.proxy.kursart = ZulaessigeKursart.VTF.daten(this.schuljahr())?.kuerzel ?? null;
		} else if (asdFach === Fach.PX) { // Speziallfall Gymnasiale Oberstufe - Projektkursfach
			this.proxy.kursart = ZulaessigeKursart.PJK.daten(this.schuljahr())?.kuerzel ?? null;
		} else { // Allgemeiner Fall: Entfernen des Kurses und setzen einer speziellen Kursart, wenn die kursart der Leistung null ist
			let kursart = (leistung.kursart === null) ? null : ZulaessigeKursart.data().getWertByKuerzel(leistung.kursart);
			kursart ??= ZulaessigeKursart.PUK;
			this.proxy.kursart = kursart.daten(this.schuljahr())?.kuerzel ?? null;
		}

		this.proxy.fachID = fach.id;
		this.proxy.kursID = null;
		await this.patch();
	};

	patchKursart = async (kursart: ZulaessigeKursart | undefined, leistung: SchuelerLeistungsdaten) => {
		this.proxy.kursart = kursart?.daten(this.schuljahr())?.kuerzel ?? null;
		if ((kursart === ZulaessigeKursart.GKM) || (kursart === ZulaessigeKursart.GKS) || (kursart === ZulaessigeKursart.EFSP)) {
			this.proxy.abifach = null;
		} else if (kursart === ZulaessigeKursart.LK1) {
			this.proxy.abifach = 1;
		} else if (kursart === ZulaessigeKursart.LK2) {
			this.proxy.abifach = 2;
		} else if (kursart === ZulaessigeKursart.AB3) {
			this.proxy.abifach = 3;
		} else if (kursart === ZulaessigeKursart.AB4) {
			this.proxy.abifach = 4;
		} else if (kursart === ZulaessigeKursart.AB5) {
			this.proxy.abifach = 5;
		}
		await this.patch();
	};

	patchKurs = async (kurs: KursDaten | undefined, leistung: SchuelerLeistungsdaten) => {
		if (kurs === undefined) {
			this.proxy.kursID = null;
			this.proxy.kursart = ZulaessigeKursart.PUK.daten(this.schuljahr())?.kuerzel ?? null;
			this.proxy.abifach = null;
			await this.patch();
			return;
		}

		const aenderungen: Partial<SchuelerLeistungsdaten> = { kursID: kurs.id, lehrerID: kurs.idLehrer };
		const kursart = (leistung.kursart === null) ? ZulaessigeKursart.PUK : ZulaessigeKursart.data().getWertByKuerzel(leistung.kursart);
		if (kurs.kursartAllg !== kursart?.daten(this.schuljahr())?.kuerzelAllg) {
			const { kursart, abifach } = this.bestimmeKursartUndAbifach(kurs, leistung);
			aenderungen.kursart = kursart?.daten(this.schuljahr())?.kuerzel ?? null;
			aenderungen.abifach = abifach;
		}
		aenderungen.wochenstunden = kurs.wochenstunden;

		// Die Änderungen werden gemeinsam übernommen. Einzeln über den Proxy gesetzt, würden die Autopatch-Attribute (Lehrer,
		// Wochenstunden) jeweils einen eigenen, unvollständigen Patch auslösen.
		const geaendert: Partial<SchuelerLeistungsdaten> = {};
		for (const key of Object.keys(aenderungen) as Array<keyof SchuelerLeistungsdaten>) {
			if (this.proxy[key] !== aenderungen[key]) {
				Object.assign(geaendert, { [key]: aenderungen[key] });
			}
		}
		await this.applyToPending(geaendert);
	};

	bestimmeKursartUndAbifach = (kurs: KursDaten, leistung: SchuelerLeistungsdaten) => {
		const kursarten: List<ZulaessigeKursart> = ZulaessigeKursart.getByAllgemeinerKursart(this.schuljahr(), kurs.kursartAllg);
		let kursart: ZulaessigeKursart | null;
		let abifach: number | null = leistung.abifach;

		if (kurs.kursartAllg === ZulaessigeKursart.E.daten(this.schuljahr())?.kuerzel) { // Speziallfall Gesamtschule E-Kurs
			kursart = ZulaessigeKursart.E;
		} else if (kurs.kursartAllg === ZulaessigeKursart.G.daten(this.schuljahr())?.kuerzel) { // Speziallfall Gesamtschule G-Kurs
			kursart = ZulaessigeKursart.G;
		} else if (kurs.kursartAllg === ZulaessigeKursart.E.daten(this.schuljahr())?.kuerzelAllg) { // Spezialfall Gesamtschule DK-Kurs -> nehme G als Default
			kursart = ZulaessigeKursart.G;
		} else if (kurs.kursartAllg === ZulaessigeKursart.GKM.daten(this.schuljahr())?.kuerzelAllg) { // Spezialfall Gymnasiale Oberstufe GK -> Berücksichtige Abiturfach, Default GKM
			kursart = ZulaessigeKursart.GKM;
			if ((leistung.abifach === 1) || (leistung.abifach === 2)) {
				abifach = null;
			}
			if (leistung.abifach === 3) {
				kursart = ZulaessigeKursart.AB3;
			} else if (leistung.abifach === 4) {
				kursart = ZulaessigeKursart.AB4;
			}
		} else if (kurs.kursartAllg === ZulaessigeKursart.LK1.daten(this.schuljahr())?.kuerzelAllg) { // Spezialfall Gymnasiale Oberstufe LK -> Berücksichtige Abiturfach, Default LK1
			// TODO Prüfen, ob das Fach für LK1 zulässig ist -> wenn nicht immer LK2, ansonsten prüfen, ob LK1 bereits bei den Lernabschnittsdaten zugeordnet ist und LK2 nicht. Ist dies der Fall -> LK2, sonst LK1
			// Die Kursart LK1 bedeutet Abiturfach 1, die Kursart LK2 Abiturfach 2
			kursart = (leistung.abifach === 2) ? ZulaessigeKursart.LK2 : ZulaessigeKursart.LK1;
			abifach = (kursart === ZulaessigeKursart.LK2) ? 2 : 1;
		} else {
			kursart = kursarten.isEmpty() ? null : kursarten.get(0);
		}
		return { kursart, abifach };
	};
}
