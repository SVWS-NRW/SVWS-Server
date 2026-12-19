import { computed, ref, shallowRef } from "vue";

import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { UvSchuelerImportManager } from "@core/core/utils/uv/schueler/UvSchuelerImportManager";
import { UvSchuelerPlanvergleich } from "@core/core/utils/uv/schueler/UvSchuelerPlanvergleich";
import { UvSchuelerZielauswahl } from "@core/core/utils/uv/schueler/UvSchuelerZielauswahl";
import { UvManager } from "@core/core/utils/uv/UvManager";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashSet } from "@core/java/util/HashSet";
import type { List } from "@core/java/util/List";
import type { UvSchuelerImportVorschau } from "@ui/states/UvState";
import { TabManager } from "@ui/ui/nav/TabManager";

export interface Klassenoption {
	idKlasse: number | null;
	kuerzelNeueKlasse: string | null;
	idVorlagenklasse: number | null;
	vorlagenkonflikt: boolean;
	text: string;
	idsJahrgaengeErlaubt: List<number>;
}

type Vorschautab = "aktuell" | "abweichungen" | "fehlende" | "nicht-in-quelle";

export interface Vorschauzeile extends UvSchuelerPlanvergleich {
	statusLabel: string;
	uvJahrgang: JahrgangsDaten | null;
	vorgeschlagenerJahrgang: JahrgangsDaten | null;
	vorgeschlageneKlasse: string | null;
	uvKlasse: Klassenoption | null;
	entfernen: boolean;
	quelljahrgang: JahrgangsDaten | null;
	jahrgang: JahrgangsDaten | null | undefined;
	klasse: Klassenoption | null | undefined;
	uebernehmen: boolean;
}


/** Die Quelle bestimmt bei einem Jahreswechsel den ersten Zielabschnitt, sonst ist sie selbst das Ziel. */
export function quellabschnitteFuerPlan(alle: Iterable<Schuljahresabschnitt>, schuljahr: number): Schuljahresabschnitt[] {
	return [...alle].filter(a => a.schuljahr === schuljahr || (a.schuljahr === schuljahr - 1 && a.abschnitt === 2))
		.sort((a, b) => a.schuljahr === b.schuljahr ? b.abschnitt - a.abschnitt : b.schuljahr - a.schuljahr);
}

export type UvSchuelerImportVorschauManager = ReturnType<typeof erstelleVorschauManager>;

/** Hält die Vorschau eines Abgleichs getrennt von den gespeicherten UV-Daten. */
export function erstelleVorschauManager(uvManager: UvManager, ergebnis: UvSchuelerImportVorschau, schuljahr: number) {
	const { jahrgaenge, statusText, klassenoptionen, zeilen } = erstelleVorschau(uvManager, ergebnis, schuljahr);
	const tabs = [
		{ name: "aktuell", text: "Aktuell" },
		{ name: "abweichungen", text: "Abweichungen" },
		{ name: "fehlende", text: "Fehlende" },
		{ name: "nicht-in-quelle", text: "Nicht in der Quelle" },
	] satisfies { name: Vorschautab; text: string }[];
	const zeilenNachTab = new Map<string, Vorschauzeile[]>(tabs.map(({ name }) => [name, zeilen.value.filter(eintrag => istInTab(eintrag, name))]));
	const sichtbareTabs = tabs.filter(tab => (zeilenNachTab.get(tab.name)?.length ?? 0) > 0);
	const tabManager = new TabManager(sichtbareTabs, sichtbareTabs[0] ?? tabs[0], async tab => {
		if (tab.name !== tabManager.tab.name) {
			filterQuellklassen.value = [];
			filterZielklassen.value = [];
			nurUngueltige.value = false;
			nurKlaerungsfaelle.value = false;
		}
	});
	const namensspalten = [
		{ feld: "nachname", text: "Nachname" },
		{ feld: "vorname", text: "Vorname" },
	] as const;
	type Sortierfeld = typeof namensspalten[number]["feld"];
	const sortierfeld = ref<Sortierfeld>("nachname");
	const aufsteigend = ref(true);
	const namensvergleich = new Intl.Collator("de");
	const aktiverTab = computed(() => tabManager.tab.name);
	const istBearbeitungsTab = computed(() => aktiverTab.value === "abweichungen" || aktiverTab.value === "fehlende");
	const zeigtLoeschspalte = computed(() => aktiverTab.value !== "fehlende");
	const nurKlaerungsfaelle = ref(false);
	const abschlussAusblenden = ref(true);
	// Abschluss, Abgang und Ehemalige sind nicht wählbar. Ohne Auswahl sind alle Status sichtbar.
	const statusOptionen = SchuelerStatus.values().filter(status => status !== SchuelerStatus.ABSCHLUSS
		&& status !== SchuelerStatus.ABGANG && status !== SchuelerStatus.EHEMALIGE);
	const filterStatus = shallowRef([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN]);
	const filterQuellklassen = ref<string[]>([]);
	const filterQuelljahrgaenge = ref<JahrgangsDaten[]>([]);
	const filterZieljahrgaenge = ref<JahrgangsDaten[]>([]);
	const filterZielklassen = ref<string[]>([]);
	const suchtext = ref<string | null>(null);

	const nurUngueltige = ref(false);
	const tabZeilen = computed(() => zeilenNachTab.get(aktiverTab.value) ?? []);
	const klassenNachJahrgang = new Map(jahrgaenge.map(jahrgang => [
		jahrgang.id, klassenoptionen.filter(klasse => passtZumZieljahrgang(klasse, jahrgang.id)),
	]));

	function quellklasse(eintrag: Vorschauzeile) {
		return aktiverTab.value === "abweichungen" ? eintrag.vorgeschlageneKlasse : eintrag.quellklasse;
	}

	function zielklasse(eintrag: Vorschauzeile) {
		return (istBearbeitungsTab.value ? eintrag.klasse : eintrag.uvKlasse)?.text;
	}

	function klassenImTab(leseKlasse: (eintrag: Vorschauzeile) => string | null | undefined) {
		const klassen = tabZeilen.value.map(leseKlasse).filter((text): text is string => text !== undefined && text !== null && text !== "");
		return [...new Set(klassen)].sort((a, b) => a.localeCompare(b, "de", { numeric: true }));
	}

	const quellklassen = computed(() => klassenImTab(quellklasse));
	const zielklassen = computed(() => klassenImTab(zielklasse));
	const hatKlaerungsfaelle = computed(() => istBearbeitungsTab.value && tabZeilen.value.some(eintrag => eintrag.klaerungsfall));
	const sichtbareVorschlaege = computed(() => {
		const suchbegriffe = suchtext.value?.toLocaleLowerCase().split(/[\s,]+/).filter(begriff => begriff.length > 0) ?? [];
		const sucheNachId = suchbegriffe.length === 1 && /^\d+$/.test(suchbegriffe[0]);
		const statusIds = new Set(filterStatus.value.map(status => status.daten(schuljahr)?.id));
		const quelljahrgangIds = new Set(filterQuelljahrgaenge.value.map(jahrgang => jahrgang.id));
		const zieljahrgangIds = new Set(filterZieljahrgaenge.value.map(jahrgang => jahrgang.id));
		const name = aktiverTab.value;
		const gefiltert = tabZeilen.value.filter(eintrag => {
			if (nurUngueltige.value && !ungueltigeIds.value.has(eintrag.idSchueler)) {
				return false;
			}
			if ((name === "fehlende" && abschlussAusblenden.value && eintrag.abschluss)
				|| (hatKlaerungsfaelle.value && nurKlaerungsfaelle.value && !eintrag.klaerungsfall)) {
				return false;
			}
			const bisherigerJahrgang = name === "abweichungen" ? eintrag.vorgeschlagenerJahrgang : eintrag.quelljahrgang;
			const neuerJahrgang = istBearbeitungsTab.value ? eintrag.jahrgang : eintrag.uvJahrgang;
			return (sucheNachId ? String(eintrag.idSchueler).includes(suchbegriffe[0]) : passtZumNamen(eintrag, suchbegriffe))
				&& (statusIds.size === 0 || statusIds.has(eintrag.status))
				&& (filterQuellklassen.value.length === 0 || filterQuellklassen.value.includes(quellklasse(eintrag) ?? ""))
				&& (quelljahrgangIds.size === 0 || quelljahrgangIds.has(bisherigerJahrgang?.id ?? -1))
				&& (zieljahrgangIds.size === 0 || zieljahrgangIds.has(neuerJahrgang?.id ?? -1))
				&& (filterZielklassen.value.length === 0 || filterZielklassen.value.includes(zielklasse(eintrag) ?? ""));
		});
		const feld = sortierfeld.value;
		const zweitesFeld = feld === "nachname" ? "vorname" : "nachname";
		const richtung = aufsteigend.value ? 1 : -1;
		return gefiltert.sort((a, b) => {
			const vergleich = namensvergleich.compare(a[feld], b[feld]);
			return richtung * (vergleich === 0 ? namensvergleich.compare(a[zweitesFeld], b[zweitesFeld]) : vergleich);
		});
	});
	const zurUebernahmeWaehlbareZeilen = computed(() => sichtbareVorschlaege.value.filter(eintrag => !eintrag.entfernen));
	const alleZurUebernahmeMarkiert = computed(() => zurUebernahmeWaehlbareZeilen.value.length > 0
		&& zurUebernahmeWaehlbareZeilen.value.every(eintrag => eintrag.uebernehmen));
	const teilweiseZurUebernahmeMarkiert = computed(() => !alleZurUebernahmeMarkiert.value
		&& zurUebernahmeWaehlbareZeilen.value.some(eintrag => eintrag.uebernehmen));
	const alleZumEntfernenMarkiert = computed(() => sichtbareVorschlaege.value.length > 0
		&& sichtbareVorschlaege.value.every(eintrag => eintrag.entfernen));
	const teilweiseZumEntfernenMarkiert = computed(() => !alleZumEntfernenMarkiert.value
		&& sichtbareVorschlaege.value.some(eintrag => eintrag.entfernen));
	const ausgewaehlteEintraege = computed(() => zeilen.value.filter(eintrag => !eintrag.entfernen && (eintrag.uebernehmen || hatUvAenderung(eintrag))));
	const zuEntfernendeEintraege = computed(() => zeilen.value.filter(eintrag => eintrag.imPlan && eintrag.entfernen));

	const ungueltigeEintraege = computed(() => ausgewaehlteEintraege.value.filter(eintrag => !istZuordnungGueltig(eintrag)));
	const ungueltigeIds = computed(() => new Set(ungueltigeEintraege.value.map(eintrag => eintrag.idSchueler)));
	const kannUebernehmen = computed(() => (ausgewaehlteEintraege.value.length > 0 || zuEntfernendeEintraege.value.length > 0)
		&& ungueltigeEintraege.value.length === 0);

	async function zeigeUngueltige() {
		const eintrag = ungueltigeEintraege.value.at(0);
		if (eintrag === undefined) {
			return;
		}
		const tab = sichtbareTabs.find(t => t.name === (eintrag.imPlan ? "abweichungen" : "fehlende"));
		if (tab === undefined) {
			return;
		}
		await tabManager.setTab(tab);
		suchtext.value = null;
		filterStatus.value = [];
		filterQuellklassen.value = [];
		filterQuelljahrgaenge.value = [];
		filterZielklassen.value = [];
		filterZieljahrgaenge.value = [];
		abschlussAusblenden.value = false;
		nurKlaerungsfaelle.value = false;
		nurUngueltige.value = true;
	}

	function markiereAlleZurUebernahme(uebernehmen: boolean) {
		for (const eintrag of zurUebernahmeWaehlbareZeilen.value) {
			eintrag.uebernehmen = uebernehmen;
		}
	}

	function markiereAlleZumEntfernen(entfernen: boolean) {
		for (const eintrag of sichtbareVorschlaege.value) {
			markiereZumEntfernen(eintrag, entfernen);
		}
	}

	function markiereZumEntfernen(eintrag: Vorschauzeile, entfernen: boolean) {
		eintrag.entfernen = entfernen;
		if (entfernen) {
			eintrag.uebernehmen = false;
		}
	}

	function sortiereNach(feld: Sortierfeld) {
		aufsteigend.value = sortierfeld.value === feld ? !aufsteigend.value : true;
		sortierfeld.value = feld;
	}

	function istInTab(eintrag: Vorschauzeile, tab: Vorschautab): boolean {
		switch (tab) {
			case "aktuell":
				return eintrag.imPlan;
			case "abweichungen":
				return eintrag.abweichung;
			case "fehlende":
				return !eintrag.imPlan;
			case "nicht-in-quelle":
				return eintrag.imPlan && !eintrag.inQuelle;
		}
	}

	// Nur automatisch entfernte Klassen dürfen bei einem passenden Jahrgang wiederhergestellt werden.
	const zurueckgestellteKlassen = new WeakMap<Vorschauzeile, Klassenoption>();

	function setzeZielklasse(eintrag: Vorschauzeile, klasse: Klassenoption | null | undefined) {
		zurueckgestellteKlassen.delete(eintrag);
		eintrag.klasse = klasse;
	}

	function setzeZieljahrgang(eintrag: Vorschauzeile, jahrgang: JahrgangsDaten | null | undefined) {
		eintrag.jahrgang = jahrgang;
		const klasse = eintrag.klasse ?? zurueckgestellteKlassen.get(eintrag);
		if (klasse === undefined) {
			return;
		}
		if (jahrgang && passtZumZieljahrgang(klasse, jahrgang.id)) {
			setzeZielklasse(eintrag, klasse);
		} else {
			zurueckgestellteKlassen.set(eintrag, klasse);
			eintrag.klasse = null;
		}
	}

	return {
		idZielplan: ergebnis.idZielplan,
		tabManager, zeilenNachTab, aktiverTab, istBearbeitungsTab, zeigtLoeschspalte, sichtbareVorschlaege,
		namensspalten, sortierfeld, aufsteigend, sortiereNach, jahrgaenge, klassenNachJahrgang,
		statusOptionen, statusText, filterStatus, filterQuellklassen, filterQuelljahrgaenge, filterZielklassen, filterZieljahrgaenge,
		quellklassen, zielklassen, suchtext, nurKlaerungsfaelle, hatKlaerungsfaelle, abschlussAusblenden, nurUngueltige,
		alleZurUebernahmeMarkiert, teilweiseZurUebernahmeMarkiert, markiereAlleZurUebernahme, zurUebernahmeWaehlbareZeilen,
		alleZumEntfernenMarkiert, teilweiseZumEntfernenMarkiert, markiereAlleZumEntfernen, markiereZumEntfernen,
		setzeZieljahrgang, setzeZielklasse, istZuordnungGueltig, hatUvAenderung, ausgewaehlteEintraege, zuEntfernendeEintraege,
		ungueltigeEintraege, zeigeUngueltige, kannUebernehmen,
		erstelleAuftrag: () => UvSchuelerImportManager.erstelleSyncAuftrag(ergebnis.idZielplan, ergebnis.idZielabschnitt,
			ArrayList.of(...ausgewaehlteEintraege.value.map(leseZielauswahl)),
			ArrayList.of(...zuEntfernendeEintraege.value.map(eintrag => eintrag.idSchueler))),
	};
}

/** Bereitet die Ausgangsdaten einmalig vor. Nachträgliche Eingaben ändern die Tab-Zugehörigkeit nicht. */
function erstelleVorschau(uvManager: UvManager, ergebnis: UvSchuelerImportVorschau, schuljahr: number) {
	const plan = uvManager.planungsabschnittGetByIdOrException(ergebnis.idZielplan);
	const jahrgaenge = [...uvManager.jahrgangsdatenGetMenge()];
	const statusText = (status: SchuelerStatus) => status.daten(schuljahr)?.text ?? "—";
	const planKlassen = [...uvManager.klasseGetMengeByPlanungsabschnitt(plan)];
	const idsZielklassen = new Set(planKlassen.filter(klasse => klasse.idSchuljahresabschnitt === ergebnis.idZielabschnitt).map(klasse => klasse.id));
	const alleKlassen: Klassenoption[] = planKlassen
		.map(klasse => {
			const gruppe = uvManager.schuelergruppeGetByKlasse(klasse);
			return {
				idKlasse: klasse.id,
				kuerzelNeueKlasse: null,
				idVorlagenklasse: null,
				vorlagenkonflikt: false,
				text: klasse.kuerzel,
				idsJahrgaengeErlaubt: gruppe.idsJahrgaengeErlaubt,
			};
		});
	const vorlagenkonflikte = new HashSet<string>();
	const vorschlaege = UvSchuelerImportManager.erstelleKlassenvorschlaege(
		ergebnis.idZielabschnitt, ArrayList.of(...ergebnis.planvergleiche), vorlagenkonflikte
	);
	const neueKlassen = new Map<string, Klassenoption>();
	for (const klasse of vorschlaege) {
		const schluessel = UvManager.normalisiereKlassenkuerzel(klasse.kuerzel);
		neueKlassen.set(schluessel, {
			idKlasse: null,
			kuerzelNeueKlasse: klasse.kuerzel,
			idVorlagenklasse: klasse.idVorlagenklasse,
			vorlagenkonflikt: vorlagenkonflikte.contains(schluessel),
			text: `${klasse.kuerzel} (neu)`,
			idsJahrgaengeErlaubt: klasse.idsJahrgaengeErlaubt,
		});
	}
	const klassenoptionen = [...alleKlassen.filter(klasse => klasse.idKlasse !== null && idsZielklassen.has(klasse.idKlasse)), ...neueKlassen.values()];
	const jahrgangById = new Map(jahrgaenge.map(jahrgang => [jahrgang.id, jahrgang]));
	const klasseById = new Map(alleKlassen.map(klasse => [klasse.idKlasse, klasse]));
	const statusLabels = new Map(SchuelerStatus.values().map(status => [
		status.daten(schuljahr)?.id, status === SchuelerStatus.AKTIV ? "" : statusText(status),
	]));
	const zeilen = ref(ergebnis.planvergleiche.map((eintrag): Vorschauzeile => {
		const uvJahrgang = jahrgangById.get(eintrag.idUvJahrgang ?? -1) ?? null;
		const uvKlasse = klasseById.get(eintrag.idUvKlasse) ?? null;
		const quelljahrgang = jahrgangById.get(eintrag.idQuelljahrgang ?? -1) ?? null;
		const jahrgang = jahrgangById.get(eintrag.idZieljahrgang ?? -1) ?? null;
		const zielklasse = eintrag.neueKlasse && eintrag.zielklasse !== null
			? neueKlassen.get(UvManager.normalisiereKlassenkuerzel(eintrag.zielklasse)) : klasseById.get(eintrag.idZielklasse);
		const passendeZielklasse = zielklasse && jahrgang !== null && passtZumZieljahrgang(zielklasse, jahrgang.id) ? zielklasse : null;
		const zeile: Vorschauzeile = Object.assign(new UvSchuelerPlanvergleich(), eintrag, {
			statusLabel: statusLabels.get(eintrag.status) ?? "",
			uvJahrgang,
			uvKlasse,
			quelljahrgang,
			vorgeschlagenerJahrgang: jahrgang,
			vorgeschlageneKlasse: zielklasse?.text ?? eintrag.zielklasse,
			jahrgang: eintrag.imPlan ? uvJahrgang : jahrgang,
			klasse: eintrag.imPlan ? uvKlasse : passendeZielklasse,
			entfernen: false,
			uebernehmen: !eintrag.imPlan && !eintrag.abschluss && !eintrag.klaerungsfall && jahrgang !== null,
		});
		// Ein ursprünglicher Klärungsfall bleibt auch nach einer gültigen Korrektur erkennbar.
		zeile.klaerungsfall ||= !istZuordnungGueltig(zeile);
		return zeile;
	}));

	return { jahrgaenge, statusText, klassenoptionen, zeilen };
}

/** Jeder Suchbegriff muss unabhängig von der Eingabereihenfolge in einem der beiden Namen vorkommen. */
function passtZumNamen(eintrag: Vorschauzeile, suchbegriffe: string[]): boolean {
	if (suchbegriffe.length === 0) {
		return true;
	}
	const vorname = eintrag.vorname.toLocaleLowerCase();
	const nachname = eintrag.nachname.toLocaleLowerCase();
	return suchbegriffe.every(begriff => vorname.includes(begriff) || nachname.includes(begriff));
}

function passtZumZieljahrgang(klasse: Klassenoption, idJahrgang: number): boolean {
	return UvManager.istJahrgangInSchuelergruppeZulaessig(klasse.idsJahrgaengeErlaubt, idJahrgang);
}

/** Liest die aktuelle Auswahl aus den Dropdowns, ohne den ursprünglichen Vorschlag zu ändern. */
function leseZielauswahl(eintrag: Vorschauzeile): UvSchuelerZielauswahl {
	const auswahl = new UvSchuelerZielauswahl();
	auswahl.idSchueler = eintrag.idSchueler;
	auswahl.imPlan = eintrag.imPlan;
	auswahl.idJahrgang = eintrag.jahrgang?.id ?? null;
	if (eintrag.klasse) {
		auswahl.idKlasse = eintrag.klasse.idKlasse;
		auswahl.kuerzelNeueKlasse = eintrag.klasse.kuerzelNeueKlasse;
		auswahl.idVorlagenklasse = eintrag.klasse.idVorlagenklasse;
		auswahl.idsJahrgaengeErlaubt = eintrag.klasse.idsJahrgaengeErlaubt;
	}
	return auswahl;
}

function hatUvAenderung(eintrag: Vorschauzeile): boolean {
	return eintrag.abweichung && leseZielauswahl(eintrag).hatUvAenderung(eintrag);
}

function istZuordnungGueltig(eintrag: Vorschauzeile): boolean {
	return leseZielauswahl(eintrag).istGueltig();
}
