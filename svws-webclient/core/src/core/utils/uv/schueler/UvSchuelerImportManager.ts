import { JavaObject } from '../../../../java/lang/JavaObject';
import { KlassenDaten } from '../../../../asd/data/klassen/KlassenDaten';
import { UvSchuelergruppe } from '../../../../core/data/uv/UvSchuelergruppe';
import { SchuelerListeEintrag } from '../../../../core/data/schueler/SchuelerListeEintrag';
import { SchuelerStatusKatalogEintrag } from '../../../../asd/data/schueler/SchuelerStatusKatalogEintrag';
import type { JavaSet } from '../../../../java/util/JavaSet';
import { HashMap } from '../../../../java/util/HashMap';
import { ArrayList } from '../../../../java/util/ArrayList';
import { JahrgangsDaten } from '../../../../core/data/jahrgang/JahrgangsDaten';
import { JavaString } from '../../../../java/lang/JavaString';
import { DeveloperNotificationException } from '../../../../core/exceptions/DeveloperNotificationException';
import { SchuelerStatus } from '../../../../asd/types/schueler/SchuelerStatus';
import type { List } from '../../../../java/util/List';
import { UvSchuelerSyncZielzuordnung } from '../../../../core/data/uv/schueler/UvSchuelerSyncZielzuordnung';
import { UvSchuelerSyncKlassenanlage } from '../../../../core/data/uv/schueler/UvSchuelerSyncKlassenanlage';
import { Versetzungsvermerk } from '../../../../asd/types/schueler/Versetzungsvermerk';
import { HashSet } from '../../../../java/util/HashSet';
import { UvSchuelerZielauswahl } from '../../../../core/utils/uv/schueler/UvSchuelerZielauswahl';
import { UvPlanungsabschnitt } from '../../../../core/data/uv/UvPlanungsabschnitt';
import { UvSchuelerPlanvergleich } from '../../../../core/utils/uv/schueler/UvSchuelerPlanvergleich';
import { UvSchuelerImportEingabe } from '../../../../core/utils/uv/schueler/UvSchuelerImportEingabe';
import { UvSchuelerSyncAenderungen } from '../../../../core/data/uv/schueler/UvSchuelerSyncAenderungen';
import { SchuelerLernabschnittsdatenMinimal } from '../../../../asd/data/schueler/SchuelerLernabschnittsdatenMinimal';
import { UvManager } from '../../../../core/utils/uv/UvManager';
import { KlassenDatenMinimal } from '../../../../asd/data/klassen/KlassenDatenMinimal';
import { UvKlasse } from '../../../../core/data/uv/UvKlasse';
import { Class } from '../../../../java/lang/Class';
import type { JavaMap } from '../../../../java/util/JavaMap';
import { Schuljahresabschnitt } from '../../../../asd/data/schule/Schuljahresabschnitt';

export class UvSchuelerImportManager extends JavaObject {

	private readonly uv: UvManager;

	private readonly idPlan: number;

	private readonly idQuelle: number;

	private readonly aktiv: SchuelerStatusKatalogEintrag | null;

	private readonly jahrgaenge: JavaMap<number, JahrgangsDaten> = new HashMap<number, JahrgangsDaten>();

	private readonly quelle: JavaMap<number, SchuelerLernabschnittsdatenMinimal> = new HashMap<number, SchuelerLernabschnittsdatenMinimal>();

	private readonly ziel: JavaMap<number, SchuelerLernabschnittsdatenMinimal> = new HashMap<number, SchuelerLernabschnittsdatenMinimal>();

	private readonly quellklassen: JavaMap<number, KlassenDaten> = new HashMap<number, KlassenDaten>();

	private readonly zielklassen: JavaMap<number, KlassenDatenMinimal> = new HashMap<number, KlassenDatenMinimal>();

	private readonly vorlagen: JavaMap<string, KlassenDatenMinimal> = new HashMap<string, KlassenDatenMinimal>();

	private readonly planklassen: JavaMap<string, UvKlasse> = new HashMap<string, UvKlasse>();

	private readonly mehrdeutigeKuerzel: JavaSet<string> = new HashSet<string>();

	/**
	 * Vergleich aller Schüler aus Quellabschnitt und Zielplan.
	 */
	public readonly planvergleiche: List<UvSchuelerPlanvergleich> = new ArrayList<UvSchuelerPlanvergleich>();


	/**
	 * Berechnet die Vorschläge für einen Schülerimport ohne Änderungen am Zielplan.
	 *
	 * @param uv          die UV-Daten
	 * @param plan        der Zielplan
	 * @param abschnitt   der Quellabschnitt
	 * @param eingabe     geladene Daten und Einstellungen für diesen Import
	 */
	public constructor(uv: UvManager, plan: UvPlanungsabschnitt, abschnitt: Schuljahresabschnitt, eingabe: UvSchuelerImportEingabe) {
		super();
		this.uv = uv;
		this.idPlan = plan.id;
		this.idQuelle = abschnitt.id;
		this.aktiv = SchuelerStatus.AKTIV.daten(abschnitt.schuljahr);
		for (const jahrgang of uv.jahrgangsdatenGetMenge()) {
			this.jahrgaenge.put(jahrgang.id, jahrgang);
		}
		for (const klasse of uv.klasseGetMengeByPlanungsabschnitt(plan)) {
			if (klasse.idSchuljahresabschnitt === eingabe.idZielabschnitt) {
				const key: string = UvManager.normalisiereKlassenkuerzel(klasse.kuerzel);
				if (this.planklassen.put(key, klasse) !== null) {
					this.mehrdeutigeKuerzel.add(key);
				}
			}
		}
		for (const daten of eingabe.lernabschnitte) {
			if (daten.wechselNr === 0) {
				this.quelle.put(daten.schuelerID, daten);
			}
		}
		for (const daten of eingabe.zielabschnitte) {
			if (daten.wechselNr === 0) {
				this.ziel.put(daten.schuelerID, daten);
			}
		}
		for (const klasse of eingabe.quellklassen) {
			this.quellklassen.put(klasse.id, klasse);
		}
		for (const klasse of eingabe.folgeklassen) {
			this.zielklassen.put(klasse.id, klasse);
			if (klasse.kuerzel !== null) {
				this.vorlagen.put(UvManager.normalisiereKlassenkuerzel(klasse.kuerzel), klasse);
			}
		}
		this.berechneVorschlaege(eingabe);
		this.vergleicheMitPlan(plan, eingabe.klassenzuweisungenUebernehmen);
	}

	private vergleicheMitPlan(plan: UvPlanungsabschnitt, klassenUebernehmen: boolean): void {
		const nachSchueler: JavaMap<number, UvSchuelerPlanvergleich> = new HashMap<number, UvSchuelerPlanvergleich>();
		for (const vergleich of this.planvergleiche) {
			vergleich.inQuelle = true;
			nachSchueler.put(vergleich.idSchueler, vergleich);
		}
		for (const person of this.uv.planungsabschnittSchuelerGetMengeByPlanungsabschnitt(plan)) {
			let vergleich: UvSchuelerPlanvergleich | null = nachSchueler.get(person.idSchueler);
			if (vergleich === null) {
				vergleich = new UvSchuelerPlanvergleich();
				vergleich.idSchueler = person.idSchueler;
				vergleich.status = person.daten.status;
				vergleich.nachname = person.daten.nachname;
				vergleich.vorname = person.daten.vorname;
				vergleich.inQuelle = this.quelle.containsKey(person.idSchueler);
				this.planvergleiche.add(vergleich);
			} else
				if (!vergleich.abschluss) {
					vergleich.abweichung = vergleich.zielkonflikt || (vergleich.idZieljahrgang === null) || (vergleich.idZieljahrgang !== person.idJahrgang) || (klassenUebernehmen && this.weichtKlasseAb(vergleich, person.idKlasse));
				}
			vergleich.imPlan = true;
			vergleich.idUvJahrgang = person.idJahrgang;
			vergleich.idUvKlasse = person.idKlasse;
		}
	}

	private weichtKlasseAb(vergleich: UvSchuelerPlanvergleich, idKlasse: number | null): boolean {
		if (vergleich.idZielklasse !== null) {
			return !JavaObject.equalsTranspiler(vergleich.idZielklasse, (idKlasse));
		}
		if (vergleich.zielklasse !== null) {
			return true;
		}
		if (idKlasse === null) {
			return false;
		}
		const klasse: UvKlasse | null = this.uv.klasseGetByIdOrNull(idKlasse);
		if ((klasse === null) || (vergleich.idZieljahrgang === null)) {
			return true;
		}
		const gruppe: UvSchuelergruppe = this.uv.schuelergruppeGetByKlasse(klasse);
		return !UvManager.istJahrgangInSchuelergruppeZulaessig(gruppe.idsJahrgaengeErlaubt, vergleich.idZieljahrgang);
	}

	private berechneVorschlaege(eingabe: UvSchuelerImportEingabe): void {
		for (const person of eingabe.schueler) {
			const daten: SchuelerLernabschnittsdatenMinimal | null = this.quelle.get(person.id);
			if ((daten === null) && (person.idSchuljahresabschnittSchueler !== this.idQuelle)) {
				continue;
			}
			const vergleich: UvSchuelerPlanvergleich = this.erstelleVorschlag(person, daten, eingabe);
			this.pruefePlanklasse(vergleich, eingabe.createMissingKlassen);
			if (vergleich.neueKlasse) {
				vergleich.addHinweis("Zielklasse ist zur Neuanlage vorgesehen.");
			}
			this.planvergleiche.add(vergleich);
		}
	}

	private erstelleVorschlag(person: SchuelerListeEintrag, daten: SchuelerLernabschnittsdatenMinimal | null, eingabe: UvSchuelerImportEingabe): UvSchuelerPlanvergleich {
		const folgejahrgang: boolean = eingabe.folgejahrgang;
		const klassen: boolean = eingabe.klassenzuweisungenUebernehmen;
		const vergleich: UvSchuelerPlanvergleich = new UvSchuelerPlanvergleich();
		vergleich.idSchueler = person.id;
		vergleich.nachname = person.nachname;
		vergleich.vorname = person.vorname;
		vergleich.status = person.status;
		const klasse: KlassenDaten | null = (daten === null) ? null : this.quellklassen.get(daten.klassenID);
		vergleich.quellklasse = (klasse === null) ? null : klasse.kuerzel;
		vergleich.idQuelljahrgang = (daten === null) ? null : daten.jahrgangID;
		const eintrag: Versetzungsvermerk | null = (daten === null) ? null : Versetzungsvermerk.data().getWertByIDOrNull(daten.idVersetzungsvermerk);
		vergleich.abschluss = eintrag as unknown === Versetzungsvermerk.ABSCHLUSS as unknown;
		const individuell: boolean = folgejahrgang && eingabe.versetzungsvermerkeBeruecksichtigen;
		const vermerk: Versetzungsvermerk | null = individuell ? eintrag : null;
		const idFolgeklasse: number | null = (individuell && (daten !== null)) ? daten.folgeklassenID : null;
		const folgeklasse: KlassenDatenMinimal | null = this.zielklassen.get(idFolgeklasse);
		const verbleib: boolean = UvSchuelerImportManager.bleibtImJahrgang(vermerk);
		const vorversetzt: boolean = vermerk as unknown === Versetzungsvermerk.VORVERSETZT as unknown;
		vergleich.idZieljahrgang = (folgejahrgang) ? this.ermittleFolgejahrgang(vergleich.idQuelljahrgang, folgeklasse, verbleib, vorversetzt) : vergleich.idQuelljahrgang;
		if (klassen) {
			if ((folgeklasse !== null) && (folgeklasse.kuerzel !== null)) {
				vergleich.zielklasse = UvSchuelerImportManager.kuerzel(folgeklasse.kuerzel);
			} else
				if (!verbleib && !vorversetzt && (klasse !== null)) {
					vergleich.zielklasse = UvSchuelerImportManager.kuerzel(folgejahrgang ? klasse.kuerzelFolgeklasse : klasse.kuerzel);
				}
		}
		const zielklasse: KlassenDatenMinimal | null = this.uebernehmeZielabschnitt(vergleich, klassen);
		this.pruefeZuordnung(vergleich, daten, vorversetzt, klassen);
		if ((idFolgeklasse !== null) && (folgeklasse === null)) {
			vergleich.addZielkonflikt("Individuelle Folgeklasse nicht gefunden.");
		} else
			if (!vorversetzt && klassen && (vergleich.zielklasse === null)) {
				if (verbleib && (folgeklasse === null)) {
					vergleich.addKlaerungsfall("Der Versetzungsvermerk sieht einen Verbleib im Jahrgang vor. Eine individuelle Folgeklasse fehlt.");
				} else
					if (folgejahrgang && (klasse !== null) && (folgeklasse === null)) {
						vergleich.addKlaerungsfall("Für die bisherige Klasse ist keine Folgeklasse hinterlegt.");
					} else {
						vergleich.addKlaerungsfall("Zielklasse fehlt.");
					}
			}
		if (vergleich.zielklasse !== null) {
			vergleich.idVorlagenklasse = this.ermittleVorlage(vergleich.zielklasse, zielklasse, folgeklasse, klasse);
		}
		return vergleich;
	}

	private ermittleVorlage(kuerzel: string, zielklasse: KlassenDatenMinimal | null, folgeklasse: KlassenDatenMinimal | null, quellklasse: KlassenDaten | null): number | null {
		const schluessel: string = UvManager.normalisiereKlassenkuerzel(kuerzel);
		if (this.planklassen.containsKey(schluessel)) {
			return null;
		}
		if (zielklasse !== null) {
			return zielklasse.id;
		}
		if (folgeklasse !== null) {
			return folgeklasse.id;
		}
		const vorlage: KlassenDatenMinimal | null = this.vorlagen.get(schluessel);
		if (vorlage !== null) {
			return vorlage.id;
		}
		return (quellklasse === null) ? null : quellklasse.id;
	}

	private pruefeZuordnung(vergleich: UvSchuelerPlanvergleich, daten: SchuelerLernabschnittsdatenMinimal | null, vorversetzt: boolean, klassen: boolean): void {
		const jahrgangFehlt: boolean = (vergleich.idZieljahrgang === null) || !this.jahrgaenge.containsKey(vergleich.idZieljahrgang);
		if (vorversetzt && (jahrgangFehlt || (klassen && (vergleich.zielklasse === null)))) {
			vergleich.addZielkonflikt("Vorversetzung ohne eindeutige Zielzuordnung. Bitte das Ziel prüfen.");
		}
		if (!vergleich.abschluss && ((this.aktiv === null) || (vergleich.status !== this.aktiv.id)) && (this.uv.planungsabschnittSchuelerGetByIdOrNull(this.idPlan, vergleich.idSchueler) === null)) {
			vergleich.addKlaerungsfall("Der Schüler hat keinen aktiven Status.");
		}
		if (daten === null) {
			vergleich.addKlaerungsfall("Kein aktueller Lernabschnitt in der Quelle.");
		} else
			if (!vorversetzt && jahrgangFehlt) {
				vergleich.addKlaerungsfall("Zieljahrgang fehlt.");
			}
	}

	private static kuerzel(wert: string | null): string | null {
		return ((wert === null) || JavaString.isEmpty(wert.trim())) ? null : wert.trim();
	}

	private static bleibtImJahrgang(vermerk: Versetzungsvermerk | null): boolean {
		return (vermerk as unknown === Versetzungsvermerk.FREIWILLIG_ZURUECK as unknown) || (vermerk as unknown === Versetzungsvermerk.NICHT_VERSETZT as unknown) || (vermerk as unknown === Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG as unknown) || (vermerk as unknown === Versetzungsvermerk.VERBLEIB_SCHULEINGANGSPHASE as unknown) || (vermerk as unknown === Versetzungsvermerk.VERBLEIB_STUFE as unknown);
	}

	private ermittleFolgejahrgang(idQuelleJahrgang: number | null, klasse: KlassenDatenMinimal | null, verbleib: boolean, vorversetzt: boolean): number | null {
		if ((klasse !== null) && (klasse.idJahrgang !== null)) {
			return klasse.idJahrgang;
		}
		if (verbleib) {
			return idQuelleJahrgang;
		}
		const jahrgang: JahrgangsDaten | null = this.jahrgaenge.get(idQuelleJahrgang);
		return (vorversetzt || (jahrgang === null)) ? null : jahrgang.idFolgejahrgang;
	}

	private jahrgangText(id: number): string {
		const jahrgang: JahrgangsDaten | null = this.jahrgaenge.get(id);
		return ((jahrgang === null) || (jahrgang.kuerzel === null)) ? ("" + id) : jahrgang.kuerzel;
	}

	private uebernehmeZielabschnitt(vergleich: UvSchuelerPlanvergleich, klassen: boolean): KlassenDatenMinimal | null {
		const daten: SchuelerLernabschnittsdatenMinimal | null = this.ziel.get(vergleich.idSchueler);
		if (daten === null) {
			return null;
		}
		const klasse: KlassenDatenMinimal | null = this.zielklassen.get(daten.klassenID);
		let jahrgang: number | null = daten.jahrgangID;
		if ((jahrgang === null) && (klasse !== null)) {
			jahrgang = klasse.idJahrgang;
		}
		if (jahrgang !== null) {
			if ((vergleich.idZieljahrgang !== null) && !JavaObject.equalsTranspiler(jahrgang, (vergleich.idZieljahrgang))) {
				vergleich.addZielkonflikt("Ziel-Lernabschnitt: Jahrgang " + this.jahrgangText(jahrgang) + ". Aus den Quelldaten ergibt sich Jahrgang " + this.jahrgangText(vergleich.idZieljahrgang) + ".");
				if (daten.klassenID === null) {
					vergleich.zielklasse = null;
				}
			}
			vergleich.idZieljahrgang = jahrgang;
		}
		if (!klassen || (daten.klassenID === null)) {
			return null;
		}
		const name: string | null = (klasse === null) ? null : UvSchuelerImportManager.kuerzel(klasse.kuerzel);
		if (name === null) {
			vergleich.addZielkonflikt("Die Klasse des Ziel-Lernabschnitts wurde nicht gefunden.");
		} else
			if ((vergleich.zielklasse !== null) && !JavaObject.equalsTranspiler(UvManager.normalisiereKlassenkuerzel(name), (UvManager.normalisiereKlassenkuerzel(vergleich.zielklasse)))) {
				vergleich.addZielkonflikt("Ziel-Lernabschnitt: Klasse " + name + ". Aus den Quelldaten ergibt sich Klasse " + vergleich.zielklasse + ".");
			}
		if ((klasse !== null) && (klasse.idJahrgang !== null) && !JavaObject.equalsTranspiler(klasse.idJahrgang, (jahrgang))) {
			vergleich.addZielkonflikt("Jahrgang und Klasse im Ziel-Lernabschnitt widersprechen sich.");
		}
		vergleich.zielklasse = name;
		return klasse;
	}

	private pruefePlanklasse(vergleich: UvSchuelerPlanvergleich, neueKlassen: boolean): void {
		if (vergleich.zielklasse === null) {
			return;
		}
		const key: string = UvManager.normalisiereKlassenkuerzel(vergleich.zielklasse);
		if (this.mehrdeutigeKuerzel.contains(key)) {
			vergleich.addZielkonflikt("Mehrere Zielklassen mit diesem Kürzel vorhanden.");
			return;
		}
		const klasse: UvKlasse | null = this.planklassen.get(key);
		if (klasse === null) {
			vergleich.neueKlasse = neueKlassen && (vergleich.zielklasse.length <= 15);
			if (!vergleich.neueKlasse) {
				vergleich.idVorlagenklasse = null;
				vergleich.addKlaerungsfall("Zielklasse fehlt im UV-Plan.");
			}
			return;
		}
		vergleich.idZielklasse = klasse.id;
		const gruppe: UvSchuelergruppe = this.uv.schuelergruppeGetByKlasse(klasse);
		if ((vergleich.idZieljahrgang !== null) && !UvManager.istJahrgangInSchuelergruppeZulaessig(gruppe.idsJahrgaengeErlaubt, vergleich.idZieljahrgang)) {
			vergleich.addZielkonflikt("Zielklasse und Zieljahrgang passen nicht zusammen.");
		}
	}

	/**
	 * Erstellt aus den ausgewählten Zuordnungen und Löschungen den zu bestätigenden Auftrag.
	 *
	 * @param idZielplan       der zu synchronisierende Plan
	 * @param idZielabschnitt  der Schuljahresabschnitt neuer Klassen
	 * @param zuordnungen      die ausgewählten Anlagen und Änderungen
	 * @param idsZuEntfernen   die aus dem Plan zu entfernenden Schüler
	 * @return der vollständige Auftrag mit temporären Referenzen für neue Klassen
	 */
	public static erstelleSyncAuftrag(idZielplan: number, idZielabschnitt: number, zuordnungen: List<UvSchuelerZielauswahl>, idsZuEntfernen: List<number>): UvSchuelerSyncAenderungen {
		const auftrag: UvSchuelerSyncAenderungen = new UvSchuelerSyncAenderungen();
		auftrag.idsZuEntfernen.addAll(idsZuEntfernen);
		const klassen: JavaMap<string, UvSchuelerSyncKlassenanlage> = new HashMap<string, UvSchuelerSyncKlassenanlage>();
		const vorlagenkonflikte: JavaSet<string> = new HashSet<string>();
		for (const auswahl of zuordnungen) {
			if ((auswahl.idJahrgang === null) || !auswahl.istGueltig()) {
				throw new DeveloperNotificationException("Zieljahrgang und Zielklasse prüfen.");
			}
			const daten: UvSchuelerSyncZielzuordnung = new UvSchuelerSyncZielzuordnung();
			daten.idPlanungsabschnitt = idZielplan;
			daten.idSchueler = auswahl.idSchueler;
			daten.idJahrgang = auswahl.idJahrgang.valueOf();
			if (auswahl.kuerzelNeueKlasse === null) {
				daten.idKlasse = auswahl.idKlasse;
			} else {
				daten.idKlasse = UvSchuelerImportManager.erfasseKlasse(auftrag.neueKlassen, klassen, vorlagenkonflikte, idZielabschnitt, auswahl.kuerzelNeueKlasse, auswahl.idVorlagenklasse, auswahl.idsJahrgaengeErlaubt);
			}
			if (auswahl.imPlan) {
				auftrag.aenderungen.add(daten);
			} else {
				auftrag.anlagen.add(daten);
			}
		}
		return auftrag;
	}

	/**
	 * Ermittelt neue Klassen aus der gesamten Vorschau, damit auch Teilimporte alle Jahrgänge berücksichtigen.
	 *
	 * @param idZielabschnitt      der Schuljahresabschnitt der neuen Klassen
	 * @param vergleiche           alle Schüler der Vorschau
	 * @param vorlagenkonflikte    nimmt die normalisierten Kürzel mit widersprüchlichen Vorlagen auf
	 * @return die Klassen in der Reihenfolge ihres ersten Auftretens
	 */
	public static erstelleKlassenvorschlaege(idZielabschnitt: number, vergleiche: List<UvSchuelerPlanvergleich>, vorlagenkonflikte: JavaSet<string>): List<UvSchuelerSyncKlassenanlage> {
		const neueKlassen: List<UvSchuelerSyncKlassenanlage> = new ArrayList<UvSchuelerSyncKlassenanlage>();
		const klassen: JavaMap<string, UvSchuelerSyncKlassenanlage> = new HashMap<string, UvSchuelerSyncKlassenanlage>();
		for (const vergleich of vergleiche) {
			if (vergleich.neueKlasse && (vergleich.zielklasse !== null) && (vergleich.idZieljahrgang !== null)) {
				UvSchuelerImportManager.erfasseKlasse(neueKlassen, klassen, vorlagenkonflikte, idZielabschnitt, vergleich.zielklasse, vergleich.idVorlagenklasse, ArrayList.of(vergleich.idZieljahrgang));
			}
		}
		return neueKlassen;
	}

	private static erfasseKlasse(neueKlassen: List<UvSchuelerSyncKlassenanlage>, klassenByKuerzel: JavaMap<string, UvSchuelerSyncKlassenanlage>, vorlagenkonflikte: JavaSet<string>, idZielabschnitt: number, kuerzel: string, idVorlagenklasse: number | null, idsJahrgaengeErlaubt: List<number>): number {
		const schluessel: string = UvManager.normalisiereKlassenkuerzel(kuerzel);
		let klasse: UvSchuelerSyncKlassenanlage | null = klassenByKuerzel.get(schluessel);
		const ersteAngabe: boolean = klasse === null;
		if (klasse === null) {
			klasse = new UvSchuelerSyncKlassenanlage();
			klasse.id = -(neueKlassen.size() + 2);
			klasse.idSchuljahresabschnitt = idZielabschnitt;
			klasse.kuerzel = kuerzel;
			klassenByKuerzel.put(schluessel, klasse);
			neueKlassen.add(klasse);
		}
		UvSchuelerImportManager.vereinigeJahrgaenge(klasse, idsJahrgaengeErlaubt, ersteAngabe);
		UvSchuelerImportManager.beruecksichtigeVorlage(klasse, schluessel, idVorlagenklasse, vorlagenkonflikte);
		return klasse.id;
	}

	private static vereinigeJahrgaenge(klasse: UvSchuelerSyncKlassenanlage, ids: List<number>, ersteAngabe: boolean): void {
		if (ids.isEmpty()) {
			klasse.idsJahrgaengeErlaubt.clear();
		} else
			if (ersteAngabe || !klasse.idsJahrgaengeErlaubt.isEmpty()) {
				for (const id of ids) {
					if (!klasse.idsJahrgaengeErlaubt.contains(id)) {
						klasse.idsJahrgaengeErlaubt.add(id);
					}
				}
			}
	}

	private static beruecksichtigeVorlage(klasse: UvSchuelerSyncKlassenanlage, schluessel: string, idVorlagenklasse: number | null, vorlagenkonflikte: JavaSet<string>): void {
		if ((idVorlagenklasse === null) || vorlagenkonflikte.contains(schluessel)) {
			return;
		}
		if ((klasse.idVorlagenklasse !== null) && !JavaObject.equalsTranspiler(idVorlagenklasse, (klasse.idVorlagenklasse))) {
			klasse.idVorlagenklasse = null;
			vorlagenkonflikte.add(schluessel);
		} else {
			klasse.idVorlagenklasse = idVorlagenklasse;
		}
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportManager'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerImportManager>('de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportManager');

}

export function cast_de_svws_nrw_core_utils_uv_schueler_UvSchuelerImportManager(obj: unknown): UvSchuelerImportManager {
	return obj as UvSchuelerImportManager;
}
