package de.svws_nrw.asd.validate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.fach.FachKatalogEintrag;
import de.svws_nrw.asd.data.kurse.KursLehrer;
import de.svws_nrw.asd.data.lehrer.LehrerLehramtEintrag;
import de.svws_nrw.asd.data.lehrer.LehrerLehrbefaehigungEintrag;
import de.svws_nrw.asd.data.lehrer.LehrerPersonalabschnittsdatenAnrechnungsstunden;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.data.statistik.FachStatistikGesamt;
import de.svws_nrw.asd.data.statistik.FoerderschwerpunktStatistikGesamt;
import de.svws_nrw.asd.data.statistik.JahrgaengeStatistikGesamt;
import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.data.statistik.KursStatistikGesamt;
import de.svws_nrw.asd.data.statistik.LehrerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.OrteStatistikGesamt;
import de.svws_nrw.asd.data.statistik.ReligionStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuelerLernabschnittStatistikGesamt;
import de.svws_nrw.asd.data.statistik.SchuelerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.data.statistik.ZusatzerhebungenStatistikGesamt;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.lehrer.LehrerLehramt;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.validate.gesamt.ValidatorGlGesamtLehrerdaten;
import de.svws_nrw.asd.validate.gesamt.ValidatorGsGesamtSchuelerdaten;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIaaIntKatalogFaecherAsdKatalog;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIabIntKatalogFaecherBilingualeSprache;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIjjaIntKatalogJahrgaengeJahrgangAsdKatalog;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIkaIntKatalogKonfessionenAsdKatalog;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIolIntKatalogOrteLand;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIooIntKatalogOrteOrtsname;
import de.svws_nrw.asd.validate.intKataloge.ValidatorIopIntKatalogOrtePlz;
import de.svws_nrw.asd.validate.klassen.ValidatorKaKlassenAbkuerzung;
import de.svws_nrw.asd.validate.klassen.ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet;
import de.svws_nrw.asd.validate.klassen.ValidatorKlKlassenKlassenleitung;
import de.svws_nrw.asd.validate.klassen.ValidatorKrKlassenReformpaedagogik;
import de.svws_nrw.asd.validate.klassen.ValidatorKvKlassenJva;
import de.svws_nrw.asd.validate.kurse.ValidatorUfUnterrichtsverteilungsdatenFach;
import de.svws_nrw.asd.validate.kurse.ValidatorUkUnterrichtsverteilungsdatenKursart;
import de.svws_nrw.asd.validate.kurse.ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft;
import de.svws_nrw.asd.validate.kurse.ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden;
import de.svws_nrw.asd.validate.kurse.ValidatorUwUnterrichtsverteilungsdatenWochenstunden;
import de.svws_nrw.asd.validate.kurse.ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft;
import de.svws_nrw.asd.validate.kurse.ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden;
import de.svws_nrw.asd.validate.lehrer.ValidatorLpLehrerPersonaldaten;
import de.svws_nrw.asd.validate.lehrer.ValidatorLplaLehrerPersonaldatenLehramtLehrbefaehigung;
import de.svws_nrw.asd.validate.lehrer.ValidatorLplaaLehrerPersonaldatenLehramtLehrbefaehigungAnerkennung;
import de.svws_nrw.asd.validate.lehrer.ValidatorLplfLehrerPersonaldatenLehramtFachrichtung;
import de.svws_nrw.asd.validate.lehrer.ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden;
import de.svws_nrw.asd.validate.lehrer.ValidatorLsLehrerStammdaten;
import de.svws_nrw.asd.validate.schueler.ValidatorSbSchuelerSchulbesuchsdaten;
import de.svws_nrw.asd.validate.schueler.ValidatorSlSchuelerLernabschnittsdaten;
import de.svws_nrw.asd.validate.schueler.ValidatorSsSchuelerStammdaten;
import de.svws_nrw.asd.validate.schule.ValidatorAsSchuleStammdaten;
import de.svws_nrw.asd.validate.schule.ValidatorAzSchuleZusatzerhebungen;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf alle Daten einer Schule aus.
 */
public final class ValidatorGesamt extends Validator {

	/** Eine Liste von Validatoren, die bei diesem Validator mitgeprüft werden. */
	protected final @NotNull List<Validator> validatoren = new ArrayList<>();

	/** Die Daten des Validators */
	protected final @NotNull Supplier<StatistikGesamt> _gesamt;

	/** Eine Map mit allen Sub-Validatoren, welche direkt auf Schülerdatensätzen arbeiten, zugeordnet zu ihrer ID */
	protected final @NotNull Map<Long, List<Validator>> mapValidatorenSchueler = new HashMap<>();

	/** Eine List mit allen Sub-Validatoren, welche direkt auf der Schule arbeiten */
	protected final @NotNull List<Validator> listValidatorenSchule = new ArrayList<>();

	/** Eine Map mit allen Sub-Validatoren, welche direkt auf Lehrerdatensätzen arbeiten, zugeordnet zu ihrer ID */
	protected final @NotNull Map<Long, List<Validator>> mapValidatorenLehrer = new HashMap<>();

	/** Eine Map mit allen Sub-Validatoren, welche direkt auf Klassendatensätzen arbeiten, zugeordnet zu ihrer ID */
	protected final @NotNull Map<Long, List<Validator>> mapValidatorenKlassen = new HashMap<>();

	/** Eine Map mit allen Sub-Validatoren, welche direkt auf Kursdatensätzen arbeiten, zugeordnet zu ihrer ID */
	protected final @NotNull Map<Long, List<Validator>> mapValidatorenKurse = new HashMap<>();

	/** Eine Map zur Umwandlung der Foerderschwerpunkt ID des schulinternen Kataloges auf die zugehörige ID des Core-Types */
	private final @NotNull Map<Long, Long> mapFoerderschwerpunkte = new HashMap<>();

	/** Eine Map zur Umwandlung der Jahrgang-ID des schulinternen Kataloges auf die zugehörige ID des Core-Types */
	private final @NotNull Map<Long, Long> mapJahrgaenge = new HashMap<>();

	/** Eine Map zur Umwandlung der Fach-ID des schulinternen Kataloges auf die zugehörige ID des Core-Types */
	private final @NotNull Map<Long, Long> mapFaecher = new HashMap<>();


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param gesamt     die Daten des Validators
	 * @param kontext   der Kontext des Validators
	 */
	public ValidatorGesamt(final @NotNull Supplier<StatistikGesamt> gesamt, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_gesamt = gesamt;
	}


	/**
	 * Fügt die Subvalidatoren für die Schule hinzu.
	 *
	 * @param gesamt   die Statistikdaten der Schule
	 */
	private void addSubvalidatorenSchule(final @NotNull StatistikGesamt gesamt) {
		// Ergänze die Validatoren
		final @NotNull List<Validator> validatorenSchule = new ArrayList<>();
		validatorenSchule.add(new ValidatorAsSchuleStammdaten(
				() -> gesamt.schule.schulform,
				() -> gesamt.schule.idFormOffenerGanztag,
				() -> gesamt.schule.idBilingualerUnterricht,
				() -> gesamt.schule.idTalentschule,
				() -> gesamt.schule.idGebundenerGanztag,
				() -> gesamt.schule.idReformpaedagogik,
				kontext()));
		_validatoren.addAll(validatorenSchule);

	}

	/**
	 * Fügt die Subvalidatoren für die Lehrerdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Lehrerdatensätzen
	 */
	private void addSubvalidatorenLehrer(final @NotNull StatistikGesamt gesamt) {
		// Leere zunächst die Map für die Lehrervalidatoren
		mapValidatorenLehrer.clear();
		// Ergänze die allgemeinen Validatoren unter der ID -1
		final @NotNull List<Validator> allgemein = new ArrayList<>();
		allgemein.add(new ValidatorGlGesamtLehrerdaten(() -> gesamt.lehrer, this.kontext()));
		_validatoren.addAll(allgemein);
		mapValidatorenLehrer.put(-1L, allgemein);

		// Durchwandere die Lehrerdatensätze und ergänze die Subvalidatoren für die Lehrer
		for (final LehrerStatistikGesamt lehrer : gesamt.lehrer) {
			// Erzeuge die Liste der Subvalidatoren für den Lehrer
			final @NotNull List<Validator> list = new ArrayList<>();
			list.add(new ValidatorLsLehrerStammdaten(
					() -> gesamt.schule.idSchuljahresabschnitt,
					() -> lehrer.nachname,
					() -> lehrer.vorname,
					() -> lehrer.geburtsdatum,
					() -> lehrer.geschlecht,
					() -> lehrer.kuerzelStatistik,
					() -> lehrer.idStaatsangehoerigkeit,
					this.kontext()));
			list.add(new ValidatorLpLehrerPersonaldaten(
					() -> lehrer.id,
					() -> gesamt.schule.idSchuljahresabschnitt,
					() -> lehrer.idStaatsangehoerigkeit,
					() -> lehrer.idRechtsverhaeltnis,
					() -> lehrer.pflichtstundensoll,
					() -> lehrer.anrechnungen,
					() -> lehrer.idEinsatzstatus,
					() -> lehrer.idBeschaeftigungsart,
					() -> lehrer.geburtsdatum,
					() -> lehrer.geschlecht,
					() -> lehrer.lehraemter,
					() -> lehrer.mehrleistung,
					() -> lehrer.minderleistung,
					this.kontext()));

			for (final LehrerLehramtEintrag lehraemter : lehrer.lehraemter) {
				for (final LehrerLehrbefaehigungEintrag lehrbefaehigungen : lehraemter.lehrbefaehigungen) {
					list.add(new ValidatorLplaLehrerPersonaldatenLehramtLehrbefaehigung(
							() -> gesamt.schule.idSchuljahresabschnitt,
							() -> lehrbefaehigungen.idLehrbefaehigung,
							() -> LehrerLehramt.data().getWertByIDOrNull(lehraemter.idKatalogLehramt),
							this.kontext()));
					list.add(new ValidatorLplaaLehrerPersonaldatenLehramtLehrbefaehigungAnerkennung(
							() -> gesamt.schule.idSchuljahresabschnitt,
							() -> lehrbefaehigungen.idAnerkennungsgrund,
							this.kontext()));
				}
				list.add(new ValidatorLplfLehrerPersonaldatenLehramtFachrichtung(
						() -> gesamt.schule.idSchuljahresabschnitt,
						() -> lehraemter.idKatalogLehramt,
						() -> lehraemter.fachrichtungen,
						this.kontext()));
			}

			for (final  LehrerPersonalabschnittsdatenAnrechnungsstunden anrechnung : lehrer.anrechnungen) {
				list.add(new ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
						() -> anrechnung.anzahl,
						this.kontext()));			}


			// Füge diese in die allgemeine Liste für die Ausführung ein und in die Map für den Lehrer
			_validatoren.addAll(list);
			mapValidatorenLehrer.put(lehrer.id, list);
		}
	}

	/**
	 * Fügt die Subvalidatoren für die Schülerdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Schülerdatensätzen
	 */
	private void addSubvalidatorenSchueler(final @NotNull StatistikGesamt gesamt) {
		// Leere zunächst die Map für die Schülervalidatoren
		mapValidatorenSchueler.clear();

		// Id-Liste der Jahrgänge
		final @NotNull List<Long> idListJahrgaenge = new ArrayList<>();
		for (final JahrgaengeStatistikGesamt jahrgang : gesamt.jahrgaenge) {
			idListJahrgaenge.add(jahrgang.id);
		}

		// Ergänze die allgemeinen Validatoren unter der ID -1
		final @NotNull List<Validator> allgemein = new ArrayList<>();
		allgemein.add(new ValidatorGsGesamtSchuelerdaten(() -> gesamt.schueler, this.kontext()));
		_validatoren.addAll(allgemein);
		mapValidatorenSchueler.put(-1L, allgemein);

		// Durchwandere die Schülerdatensätze und ergänze die Subvalidatoren für die Schüler
		for (final SchuelerStatistikGesamt schueler : gesamt.schueler) {
			// Erzeuge die Liste der Subvalidatoren für den Schüler
			final @NotNull List<Validator> list = new ArrayList<>();

			// Ermittle die ASD-Katalog-ID des Jahrgangs aus dem aktuellen Lernabschnitt des Schülers
			Long idJahrgangKatalog = null;
			for (final SchuelerLernabschnittStatistikGesamt lernabschnitt : schueler.lernabschnitte) {
				if ((lernabschnitt.idSchuljahresabschnitt == gesamt.schule.idSchuljahresabschnitt) && (lernabschnitt.idJahrgang != null)) {
					idJahrgangKatalog = this.mapJahrgaenge.get(lernabschnitt.idJahrgang);
					break;
				}
			}
			final Long idJahrgang = idJahrgangKatalog;
			list.add(new ValidatorSbSchuelerSchulbesuchsdaten(
					() -> schueler.idKuerzelGrundschuleUebergangsempfehlung,
					() -> idJahrgang,
					() -> schueler.idSchuljahresabschnitt,
					() -> schueler.schluesselAbschlussartAllgemeinbildendVorherigeSchule,
					() -> schueler.schluesselAbschlussartBerufsbildendDieseSchule,
					this.kontext()));

			list.add(new ValidatorSsSchuelerStammdaten(
					() -> schueler.idSchuljahresabschnitt,
					() -> schueler.geschlecht,
					() -> schueler.geburtsdatum,
					() -> schueler.idGeburtsland,
					() -> schueler.idGeburtslandMutter,
					() -> schueler.idGeburtslandVater,
					() -> schueler.hatMigrationshintergrund,
					() -> schueler.idStaatsangehoerigkeit,
					() -> schueler.idStaatsangehoerigkeit2,
					() -> schueler.idVerkehrspracheFamilie,
					() -> schueler.zuzugsjahr,
					this.kontext()));
			// Prüfe nur die Lernabschnitte, die in die Statistik eingehen, beim Lernabschnitt der letzten Versetzung aktiver Schüler nur die Daten zur Herkunft
			final SchuelerStatus status = SchuelerStatus.data().getWertByIDOrNull((long) schueler.status);
			for (final SchuelerLernabschnittStatistikGesamt lernabschnitt : schueler.lernabschnitte) {
				if (!istLernabschnittStatistikrelevant(status, lernabschnitt)) {
					continue;
				}
				final boolean istAktuell = (lernabschnitt.idSchuljahresabschnitt == gesamt.schule.idSchuljahresabschnitt);
				final boolean isLernabschnittLetzteVersetzung = ((status == SchuelerStatus.AKTIV) || (status == SchuelerStatus.EXTERN)) && !istAktuell;
				list.add(new ValidatorSlSchuelerLernabschnittsdaten(
						() -> lernabschnitt.idOrganisationsform,
						() -> lernabschnitt.idSchulgliederung,
						() -> lernabschnitt.idFachklasse,
						() -> lernabschnitt.hatSchwerbehinderungsNachweis,
						() -> this.mapFoerderschwerpunkte.get(lernabschnitt.idFoerderschwerpunkt1),
						() -> this.mapFoerderschwerpunkte.get(lernabschnitt.idFoerderschwerpunkt2),
						() -> lernabschnitt.idSchuljahresabschnitt,
						() -> lernabschnitt.idKlassenart,
						() -> lernabschnitt.idEpJahre,
						() -> lernabschnitt.idJahrgang,
						() -> idListJahrgaenge,
						isLernabschnittLetzteVersetzung,
						this.kontext()));
			}

			// Füge diese in die allgemeine Liste für die Ausführung ein und in die Map für den Schüler
			_validatoren.addAll(list);
			mapValidatorenSchueler.put(schueler.id, list);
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
	private boolean istLernabschnittStatistikrelevant(final SchuelerStatus status, final @NotNull SchuelerLernabschnittStatistikGesamt lernabschnitt) {
		if ((status == SchuelerStatus.ABGANG) || (status == SchuelerStatus.ABSCHLUSS)) {
			final Schuljahresabschnitt abschnitt = this.kontext().getSchuljahresabschnittByID(lernabschnitt.idSchuljahresabschnitt);
			return (abschnitt != null) && (abschnitt.schuljahr == (this.kontext().getSchuljahr() - 1));
		}
		if (status == SchuelerStatus.BEURLAUBT) {
			return this.kontext().getSchulform().istWeiterbildung();
		}
		return true;
	}


	/**
	 * Fügt die Subvalidatoren für die Klassendatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Klassendatensätzen
	 */
	private void addSubvalidatorenKlassen(final @NotNull StatistikGesamt gesamt) {
		// Leere zunächst die Map für die Klassenvalidatoren
		mapValidatorenKlassen.clear();

		// Id-Liste der Lehrer
		final @NotNull List<Long> idListLehrer = new ArrayList<>();
		for (final LehrerStatistikGesamt lehrer : gesamt.lehrer) {
			idListLehrer.add(lehrer.id);
		}

		// Klassenkürzelliste
		final @NotNull List<String> klassenKuerzelListe = new ArrayList<>();
		for (final KlassenStatistikGesamt klasse : gesamt.klassen) {
			klassenKuerzelListe.add(klasse.kuerzel);
		}

		// Ergänze die allgemeinen Validatoren unter der ID -1
		final @NotNull List<Validator> allgemein = new ArrayList<>();
		allgemein.add(new ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet(
				() -> gesamt.klassen,
				() -> null,
				this.kontext()));
		_validatoren.addAll(allgemein);
		mapValidatorenKlassen.put(-1L, allgemein);

		// Durchwandere die Klassendatensätze und ergänze die Subvalidatoren für die Klassen
		for (final KlassenStatistikGesamt klasse : gesamt.klassen) {
			// Erzeuge die Liste der Subvalidatoren für die Klasse
			final @NotNull List<Validator> list = new ArrayList<>();

			list.add(new ValidatorKaKlassenAbkuerzung(
					() -> klasse.kuerzel,
					() -> klassenKuerzelListe,
					this.kontext()));
			// Validatoren KK* laufen nur an der Oberfläche
			list.add(new ValidatorKlKlassenKlassenleitung(
					() -> klasse.klassenLeitungen,
					() -> idListLehrer,
					this.kontext()));
			// Validatoren KO* laufen nur an der Oberfläche
			list.add(new ValidatorKrKlassenReformpaedagogik(
					() -> gesamt.schule.idReformpaedagogik,
					() -> klasse.istReformpaedagogik,
					() -> klasse.idSchuljahresabschnitt,
					this.kontext()));
			// Validatoren KS* laufen nur an der Oberfläche
			list.add(new ValidatorKvKlassenJva(
					() -> klasse.istJva,
					() -> gesamt.schule.istJva,
					this.kontext()));

			// Füge diese in die allgemeine Liste für die Ausführung ein und in die Map für die Klasse
			_validatoren.addAll(list);
			mapValidatorenKlassen.put(klasse.id, list);
		}
	}


	/**
	 * Fügt die Subvalidatoren für die Kursdatensätze hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit den Kursdatensätzen
	 */
	private void addSubvalidatorenKurse(final @NotNull StatistikGesamt gesamt) {
		// Leere zunächst die Map für die Kursvalidatoren
		mapValidatorenKurse.clear();

		// Ergänze die allgemeinen Validatoren unter der ID -1
		final @NotNull List<Validator> allgemein = new ArrayList<>();
		// hier ggf. allgemeine Kurs-Validierung
		_validatoren.addAll(allgemein);
		mapValidatorenKurse.put(-1L, allgemein);

		// ID-Liste alle Lehrer
		final @NotNull List<Long> idsAlleLehrer = new ArrayList<>();
		for (final LehrerStatistikGesamt lehrer : gesamt.lehrer) {
			idsAlleLehrer.add(lehrer.id);
		}

		// Durchwandere die Kursdatensätze und ergänze die Subvalidatoren für die Kurse
		for (final KursStatistikGesamt kurs : gesamt.kurse) {
			// Erzeuge die Liste der Subvalidatoren für die Kurse
			final @NotNull List<Validator> list = new ArrayList<>();
			list.add(new ValidatorUfUnterrichtsverteilungsdatenFach(
					() -> this.mapFaecher.get(kurs.idFach),
					this.kontext()));
			list.add(new ValidatorUkUnterrichtsverteilungsdatenKursart(
					() -> gesamt.schule.idSchuljahresabschnitt,
					() -> kurs.kursartAllg,
					this.kontext()));
			list.add(new ValidatorUllUnterrichtsverteilungsdatenLehrkraefteLehrkraft(
					() -> kurs.idLehrer,
					() -> gesamt.lehrer,
					this.kontext()));
			list.add(new ValidatorUlwUnterrichtsverteilungsdatenLehrkraefteWochenstunden(
					() -> kurs.wochenstundenLehrer,
					this.kontext()));
			list.add(new ValidatorUwUnterrichtsverteilungsdatenWochenstunden(
					() -> (double) kurs.wochenstunden,
					this.kontext()));
			// ID-Liste der weiteren Lehrer
			final @NotNull List<Long> idsWeitereLehrer = new ArrayList<>();
			for (final KursLehrer idWeitererlehrer : kurs.weitereLehrer) {
				idsWeitereLehrer.add(idWeitererlehrer.idLehrer);
			}

			list.add(new ValidatorUzlUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft(
					() -> idsWeitereLehrer,
					() -> idsAlleLehrer,
					() -> kurs.idLehrer,
					this.kontext()));
			list.add(new ValidatorUzwUnterrichtsverteilungsdatenZusaetzlicheLehrkraefteWochenstunden(
					() -> kurs.wochenstundenLehrer,
					this.kontext()));

			// Füge diese in die allgemeine Liste für die Ausführung ein und in die Map für die Kurse
			_validatoren.addAll(list);
			mapValidatorenKurse.put(kurs.id, list);
		}
	}


	/**
	 * Fügt die Subvalidatoren für die internen Katalogehinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Fächer
	 */
	private void addSubvalidatorenKataloge(final @NotNull StatistikGesamt gesamt) {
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
	private void addSubvalidatorenKatalogOrte(final @NotNull StatistikGesamt gesamt) {
		for (final OrteStatistikGesamt ort : gesamt.orte) {
			_validatoren.add(new ValidatorIolIntKatalogOrteLand(
					() -> ort.idLand,
					this.kontext()));
			_validatoren.add(new ValidatorIooIntKatalogOrteOrtsname(
					() -> ort.plz,
					() -> ort.ortsname,
					() -> ort.idLand,
					this.kontext()));
			_validatoren.add(new ValidatorIopIntKatalogOrtePlz(
					() -> ort.plz,
					() -> ort.ortsname,
					() -> ort.idLand,
					this.kontext()));
		}
	}


	/**
	 * Fügt die Subvalidatoren für den Katalog der Fächer hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Fächer
	 */
	private void addSubvalidatorenKatalogFaecher(final @NotNull StatistikGesamt gesamt) {
		for (final FachStatistikGesamt fach : gesamt.faecher) {
			_validatoren.add(new ValidatorIaaIntKatalogFaecherAsdKatalog(
					() -> fach.kuerzelStatistik,
					this.kontext()));
			_validatoren.add(new ValidatorIabIntKatalogFaecherBilingualeSprache(
					() -> fach.idBilingualeSprache,
					this.kontext()));
		}
	}


	/**
	 * Fügt die Subvalidatoren für den Katalog der Förderschwerpunkte hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Förderschwerpunkte
	 */
	private void addSubvalidatorenKatalogFoerderschwerpunkte(final @NotNull StatistikGesamt gesamt) {
		for (final FoerderschwerpunktStatistikGesamt foerderschwerpunkt : gesamt.foederschwerpunkte) {
			_validatoren.add(new ValidatorIfaIntKatalogFoerderschwerpunkteAsdKatalog(
					() -> foerderschwerpunkt.idKatalog,
					this.kontext()));
		}
	}


	/**
	 * Fügt die Subvalidatoren für den Katalog der Religionen hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Religionen
	 */
	private void addSubvalidatorenKatalogReligion(final @NotNull StatistikGesamt gesamt) {
		for (final ReligionStatistikGesamt religion : gesamt.religionen) {
			_validatoren.add(new ValidatorIkaIntKatalogKonfessionenAsdKatalog(
					() -> religion.idKatalog,
					this.kontext()));
		}
	}


	/**
	 * Fügt die Subvalidatoren für die Zusatzerhebungen hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Zusatzerhebungen
	 */
	private void addSubvalidatorenZusatzerhebungen(final @NotNull StatistikGesamt gesamt) {
		//TODO: Fehler hier
		 final ZusatzerhebungenStatistikGesamt zusatzerhebungen = gesamt.zusatzerhebungen;
			_validatoren.add(new ValidatorAzSchuleZusatzerhebungen(
					() -> zusatzerhebungen.idInternatArt,
					() -> zusatzerhebungen.anzahlInternatplaetzeJungenMoeglich,
					() -> zusatzerhebungen.anzahlInternatplaetzeJungenBelegt,
					() -> zusatzerhebungen.anzahlInternatplaetzeMaedchenMoeglich,
					() -> zusatzerhebungen.anzahlInternatplaetzeMaedchenBelegt,
					() -> zusatzerhebungen.anzahlInternatplaetzeNeutralMoeglich,
					() -> zusatzerhebungen.anzahlInternatplaetzeNeutralBelegt,
					this.kontext()));
	}


	/**
	 * Fügt die Subvalidatoren für den Katalog der Jahrgänge hinzu.
	 *
	 * @param gesamt   die Statistikdaten mit dem Katalog der Jahrgänge
	 */
	private void addSubvalidatorenKatalogJahrgaenge(final @NotNull StatistikGesamt gesamt) {
		for (final JahrgaengeStatistikGesamt jahrgang : gesamt.jahrgaenge) {
			_validatoren.add(new ValidatorIjjaIntKatalogJahrgaengeJahrgangAsdKatalog(
					() -> jahrgang.idKatalog,
					this.kontext()));
		}
	}


	/**
	 * Gibt die Liste der Validatoren für den Schüler mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Schülers
	 *
	 * @return die Liste der Validatoren
	 */
	public @NotNull List<Validator> getBySchuelerID(final long id) {
		final List<Validator> result = mapValidatorenSchueler.get(id);
		if (result == null) {
			return new ArrayList<>();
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
	public @NotNull List<Validator> getByLehrerID(final long id) {
		final List<Validator> result = mapValidatorenLehrer.get(id);
		if (result == null) {
			return new ArrayList<>();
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
	public @NotNull List<Validator> getByKlassenID(final long id) {
		final List<Validator> result = mapValidatorenKlassen.get(id);
		if (result == null) {
			return new ArrayList<>();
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
	public @NotNull List<Validator> getByKursID(final long id) {
		final List<Validator> result = mapValidatorenKurse.get(id);
		if (result == null) {
			return new ArrayList<>();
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
	public @NotNull List<ValidatorFehler> getFehlerBySchuelerID(final long id) {
		return Validator.getFehlerOfListe(this.getBySchuelerID(id));
	}


	/**
	 * Gibt die Liste der Validator-Fehler für den Lehrer mit der übergebenen ID zurück.
	 *
	 * @param id   die ID des Lehrers
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerByLehrerID(final long id) {
		return Validator.getFehlerOfListe(this.getByLehrerID(id));
	}


	/**
	 * Gibt die Liste der Validator-Fehler für die Klasse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerByKlassenID(final long id) {
		return Validator.getFehlerOfListe(this.getByKlassenID(id));
	}


	/**
	 * Gibt die Liste der Validator-Fehler für die Kurse mit der übergebenen ID zurück.
	 *
	 * @param id   die ID der Kurse
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerByKursID(final long id) {
		return Validator.getFehlerOfListe(this.getByKursID(id));
	}


	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Schüler zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerSchueler() {
		return Validator.getFehlerOfListen(mapValidatorenSchueler.values());
	}


	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Lehrer zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerLehrer() {
		return Validator.getFehlerOfListen(mapValidatorenLehrer.values());
	}


	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Klassen zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerKlassen() {
		return Validator.getFehlerOfListen(mapValidatorenKlassen.values());
	}


	/**
	 * Gibt die Liste aller Validator-Fehler für den Bereich Kurse zurück.
	 *
	 * @return die Liste der Fehler
	 */
	public @NotNull List<ValidatorFehler> getFehlerKurse() {
		return Validator.getFehlerOfListen(mapValidatorenKurse.values());
	}

	private void buildMapFoerderschwerpunkte(final @NotNull StatistikGesamt gesamt) {
		this.mapFoerderschwerpunkte.clear();
		for (final @NotNull FoerderschwerpunktStatistikGesamt fsp : gesamt.foederschwerpunkte) {
			this.mapFoerderschwerpunkte.put(fsp.id, fsp.idKatalog);
		}
	}

	private void buildMapJahrgaenge(final @NotNull StatistikGesamt gesamt) {
		this.mapJahrgaenge.clear();
		for (final @NotNull JahrgaengeStatistikGesamt jahrgang : gesamt.jahrgaenge) {
			if (jahrgang.idKatalog != null) {
				this.mapJahrgaenge.put(jahrgang.id, jahrgang.idKatalog);
			}
		}
	}

	private void buildMapFaecher(final @NotNull StatistikGesamt gesamt) {
		this.mapFaecher.clear();
		for (final @NotNull FachStatistikGesamt fach : gesamt.faecher) {
			// Verwende den letzten Eintrag, wenn das Fach im Schuljahr nicht gültig ist, damit UF02 dies erkennt
			FachKatalogEintrag eintrag = Fach.data().getEintragBySchuljahrUndSchluessel(this.kontext().getSchuljahr(), fach.kuerzelStatistik);
			if (eintrag == null) {
				eintrag = Fach.data().getLastEintragBySchluesselOrNull(fach.kuerzelStatistik);
			}
			this.mapFaecher.put(fach.id, (eintrag == null) ? -1L : eintrag.id);
		}
	}

	@Override
	protected boolean pruefe() {
		_validatoren.clear();
		_validatoren.addAll(validatoren);

		final @NotNull StatistikGesamt gesamt = _gesamt.get();

		buildMapFoerderschwerpunkte(gesamt);
		buildMapJahrgaenge(gesamt);
		buildMapFaecher(gesamt);

		// Erzeuge dynamisch Subvalidatoren anhand der übergebenen Daten zur späteren Ausführung in diesem Validator
		this.addSubvalidatorenSchule(gesamt);
		this.addSubvalidatorenLehrer(gesamt);
		this.addSubvalidatorenSchueler(gesamt);
		this.addSubvalidatorenKlassen(gesamt);
		this.addSubvalidatorenKurse(gesamt);
		this.addSubvalidatorenKataloge(gesamt);


		return true;
	}

}
