package de.svws_nrw.service.abschluesse;

import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;

/**
 * Eine Factory zum Erstellen der Services für die Abschlüsse
 */
public final class AbschlussServiceFactory {

	/** die Factory für die Schul-Repositories */
	private final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory;

	/** die Factory für die Schüler-Repositories */
	private final SchuelerRepositoryFactory schuelerRepositoryFactory;

	/** die Factory für die Katalog-Repositories */
	private final KatalogRepositoryFactory katalogRepositoryFactory;

	/** die Factory für die Benutzer-Services */
	private final BenutzerServiceFactory benutzerServiceFactory;


	/**
	 * Erstellt eine neue Service-Factory
	 *
	 * @param eigeneSchuleRepositoryFactory          die Factory für Schul-Repositories
	 * @param schuelerRepositoryFactory        die Factory für Schüler-Repositories
	 * @param katalogRepositoryFactory         die Factory für Katalog-Repositories
	 * @param benutzerServiceFactory           die Factory für Benutzer-Services
	 */
	private AbschlussServiceFactory(final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final SchuelerRepositoryFactory schuelerRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory) {
		this.eigeneSchuleRepositoryFactory = eigeneSchuleRepositoryFactory;
		this.schuelerRepositoryFactory = schuelerRepositoryFactory;
		this.katalogRepositoryFactory = katalogRepositoryFactory;
		this.benutzerServiceFactory = benutzerServiceFactory;
	}


	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param eigeneSchuleRepositoryFactory     die Factory für Schul-Repositories
	 * @param schuelerRepositoryFactory   die Factory für Schüler-Repositories
	 * @param katalogRepositoryFactory    die Factory für Katalog-Repositories
	 * @param benutzerServiceFactory      die Factory für Benutzer-Services
	 *
	 * @return die Factory
	 */
	public static AbschlussServiceFactory getNewInstance(final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final SchuelerRepositoryFactory schuelerRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory) {
		return new AbschlussServiceFactory(eigeneSchuleRepositoryFactory, schuelerRepositoryFactory, katalogRepositoryFactory, benutzerServiceFactory);
	}


	/**
	 * Erstellt einen neuen Service für die Fächer der gymnasialen Oberstufe
	 *
	 * @return der Service
	 */
	public AbschlussService getAbschlussService() {
		return new AbschlussService(eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				eigeneSchuleRepositoryFactory.getSchuleRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				benutzerServiceFactory.getBenutzerKompetenzService());
	}


	/**
	 * Erstellt einen neuen Service für die Fächer der Abschlussberechnung an der Gesamtschule
	 *
	 * @return der Service
	 */
	public GesamtschuleAbschlussFaecherService getGesamtschuleAbschlussFaecherService() {
		return new GesamtschuleAbschlussFaecherService(eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				eigeneSchuleRepositoryFactory.getSchuleRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				katalogRepositoryFactory.getFachRepository());
	}


	/**
	 * Erstellt einen neuen Service für die Abschlussberechnung
	 *
	 * @return der Service
	 */
	public AbschlussberechnungService getAbschlussberechnungService() {
		return new AbschlussberechnungService(eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				eigeneSchuleRepositoryFactory.getSchuleRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				schuelerRepositoryFactory.getSchuelerRepository(),
				schuelerRepositoryFactory.getSchuelerSprachenfolgeRepository(),
				katalogRepositoryFactory.getFachRepository(),
				benutzerServiceFactory.getBenutzerKompetenzService());
	}

}
