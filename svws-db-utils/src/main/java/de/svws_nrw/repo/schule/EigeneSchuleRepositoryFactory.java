package de.svws_nrw.repo.schule;

import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOSchulleitung;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungsKlassen;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.dto.current.schild.schule.DTOStatistikZusatzerhebungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOTeilstandorte;
import de.svws_nrw.repo.RepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungKlasseRepository;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungKlasseRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungenRepository;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungenRepositoryImpl;
import de.svws_nrw.repo.schule.schulgliederung.SchuleSchulgliederungRepository;
import de.svws_nrw.repo.schule.schulgliederung.SchuleSchulgliederungRepositoryImpl;
import de.svws_nrw.repo.schule.schulinternefunktion.SchulinterneFunktionRepository;
import de.svws_nrw.repo.schule.schulinternefunktion.SchulinterneFunktionRepositoryImpl;
import de.svws_nrw.repo.schule.schulleitung.SchulleitungRepository;
import de.svws_nrw.repo.schule.schulleitung.SchulleitungRepositoryImpl;
import de.svws_nrw.repo.schule.teilstandort.TeilstandortRepository;
import de.svws_nrw.repo.schule.teilstandort.TeilstandortRepositoryImpl;

/**
 * Eine Factory zum Erstellen von Repositories für Datenbank-Entitäten und ggf. auch komplexere Abfragen.
 */
public final class EigeneSchuleRepositoryFactory extends RepositoryFactory {

	/**
	 * Erstellt eine neue Factory-Instanz
	 *
	 * @return die neue Factory
	 */
	public static EigeneSchuleRepositoryFactory getNewInstance() {
		return new EigeneSchuleRepositoryFactory();
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOEigeneSchule}.
	 *
	 * @return das Repository-Objekt
	 */
	public EigeneSchuleRepository getSchuleRepository() {
		return getOrCreate(EigeneSchuleRepository.class, () -> new EigeneSchuleRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOSchulleitung}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchulleitungRepository getSchulleitungRepository() {
		return getOrCreate(SchulleitungRepository.class, () -> new SchulleitungRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOSchulinterneFunktion}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchulinterneFunktionRepository getSchulinterneFunktionRepository() {
		return getOrCreate(SchulinterneFunktionRepository.class, () -> new SchulinterneFunktionRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOSchuljahresabschnitte}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuljahresabschnitteRepository getSchuljahresabschnitteRepository() {
		return getOrCreate(SchuljahresabschnitteRepository.class, () -> new SchuljahresabschnitteRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOAbteilungen}.
	 *
	 * @return das Repository-Objekt
	 */
	public AbteilungenRepository getAbteilungenRepository() {
		return getOrCreate(AbteilungenRepository.class, () -> new AbteilungenRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOAbteilungsKlassen}.
	 *
	 * @return das Repository-Objekt
	 */
	public AbteilungKlasseRepository getAbteilungenKlassenRepository() {
		return getOrCreate(AbteilungKlasseRepository.class, () -> new AbteilungKlasseRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOSchulformen}, d.h. für die an der Schule vorhandenen Schulgliederungen.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuleSchulgliederungRepository getSchuleSchulgliederungRepository() {
		return getOrCreate(SchuleSchulgliederungRepository.class, () -> new SchuleSchulgliederungRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOTeilstandorte}
	 *
	 * @return das Repository-Objekt
	 */
	public TeilstandortRepository getTeilstandortRepository() {
		return getOrCreate(TeilstandortRepository.class, () -> new TeilstandortRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOStatistikZusatzerhebungen}.
	 *
	 * @return das Repository-Objekt
	 */
	public ZusatzerhebungenStatistikRepository getZusatzerhebungenStatistikRepository() {
		return getOrCreate(ZusatzerhebungenStatistikRepository.class, () -> new ZusatzerhebungenStatistikRepositoryImpl(conn));
	}

}
