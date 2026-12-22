package de.svws_nrw.data.schule;

import java.io.InputStream;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import de.svws_nrw.asd.data.CoreTypeData;
import de.svws_nrw.asd.data.fach.FachgruppeKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchuleStammdaten;
import de.svws_nrw.asd.data.schule.SchulformKatalogEintrag;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.fach.Fachgruppe;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schule.FormBilingualerUnterricht;
import de.svws_nrw.asd.types.schule.FormGebundenerGanztag;
import de.svws_nrw.asd.types.schule.FormOffenerGanztag;
import de.svws_nrw.asd.types.schule.Herkunftsschulnummer;
import de.svws_nrw.asd.types.schule.Reformpaedagogik;
import de.svws_nrw.asd.types.schule.Religion;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.types.schule.Talentschule;
import de.svws_nrw.asd.utils.CoreTypeDataManager;
import de.svws_nrw.base.CsvReader;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.core.types.schule.PersonTyp;
import de.svws_nrw.core.utils.AdressenUtils;
import de.svws_nrw.data.DataManager;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOErzieherart;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.db.dto.current.schild.katalog.DTOEinwilligungsart;
import de.svws_nrw.db.dto.current.schild.katalog.DTOKursarten;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrt;
import de.svws_nrw.db.dto.current.schild.katalog.DTOReligion;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuelerSchwerpunkt;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEinschulungsart;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchuleLogo;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.dto.current.schild.schule.DTOTeilstandorte;
import de.svws_nrw.db.schema.Schema;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.SchuljahresabschnittMapper;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryImpl;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepositoryImpl;
import de.svws_nrw.repo.schule.schulgliederung.SchuleSchulgliederungRepositoryImpl;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungService;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;


/**
 * Diese Klasse erweitert den abstrakten {@link DataManager} für den
 * Core-DTO {@link SchuleStammdaten}.
 */
public final class DataSchuleStammdaten extends DataManager<Long> {

	/** Der Schlüssel der Unterrichtssprache Deutsch, d. h. kein bilingualer Sachfachunterricht */
	private static final String SCHLUESSEL_DEUTSCH = "D";

	/**
	 * Erstellt einen neuen {@link DataManager} für den Core-DTO {@link SchuleStammdaten}.
	 *
	 * @param conn   die Datenbank-Verbindung für den Datenbankzugriff
	 */
	public DataSchuleStammdaten(final DBEntityManager conn) {
		super(conn);
	}


	private static SchuleStammdaten map(final DTOEigeneSchule schule) {
		final SchuleStammdaten daten = new SchuleStammdaten();
		daten.schulNr = schule.SchulNr;
		daten.schulform = schule.SchulformKuerzel;
		daten.bezeichnung1 = schule.Bezeichnung1;
		daten.bezeichnung2 = schule.Bezeichnung2;
		daten.bezeichnung3 = schule.Bezeichnung3;
		daten.strassenname = schule.Strassenname;
		daten.hausnummer = schule.HausNr;
		daten.hausnummerZusatz = schule.HausNrZusatz;
		daten.plz = schule.PLZ;
		daten.ort = schule.Ort;
		daten.telefon = schule.Telefon;
		daten.fax = schule.Fax;
		daten.email = schule.Email;
		daten.webAdresse = schule.WebAdresse;
		daten.idSchuljahresabschnitt = schule.Schuljahresabschnitts_ID;
		daten.anzJGS_Jahr = (schule.AnzJGS_Jahr == null) ? 1 : schule.AnzJGS_Jahr;
		daten.schuleAbschnitte.anzahlAbschnitte = schule.AnzahlAbschnitte;
		daten.schuleAbschnitte.abschnittBez = ((schule.AbschnittBez == null) || (schule.AbschnittBez.isBlank())) ? "Halbjahr" : schule.AbschnittBez;
		final @NotNull String bezAbschnitt1 = ((schule.BezAbschnitt1 == null) || (schule.BezAbschnitt1.isBlank())) ? "1. Halbjahr" : schule.BezAbschnitt1;
		daten.schuleAbschnitte.bezAbschnitte.add(bezAbschnitt1);
		if (daten.schuleAbschnitte.anzahlAbschnitte >= 2) {
			final @NotNull String bezAbschnitt2 = ((schule.BezAbschnitt2 == null) || (schule.BezAbschnitt2.isBlank())) ? "2. Halbjahr" : schule.BezAbschnitt2;
			daten.schuleAbschnitte.bezAbschnitte.add(bezAbschnitt2);
		}
		if (daten.schuleAbschnitte.anzahlAbschnitte >= 3) {
			final @NotNull String bezAbschnitt3 = ((schule.BezAbschnitt3 == null) || (schule.BezAbschnitt3.isBlank())) ? "" : schule.BezAbschnitt3;
			daten.schuleAbschnitte.bezAbschnitte.add(bezAbschnitt3);
		}
		if (daten.schuleAbschnitte.anzahlAbschnitte >= 4) {
			final @NotNull String bezAbschnitt4 = ((schule.BezAbschnitt4 == null) || (schule.BezAbschnitt4.isBlank())) ? "" : schule.BezAbschnitt4;
			daten.schuleAbschnitte.bezAbschnitte.add(bezAbschnitt4);
		}
		daten.dauerUnterrichtseinheit = (schule.DauerUnterrichtseinheit == null) ? 45 : schule.DauerUnterrichtseinheit;
		daten.idGebundenerGanztag = schule.idGebundenerGanztag;
		daten.istOffenerGanztag = Boolean.TRUE.equals(schule.istOffenerGanztag);
		daten.idFormOffenerGanztag = schule.idFormOffenerGanztag;
		daten.istJva = Boolean.TRUE.equals(schule.JVAZeigen);
		daten.idBilingualerUnterricht = schule.idBilingualerUnterricht;
		daten.hatRealschuleHauptschulbildungsgang = Boolean.TRUE.equals(schule.hatRealschuleHauptschulbildungsgang);
		daten.hatKonfessionelleKooperation = Boolean.TRUE.equals(schule.hatKonfessionelleKooperation);
		daten.idTalentschule = schule.idTalentschule;
		daten.idReformpaedagogik = schule.idReformpaedagogik;
		return daten;
	}

	@Override
	public Response getAll() {
		throw new UnsupportedOperationException();
	}

	@Override
	public Response getList() {
		throw new UnsupportedOperationException();
	}

	/**
	 * Ermittelt die Schulstammdaten zu der angegebenen ID aus der DB.
	 *
	 * @param conn   die Datenbank-Verbindung
	 *
	 * @return die Stammdaten
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public static SchuleStammdaten getStammdaten(final DBEntityManager conn) {
		return getStammdaten(conn, true);
	}


	/**
	 * Ermittelt die Schulstammdaten für die Anmeldung eines Benutzers. Die Schulgliederungen werden dabei nicht
	 * geladen, da sie serverseitig beim Benutzer nicht benötigt werden und ihre Bestimmung zusätzliche Abfragen erfordert.
	 *
	 * @param conn   die Datenbank-Verbindung
	 *
	 * @return die Stammdaten ohne Schulgliederungen
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public static SchuleStammdaten getStammdatenForLogin(final DBEntityManager conn) {
		return getStammdaten(conn, false);
	}


	private static SchuleStammdaten getStammdaten(final DBEntityManager conn, final boolean withSchulgliederungen) {
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if (schule == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Keine Schuldaten für die Schule vorhanden.");
		}
		final DTOSchuljahresabschnitte schuljahresabschnitt = conn.queryByKey(DTOSchuljahresabschnitte.class, schule.Schuljahresabschnitts_ID);
		if (schuljahresabschnitt == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Schule hat keinen gültigen aktuellen Schuljahresabschnitt.");
		}
		final SchuleStammdaten daten = map(schule);
		daten.abschnitte.addAll(createSchuljahresabschnittService(conn).getList());
		if (withSchulgliederungen) {
			daten.schulgliederungen.addAll(SchuleSchulgliederungService.getAll(new SchuleSchulgliederungRepositoryImpl(conn), schuljahresabschnitt.Jahr));
		}
		return daten;
	}

	@Nonnull
	private static SchuljahresabschnittService createSchuljahresabschnittService(final DBEntityManager conn) {
		return new SchuljahresabschnittService(new SchuljahresabschnitteRepositoryImpl(conn), new EigeneSchuleRepositoryImpl(conn),
				SchuljahresabschnittMapper.INSTANCE);
	}

	@Override
	public Response get(final Long id) {
		final SchuleStammdaten daten = getStammdaten(conn);
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(daten).build();
	}

	/**
	 * Bestimmt die Schulnummer der Schule
	 *
	 * @return die Schulnummer oder null im Fehlerfall
	 */
	public Integer getSchulnummer() {
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if (schule == null) {
			return null;
		}
		return schule.SchulNr;
	}


	/**
	 * Bestimmt die Schulnummer der Schule
	 *
	 * @return Die HTTP-Response (NOT_FOUND im Fehlerfall)
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public Response getSchulnummerResponse() {
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if (schule == null) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(schule.SchulNr).build();
	}


	/**
	 * Gibt die Anzahl der Abschnitte pro Schuljahr
	 *
	 * @param conn   die Datenbankverbindung, welche bei der Abfrage genutzt wird
	 *
	 * @return die Anzahl der Abschnitte pro Schuljahr
	 */
	public static int getAnzahlAbschnitte(final DBEntityManager conn) {
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if ((schule == null) || (schule.AnzahlAbschnitte == null)) {
			return 2;   // Default-Wert
		}
		return schule.AnzahlAbschnitte;
	}


	/**
	 * Konvertiert den übergebenen Wert in eine ID und prüft, ob diese in dem übergebenen Katalog (Core-Type) vorhanden ist.
	 *
	 * @param value       der zu konvertierende Wert
	 * @param katalog     der Manager des Katalogs, gegen den geprüft wird
	 * @param attribut    der Name des Attributes (für die Fehlermeldung)
	 *
	 * @return die ID
	 *
	 * @throws ApiOperationException   falls der Wert keine gültige ID des Katalogs ist
	 */
	private static long convertToKatalogId(final Object value, final CoreTypeDataManager<?, ?> katalog, final String attribut)
			throws ApiOperationException {
		final long idKatalog = JSONMapper.convertToLong(value, false, attribut);
		if (katalog.getWertByIDOrNull(idKatalog) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Attribut %s: Die ID %d ist im zugehörigen Katalog nicht vorhanden.".formatted(attribut, idKatalog));
		}
		return idKatalog;
	}


	@Override
	public Response patch(final Long id, final InputStream is) {
		final Map<String, Object> map = JSONMapper.toMap(is);
		if (map.size() > 0) {
			final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
			if (schule == null) {
				throw new ApiOperationException(Status.NOT_FOUND);
			}
			for (final Entry<String, Object> entry : map.entrySet()) {
				final String key = entry.getKey();
				final Object value = entry.getValue();
				switch (key) {
					case "schulNr" -> throw new ApiOperationException(Status.BAD_REQUEST);
					case "schulform" -> throw new ApiOperationException(Status.BAD_REQUEST);
					case "bezeichnung1" ->
						schule.Bezeichnung1 = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Bezeichnung1.datenlaenge());
					case "bezeichnung2" ->
						schule.Bezeichnung2 = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Bezeichnung2.datenlaenge());
					case "bezeichnung3" ->
						schule.Bezeichnung3 = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Bezeichnung3.datenlaenge());
					case "strassenname" ->
						schule.Strassenname = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Strassenname.datenlaenge());
					case "hausnummer" -> schule.HausNr = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_HausNr.datenlaenge());
					case "hausnummerZusatz" ->
						schule.HausNrZusatz = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_HausNrZusatz.datenlaenge());

					case "plz" -> schule.PLZ = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_PLZ.datenlaenge()); // TODO Schema anpassen: Stakue-Ortskatalog nutzen -> Orts-ID
					case "ort" -> schule.Ort = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Ort.datenlaenge()); // TODO Schema anpassen: Stakue-Ortskatalog nutzen -> Orts-ID

					case "telefon" -> schule.Telefon = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Telefon.datenlaenge());
					case "fax" -> schule.Fax = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Fax.datenlaenge());
					case "email" -> schule.Email = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_Email.datenlaenge());
					case "webAdresse" ->
						schule.WebAdresse = JSONMapper.convertToString(value, true, true, Schema.tab_EigeneSchule.col_WebAdresse.datenlaenge());

					case "idSchuljahresabschnitt" -> schule.Schuljahresabschnitts_ID = JSONMapper.convertToLong(value, false); // TODO ID des Schuljahresabschnittes überprüfen
					case "textSchuljahr" -> throw new ApiOperationException(Status.BAD_REQUEST);
					case "textSchuljahresabschnitt" -> throw new ApiOperationException(Status.BAD_REQUEST);
					case "anzJGS_Jahr" -> schule.AnzJGS_Jahr = JSONMapper.convertToInteger(value, false); // TODO Abschnitt überprüfen

					case "schuleAbschnitte" -> {
						@SuppressWarnings("unchecked") // TODO check conversion
						final Map<String, Object> mapAbschnitte = (Map<String, Object>) value;
						if (mapAbschnitte.containsKey("anzahlAbschnitte")) {
							final Integer anzahlAbschnitte = JSONMapper.convertToInteger(mapAbschnitte.get("anzahlAbschnitte"), false);
							if ((anzahlAbschnitte < 1) || (anzahlAbschnitte > 4)) {
								throw new ApiOperationException(Status.CONFLICT);
							}
							schule.AnzahlAbschnitte = anzahlAbschnitte;
						}
						if (mapAbschnitte.containsKey("abschnittBez")) {
							schule.AbschnittBez = JSONMapper.convertToString(mapAbschnitte.get("abschnittBez"), true, true,
									Schema.tab_EigeneSchule.col_BezAbschnitt1.datenlaenge());
						}
						if (mapAbschnitte.containsKey("bezAbschnitte")) {
							final List<?> bezAbschnitte = (List<?>) mapAbschnitte.get("bezAbschnitte");
							if (bezAbschnitte.size() != schule.AnzahlAbschnitte) {
								throw new ApiOperationException(Status.CONFLICT);
							}
							for (int i = 0; i < bezAbschnitte.size(); i++) {
								final Object objBezeichnung = bezAbschnitte.get(i);
								if (!(objBezeichnung instanceof String)) {
									throw new ApiOperationException(Status.BAD_REQUEST);
								}
								switch (i) {
									case 0 -> schule.BezAbschnitt1 = (String) objBezeichnung;
									case 1 -> schule.BezAbschnitt2 = (String) objBezeichnung;
									case 2 -> schule.BezAbschnitt3 = (String) objBezeichnung;
									case 3 -> schule.BezAbschnitt4 = (String) objBezeichnung;
									default -> throw new ApiOperationException(Status.BAD_REQUEST);
								}
							}
						}
					}

					case "dauerUnterrichtseinheit" -> schule.DauerUnterrichtseinheit = JSONMapper.convertToInteger(value, false); // TODO Dauer in Minuten prüfen, evtl. einschränken
					case "idGebundenerGanztag" -> schule.idGebundenerGanztag = convertToKatalogId(value, FormGebundenerGanztag.data(), key);
					case "istOffenerGanztag" -> schule.istOffenerGanztag = JSONMapper.convertToBoolean(value, false, key);
					case "idFormOffenerGanztag" -> schule.idFormOffenerGanztag = convertToKatalogId(value, FormOffenerGanztag.data(), key);
					case "istJva" -> schule.JVAZeigen = JSONMapper.convertToBoolean(value, false, key);
					case "idBilingualerUnterricht" -> schule.idBilingualerUnterricht = convertToKatalogId(value, FormBilingualerUnterricht.data(), key);
					case "hatRealschuleHauptschulbildungsgang" -> schule.hatRealschuleHauptschulbildungsgang = JSONMapper.convertToBoolean(value, false, key);
					case "hatKonfessionelleKooperation" -> schule.hatKonfessionelleKooperation = JSONMapper.convertToBoolean(value, false, key);
					case "idTalentschule" -> schule.idTalentschule = convertToKatalogId(value, Talentschule.data(), key);
					case "idReformpaedagogik" -> schule.idReformpaedagogik = convertToKatalogId(value, Reformpaedagogik.data(), key);
					case "abschnitte" -> throw new ApiOperationException(Status.BAD_REQUEST);
					case "schulgliederungen" -> throw new ApiOperationException(Status.BAD_REQUEST);

					default -> throw new ApiOperationException(Status.BAD_REQUEST);
				}
			}
			conn.transactionPersist(schule);
		}
		return Response.status(Status.OK).build();
	}


	/**
	 * Ermittelt das Schullogo.
	 *
	 * @return Die HTTP-Response der Get-Operation
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public Response getSchullogo() {
		final DTOEigeneSchuleLogo logo = conn.querySingle(DTOEigeneSchuleLogo.class);
		if (logo == null) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		final String daten = "\"" + logo.LogoBase64 + "\"";
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(daten).build();
	}

	/**
	 * Ermittelt das Schullogo im Base64-Format.
	 *
	 * @return Schullogo im Base64-Format
	 */
	public String getSchullogoBase64() {
		final DTOEigeneSchuleLogo logo = conn.querySingle(DTOEigeneSchuleLogo.class);
		if (logo == null) {
			return "";
		}
		return logo.LogoBase64;
	}

	/**
	 * Ersetzt das Schullogo.
	 *
	 * @param is            der {@link InputStream} mit dem JSON-Patch für das Logo
	 *
	 * @return Die HTTP-Response der Patch-Operation
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public Response putSchullogo(final InputStream is) {
		final DTOEigeneSchuleLogo logo = conn.querySingle(DTOEigeneSchuleLogo.class);
		if (logo == null) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		logo.LogoBase64 = JSONMapper.toString(is);
		conn.transactionPersist(logo);
		return Response.ok().build();
	}


	/**
	 * Bestimmt den Eintrag der Schule im Katalog der Schulen. Da das Schema noch keine Schule enthält und damit keinen Stand der Schuldatei
	 * speichern kann, wird der Katalog aus der mit dem Server ausgelieferten Schuldatei erstellt. Kann die Schuldatei nicht gelesen werden, wird der
	 * Katalog aus der CSV-Datei (Schulverzeichnis) verwendet.
	 *
	 * @param schulnummer   die Schulnummer der Schule
	 * @param schuljahr     das Schuljahr, für das der Eintrag bestimmt wird
	 *
	 * @return der Eintrag oder null, falls es die Schule im Katalog nicht gibt
	 */
	static SchulenKatalogEintrag findKatalogEintrag(final int schulnummer, final int schuljahr) {
		try {
			return SchuldateiService.findSchulenKatalogEintrag("" + schulnummer, schuljahr);
		} catch (final RuntimeException e) {
			Logger.global().logLn(LogLevel.WARNING, "Die Schuldatei kann nicht gelesen werden, es wird der Katalog der Schulen aus der CSV-Datei verwendet: " + e.getMessage());
			for (final SchulenKatalogEintrag eintrag : DataKatalogSchulen.getKatalog()) {
				if (eintrag.SchulNr.equals("" + schulnummer)) {
					return eintrag;
				}
			}
			return null;
		}
	}


	/**
	 * Bestimmt die Schulform der Schule aus dem Eintrag im Katalog der Schulen.
	 *
	 * @param schulEintrag   der Eintrag der Schule im Katalog der Schulen
	 *
	 * @return die Schulform oder null, falls der Eintrag keine Schulform enthält oder diese unbekannt ist
	 */
	static Schulform findSchulform(final SchulenKatalogEintrag schulEintrag) {
		if (schulEintrag.SF == null) {
			return null;
		}
		return switch (schulEintrag.SF) {
			case "81" -> Schulform.S;
			default -> Schulform.data().getWertBySchluessel(schulEintrag.SF);
		};
	}


	/**
	 * Erzeugt die Jahrgänge, die bei der Initialisierung einer Schule der angegebenen Schulform angelegt werden.
	 *
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform der Schule
	 * @param sgl         die Schulgliederung, der die Jahrgänge zugeordnet werden
	 *
	 * @return die Liste der Jahrgänge
	 */
	static List<DTOJahrgang> createJahrgaenge(final int schuljahr, final Schulform schulform, final Schulgliederung sgl) {
		final ArrayList<DTOJahrgang> dtoJahrgaenge = new ArrayList<>();
		final List<Jahrgaenge> jahrgaenge = Jahrgaenge.getListBySchuljahrAndSchulform(schuljahr, schulform);
		for (int i = 0; i < jahrgaenge.size(); i++) {
			final Jahrgaenge jg = jahrgaenge.get(i);
			final DTOJahrgang dto = new DTOJahrgang((long) i + 1);
			dto.InternKrz = jg.daten(schuljahr).kuerzel;
			dto.GueltigVon = null;
			dto.GueltigBis = null;
			dto.ASDJahrgang = jg.daten(schuljahr).schluessel;
			dto.ASDBezeichnung = jg.daten(schuljahr).text;
			dto.Sichtbar = true;
			dto.Sortierung = i + 1;
			dto.IstChronologisch = true;
			dto.Kurzbezeichnung = jg.daten(schuljahr).kuerzel;
			dto.GliederungKuerzel = sgl.daten(schuljahr).kuerzel;
			dto.Sekundarstufe = null;
			dto.AnzahlRestabschnitte = null;
			dto.Folgejahrgang_ID = null;
			dtoJahrgaenge.add(dto);
		}
		return dtoJahrgaenge;
	}


	/**
	 * Initialisiert das Schema mit der angebenen Schulnummer
	 *
	 * @param schulnummer   die Schulnummer der anzulegenden Schule
	 *
	 * @return die HTTP-Response mit den Stammdaten der Schule
	 *
	 * @throws ApiOperationException im Fehlerfall
	 */
	public Response init(final int schulnummer) {
		// Prüfe, ob bereits ein Eintrag in der Tabelle EigeneSchule vorliegt...
		DTOEigeneSchule eigeneSchule = conn.querySingle(DTOEigeneSchule.class);
		if (eigeneSchule != null) {
			throw new ApiOperationException(Status.CONFLICT, "Das Datenbank-Schema kann nicht mit einer Schule initialisiert werden, da es bereits einen"
					+ " Schuleintrag enthält.");
		}
		// Bestimme das aktuelle Datum und das Schuljahr
		final LocalDate date = LocalDate.now();
		final int month = date.getMonthValue();
		final int schuljahr = SchuldateiService.getCurrentSchuljahr(Clock.systemUTC());
		// Prüfe, ob die Schulnummer im Katalog der Schulen vorkommt.
		final SchulenKatalogEintrag schulEintrag = findKatalogEintrag(schulnummer, schuljahr);
		if (schulEintrag == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Keine Schule mit der Schulnummer " + schulnummer + " im Katalog der Schulen gefunden.");
		}
		// Lege den ersten Schuljahresabschnitt an
		final int abschnitt = ((month > 2) && (month < 8)) ? 2 : 1;
		final DTOSchuljahresabschnitte schuljahresabschnitt = new DTOSchuljahresabschnitte(1L, schuljahr, abschnitt);
		conn.transactionPersist(schuljahresabschnitt);
		conn.transactionFlush();
		// Initialisiere die Daten in der Tabelle EigeneSchule
		eigeneSchule = new DTOEigeneSchule(1L, 1L, 3L, false, 1L, false, false, 1L, 0L);
		final Schulform schulform = findSchulform(schulEintrag);
		if (schulform == null) {
			throw new ApiOperationException(Status.NOT_FOUND, (schulEintrag.SF == null) ? "Der Eintrag der Schule im Katalog der Schulen enthält keine Schulform."
					: ("Keine Schulform mit der Nummer " + schulEintrag.SF + " bei den Schulformen gefunden."));
		}
		final SchulformKatalogEintrag ske = schulform.daten(schuljahr);
		if (ske == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Schulform mit der Nummer %s ist im Schuljahr %d nicht gültig."
					.formatted(schulEintrag.SF, schuljahr));
		}
		eigeneSchule.SchulformKuerzel = ske.kuerzel;
		eigeneSchule.SchulformNr = ske.schluessel;
		eigeneSchule.SchulformBez = ske.text;
		eigeneSchule.SchultraegerArt = schulEintrag.ArtDerTraegerschaft;
		eigeneSchule.SchultraegerNr = schulEintrag.SchultraegerNr;
		eigeneSchule.SchulNr = Integer.parseInt(schulEintrag.SchulNr);
		eigeneSchule.Bezeichnung1 = schulEintrag.ABez1;
		eigeneSchule.Bezeichnung2 = schulEintrag.ABez2;
		eigeneSchule.Bezeichnung3 = schulEintrag.ABez3;
		final String[] strasse = AdressenUtils.splitAndTrimStrasse(schulEintrag.Strasse);
		eigeneSchule.Strassenname = strasse[0];
		eigeneSchule.HausNr = strasse[1];
		eigeneSchule.HausNrZusatz = strasse[2];
		eigeneSchule.PLZ = schulEintrag.PLZ;
		eigeneSchule.Ort = schulEintrag.Ort;
		eigeneSchule.Telefon = schulEintrag.TelVorw + " " + schulEintrag.Telefon;
		eigeneSchule.Fax = schulEintrag.FaxVorw + " " + schulEintrag.Fax;
		eigeneSchule.Email = schulEintrag.Email;
		eigeneSchule.Ganztags = Integer.parseInt(schulEintrag.Ganztagsbetrieb) > 0;
		eigeneSchule.Schuljahresabschnitts_ID = schuljahresabschnitt.ID;
		eigeneSchule.AnzahlAbschnitte = 2;
		eigeneSchule.Fremdsprachen = null;
		eigeneSchule.JVAZeigen = null;
		eigeneSchule.RefPaedagogikZeigen = null;
		eigeneSchule.AnzJGS_Jahr = null;
		eigeneSchule.AbschnittBez = "Halbjahr";
		eigeneSchule.BezAbschnitt1 = "1. Halbjahr";
		eigeneSchule.BezAbschnitt2 = "2. Halbjahr";
		eigeneSchule.BezAbschnitt3 = null;
		eigeneSchule.BezAbschnitt4 = null;
		eigeneSchule.IstHauptsitz = true;
		conn.transactionPersist(eigeneSchule);
		conn.transactionFlush();

		// Der Hauptstandort einrichten
		final DTOTeilstandorte teilstandort = new DTOTeilstandorte("A");
		teilstandort.PLZ = schulEintrag.PLZ;
		teilstandort.Ort = schulEintrag.Ort;
		teilstandort.Strassenname = strasse[0];
		teilstandort.HausNr = strasse[1];
		teilstandort.HausNrZusatz = strasse[2];
		teilstandort.Bemerkung = "Hauptstandort";
		teilstandort.Kuerzel = "";
		conn.transactionPersist(teilstandort);
		conn.transactionFlush();

		// Einrichten der Schulgliederung in EigeneSchule_Schulformen - je nach Schulform
		final DTOSchulformen schulgliederung = new DTOSchulformen(1L);
		final Schulgliederung sgl = switch (schulform) {
			case BK, SB -> Schulgliederung.A01;
			case SG, SR, V, PS, S, SK, R, H, GE, G, FW, HI, WF -> Schulgliederung.DEFAULT;
			case KS -> Schulgliederung.AB;
			case GM -> Schulgliederung.GRH;
			case GY -> Schulgliederung.GY9;
			case WB -> Schulgliederung.G02;
		};
		SchuleSchulgliederungService.setDatenAusKatalogEintrag(schulgliederung, schulform.daten(schuljahr).kuerzel, sgl.daten(schuljahr));
		schulgliederung.Sortierung = 1;
		conn.transactionPersist(schulgliederung);
		conn.transactionFlush();

		// Grundlegende Fächer - je nach Schulform - einrichten
		final List<Fach> faecher = switch (schulform) {
			case BK, SB -> Arrays.asList(Fach.D, Fach.E, Fach.M);
			case G -> Arrays.asList(Fach.KR, Fach.ER, Fach.D, Fach.D, Fach.D,
					Fach.E, Fach.M, Fach.SU, Fach.SP, Fach.MU, Fach.KU);
			case GE, GY -> Arrays.asList(Fach.D, Fach.E, Fach.F7, Fach.L7, Fach.S7,
					Fach.KU, Fach.MU, Fach.LI, Fach.EK, Fach.GE,
					Fach.SW, Fach.PL, Fach.PA, Fach.ER, Fach.KR,
					Fach.M, Fach.BI, Fach.CH, Fach.PH, Fach.IF, Fach.SP);
			default -> Arrays.asList(Fach.D, Fach.E, Fach.M);
		};
		final ArrayList<DTOFach> dtoFaecher = new ArrayList<>();
		int iDeutsch = 1;
		for (int i = 0; i < faecher.size(); i++) {
			final Fach fach = faecher.get(i);
			final DTOFach dto = new DTOFach(i + 1L, true);
			String kuerzel = fach.daten(schuljahr).kuerzel;
			String bezeichnung = fach.daten(schuljahr).text;
			if ((schulform == Schulform.G) && (fach == Fach.D)) {
				if (iDeutsch == 1) {
					kuerzel = "SG";
					bezeichnung = "Sprachgebrauch";
				} else if (iDeutsch == 2) {
					kuerzel = "LE";
					bezeichnung = "Lesen";
				} else if (iDeutsch == 3) {
					kuerzel = "RS";
					bezeichnung = "Rechtschreibung";
				}
				iDeutsch++;
			}
			dto.Kuerzel = kuerzel;
			dto.Bezeichnung = bezeichnung;
			dto.BezeichnungZeugnis = bezeichnung;
			dto.BezeichnungUeberweisungsZeugnis = bezeichnung;
			final Fachgruppe gruppe = fach.getFachgruppe(schuljahr);
			final FachgruppeKatalogEintrag fgke = (gruppe == null) ? null : gruppe.daten(schuljahr);
			dto.Zeugnisdatenquelle_ID = ((fgke == null) || (fgke.schluessel == null)) ? null : Long.valueOf(fgke.schluessel);
			dto.StatistikKuerzel = fach.daten(schuljahr).schluessel;
			dto.IstFremdsprache = fach.daten(schuljahr).istFremdsprache;
			dto.SortierungAllg = i * 100;
			dto.SortierungSekII = i * 100;
			dto.IstNachpruefungErlaubt = (fach == Fach.D) || (fach == Fach.M) || (fach == Fach.E);
			dto.Sichtbar = true;
			dto.Aenderbar = true;
			dto.Gewichtung = 1;
			dto.schluesselBilingualeSprache = SCHLUESSEL_DEUTSCH;
			dto.IstSchriftlichZK = (fach == Fach.D) || (fach == Fach.M) || (fach == Fach.E);
			dto.IstSchriftlichBA = false;
			dto.AufZeugnis = true;
			dto.Lernfelder = null;
			// nur für GymOb
			final boolean istOberstufenfach = schulform.daten(schuljahr).hatGymOb;
			dto.IstOberstufenFach = istOberstufenfach;
			dto.IstMoeglichAbiLK = istOberstufenfach;
			dto.IstMoeglichAbiGK = istOberstufenfach;
			dto.IstMoeglichEF1 = istOberstufenfach;
			dto.IstMoeglichEF2 = istOberstufenfach;
			dto.IstMoeglichQ11 = istOberstufenfach;
			dto.IstMoeglichQ12 = istOberstufenfach;
			dto.IstMoeglichQ21 = istOberstufenfach;
			dto.IstMoeglichQ22 = istOberstufenfach;
			dto.IstMoeglichAlsNeueFremdspracheInSekII = false;
			dto.ProjektKursLeitfach1_ID = null;
			dto.ProjektKursLeitfach2_ID = null;
			// nur für WBK
			dto.WochenstundenEF1 = (schulform == Schulform.WB) ? 3 : null;
			dto.WochenstundenEF2 = (schulform == Schulform.WB) ? 3 : null;
			dto.WochenstundenQualifikationsphase = (schulform == Schulform.WB) ? 3 : null;
			dto.MussSchriftlichEF1 = (schulform == Schulform.WB);
			dto.MussSchriftlichEF2 = (schulform == Schulform.WB);
			dto.MussMuendlich = false;
			// ...
			dto.Aufgabenfeld = (fach.daten(schuljahr).aufgabenfeld == null) ? null : ("" + fach.daten(schuljahr).aufgabenfeld);
			dto.AbgeschlFaecherHolen = true;
			dto.GewichtungFHR = 1;
			dto.MaxBemZeichen = null;
			dtoFaecher.add(dto);
		}
		conn.transactionPersistAll(dtoFaecher);
		conn.transactionFlush();

		// Kursarten - je nach Schulform - einrichten
		final ArrayList<DTOKursarten> dtoKursarten = new ArrayList<>();
		final List<ZulaessigeKursart> kursarten = ZulaessigeKursart.getListBySchuljahrAndSchulform(schuljahr, schulform);
		for (int i = 0; i < kursarten.size(); i++) {
			final ZulaessigeKursart kursart = kursarten.get(i);
			final DTOKursarten dto = new DTOKursarten((long) i + 1);
			dto.Bezeichnung = kursart.daten(schuljahr).text;
			dto.InternBez = kursart.daten(schuljahr).kuerzel;
			dto.Kursart = kursart.daten(schuljahr).kuerzel;
			dto.KursartAllg = kursart.daten(schuljahr).kuerzelAllg;
			dto.Sortierung = i * 100;
			dto.Sichtbar = true;
			dto.Aenderbar = true;
			dtoKursarten.add(dto);
		}
		conn.transactionPersistAll(dtoKursarten);
		conn.transactionFlush();

		// Einrichten der Jahrgänge - je nach Schulform
		conn.transactionPersistAll(createJahrgaenge(schuljahr, schulform, sgl));
		conn.transactionFlush();

		// K_Adressart mit Betrieb füllen
		final DTOBetriebsart betriebsart = new DTOBetriebsart(1L, "Betrieb");
		betriebsart.sortierung = 1;
		conn.transactionPersist(betriebsart);
		conn.transactionFlush();

		// K_Beschaeftigungsart mit Ausbildung und Praktikum füllen
		final ArrayList<DTOBeschaeftigungsart> beschaeftigungsart = new ArrayList<>();
		beschaeftigungsart.add(new DTOBeschaeftigungsart(1L, "Ausbildung"));
		beschaeftigungsart.add(new DTOBeschaeftigungsart(2L, "Praktikum"));
		for (int i = 0; i < beschaeftigungsart.size(); i++) {
			beschaeftigungsart.get(i).sortierung = i + 1;
		}
		conn.transactionPersistAll(beschaeftigungsart);
		conn.transactionFlush();

		// K_Datenschutz mit Verwendung Foto
		final DTOEinwilligungsart foto = new DTOEinwilligungsart(1L, "Verwendung Foto", true, 32000);
		foto.schluessel = "FOTO";
		foto.personTyp = PersonTyp.SCHUELER;
		conn.transactionPersist(foto);
		conn.transactionFlush();


		// K_EinschulgungsArt normal, vorzeitig und zurückgestellt
		final ArrayList<DTOEinschulungsart> einschulungsart = new ArrayList<>();
		einschulungsart.add(new DTOEinschulungsart(1L, "normal"));
		einschulungsart.add(new DTOEinschulungsart(2L, "vorzeitig"));
		einschulungsart.add(new DTOEinschulungsart(3L, "zurückgestellt"));
		for (int i = 0; i < einschulungsart.size(); i++) {
			einschulungsart.get(i).Sortierung = i + 1;
		}
		conn.transactionPersistAll(einschulungsart);
		conn.transactionFlush();

		// K_Entlassgrund mit "Schulpflicht endet", "Normaler Abschluss", "Ohne Angabe" und "Wechsel zu anderer Schule"
		final ArrayList<DTOEntlassarten> entlassart = new ArrayList<>();
		entlassart.add(new DTOEntlassarten(1L, "Schulpflicht endet"));
		entlassart.add(new DTOEntlassarten(2L, "Normaler Abschluss"));
		entlassart.add(new DTOEntlassarten(3L, "Ohne Angabe"));
		entlassart.add(new DTOEntlassarten(4L, "Wechsel zu anderer Schule"));
		for (int i = 0; i < entlassart.size(); i++) {
			entlassart.get(i).sortierung = i + 1;
		}
		conn.transactionPersistAll(entlassart);
		conn.transactionFlush();

		// K_Erzieherart mit den Vorgaben von Schild-NRW befüllen
		final ArrayList<DTOErzieherart> erzieherarten = new ArrayList<>();
		erzieherarten.add(new DTOErzieherart(1L, "Vater"));
		erzieherarten.add(new DTOErzieherart(2L, "Mutter"));
		erzieherarten.add(new DTOErzieherart(3L, "Schüler ist volljährig"));
		erzieherarten.add(new DTOErzieherart(4L, "Schülerin ist volljährig"));
		erzieherarten.add(new DTOErzieherart(5L, "Eltern"));
		erzieherarten.add(new DTOErzieherart(6L, "Sonstige"));
		for (int i = 0; i < erzieherarten.size(); i++) {
			erzieherarten.get(i).Sortierung = i + 1;
		}
		conn.transactionPersistAll(erzieherarten);
		conn.transactionFlush();

		// K-Ort aus der Default-Daten-Tabelle befüllen
		final ArrayList<DTOOrt> dtoOrt = new ArrayList<>();
		final List<KatalogEintragOrt> katalog = CsvReader.fromResource("daten/csv/Orte.csv", KatalogEintragOrt.class);
		for (int i = 0; i < katalog.size(); i++) {
			final KatalogEintragOrt ort = katalog.get(i);
			final DTOOrt dto = new DTOOrt((long) i + 1, ort.PLZ, ort.Ort);
			dtoOrt.add(dto);
		}
		conn.transactionPersistAll(dtoOrt);
		conn.transactionFlush();

		// K_Religion aus dem Core-Type befüllen
		final ArrayList<DTOReligion> dtoReligionen = new ArrayList<>();
		int i = 1;
		for (final Religion kon : Religion.values()) {
			final CoreTypeData eintrag = kon.daten(schuljahr);
			if (eintrag == null) {
				continue;
			}
			final DTOReligion dto = new DTOReligion(i, eintrag.text);
			dto.schluesselReligion = eintrag.schluessel;
			dto.sortierung = i;
			dtoReligionen.add(dto);
			i++;
		}
		conn.transactionPersistAll(dtoReligionen);
		conn.transactionFlush();

		// K_Schule mit Schulen aus dem sonstigen Ausland, den Bundesländern und Nachbarländern, Keine Schule und der eigenen Schule befüllen (Core-Type)
		final ArrayList<DTOSchuleNRW> dtoSchulen = new ArrayList<>();
		i = 1;
		for (final Herkunftsschulnummer snr : Herkunftsschulnummer.values()) {
			final DTOSchuleNRW dto = new DTOSchuleNRW(i, "" + (200000 + i + 1));
			dto.SchulNr_SIM = "" + snr.daten(schuljahr).schluessel;
			dto.Name = snr.daten(schuljahr).text;
			dto.Sortierung = i;
			dto.Sichtbar = true;
			dto.Aenderbar = true;
			dto.KurzBez = snr.daten(schuljahr).kuerzel;
			dtoSchulen.add(dto);
			i++;
		}
		conn.transactionPersistAll(dtoSchulen);
		conn.transactionFlush();

		// K_Schwerpunkte befüllen
		final ArrayList<DTOSchuelerSchwerpunkt> schwerpunkte = new ArrayList<>();
		schwerpunkte.add(new DTOSchuelerSchwerpunkt(1L, "naturwissenschaftlich-technisch"));
		schwerpunkte.add(new DTOSchuelerSchwerpunkt(2L, "sozialwissenschaftlich"));
		schwerpunkte.add(new DTOSchuelerSchwerpunkt(3L, "musisch-künstlerisch"));
		schwerpunkte.add(new DTOSchuelerSchwerpunkt(4L, "fremdsprachlich"));
		for (i = 0; i < schwerpunkte.size(); i++) {
			schwerpunkte.get(i).Sortierung = i + 1;
		}
		conn.transactionPersistAll(schwerpunkte);
		conn.transactionFlush();

		// K_Telefonart mit den Schild-NRW-Vorgaben befüllen
		final ArrayList<DTOTelefonArt> telefonArten = new ArrayList<>();
		telefonArten.add(new DTOTelefonArt(1L, "Eltern"));
		telefonArten.add(new DTOTelefonArt(2L, "Mutter"));
		telefonArten.add(new DTOTelefonArt(3L, "Vater"));
		telefonArten.add(new DTOTelefonArt(4L, "Schüler/-in"));
		telefonArten.add(new DTOTelefonArt(5L, "(sonst.) gesetzl. Vertreter"));
		telefonArten.add(new DTOTelefonArt(6L, "Notfallnummer"));
		telefonArten.add(new DTOTelefonArt(7L, "Festnetznummer"));
		telefonArten.add(new DTOTelefonArt(8L, "Mobilnummer"));
		telefonArten.add(new DTOTelefonArt(9L, "Fax-Nummer"));
		for (i = 0; i < telefonArten.size(); i++) {
			telefonArten.get(i).sortierung = i + 1;
		}
		conn.transactionPersistAll(telefonArten);
		conn.transactionFlush();

		// Liefere die Schul-Stammdaten der neu angelegten Schule zurück.
		return this.get(null);
	}

	private record KatalogEintragOrt(Long ID, String PLZ, String RegSchl, String Ort, Integer Sortierung, Integer gueltigVon, Integer gueltigBis) {
	}

}
