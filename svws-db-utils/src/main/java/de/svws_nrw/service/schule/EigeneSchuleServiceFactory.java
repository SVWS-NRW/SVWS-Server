package de.svws_nrw.service.schule;

import de.svws_nrw.mapper.schule.SchuljahresabschnittMapper;
import de.svws_nrw.mapper.schule.schulinternefunktion.SchulinterneFunktionMapper;
import de.svws_nrw.mapper.schule.teilstandort.TeilstandortMapper;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungService;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionService;
import de.svws_nrw.service.schule.teilstandort.TeilstandortService;

/**
 * Eine Factory zum Erstellen der Statistik-spezifischen Services
 */
public final class EigeneSchuleServiceFactory {

	/** die Factory für die Schule-Repositories */
	private final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory;


	/**
	 * Erstellt eine neue Service-Factory
	 *
	 * @param eigeneSchuleRepositoryFactory   die Factory für Schule-Repositories
	 */
	private EigeneSchuleServiceFactory(final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory) {
		this.eigeneSchuleRepositoryFactory = eigeneSchuleRepositoryFactory;
	}


	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param eigeneSchuleRepositoryFactory   die Factory für Schule-Repositories
	 *
	 * @return die neue Factory-Instanz
	 */
	public static EigeneSchuleServiceFactory getNewInstance(final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory) {
		return new EigeneSchuleServiceFactory(eigeneSchuleRepositoryFactory);
	}


	/**
	 * Erstellt einen neuen Schule-Service für den Zugriff auf die Schuldaten.
	 *
	 * @return der Service für die Schuldaten
	 */
	public EigeneSchuleService getSchuleService() {
		return new EigeneSchuleService(
				eigeneSchuleRepositoryFactory.getSchuleRepository(),
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository()
		);
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf Schuljahresabschnitte.
	 *
	 * @return der Service für die Schuljahresabschnitte
	 */
	public SchuljahresabschnittService getSchuljahresabschnittService() {
		return new SchuljahresabschnittService(eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(), eigeneSchuleRepositoryFactory.getSchuleRepository(),
				SchuljahresabschnittMapper.INSTANCE);
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf die an der Schule vorhandenen Schulgliederungen.
	 *
	 * @return der Service für die Schulgliederungen der Schule
	 */
	public SchuleSchulgliederungService getSchuleSchulgliederungService() {
		return new SchuleSchulgliederungService(eigeneSchuleRepositoryFactory.getSchuleSchulgliederungRepository(), getSchuleService());
	}

	/**
	 * Erstellt einen neuen Teilstandort-Service für den Zugriff auf Teilstandorte
	 *
	 * @return der Service für die Teilstandorte
	 */
	public TeilstandortService getTeilstandortService() {
		return new TeilstandortService(eigeneSchuleRepositoryFactory.getTeilstandortRepository(), TeilstandortMapper.INSTANCE);
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf den Katalog der schulinternen Funktionen.
	 *
	 * @return der Service für die schulinternen Funktionen
	 */
	public SchulinterneFunktionService getSchulinterneFunktionService() {
		return new SchulinterneFunktionService(eigeneSchuleRepositoryFactory.getSchulinterneFunktionRepository(),
				SchulinterneFunktionMapper.INSTANCE);
	}
}
