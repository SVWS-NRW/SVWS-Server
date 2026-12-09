package de.svws_nrw.service.schulwechsel;

import de.svws_nrw.mapper.schulwechsel.abgang.SchulwechselAbgangMapper;
import de.svws_nrw.mapper.schulwechsel.dokument.SchulwechselDokumentMapper;
import de.svws_nrw.mapper.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungMapper;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.repo.benutzer.BenutzerRepositoryFactory;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.repo.schulwechsel.SchulwechselRepositoryFactory;
import de.svws_nrw.schulwechsel.XSchuleSchuelerWechselDeserializer;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.schueler.SchuelerServiceFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schulwechsel.abgang.SchulwechselAbgangService;
import de.svws_nrw.service.schulwechsel.client.SchulbewerbungClientFactory;
import de.svws_nrw.service.schulwechsel.dokument.SchulwechselDokumentService;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.NeuaufnahmeTargetService;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungService;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.SchulwechselNeuaufnahmeService;

/**
 * Factory für die Services im Bereich Schulwechsel.
 */
public final class SchulwechselServiceFactory {

	private final SchulwechselRepositoryFactory repoFactory;
	private final SchuelerRepositoryFactory schuelerRepoFactory;
	private final SchulbewerbungClientFactory clientFactory;
	private final SchuelerServiceFactory schuelerServiceFactory;
	private final EigeneSchuleServiceFactory eigeneSchuleServiceFactory;
	private final KatalogRepositoryFactory katalogRepositoryFactory;
	private final BenutzerServiceFactory benutzerServiceFactory;

	private SchulwechselServiceFactory(
			final SchulwechselRepositoryFactory repoFactory,
			final SchuelerRepositoryFactory schuelerRepoFactory,
			final SchulbewerbungClientFactory clientFactory,
			final SchuelerServiceFactory schuelerServiceFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory) {
		this.repoFactory = repoFactory;
		this.schuelerRepoFactory = schuelerRepoFactory;
		this.clientFactory = clientFactory;
		this.schuelerServiceFactory = schuelerServiceFactory;
		this.eigeneSchuleServiceFactory = eigeneSchuleServiceFactory;
		this.katalogRepositoryFactory = katalogRepositoryFactory;
		this.benutzerServiceFactory = benutzerServiceFactory;
	}

	/**
	 * Erstellt eine neue Instanz mit allen expliziten Abhängigkeiten (für Tests).
	 *
	 * @param repoFactory                die Repository-Factory
	 * @param schuelerRepoFactory        die Repository-Factory für das Schüler-Repository
	 * @param clientFactory              die Client-Factory
	 * @param schuelerServiceFactory     die Service-Factory für Schüler
	 * @param eigeneSchuleServiceFactory die Service-Factory für die eigene Schule
	 * @param katalogRepositoryFactory   die Repository-Factory für die Kataloge
	 * @param benutzerServiceFactory     die Service-Factory für die Kompetenzen des Benutzers
	 * @return eine neue {@link SchulwechselServiceFactory}
	 */
	public static SchulwechselServiceFactory getNewInstance(
			final SchulwechselRepositoryFactory repoFactory,
			final SchuelerRepositoryFactory schuelerRepoFactory,
			final SchulbewerbungClientFactory clientFactory,
			final SchuelerServiceFactory schuelerServiceFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final BenutzerServiceFactory benutzerServiceFactory) {
		return new SchulwechselServiceFactory(repoFactory, schuelerRepoFactory, clientFactory, schuelerServiceFactory,
				eigeneSchuleServiceFactory, katalogRepositoryFactory, benutzerServiceFactory);
	}

	/**
	 * Erstellt eine neue Instanz mit Produktiv-Defaults. Die Datenbankverbindung des Requests muss bereits gesetzt sein.
	 *
	 * @return eine neue {@link SchulwechselServiceFactory}
	 */
	public static SchulwechselServiceFactory getNewInstance() {
		return getNewInstance(
				SchulwechselRepositoryFactory.getNewInstance(),
				SchuelerRepositoryFactory.getNewInstance(),
				SchulbewerbungClientFactory.getNewInstance(OAuthHttpClientFactory.getNewInstance()),
				SchuelerServiceFactory.getNewInstance(),
				getNewEigeneSchuleServiceFactory(),
				KatalogRepositoryFactory.getNewInstance(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance())
		);
	}

	private static EigeneSchuleServiceFactory getNewEigeneSchuleServiceFactory() {
		return EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance());
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselAbgangService}.
	 *
	 * @return ein neuer Service
	 */
	public SchulwechselAbgangService getSchulwechselAbgangService() {
		return new SchulwechselAbgangService(
				this.repoFactory.getSchulwechselAbgangRepository(),
				schuelerRepoFactory.getSchuelerRepository(),
				SchulwechselAbgangMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselDokumentService}.
	 *
	 * @return ein neuer Service
	 */
	public SchulwechselDokumentService getSchulwechselDokumentService() {
		return new SchulwechselDokumentService(
				this.repoFactory.getSchulwechselDokumentRepository(),
				SchulwechselDokumentMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselErfolgreicheBewerbungService}.
	 *
	 * @return ein neuer Service
	 */
	public SchulwechselErfolgreicheBewerbungService getSchulwechselErfolgreicheBewerbungService() {
		final var neuaufnahmeService = new SchulwechselNeuaufnahmeService(
				this.schuelerRepoFactory.getSchuelerRepository(),
				katalogRepositoryFactory.getOrtRepository(),
				schuelerServiceFactory.getSchuelerCreateService(),
				schuelerServiceFactory.getSchuelerStammdatenService(),
				benutzerServiceFactory.getBenutzerKompetenzService()
		);
		final var neuaufnahmeTargetService = new NeuaufnahmeTargetService(
				eigeneSchuleServiceFactory.getSchuleService(),
				eigeneSchuleServiceFactory.getSchuljahresabschnittService(),
				katalogRepositoryFactory.getJahrgangRepository()
		);
		return new SchulwechselErfolgreicheBewerbungService(
				this.repoFactory.getSchulwechselErfolgreicheBewerbungRepository(),
				SchulwechselErfolgreicheBewerbungMapper.INSTANCE,
				this.getSchulwechselDokumentService(),
				this.clientFactory.getErfolgreicheBewerbungenClient(),
				new XSchuleSchuelerWechselDeserializer(),
				neuaufnahmeService,
				neuaufnahmeTargetService
		);
	}

}
