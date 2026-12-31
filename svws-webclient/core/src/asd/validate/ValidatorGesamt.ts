import { ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog } from '../../asd/validate/intKataloge/ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog';
import { ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft } from '../../asd/validate/kurse/ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft';
import { HashMap } from '../../java/util/HashMap';
import { ArrayList } from '../../java/util/ArrayList';
import { ValidatorSlSchuelerLernabschnittsdaten } from '../../asd/validate/schueler/ValidatorSlSchuelerLernabschnittsdaten';
import { ValidatorIolIntKatalogOrteLand } from '../../asd/validate/intKataloge/ValidatorIolIntKatalogOrteLand';
import { ValidatorUwUnterrichtsverteilungsdatenWochenstunden } from '../../asd/validate/kurse/ValidatorUwUnterrichtsverteilungsdatenWochenstunden';
import { ZusatzerhebungenStatistikGesamt } from '../../asd/data/statistik/ZusatzerhebungenStatistikGesamt';
import { ValidatorAzSchuleZusatzerhebungen } from '../../asd/validate/schule/ValidatorAzSchuleZusatzerhebungen';
import type { List } from '../../java/util/List';
import { ValidatorIooIntKatalogOrteOrtsname } from '../../asd/validate/intKataloge/ValidatorIooIntKatalogOrteOrtsname';
import { ValidatorKlKlassenKlassenleitung } from '../../asd/validate/klassen/ValidatorKlKlassenKlassenleitung';
import { Fach } from '../../asd/types/fach/Fach';
import { ValidatorIkaIntKatalogKonfessionenAsdKatalog } from '../../asd/validate/intKataloge/ValidatorIkaIntKatalogKonfessionenAsdKatalog';
import { ValidatorKrKlassenReformpaedagogik } from '../../asd/validate/klassen/ValidatorKrKlassenReformpaedagogik';
import { ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden } from '../../asd/validate/kurse/ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden';
import { ValidatorFehler } from '../../asd/validate/ValidatorFehler';
import { SchuelerLernabschnittStatistikGesamt } from '../../asd/data/statistik/SchuelerLernabschnittStatistikGesamt';
import { ValidatorGlGesamtLehrerdaten } from '../../asd/validate/gesamt/ValidatorGlGesamtLehrerdaten';
import { ValidatorGsGesamtSchuelerdaten } from '../../asd/validate/gesamt/ValidatorGsGesamtSchuelerdaten';
import { LehrerLehramt } from '../../asd/types/lehrer/LehrerLehramt';
import { Class } from '../../java/lang/Class';
import { StatistikGesamt } from '../../asd/data/statistik/StatistikGesamt';
import { ValidatorIaaIntKatalogFaecherAsdKatalog } from '../../asd/validate/intKataloge/ValidatorIaaIntKatalogFaecherAsdKatalog';
import type { JavaMap } from '../../java/util/JavaMap';
import { ValidatorUfUnterrichtsverteilungsdatenFach } from '../../asd/validate/kurse/ValidatorUfUnterrichtsverteilungsdatenFach';
import { ValidatorLsLehrerStammdaten } from '../../asd/validate/lehrer/ValidatorLsLehrerStammdaten';
import { ValidatorLplaLehrerPersonaldatenLehramtLehrbefaehigung } from '../../asd/validate/lehrer/ValidatorLplaLehrerPersonaldatenLehramtLehrbefaehigung';
import { ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft } from '../../asd/validate/kurse/ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft';
import { SchuelerStatus } from '../../asd/types/schueler/SchuelerStatus';
import { ValidatorUkUnterrichtsverteilungsdatenKursart } from '../../asd/validate/kurse/ValidatorUkUnterrichtsverteilungsdatenKursart';
import { ValidatorIabIntKatalogFaecherBilingualeSprache } from '../../asd/validate/intKataloge/ValidatorIabIntKatalogFaecherBilingualeSprache';
import { ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet } from '../../asd/validate/klassen/ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet';
import { ValidatorIopIntKatalogOrtePlz } from '../../asd/validate/intKataloge/ValidatorIopIntKatalogOrtePlz';
import type { Supplier } from '../../java/util/function/Supplier';
import { ValidatorKvKlassenJva } from '../../asd/validate/klassen/ValidatorKvKlassenJva';
import { ValidatorSsSchuelerStammdaten } from '../../asd/validate/schueler/ValidatorSsSchuelerStammdaten';
import { ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden } from '../../asd/validate/lehrer/ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden';
import { ValidatorIjjaIntKatalogJahrgaengeJahrgangAsdKatalog } from '../../asd/validate/intKataloge/ValidatorIjjaIntKatalogJahrgaengeJahrgangAsdKatalog';
import { ValidatorAsSchuleStammdaten } from '../../asd/validate/schule/ValidatorAsSchuleStammdaten';
import { ValidatorLplaaLehrerPersonaldatenLehramtLehrbefaehigungAnerkennung } from '../../asd/validate/lehrer/ValidatorLplaaLehrerPersonaldatenLehramtLehrbefaehigungAnerkennung';
import { ValidatorLpLehrerPersonaldaten } from '../../asd/validate/lehrer/ValidatorLpLehrerPersonaldaten';
import { ValidatorLplfLehrerPersonaldatenLehramtFachrichtung } from '../../asd/validate/lehrer/ValidatorLplfLehrerPersonaldatenLehramtFachrichtung';
import { ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden } from '../../asd/validate/kurse/ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden';
import { ValidatorSbSchuelerSchulbesuchsdaten } from '../../asd/validate/schueler/ValidatorSbSchuelerSchulbesuchsdaten';
import { ValidatorKaKlassenAbkuerzung } from '../../asd/validate/klassen/ValidatorKaKlassenAbkuerzung';
import { ValidatorKontext } from '../../asd/validate/ValidatorKontext';
import { Schuljahresabschnitt } from '../../asd/data/schule/Schuljahresabschnitt';
import { Validator, cast_de_svws_nrw_asd_validate_Validator } from '../../asd/validate/Validator';
import { FachKatalogEintrag } from '../../asd/data/fach/FachKatalogEintrag';

export class ValidatorGesamt extends Validator {

	/**
	 * Eine Liste von Validatoren, die bei diesem Validator mitgeprüft werden.
	 */
	protected readonly validatoren: List<Validator> = new ArrayList<Validator>();

	/**
	 * Die Daten des Validators
	 */
	protected readonly _gesamt: Supplier<StatistikGesamt>;

	/**
	 * Eine Map mit allen Sub-Validatoren, welche direkt auf Schülerdatensätzen arbeiten, zugeordnet zu ihrer ID
	 */
	protected readonly mapValidatorenSchueler: JavaMap<number, List<Validator>> = new HashMap<number, List<Validator>>();

	/**
	 * Eine List mit allen Sub-Validatoren, welche direkt auf der Schule arbeiten
	 */
	protected readonly listValidatorenSchule: List<Validator> = new ArrayList<Validator>();

	/**
	 * Eine Map mit allen Sub-Validatoren, welche direkt auf Lehrerdatensätzen arbeiten, zugeordnet zu ihrer ID
	 */
	protected readonly mapValidatorenLehrer: JavaMap<number, List<Validator>> = new HashMap<number, List<Validator>>();

	/**
	 * Eine Map mit allen Sub-Validatoren, welche direkt auf Klassendatensätzen arbeiten, zugeordnet zu ihrer ID
	 */
	protected readonly mapValidatorenKlassen: JavaMap<number, List<Validator>> = new HashMap<number, List<Validator>>();

	/**
	 * Eine Map mit allen Sub-Validatoren, welche direkt auf Kursdatensätzen arbeiten, zugeordnet zu ihrer ID
	 */
	protected readonly mapValidatorenKurse: JavaMap<number, List<Validator>> = new HashMap<number, List<Validator>>();

	/**
	 * Eine Map zur Umwandlung der Foerderschwerpunkt ID des schulinternen Kataloges auf die zugehörige ID des Core-Types
	 */
	private readonly mapFoerderschwerpunkte: JavaMap<number, number> = new HashMap<number, number>();

	/**
	 * Eine Map zur Umwandlung der Jahrgang-ID des schulinternen Kataloges auf die zugehörige ID des Core-Types
	 */
	private readonly mapJahrgaenge: JavaMap<number, number> = new HashMap<number, number>();

	/**
	 * Eine Map zur Umwandlung der Fach-ID des schulinternen Kataloges auf die zugehörige ID des Core-Types
	 */
	private readonly mapFaecher: JavaMap<number, number> = new HashMap<number, number>();


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param gesamt     die Daten des Validators
	 * @param kontext   der Kontext des Validators
	 */
	public constructor(gesamt: Supplier<StatistikGesamt>, kontext: ValidatorKontext) {
		super(kontext);
		this._gesamt = gesamt;
	}

	/**
	 * Fügt die Subvalidatoren für die Schule hinzu.
	 *
	 * @param gesamt   die Statistikdaten der Schule
	 */
	private addSubvalidatorenSchule(gesamt: StatistikGesamt): void {
		const validatorenSchule: List<Validator> = new ArrayList<Validator>();
		validatorenSchule.add(new ValidatorAsSchuleStammdaten({ get: () => gesamt.schule.schulform }, { get: () => gesamt.schule.idFormOffenerGanztag }, { get: () => gesamt.schule.idBilingualerUnterricht }, { get: () => gesamt.schule.idTalentschule }, { get: () => gesamt.schule.idGebundenerGanztag }, { get: () => gesamt.schule.idReformpaedagogik }, this.kontext()));
		this._validatoren.addAll(validatorenSchule);
	}

	/**
	 * Fügt die Subvalidatoren für die Lehrerdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Lehrerdatensätzen
	 */
	private addSubvalidatorenLehrer(gesamt: StatistikGesamt): void {
		this.mapValidatorenLehrer.clear();
		const allgemein: List<Validator> = new ArrayList<Validator>();
		allgemein.add(new ValidatorGlGesamtLehrerdaten({ get: () => gesamt.lehrer }, this.kontext()));
		this._validatoren.addAll(allgemein);
		this.mapValidatorenLehrer.put(-1, allgemein);
		for (const lehrer of gesamt.lehrer) {
			const list: List<Validator> = new ArrayList<Validator>();
			list.add(new ValidatorLsLehrerStammdaten({ get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => lehrer.nachname }, { get: () => lehrer.vorname }, { get: () => lehrer.geburtsdatum }, { get: () => lehrer.geschlecht }, { get: () => lehrer.kuerzelStatistik }, { get: () => lehrer.idStaatsangehoerigkeit }, this.kontext()));
			list.add(new ValidatorLpLehrerPersonaldaten({ get: () => lehrer.id }, { get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => lehrer.idStaatsangehoerigkeit }, { get: () => lehrer.idRechtsverhaeltnis }, { get: () => lehrer.pflichtstundensoll }, { get: () => lehrer.anrechnungen }, { get: () => lehrer.idEinsatzstatus }, { get: () => lehrer.idBeschaeftigungsart }, { get: () => lehrer.geburtsdatum }, { get: () => lehrer.geschlecht }, { get: () => lehrer.lehraemter }, { get: () => lehrer.mehrleistung }, { get: () => lehrer.minderleistung }, this.kontext()));
			for (const lehraemter of lehrer.lehraemter) {
				for (const lehrbefaehigungen of lehraemter.lehrbefaehigungen) {
					list.add(new ValidatorLplaLehrerPersonaldatenLehramtLehrbefaehigung({ get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => lehrbefaehigungen.idLehrbefaehigung }, { get: () => LehrerLehramt.data().getWertByIDOrNull(lehraemter.idKatalogLehramt) }, this.kontext()));
					list.add(new ValidatorLplaaLehrerPersonaldatenLehramtLehrbefaehigungAnerkennung({ get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => lehrbefaehigungen.idAnerkennungsgrund }, this.kontext()));
				}
				list.add(new ValidatorLplfLehrerPersonaldatenLehramtFachrichtung({ get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => lehraemter.idKatalogLehramt }, { get: () => lehraemter.fachrichtungen }, this.kontext()));
			}
			for (const anrechnung of lehrer.anrechnungen) {
				list.add(new ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden({ get: () => anrechnung.anzahl }, this.kontext()));
			}
			this._validatoren.addAll(list);
			this.mapValidatorenLehrer.put(lehrer.id, list);
		}
	}

	/**
	 * Fügt die Subvalidatoren für die Schülerdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Schülerdatensätzen
	 */
	private addSubvalidatorenSchueler(gesamt: StatistikGesamt): void {
		this.mapValidatorenSchueler.clear();
		const idListJahrgaenge: List<number> = new ArrayList<number>();
		for (const jahrgang of gesamt.jahrgaenge) {
			idListJahrgaenge.add(jahrgang.id);
		}
		const allgemein: List<Validator> = new ArrayList<Validator>();
		allgemein.add(new ValidatorGsGesamtSchuelerdaten({ get: () => gesamt.schueler }, this.kontext()));
		this._validatoren.addAll(allgemein);
		this.mapValidatorenSchueler.put(-1, allgemein);
		for (const schueler of gesamt.schueler) {
			const list: List<Validator> = new ArrayList<Validator>();
			let idJahrgangKatalog: number | null = null;
			for (const lernabschnitt of schueler.lernabschnitte) {
				if ((lernabschnitt.idSchuljahresabschnitt === gesamt.schule.idSchuljahresabschnitt) && (lernabschnitt.idJahrgang !== null)) {
					idJahrgangKatalog = this.mapJahrgaenge.get(lernabschnitt.idJahrgang);
					break;
				}
			}
			const idJahrgang: number | null = idJahrgangKatalog;
			list.add(new ValidatorSbSchuelerSchulbesuchsdaten({ get: () => schueler.idKuerzelGrundschuleUebergangsempfehlung }, { get: () => idJahrgang }, { get: () => schueler.idSchuljahresabschnitt }, { get: () => schueler.schluesselAbschlussartAllgemeinbildendVorherigeSchule }, { get: () => schueler.schluesselAbschlussartBerufsbildendDieseSchule }, this.kontext()));
			list.add(new ValidatorSsSchuelerStammdaten({ get: () => schueler.idSchuljahresabschnitt }, { get: () => schueler.geschlecht }, { get: () => schueler.geburtsdatum }, { get: () => schueler.idGeburtsland }, { get: () => schueler.idGeburtslandMutter }, { get: () => schueler.idGeburtslandVater }, { get: () => schueler.hatMigrationshintergrund }, { get: () => schueler.idStaatsangehoerigkeit }, { get: () => schueler.idStaatsangehoerigkeit2 }, { get: () => schueler.idVerkehrspracheFamilie }, { get: () => schueler.zuzugsjahr }, this.kontext()));
			const status: SchuelerStatus | null = SchuelerStatus.data().getWertByIDOrNull(schueler.status as number);
			for (const lernabschnitt of schueler.lernabschnitte) {
				if (!this.istLernabschnittStatistikrelevant(status, lernabschnitt)) {
					continue;
				}
				const istAktuell: boolean = (lernabschnitt.idSchuljahresabschnitt === gesamt.schule.idSchuljahresabschnitt);
				const isLernabschnittLetzteVersetzung: boolean = ((status as unknown === SchuelerStatus.AKTIV as unknown) || (status as unknown === SchuelerStatus.EXTERN as unknown)) && !istAktuell;
				list.add(new ValidatorSlSchuelerLernabschnittsdaten({ get: () => lernabschnitt.idOrganisationsform }, { get: () => lernabschnitt.idSchulgliederung }, { get: () => lernabschnitt.idFachklasse }, { get: () => lernabschnitt.hatSchwerbehinderungsNachweis }, { get: () => this.mapFoerderschwerpunkte.get(lernabschnitt.idFoerderschwerpunkt1) }, { get: () => this.mapFoerderschwerpunkte.get(lernabschnitt.idFoerderschwerpunkt2) }, { get: () => lernabschnitt.idSchuljahresabschnitt }, { get: () => lernabschnitt.idKlassenart }, { get: () => lernabschnitt.idEpJahre }, { get: () => lernabschnitt.idJahrgang }, { get: () => idListJahrgaenge }, isLernabschnittLetzteVersetzung, this.kontext()));
			}
			this._validatoren.addAll(list);
			this.mapValidatorenSchueler.put(schueler.id, list);
		}
	}

	/**
	 * Prüft, ob der Lernabschnitt eines Schülers mit dem übergebenen Status in die Statistik eingeht. Bei Abgängern geht nur ein
	 * Lernabschnitt aus dem Vorjahr in die Abgängerstatistik ein, beurlaubte Schüler werden nur am Weiterbildungskolleg gezählt.
	 *
	 * @param status          der Status des Schülers oder null, falls dieser unbekannt ist
	 * @param lernabschnitt   der Lernabschnitt
	 *
	 * @return true, wenn der Lernabschnitt in die Statistik eingeht, und ansonsten false
	 */
	private istLernabschnittStatistikrelevant(status: SchuelerStatus | null, lernabschnitt: SchuelerLernabschnittStatistikGesamt): boolean {
		if ((status as unknown === SchuelerStatus.ABGANG as unknown) || (status as unknown === SchuelerStatus.ABSCHLUSS as unknown)) {
			const abschnitt: Schuljahresabschnitt | null = this.kontext().getSchuljahresabschnittByID(lernabschnitt.idSchuljahresabschnitt);
			return (abschnitt !== null) && (abschnitt.schuljahr === (this.kontext().getSchuljahr() - 1));
		}
		if (status as unknown === SchuelerStatus.BEURLAUBT as unknown) {
			return this.kontext().getSchulform().istWeiterbildung();
		}
		return true;
	}

	/**
	 * Fügt die Subvalidatoren für die Klassendatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Klassendatensätzen
	 */
	private addSubvalidatorenKlassen(gesamt: StatistikGesamt): void {
		this.mapValidatorenKlassen.clear();
		const idListLehrer: List<number> = new ArrayList<number>();
		for (const lehrer of gesamt.lehrer) {
			idListLehrer.add(lehrer.id);
		}
		const klassenKuerzelListe: List<string> = new ArrayList<string>();
		for (const klasse of gesamt.klassen) {
			klassenKuerzelListe.add(klasse.kuerzel);
		}
		const allgemein: List<Validator> = new ArrayList<Validator>();
		allgemein.add(new ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet({ get: () => gesamt.klassen }, { get: () => null }, this.kontext()));
		this._validatoren.addAll(allgemein);
		this.mapValidatorenKlassen.put(-1, allgemein);
		for (const klasse of gesamt.klassen) {
			const list: List<Validator> = new ArrayList<Validator>();
			list.add(new ValidatorKaKlassenAbkuerzung({ get: () => klasse.kuerzel }, { get: () => klassenKuerzelListe }, this.kontext()));
			list.add(new ValidatorKlKlassenKlassenleitung({ get: () => klasse.klassenLeitungen }, { get: () => idListLehrer }, this.kontext()));
			list.add(new ValidatorKrKlassenReformpaedagogik({ get: () => gesamt.schule.idReformpaedagogik }, { get: () => klasse.istReformpaedagogik }, { get: () => klasse.idSchuljahresabschnitt }, this.kontext()));
			list.add(new ValidatorKvKlassenJva({ get: () => klasse.istJva }, { get: () => gesamt.schule.istJva }, this.kontext()));
			this._validatoren.addAll(list);
			this.mapValidatorenKlassen.put(klasse.id, list);
		}
	}

	/**
	 * Fügt die Subvalidatoren für die Kursdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Kursdatensätzen
	 */
	private addSubvalidatorenKurse(gesamt: StatistikGesamt): void {
		this.mapValidatorenKurse.clear();
		const allgemein: List<Validator> = new ArrayList<Validator>();
		this._validatoren.addAll(allgemein);
		this.mapValidatorenKurse.put(-1, allgemein);
		const idsAlleLehrer: List<number> = new ArrayList<number>();
		for (const lehrer of gesamt.lehrer) {
			idsAlleLehrer.add(lehrer.id);
		}
		for (const kurs of gesamt.kurse) {
			const list: List<Validator> = new ArrayList<Validator>();
			list.add(new ValidatorUfUnterrichtsverteilungsdatenFach({ get: () => this.mapFaecher.get(kurs.idFach) }, this.kontext()));
			list.add(new ValidatorUkUnterrichtsverteilungsdatenKursart({ get: () => gesamt.schule.idSchuljahresabschnitt }, { get: () => kurs.kursartAllg }, this.kontext()));
			list.add(new ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft({ get: () => kurs.idLehrer }, { get: () => gesamt.lehrer }, this.kontext()));
			list.add(new ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden({ get: () => kurs.wochenstundenLehrer }, this.kontext()));
			list.add(new ValidatorUwUnterrichtsverteilungsdatenWochenstunden({ get: () => kurs.wochenstunden as number }, this.kontext()));
			const idsWeitereLehrer: List<number> = new ArrayList<number>();
			for (const idWeitererlehrer of kurs.weitereLehrer) {
				idsWeitereLehrer.add(idWeitererlehrer.idLehrer);
			}
			list.add(new ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft({ get: () => idsWeitereLehrer }, { get: () => idsAlleLehrer }, { get: () => kurs.idLehrer }, this.kontext()));
			list.add(new ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden({ get: () => kurs.wochenstundenLehrer }, this.kontext()));
			this._validatoren.addAll(list);
			this.mapValidatorenKurse.put(kurs.id, list);
		}
	}

	/**
	 * Fügt die Subvalidatoren für die internen Katalogehinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Fächer
	 */
	private addSubvalidatorenKataloge(gesamt: StatistikGesamt): void {
		this.addSubvalidatorenKatalogFaecher(gesamt);
		this.addSubvalidatorenKatalogFoerderschwerpunkte(gesamt);
		this.addSubvalidatorenKatalogJahrgaenge(gesamt);
		this.addSubvalidatorenKatalogOrte(gesamt);
		this.addSubvalidatorenKatalogReligion(gesamt);
		this.addSubvalidatorenZusatzerhebungen(gesamt);
	}

	/**
	 * Fügt die Subvalidatoren für den Katalog der Orte hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Orte
	 */
	private addSubvalidatorenKatalogOrte(gesamt: StatistikGesamt): void {
		for (const ort of gesamt.orte) {
			this._validatoren.add(new ValidatorIolIntKatalogOrteLand({ get: () => ort.idLand }, this.kontext()));
			this._validatoren.add(new ValidatorIooIntKatalogOrteOrtsname({ get: () => ort.plz }, { get: () => ort.ortsname }, { get: () => ort.idLand }, this.kontext()));
			this._validatoren.add(new ValidatorIopIntKatalogOrtePlz({ get: () => ort.plz }, { get: () => ort.ortsname }, { get: () => ort.idLand }, this.kontext()));
		}
	}

	/**
	 * Fügt die Subvalidatoren für den Katalog der Fächer hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Fächer
	 */
	private addSubvalidatorenKatalogFaecher(gesamt: StatistikGesamt): void {
		for (const fach of gesamt.faecher) {
			this._validatoren.add(new ValidatorIaaIntKatalogFaecherAsdKatalog({ get: () => fach.kuerzelStatistik }, this.kontext()));
			this._validatoren.add(new ValidatorIabIntKatalogFaecherBilingualeSprache({ get: () => fach.idBilingualeSprache }, this.kontext()));
		}
	}

	/**
	 * Fügt die Subvalidatoren für den Katalog der Förderschwerpunkte hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Förderschwerpunkte
	 */
	private addSubvalidatorenKatalogFoerderschwerpunkte(gesamt: StatistikGesamt): void {
		for (const foerderschwerpunkt of gesamt.foederschwerpunkte) {
			this._validatoren.add(new ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog({ get: () => foerderschwerpunkt.idKatalog }, this.kontext()));
		}
	}

	/**
	 * Fügt die Subvalidatoren für den Katalog der Religionen hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Religionen
	 */
	private addSubvalidatorenKatalogReligion(gesamt: StatistikGesamt): void {
		for (const religion of gesamt.religionen) {
			this._validatoren.add(new ValidatorIkaIntKatalogKonfessionenAsdKatalog({ get: () => religion.idKatalog }, this.kontext()));
		}
	}

	/**
	 * Fügt die Subvalidatoren für die Zusatzerhebungen hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Zusatzerhebungen
	 */
	private addSubvalidatorenZusatzerhebungen(gesamt: StatistikGesamt): void {
		const zusatzerhebungen: ZusatzerhebungenStatistikGesamt | null = gesamt.zusatzerhebungen;
		this._validatoren.add(new ValidatorAzSchuleZusatzerhebungen({ get: () => zusatzerhebungen.idInternatArt }, { get: () => zusatzerhebungen.anzahlInternatplaetzeJungenMoeglich }, { get: () => zusatzerhebungen.anzahlInternatplaetzeJungenBelegt }, { get: () => zusatzerhebungen.anzahlInternatplaetzeMaedchenMoeglich }, { get: () => zusatzerhebungen.anzahlInternatplaetzeMaedchenBelegt }, { get: () => zusatzerhebungen.anzahlInternatplaetzeNeutralMoeglich }, { get: () => zusatzerhebungen.anzahlInternatplaetzeNeutralBelegt }, this.kontext()));
	}

	/**
	 * Fügt die Subvalidatoren für den Katalog der Jahrgänge hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Jahrgänge
	 */
	private addSubvalidatorenKatalogJahrgaenge(gesamt: StatistikGesamt): void {
		for (const jahrgang of gesamt.jahrgaenge) {
			this._validatoren.add(new ValidatorIjjaIntKatalogJahrgaengeJahrgangAsdKatalog({ get: () => jahrgang.idKatalog }, this.kontext()));
		}
	}

	/**
	 * Gibt die Liste der Validatoren für den Schüler mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Schülers
	 *
	 * @return die Liste der Validatoren
	 */
	public getBySchuelerID(id: number): List<Validator> {
		const result: List<Validator> | null = this.mapValidatorenSchueler.get(id);
		if (result === null) {
			return new ArrayList();
		}
		return result;
	}

	/**
	 * Gibt die Liste der Validatoren für den Lehrer mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @return die Liste der Validatoren
	 */
	public getByLehrerID(id: number): List<Validator> {
		const result: List<Validator> | null = this.mapValidatorenLehrer.get(id);
		if (result === null) {
			return new ArrayList();
		}
		return result;
	}

	/**
	 * Gibt die Liste der Validatoren für die Klasse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @return die Liste der Validatoren
	 */
	public getByKlassenID(id: number): List<Validator> {
		const result: List<Validator> | null = this.mapValidatorenKlassen.get(id);
		if (result === null) {
			return new ArrayList();
		}
		return result;
	}

	/**
	 * Gibt die Liste der Validatoren für die Kurse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Kurse
	 *
	 * @return die Liste der Validatoren
	 */
	public getByKursID(id: number): List<Validator> {
		const result: List<Validator> | null = this.mapValidatorenKurse.get(id);
		if (result === null) {
			return new ArrayList();
		}
		return result;
	}

	/**
	 * Gibt die Liste der Validator-Fehler für den Schüler mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Schülers
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerBySchuelerID(id: number): List<ValidatorFehler> {
		return Validator.getFehlerOfListe(this.getBySchuelerID(id));
	}

	/**
	 * Gibt die Liste der Validator-Fehler für den Lehrer mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerByLehrerID(id: number): List<ValidatorFehler> {
		return Validator.getFehlerOfListe(this.getByLehrerID(id));
	}

	/**
	 * Gibt die Liste der Validator-Fehler für die Klasse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerByKlassenID(id: number): List<ValidatorFehler> {
		return Validator.getFehlerOfListe(this.getByKlassenID(id));
	}

	/**
	 * Gibt die Liste der Validator-Fehler für die Kurse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Kurse
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerByKursID(id: number): List<ValidatorFehler> {
		return Validator.getFehlerOfListe(this.getByKursID(id));
	}

	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Schüler zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerSchueler(): List<ValidatorFehler> {
		return Validator.getFehlerOfListen(this.mapValidatorenSchueler.values());
	}

	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Lehrer zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerLehrer(): List<ValidatorFehler> {
		return Validator.getFehlerOfListen(this.mapValidatorenLehrer.values());
	}

	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Klassen zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerKlassen(): List<ValidatorFehler> {
		return Validator.getFehlerOfListen(this.mapValidatorenKlassen.values());
	}

	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Kurse zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public getFehlerKurse(): List<ValidatorFehler> {
		return Validator.getFehlerOfListen(this.mapValidatorenKurse.values());
	}

	private buildMapFoerderschwerpunkte(gesamt: StatistikGesamt): void {
		this.mapFoerderschwerpunkte.clear();
		for (const fsp of gesamt.foederschwerpunkte) {
			this.mapFoerderschwerpunkte.put(fsp.id, fsp.idKatalog);
		}
	}

	private buildMapJahrgaenge(gesamt: StatistikGesamt): void {
		this.mapJahrgaenge.clear();
		for (const jahrgang of gesamt.jahrgaenge) {
			if (jahrgang.idKatalog !== null) {
				this.mapJahrgaenge.put(jahrgang.id, jahrgang.idKatalog);
			}
		}
	}

	private buildMapFaecher(gesamt: StatistikGesamt): void {
		this.mapFaecher.clear();
		for (const fach of gesamt.faecher) {
			let eintrag: FachKatalogEintrag | null = Fach.data().getEintragBySchuljahrUndSchluessel(this.kontext().getSchuljahr(), fach.kuerzelStatistik);
			if (eintrag === null) {
				eintrag = Fach.data().getLastEintragBySchluesselOrNull(fach.kuerzelStatistik);
			}
			this.mapFaecher.put(fach.id, (eintrag === null) ? -1 : eintrag.id);
		}
	}

	protected pruefe(): boolean {
		this._validatoren.clear();
		this._validatoren.addAll(this.validatoren);
		const gesamt: StatistikGesamt = this._gesamt.get();
		this.buildMapFoerderschwerpunkte(gesamt);
		this.buildMapJahrgaenge(gesamt);
		this.buildMapFaecher(gesamt);
		this.addSubvalidatorenSchule(gesamt);
		this.addSubvalidatorenLehrer(gesamt);
		this.addSubvalidatorenSchueler(gesamt);
		this.addSubvalidatorenKlassen(gesamt);
		this.addSubvalidatorenKurse(gesamt);
		this.addSubvalidatorenKataloge(gesamt);
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.ValidatorGesamt';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.ValidatorGesamt', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorGesamt>('de.svws_nrw.asd.validate.ValidatorGesamt');

}

export function cast_de_svws_nrw_asd_validate_ValidatorGesamt(obj: unknown): ValidatorGesamt {
	return obj as ValidatorGesamt;
}
