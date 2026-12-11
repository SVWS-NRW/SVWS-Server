package de.svws_nrw.service.gost;

import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.mapper.gost.GostJahrgangMapper;
import de.svws_nrw.repo.DbConnectionProvider;
import de.svws_nrw.repo.benutzer.BenutzerRepositoryFactory;
import de.svws_nrw.repo.gost.GostRepositoryFactory;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.gost.klausuren.GostKlausurenRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.repo.lehrer.LehrerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.crypto.CryptoServiceFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schueler.SchuelerServiceFactory;

/**
 * Eine Factory zum Erstellen der Services für die gymnasiale Oberstufe
 */
public final class GostServiceFactory {

	/** die Factory für die Repositories für die gymnasiale Oberstufe */
	private final GostRepositoryFactory gostRepositoryFactory;

	/** die Factory für die Schüler-Repositories */
	private final SchuelerRepositoryFactory schuelerRepositoryFactory;

	/** die Factory für die Lehrer-Repositories */
	private final LehrerRepositoryFactory lehrerRepositoryFactory;

	/** die Factory für die Benutzer-Repositories */
	private final BenutzerRepositoryFactory benutzerRepositoryFactory;

	/** die Factory für die Katalog-Repositories */
	private final KatalogRepositoryFactory katalogRepositoryFactory;

	/** die Factory für die Schul-Repositories */
	private final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory;

	/** die Factory für die Benutzer-Services */
	private final BenutzerServiceFactory benutzerServiceFactory;

	/** die Factory für die kryptographischen Services */
	private final CryptoServiceFactory cryptoServiceFactory;

	/** die Factory für die Schüler-Services */
	private final SchuelerServiceFactory schuelerServiceFactory;

	/** die Factory für die Repositories für die Klausurplanung für die gymnasiale Oberstufe */
	private final GostKlausurenRepositoryFactory gostKlausurenRepositoryFactory;

	/** gibt an, ob die Services die Planung einer Wiederholung unberücksichtigt lassen und mit den Daten der aktuellen Planung arbeiten */
	private final boolean aktuellePlanung;


	/**
	 * Erstellt eine neue Service-Factory
	 *
	 * @param gostRepositoryFactory            die Factory für die Repositories für die gymnasiale Oberstufe
	 * @param schuelerRepositoryFactory        die Factory für Schüler-Repositories
	 * @param lehrerRepositoryFactory          die Factory für Lehrer-Repositories
	 * @param benutzerRepositoryFactory        die Factory für Benutzer-Repositories
	 * @param katalogRepositoryFactory        die Factory für die Katalog-Repositories
	 * @param eigeneSchuleRepositoryFactory          die Factory für Schul-Repositories
	 * @param benutzerServiceFactory           die Factory für die Benutzer-Services
	 * @param cryptoServiceFactory             die Factory für die kryptographischen Services
	 * @param schuelerServiceFactory           die Factory für die Schüler-Services
	 * @param gostKlausurenRepositoryFactory   die Factory für die Klausuren in der gymnasialen Oberstufe
	 * @param aktuellePlanung                  true, wenn die Services mit den Daten der aktuellen Planung arbeiten
	 */
	private GostServiceFactory(final GostRepositoryFactory gostRepositoryFactory,
			final SchuelerRepositoryFactory schuelerRepositoryFactory,
			final LehrerRepositoryFactory lehrerRepositoryFactory,
			final BenutzerRepositoryFactory benutzerRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory,
			final CryptoServiceFactory cryptoServiceFactory,
			final SchuelerServiceFactory schuelerServiceFactory,
			final GostKlausurenRepositoryFactory gostKlausurenRepositoryFactory,
			final boolean aktuellePlanung) {
		this.gostRepositoryFactory = gostRepositoryFactory;
		this.schuelerRepositoryFactory = schuelerRepositoryFactory;
		this.lehrerRepositoryFactory = lehrerRepositoryFactory;
		this.benutzerRepositoryFactory = benutzerRepositoryFactory;
		this.katalogRepositoryFactory = katalogRepositoryFactory;
		this.eigeneSchuleRepositoryFactory = eigeneSchuleRepositoryFactory;
		this.benutzerServiceFactory = benutzerServiceFactory;
		this.cryptoServiceFactory = cryptoServiceFactory;
		this.schuelerServiceFactory = schuelerServiceFactory;
		this.gostKlausurenRepositoryFactory = gostKlausurenRepositoryFactory;
		this.aktuellePlanung = aktuellePlanung;
	}


	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param gostRepositoryFactory       die Factory für die Repositories für die gymnasiale Oberstufe
	 * @param schuelerRepositoryFactory   die Factory für Schüler-Repositories
	 * @param lehrerRepositoryFactory     die Factory für Lehrer-Repositories
	 * @param benutzerRepositoryFactory   die Factory für Benutzer-Repositories
	 * @param katalogRepositoryFactory   die Factory für die Katalog-Repositories
	 * @param eigeneSchuleRepositoryFactory     die Factory für Schul-Repositories
	 * @param benutzerServiceFactory      die Factory für die Benutzer-Services
	 * @param cryptoServiceFactory        die Factory für die kryptographischen Services
	 * @param schuelerServiceFactory      die Factory für die Schüler-Services
	 * @param gostKlausurenRepositoryFactory   die Factory für die Klausuren in der gymnasialen Oberstufe
	 *
	 * @return die Factory
	 */
	public static GostServiceFactory getNewInstance(final GostRepositoryFactory gostRepositoryFactory,
			final SchuelerRepositoryFactory schuelerRepositoryFactory,
			final LehrerRepositoryFactory lehrerRepositoryFactory,
			final BenutzerRepositoryFactory benutzerRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory,
			final CryptoServiceFactory cryptoServiceFactory,
			final SchuelerServiceFactory schuelerServiceFactory,
			final GostKlausurenRepositoryFactory gostKlausurenRepositoryFactory) {
		return new GostServiceFactory(gostRepositoryFactory, schuelerRepositoryFactory, lehrerRepositoryFactory, benutzerRepositoryFactory,
				katalogRepositoryFactory, eigeneSchuleRepositoryFactory, benutzerServiceFactory, cryptoServiceFactory, schuelerServiceFactory,
				gostKlausurenRepositoryFactory, false);
	}


	/**
	 * Erzeugt eine Service-Factory für die aktuelle Planung. Ihre Services lesen und schreiben bei einem Schüler mit Wiederholung
	 * die Fachwahlen und GKL-Wahlen des bisherigen Jahrgangs statt der Planung für den neuen Jahrgang.
	 *
	 * @return die Factory
	 */
	public GostServiceFactory fuerAktuellePlanung() {
		return new GostServiceFactory(gostRepositoryFactory, schuelerRepositoryFactory, lehrerRepositoryFactory, benutzerRepositoryFactory,
				katalogRepositoryFactory, eigeneSchuleRepositoryFactory, benutzerServiceFactory, cryptoServiceFactory, schuelerServiceFactory,
				gostKlausurenRepositoryFactory, true);
	}


	/**
	 * Gibt das Repository für die Fachwahlen der Laufbahnplanung zurück. Für die aktuelle Planung sind das die Fachwahlen des
	 * bisherigen Jahrgangs, sonst bei einem Schüler mit Wiederholung die Fachwahlen für den neuen Jahrgang.
	 *
	 * @return das Repository
	 */
	private GostSchuelerFachbelegungenRepository getPlanungFachbelegungenRepository() {
		return aktuellePlanung ? gostRepositoryFactory.getGostSchuelerFachbelegungenRepository()
				: gostRepositoryFactory.getGostSchuelerPlanungFachbelegungenRepository();
	}


	/**
	 * Erstellt einen neuen Service für die Fächer der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostFaecherService getGostFaecherService() {
		return new GostFaecherService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				katalogRepositoryFactory.getFachRepository(),
				gostRepositoryFactory.getGostJahrgangFaecherRepository());
	}


	/**
	 * Erstellt einen neuen Service für die Beratungslehrer der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostBeratungslehrerService getGostBeratungslehrerService() {
		return new GostBeratungslehrerService(lehrerRepositoryFactory.getLehrerRepository(),
				gostRepositoryFactory.getGostJahrgangBeratungslehrerRepository());
	}


	/**
	 * Erstellt einen neuen Service für die Schüler der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostSchuelerService getGostSchuelerService() {
		return new GostSchuelerService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				katalogRepositoryFactory.getJahrgangRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerFachbelegungenRepository(),
				gostRepositoryFactory.getGostSchuelerWiederholungRepository(),
				gostRepositoryFactory.getGostSchuelerWiederholungFachwahlenRepository(),
				gostRepositoryFactory.getGostJahrgangsdatenRepository(),
				benutzerServiceFactory.getBenutzerKompetenzService(),
				aktuellePlanung);
	}


	/**
	 * Erstellt einen neuen Service für die Liste der Abiturjahrgänge der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostJahrgangslisteService getGostJahrgangslisteService() {
		final var eigeneSchuleServiceFactory = EigeneSchuleServiceFactory.getNewInstance(eigeneSchuleRepositoryFactory);
		return new GostJahrgangslisteService(eigeneSchuleServiceFactory.getSchuleService(),
				eigeneSchuleServiceFactory.getSchuljahresabschnittService(),
				katalogRepositoryFactory.getJahrgangRepository(),
				gostRepositoryFactory.getGostJahrgangsdatenRepository(),
				gostRepositoryFactory.getGostJahrgangsinformationenRepository(),
				GostJahrgangMapper.INSTANCE);
	}


	/**
	 * Erstellt einen neuen Service für GOSt-Belegungen zu Kursen.
	 *
	 * @return der Service
	 */
	public GostKursBelegungService getGostKursBelegungService() {
		return new GostKursBelegungService(schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository());
	}


	/**
	 * Erstellt einen neuen Service für die Aggregation der Abiturdaten aus den Leistungsdaten und den Fachwahlen der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostAbiturdatenService getGostAbiturdatenService() {
		return new GostAbiturdatenService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				katalogRepositoryFactory.getJahrgangRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				gostRepositoryFactory.getGostSchuelerFachbelegungenRepository(),
				this.getPlanungFachbelegungenRepository(),
				benutzerServiceFactory.getBenutzerKompetenzService(),
				schuelerServiceFactory.getSchuelerSprachdatenService(),
				this.getGostFaecherService(),
				this.getGostSchuelerService());
	}


	/**
	 * Erstellt einen neuen Service für die Fachwahlen der der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostFachwahlService getGostFachwahlService() {
		return new GostFachwahlService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				katalogRepositoryFactory.getJahrgangRepository(),
				katalogRepositoryFactory.getFachRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				this.getPlanungFachbelegungenRepository(),
				gostRepositoryFactory.getGostJahrgangsdatenRepository(),
				gostRepositoryFactory.getGostJahrgangFachbelegungenRepository(),
				gostKlausurenRepositoryFactory.getGostKlausurenVorgabeRepository(),
				this.getGostAbiturdatenService(),
				this.getGostSchuelerService());
	}


	/**
	 * Erstellt einen neuen Service für die aggregierten Fachwahlen eines Abiturjahrgangs der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostJahrgangFachwahlService getGostJahrgangFachwahlService() {
		return new GostJahrgangFachwahlService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				katalogRepositoryFactory.getFachRepository(),
				this.getGostAbiturdatenService(),
				this.getGostSchuelerService());
	}


	/**
	 * Erstellt einen neuen Service für die Wahlen zu gleichwertigen komplexen Leistungsnachweisen in der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostSchuelerGKLWahlService getGostSchuelerGKLWahlService() {
		return new GostSchuelerGKLWahlService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				this.getGostSchuelerService(),
				gostKlausurenRepositoryFactory.getGostKlausurenVorgabeRepository());
	}


	/**
	 * Erstellt einen neuen Service für die Simulation der Abiturzulassung der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public GostZulassungSimulationService getGostZulassungSimulationService() {
		return new GostZulassungSimulationService(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerWiederholungRepository(),
				this.getGostSchuelerService(),
				aktuellePlanung);
	}


	/**
	 * Erstellt einen neuen Export-Service für die Laufbahnplanung der gymnasialen Oberstufe (Datenformat - Version 1)
	 *
	 * @return der Service
	 */
	public GostLaufbahnplanungExportV1Service getGostLaufbahnplanungExportV1Service() {
		return new GostLaufbahnplanungExportV1Service(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				gostRepositoryFactory.getGostJahrgangFachkombinationenRepository(),
				gostRepositoryFactory.getGostJahrgangsdatenRepository(),
				cryptoServiceFactory.getSchuelerCredentialsService(),
				this.getGostAbiturdatenService(),
				this.getGostFaecherService(),
				this.getGostBeratungslehrerService());
	}


	/**
	 * Erstellt einen neuen Import-Service für die Laufbahnplanung der gymnasialen Oberstufe (Datenformat - Version 1)
	 *
	 * @return der Service
	 */
	public GostLaufbahnplanungImportV1Service getGostLaufbahnplanungImportV1Service() {
		return new GostLaufbahnplanungImportV1Service(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				this.getPlanungFachbelegungenRepository(),
				cryptoServiceFactory.getSchuelerCredentialsService(),
				this.getGostAbiturdatenService(),
				this.getGostFaecherService());
	}

	/**
	 * Erstellt einen neuen Export-Service für die Laufbahnplanung der gymnasialen Oberstufe (Datenformat - Version 1)
	 *
	 * @return der Service
	 */
	public GostLaufbahnplanungExportV2Service getGostLaufbahnplanungExportV2Service() {
		return new GostLaufbahnplanungExportV2Service(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				gostRepositoryFactory.getGostJahrgangFachkombinationenRepository(),
				gostRepositoryFactory.getGostJahrgangsdatenRepository(),
				gostKlausurenRepositoryFactory.getGostKlausurenVorgabeRepository(),
				cryptoServiceFactory.getSchuelerCredentialsService(),
				this.getGostAbiturdatenService(),
				this.getGostFaecherService(),
				this.getGostBeratungslehrerService(),
				this.getGostSchuelerService());
	}


	/**
	 * Erstellt einen neuen Service für den Versand der Laufbahnplanungs-Dateien per E-Mail an die Schüler
	 *
	 * @return der Service
	 */
	public GostLaufbahnplanungEmailService getGostLaufbahnplanungEmailService() {
		return new GostLaufbahnplanungEmailService(schuelerRepositoryFactory.getSchuelerRepository(),
				benutzerServiceFactory.getBenutzerKompetenzService(),
				this.getGostSchuelerService(),
				this.getGostLaufbahnplanungExportV2Service(),
				new DataEmailSend(DbConnectionProvider.getConnection()));
	}


	/**
	 * Erstellt einen neuen Import-Service für die Laufbahnplanung der gymnasialen Oberstufe (Datenformat - Version 1)
	 *
	 * @return der Service
	 */
	public GostLaufbahnplanungImportV2Service getGostLaufbahnplanungImportV2Service() {
		return new GostLaufbahnplanungImportV2Service(benutzerRepositoryFactory.getBenutzerAllgemeinRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				gostRepositoryFactory.getGostSchuelerRepository(),
				this.getPlanungFachbelegungenRepository(),
				cryptoServiceFactory.getSchuelerCredentialsService(),
				this.getGostAbiturdatenService(),
				this.getGostFaecherService(),
				this.getGostSchuelerService());
	}

}
