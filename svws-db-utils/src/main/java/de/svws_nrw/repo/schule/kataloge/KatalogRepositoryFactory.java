package de.svws_nrw.repo.schule.kataloge;

import de.svws_nrw.db.dto.current.katalog.DTOAnkreuzkompetenzJahrgang;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOAnkreuzdaten;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOAnkreuzkompetenz;
import de.svws_nrw.db.dto.current.schild.katalog.DTOEinwilligungsart;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrt;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrtsteil;
import de.svws_nrw.db.dto.current.schild.katalog.DTOReligion;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuelerSchwerpunkt;
import de.svws_nrw.db.dto.current.schild.schueler.DTOFoerderschwerpunkt;
import de.svws_nrw.db.dto.current.schild.schueler.DTOTeilleistungsarten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOMerkmale;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.db.dto.current.svws.auth.DTOCredentialsLernplattformen;
import de.svws_nrw.db.dto.current.svws.auth.DTOLernplattformen;
import de.svws_nrw.repo.RepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.betriebsart.BetriebsartRepository;
import de.svws_nrw.repo.schule.kataloge.betriebsart.BetriebsartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.beschaeftigungsart.BeschaeftigungsartRepository;
import de.svws_nrw.repo.schule.kataloge.beschaeftigungsart.BeschaeftigungsartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.einwilligungsart.EinwilligungsartRepository;
import de.svws_nrw.repo.schule.kataloge.einwilligungsart.EinwilligungsartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.entlassgrund.EntlassgrundRepository;
import de.svws_nrw.repo.schule.kataloge.entlassgrund.EntlassgrundRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.fahrschuelerart.FahrschuelerartRepository;
import de.svws_nrw.repo.schule.kataloge.fahrschuelerart.FahrschuelerartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.haltestelle.HaltestelleRepository;
import de.svws_nrw.repo.schule.kataloge.haltestelle.HaltestelleRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.kindergarten.KindergartenRepository;
import de.svws_nrw.repo.schule.kataloge.kindergarten.KindergartenRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.lernplattform.LernplattformCredentialRepository;
import de.svws_nrw.repo.schule.kataloge.lernplattform.LernplattformCredentialRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.lernplattform.LernplattformRepository;
import de.svws_nrw.repo.schule.kataloge.lernplattform.LernplattformRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.merkmal.MerkmalRepository;
import de.svws_nrw.repo.schule.kataloge.merkmal.MerkmalRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.ortsteil.OrtsteilRepository;
import de.svws_nrw.repo.schule.kataloge.ortsteil.OrtsteilRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.schuelerschwerpunkt.SchuelerschwerpunktRepository;
import de.svws_nrw.repo.schule.kataloge.schuelerschwerpunkt.SchuelerschwerpunktRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.schule.SchuleRepository;
import de.svws_nrw.repo.schule.kataloge.schule.SchuleRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.teilleistungsart.TeilleistungsartRepository;
import de.svws_nrw.repo.schule.kataloge.teilleistungsart.TeilleistungsartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.foerderschwerpunkt.FoerderschwerpunktRepository;
import de.svws_nrw.repo.schule.kataloge.foerderschwerpunkt.FoerderschwerpunktRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzJahrgangRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzKonfigurationRepository;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzKonfigurationRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzRepository;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepository;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.religion.ReligionRepository;
import de.svws_nrw.repo.schule.kataloge.religion.ReligionRepositoryImpl;
import de.svws_nrw.repo.schule.kataloge.vermerkart.VermerkartRepository;
import de.svws_nrw.repo.schule.kataloge.vermerkart.VermerkartRepositoryImpl;

/**
 * Eine Factory zum Erstellen von Repositories für Datenbank-Entitäten und ggf. auch komplexere Abfragen.
 */
@SuppressWarnings("java:S6539") // Alle Katalog-Repositories sind bewusst in einer Factory gebündelt
public final class KatalogRepositoryFactory extends RepositoryFactory {

	/**
	 * Erstellt eine neue Factory-Instanz
	 *
	 * @return die neue Factory
	 */
	public static KatalogRepositoryFactory getNewInstance() {
		return new KatalogRepositoryFactory();
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOFach}.
	 *
	 * @return das Repository-Objekt
	 */
	public FachRepository getFachRepository() {
		return getOrCreate(FachRepository.class, () -> new FachRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOJahrgang}.
	 *
	 * @return das Repository-Objekt
	 */
	public JahrgangRepository getJahrgangRepository() {
		return getOrCreate(JahrgangRepository.class, () -> new JahrgangRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOStundentafel}.
	 *
	 * @return das Repository-Objekt
	 */
	public StundentafelRepository getStundentafelRepository() {
		return getOrCreate(StundentafelRepository.class, () -> new StundentafelRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOStundentafelFaecher}.
	 *
	 * @return das Repository-Objekt
	 */
	public StundentafelFachRepository getStundentafelFachRepository() {
		return getOrCreate(StundentafelFachRepository.class, () -> new StundentafelFachRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOFoerderschwerpunkt}.
	 *
	 * @return das Repository-Objekt
	 */
	public FoerderschwerpunktRepository getFoerderschwerpunktRepository() {
		return getOrCreate(FoerderschwerpunktRepository.class, () -> new FoerderschwerpunktRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOSchuelerSchwerpunkt}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuelerschwerpunktRepository getSchuelerschwerpunktRepository() {
		return getOrCreate(SchuelerschwerpunktRepository.class, () -> new SchuelerschwerpunktRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOOrt}.
	 *
	 * @return das Repository-Objekt
	 */
	public OrtRepository getOrtRepository() {
		return getOrCreate(OrtRepository.class, () -> new OrtRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOOrtsteil}.
	 *
	 * @return das Repository-Objekt
	 */
	public OrtsteilRepository getOrtsteilRepository() {
		return getOrCreate(OrtsteilRepository.class, () -> new OrtsteilRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOReligion}.
	 *
	 * @return das Repository-Objekt
	 */
	public ReligionRepository getReligionRepository() {
		return getOrCreate(ReligionRepository.class, () -> new ReligionRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOAnkreuzdaten}.
	 *
	 * @return das Repository-Objekt
	 */
	public AnkreuzkompetenzKonfigurationRepository getAnkreuzkompetenzKonfigurationRepository() {
		return getOrCreate(AnkreuzkompetenzKonfigurationRepository.class, () -> new AnkreuzkompetenzKonfigurationRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOAnkreuzkompetenz}.
	 *
	 * @return das Repository-Objekt
	 */
	public AnkreuzkompetenzRepository getAnkreuzkompetenzRepository() {
		return getOrCreate(AnkreuzkompetenzRepository.class, () -> new AnkreuzkompetenzRepositoryImpl(conn));
	}


	/**
	 * Erstellt ein neues Repository für {@link DTOAnkreuzkompetenzJahrgang}.
	 *
	 * @return das Repository-Objekt
	 */
	public AnkreuzkompetenzJahrgangRepository getAnkreuzkompetenzJahrgangRepository() {
		return getOrCreate(AnkreuzkompetenzJahrgangRepository.class, () -> new AnkreuzkompetenzJahrgangRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOFloskeln}.
	 *
	 * @return das Repository-Objekt
	 */
	public FloskelRepository getFloskelRepository() {
		return getOrCreate(FloskelRepository.class, () -> new FloskelRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOFloskelgruppen}.
	 *
	 * @return das Repository-Objekt
	 */
	public FloskelgruppeRepository getFloskelgruppeRepository() {
		return getOrCreate(FloskelgruppeRepository.class, () -> new FloskelgruppeRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOFloskelnJahrgaenge}.
	 *
	 * @return das Repository-Objekt
	 */
	public FloskelJahrgangRepository getFloskelJahrgangRepository() {
		return getOrCreate(FloskelJahrgangRepository.class, () -> new FloskelJahrgangRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOTeilleistungsarten}.
	 *
	 * @return das Repository-Objekt
	 */
	public TeilleistungsartRepository getTeilleistungsartRepository() {
		return getOrCreate(TeilleistungsartRepository.class, () -> new TeilleistungsartRepositoryImpl(conn));
	}

	/**
	 * @return {@link FachklasseRepository}
	 */
	public FachklasseRepository getFachklasseRepository() {
		return this.getOrCreate(FachklasseRepository.class, () -> new FachklasseRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOMerkmale}.
	 *
	 * @return das Repository-Objekt
	 */
	public MerkmalRepository getMerkmalRepository() {
		return this.getOrCreate(MerkmalRepository.class, () -> new MerkmalRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOLernplattformen}.
	 *
	 * @return das Repository-Objekt
	 */
	public LernplattformRepository getLernplattformRepository() {
		return this.getOrCreate(LernplattformRepository.class, () -> new LernplattformRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOCredentialsLernplattformen}.
	 *
	 * @return das Repository-Objekt
	 */
	public LernplattformCredentialRepository getLernplattformCredentialRepository() {
		return this.getOrCreate(LernplattformCredentialRepository.class, () -> new LernplattformCredentialRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOEinwilligungsart}.
	 *
	 * @return das Repository-Objekt
	 */
	public EinwilligungsartRepository getEinwilligungsartRepository() {
		return this.getOrCreate(EinwilligungsartRepository.class, () -> new EinwilligungsartRepositoryImpl(this.conn));
	}

	/**
	 * @return {@link SchuleRepository}
	 */
	public SchuleRepository getSchuleRepository() {
		return this.getOrCreate(SchuleRepository.class, () -> new SchuleRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public FahrschuelerartRepository getFahrschuelerartRepository() {
		return this.getOrCreate(FahrschuelerartRepository.class, () -> new FahrschuelerartRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public HaltestelleRepository getHaltestelleRepository() {
		return this.getOrCreate(HaltestelleRepository.class, () -> new HaltestelleRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public BetriebsartRepository getBetriebsartRepository() {
		return this.getOrCreate(BetriebsartRepository.class, () -> new BetriebsartRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public BeschaeftigungsartRepository getBeschaeftigungsartRepository() {
		return this.getOrCreate(BeschaeftigungsartRepository.class, () -> new BeschaeftigungsartRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public EntlassgrundRepository getEntlassgrundRepository() {
		return this.getOrCreate(EntlassgrundRepository.class, () -> new EntlassgrundRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @return das Repository-Objekt
	 */
	public VermerkartRepository getVermerkartRepository() {
		return this.getOrCreate(VermerkartRepository.class, () -> new VermerkartRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für den Katalog der Telefonarten.
	 *
	 * @return das Repository-Objekt
	 */
	public TelefonartRepository getTelefonartRepository() {
		return this.getOrCreate(TelefonartRepository.class, () -> new TelefonartRepositoryImpl(this.conn));
	}

	/**
	 * Erstellt ein neues Repository für den Katalog der Kindergärten.
	 *
	 * @return das Repository-Objekt
	 */
	public KindergartenRepository getKindergartenRepository() {
		return this.getOrCreate(KindergartenRepository.class, () -> new KindergartenRepositoryImpl(this.conn));
	}
}
