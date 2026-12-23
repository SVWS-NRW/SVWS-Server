package de.svws_nrw.api;

import java.util.Set;

import de.svws_nrw.api.common.ApiOperationExceptionMapper;
import de.svws_nrw.api.common.GenericExceptionMapper;
import de.svws_nrw.api.common.OpenAPICorsFilter;
import de.svws_nrw.api.common.PathUtils;
import de.svws_nrw.api.common.SvwsObjectMapperResolver;
import de.svws_nrw.api.common.ValidationExceptionMapper;
import de.svws_nrw.api.server.APIAbitur;
import de.svws_nrw.api.server.APIAbschluesse;
import de.svws_nrw.api.server.APIAbteilungen;
import de.svws_nrw.api.server.APIAlgoGesamtschuleAbschluss;
import de.svws_nrw.api.server.APIAlgoGostAbschluss;
import de.svws_nrw.api.server.APIAnkreuzkompetenzen;
import de.svws_nrw.api.server.APIBKGym;
import de.svws_nrw.api.server.APIBenutzer;
import de.svws_nrw.api.server.APIClientConfig;
import de.svws_nrw.api.server.APIConfig;
import de.svws_nrw.api.server.APIDatabase;
import de.svws_nrw.api.server.APIDatenaustausch;
import de.svws_nrw.api.server.APIENM;
import de.svws_nrw.api.server.APIEmail;
import de.svws_nrw.api.server.APIErzieher;
import de.svws_nrw.api.server.APIFaecher;
import de.svws_nrw.api.server.APIFilter;
import de.svws_nrw.api.server.APIGesamtschule;
import de.svws_nrw.api.server.APIGost;
import de.svws_nrw.api.server.APIGostKlausuren;
import de.svws_nrw.api.server.APIGostKursplanung;
import de.svws_nrw.api.server.APIJahrgaenge;
import de.svws_nrw.api.server.APIKAOA;
import de.svws_nrw.api.server.APIKataloge;
import de.svws_nrw.api.server.APIKlassen;
import de.svws_nrw.api.server.APIKurse;
import de.svws_nrw.api.server.APILehrer;
import de.svws_nrw.api.server.APILehrerUnterrichte;
import de.svws_nrw.api.server.APIOAuth;
import de.svws_nrw.api.server.APIReporting;
import de.svws_nrw.api.server.APISchema;
import de.svws_nrw.api.server.APISchild;
import de.svws_nrw.api.server.APISchueler;
import de.svws_nrw.api.server.APISchuldatei;
import de.svws_nrw.api.server.APISchule;
import de.svws_nrw.api.server.APIStatistik;
import de.svws_nrw.api.server.APISchulwechsel;
import de.svws_nrw.api.server.APIStundenplan;
import de.svws_nrw.api.server.APIStundentafeln;
import de.svws_nrw.api.server.APIUnterrichtsverteilung;
import de.svws_nrw.api.server.APIWiedervorlage;
import jakarta.ws.rs.core.Application;


/**
 * Diese Klasse stellt die API-Klassen für die OpenAPI-Schnittstelle des Servers
 * zur Verfügung.
 */
public final class RestAppServer extends Application {

	/** Die Pfad-Spezifikation für diese Applikation */
	private static final String[] pathSpec = { "/db/*", "/config/*", "/status/*", "/api/*", "/openapi/server.json", "/openapi/server.yaml" };

	/** Die Pfad-Spezifikationen für diese Applikation, welche auch bei dem Zugriff über andere Ports zur Verfügung stehen sollen */
	private static final String[] pathSpecCommon = { "/config/*", "/status/*" };

	/** Enthält alle Klassen, die für die OpenAPI eingebunden werden */
	private final Set<Class<?>> classes = Set.of(
			APIConfig.class,
			APIAbitur.class,
			APIAbschluesse.class,
			APIAlgoGesamtschuleAbschluss.class,
			APIAlgoGostAbschluss.class,
			APIBenutzer.class,
			APIClientConfig.class,
			APISchule.class,
			APISchuldatei.class,
			APIJahrgaenge.class,
			APIStundentafeln.class,
			APIKlassen.class,
			APIKurse.class,
			APIFaecher.class,
			APISchueler.class,
			APIGesamtschule.class,
			APIDatenaustausch.class,
			APIGost.class,
			APIGostKursplanung.class,
			APIBKGym.class,
			APILehrer.class,
			APILehrerUnterrichte.class,
			APIErzieher.class,
			APIKataloge.class,
			APISchema.class,
			APIDatabase.class,
			APIStundenplan.class,
			APIUnterrichtsverteilung.class,
			APISchild.class,
			APIKAOA.class,
			APIENM.class,
			APIEmail.class,
			APIGostKlausuren.class,
			APIOAuth.class,
			APIReporting.class,
			APIWiedervorlage.class,
			APIAbteilungen.class,
			APIStatistik.class,
			APIAnkreuzkompetenzen.class,
			APIFilter.class,
			ValidationExceptionMapper.class,
			SvwsObjectMapperResolver.class,
			ApiOperationExceptionMapper.class,
			GenericExceptionMapper.class,
			APISchulwechsel.class,
			OpenAPICorsFilter.class,
			OpenApiServer.class);

	/**
	 * Leerer Standardkonstruktor.
	 */
	public RestAppServer() {
		// leer
	}

	@Override
	public Set<Class<?>> getClasses() {
		return this.classes;
	}

	/**
	 * Gibt die Pfad-Spezifikation für die App zurück
	 *
	 * @return die Pfad-Spezifikation
	 */
	public static String[] getPathSpecification() {
		return pathSpec;
	}

	/**
	 * Prüft, ob der übergebene Pfad in der Pfad-Spezifikation enthalten ist,
	 * welche auch die Pfade spezifiziert, die auch über den Zugriff von
	 * anderen Ports zur Verfügung stehen sollen.
	 *
	 * @param path   der zu prüfende Pfad
	 *
	 * @return true, falls er enthalten ist
	 */
	public static boolean checkIsInPathSpecificationCommon(final String path) {
		return PathUtils.checkIsInPathSpecification(pathSpecCommon, path);
	}

}
