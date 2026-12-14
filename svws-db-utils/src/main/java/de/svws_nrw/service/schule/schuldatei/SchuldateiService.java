package de.svws_nrw.service.schule.schuldatei;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.function.Supplier;

import com.fasterxml.jackson.databind.ObjectReader;

import de.svws_nrw.core.data.schule.SchuldateiInfo;
import de.svws_nrw.core.data.schule.SchuldateiTeilstandort;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheitArt;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitArtRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepository;
import de.svws_nrw.schulen.v1.SchuldateiHash;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiTimestamp;
import de.svws_nrw.schulen.v1.data.SchuldateiKatalogeintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.data.SchuldateiState;
import de.svws_nrw.schulen.v1.utils.SchuldateiUtils;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFetchResult;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFormatException;
import de.svws_nrw.schulen.v1.webservice.SchuldateiJsonChecker;
import de.svws_nrw.schulen.v1.webservice.SchuldateiWebserviceException;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response.Status;

import static de.svws_nrw.data.TransactionSupport.transactional;

/**
 * Diese Klasse stellt einer Schule (d.h. dem Schema der übergebenen Datenbankverbindung) die Schuldatei zur Verfügung.
 * Es gilt der Stand mit dem jüngeren Abrufzeitpunkt: entweder die mit dem Server ausgelieferten Ressourcen
 * oder der von der Schule abgerufene bzw. hochgeladene Stand in den Tabellen {@code Schuldatei_State} (Abrufzeitpunkt, Hashwerte, Kataloge)
 * und {@code Schuldatei_Organisationseinheiten} (der JSON-Text jeder Organisationseinheit je Schulnummer).
 * Die ausgelieferten Ressourcen bleiben immer als Rückfall erhalten. Der Stand wird nicht zwischen Schulen geteilt.
 * <p>
 * Durch die Ablage je Schulnummer müssen Abfragen zu einzelnen Organisationseinheiten (z.B. die Teilstandorte) nicht die gesamte Schuldatei
 * lesen. Dadurch ist kein Cache nötig, nur die Abfrage der gesamten Schuldatei ist aufwändig.
 * <p>
 * Die schreibenden Methoden laufen in einer Transaktion. Das Lesen verändert die Datenbank nicht, mit einer Ausnahme: {@link #getInfo()} entfernt
 * einen veralteten Stand der Schule (z.B. nach einem neuen Release mit jüngerer mitgelieferter Schuldatei) in derselben Transaktion.
 */
public final class SchuldateiService {

	/** Die ID des einzigen Datensatzes der Tabelle Schuldatei_State */
	private static final long STATE_ID = 1L;

	/**
	 * Die Sperren, die das Ändern des Standes der Schuldatei (Speichern und Zurücksetzen) je Schema auf eine Anfrage zugleich begrenzen. Die
	 * Prüfung gegen den geltenden Stand liest ohne Datenbanksperre. Ohne diese Sperre könnten zwei gleichzeitige Anfragen für dasselbe Schema beide den
	 * alten Stand lesen und die zweite würde den Stand der ersten durch einen älteren ersetzen. Die Transaktion wird erst nach dem Erwerb der Sperre
	 * gestartet, sodass die zweite Anfrage den bereits gespeicherten Stand sieht. Sie gelten je Serverprozess, der Server läuft je Installation als
	 * ein Prozess. Schemata blockieren sich nicht gegenseitig.
	 */
	private static final Map<String, ReentrantLock> STATE_LOCKS = new ConcurrentHashMap<>();

	/** Die mit dem Server ausgelieferte Schuldatei */
	private static final SchuldateiSource RESOURCE_SOURCE = new SchuldateiResourceSource();

	/** Der Reader für einzelne Organisationseinheiten. Er ist threadsicher und wird wiederverwendet, da das Erzeugen eines ObjectMapper aufwändig ist. */
	private static final ObjectReader READER_ORGANISATIONSEINHEIT = SchuldateiReader.createObjectMapper().readerFor(SchuldateiOrganisationseinheit.class);

	/** Die Art der Organisationseinheiten, welche Schulen sind */
	private static final long ART_SCHULE = 1L;

	/** Die Art der Organisationseinheiten, welche Testschulen sind. Von diesen werden nur die SVWS-Testschulen wie Schulen behandelt. */
	private static final long ART_TESTSCHULE = 15L;

	/** Die Mindestwartezeit zwischen zwei Abrufen, gerechnet ab dem Abrufzeitpunkt des aktuellen Standes. Sie kann nur mit force umgangen werden. */
	public static final @NotNull Duration MIN_FETCH_INTERVAL = Duration.ofHours(24);

	/** Die Schulnummer der Organisationseinheit des Ministeriums für Schule und Bildung als oberste Schulaufsichtsbehörde */
	public static final @NotNull String SCHULNUMMER_MINISTERIUM = "1016";

	/**
	 * Ruft die Schuldatei ab. Dies erlaubt für Tests einen Ersatz für den Webservice.
	 */
	@FunctionalInterface
	public interface Fetcher {

		/**
		 * Ruft die Schuldatei ab.
		 *
		 * @return das Ergebnis des Abrufs
		 *
		 * @throws SchuldateiWebserviceException   falls der Abruf fehlschlägt oder die Daten nicht kompatibel sind
		 */
		@NotNull SchuldateiFetchResult fetch() throws SchuldateiWebserviceException;

	}

	/** Das Repository für den Stand der Schuldatei der Schule */
	private final @NotNull SchuldateiStateRepository repository;

	/** Das Repository für die Organisationseinheiten des Standes der Schuldatei der Schule */
	private final @NotNull SchuldateiOrganisationseinheitRepository oeRepository;

	/** Das Repository für die Arten der Organisationseinheiten des Standes der Schuldatei der Schule */
	private final @NotNull SchuldateiOrganisationseinheitArtRepository artRepository;

	/** Das Repository für die Schuljahresabschnitte der Schule */
	private final @NotNull SchuljahresabschnitteRepository abschnittRepository;

	/** Der Abruf der Schuldatei */
	private final @NotNull Fetcher fetcher;

	/** Die Uhr für den aktuellen Zeitpunkt */
	private final @NotNull Clock clock;

	/** Liefert den Namen des Schemas der Schule, für das die Sperre beim Ändern des Standes gilt */
	private final @NotNull Supplier<String> schemaName;


	/**
	 * Erstellt einen Service mit einem Abruf und einer Uhr.
	 *
	 * @param repository            das Repository für den Stand der Schuldatei der Schule
	 * @param oeRepository          das Repository für die Organisationseinheiten des Standes der Schuldatei der Schule
	 * @param artRepository         das Repository für die Arten der Organisationseinheiten des Standes der Schuldatei der Schule
	 * @param abschnittRepository   das Repository für die Schuljahresabschnitte der Schule
	 * @param fetcher               der Abruf der Schuldatei
	 * @param clock                 die Uhr für den aktuellen Zeitpunkt
	 * @param schemaName            liefert den Namen des Schemas der Schule, damit sich nur Änderungen desselben Schemas gegenseitig sperren
	 */
	public SchuldateiService(final @NotNull SchuldateiStateRepository repository, final @NotNull SchuldateiOrganisationseinheitRepository oeRepository,
			final @NotNull SchuldateiOrganisationseinheitArtRepository artRepository, final @NotNull SchuljahresabschnitteRepository abschnittRepository, final @NotNull Fetcher fetcher, final @NotNull Clock clock,
			final @NotNull Supplier<String> schemaName) {
		this.repository = Objects.requireNonNull(repository);
		this.oeRepository = Objects.requireNonNull(oeRepository);
		this.artRepository = Objects.requireNonNull(artRepository);
		this.abschnittRepository = Objects.requireNonNull(abschnittRepository);
		this.fetcher = Objects.requireNonNull(fetcher);
		this.clock = Objects.requireNonNull(clock);
		this.schemaName = Objects.requireNonNull(schemaName);
	}


	/**
	 * Liefert die Sperre für das Ändern des Standes der Schuldatei im Schema der Schule.
	 *
	 * @return die Sperre
	 */
	private @NotNull ReentrantLock getStateLock() {
		return STATE_LOCKS.computeIfAbsent(schemaName.get().toLowerCase(Locale.ROOT), k -> new ReentrantLock());
	}


	/**
	 * Liefert den Datenstand der mitgelieferten Ressourcen.
	 *
	 * @return der Datenstand der Ressourcen
	 */
	private static @NotNull SchuldateiState getResourceState() {
		try {
			return SchuldateiReader.getLocalState();
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Der Datenstand der mitgelieferten Schuldatei kann nicht gelesen werden.");
		}
	}


	/**
	 * Erstellt den Datenstand aus dem Datenbankeintrag. Der Zeitstempel wird im Format der Schuldatei (yyyy-MM-dd HH:mm:ss.SSS) geliefert, da die
	 * Datenbank ihn ohne die Nullen am Ende der Millisekunden zurückgibt (z.B. 12:36:52.0 statt 12:36:52.000).
	 *
	 * @param dto   der Datenbankeintrag
	 *
	 * @return der Datenstand
	 */
	private static @NotNull SchuldateiState toState(final @NotNull DTOSchuldateiState dto) {
		String timestamp = dto.timestamp;
		try {
			timestamp = SchuldateiTimestamp.format(SchuldateiTimestamp.parse(dto.timestamp));
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			// Ein ungültiger Zeitstempel bleibt unverändert, der Eintrag gilt dann nicht (siehe isNewer)
		}
		return new SchuldateiState(timestamp, dto.hashSchuldatei, dto.hashSchuldateiKataloge);
	}


	/**
	 * Bestimmt, ob der Datenbankeintrag jünger ist als der Stand der Ressourcen und damit gilt.
	 * Ein nicht lesbarer Zeitstempel gilt als veraltet.
	 *
	 * @param dto             der Datenbankeintrag
	 * @param resourceState   der Datenstand der Ressourcen
	 *
	 * @return true, wenn der Datenbankeintrag gilt
	 */
	private static boolean isNewer(final @NotNull DTOSchuldateiState dto, final @NotNull SchuldateiState resourceState) {
		try {
			return SchuldateiTimestamp.parse(dto.timestamp).isAfter(SchuldateiTimestamp.parse(resourceState.timestamp));
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return false;
		}
	}


	/**
	 * Liefert den Datenbankeintrag, falls er gilt (also jünger ist als der Stand der Ressourcen).
	 *
	 * @param resourceState   der Datenstand der Ressourcen
	 *
	 * @return der gültige Datenbankeintrag oder leer, wenn die Ressourcen gelten
	 */
	private Optional<DTOSchuldateiState> findValidEntry(final @NotNull SchuldateiState resourceState) {
		return repository.findById(STATE_ID).filter(dto -> isNewer(dto, resourceState));
	}


	/**
	 * Entfernt alle Organisationseinheiten und ihre Arten. Die Organisationseinheiten verweisen auf die Arten, daher
	 * müssen sie zuerst entfernt werden.
	 */
	private void deleteOrganisationseinheiten() {
		oeRepository.deleteAll();
		artRepository.deleteAll();
	}


	/**
	 * Liefert den Datenstand, der für die Schule gilt.
	 *
	 * @return der Datenstand
	 */
	public @NotNull SchuldateiState getState() {
		final SchuldateiState resourceState = getResourceState();
		return findValidEntry(resourceState).map(dto -> toState(dto)).orElse(resourceState);
	}


	/**
	 * Erstellt die Beschreibung des Datenstandes für die Anzeige im Client.
	 *
	 * @param resourceState   der Datenstand der mitgelieferten Ressourcen
	 * @param state           der Datenstand, der für die Schule gilt
	 * @param istSchulspezifisch true, wenn der Datenstand ein Stand der Schule ist
	 *
	 * @return die Beschreibung des Datenstandes
	 */
	private @NotNull SchuldateiInfo createInfo(final @NotNull SchuldateiState resourceState, final @NotNull SchuldateiState state,
			final boolean istSchulspezifisch) {
		final SchuldateiInfo info = new SchuldateiInfo();
		info.timestamp = state.timestamp;
		info.hashSchuldatei = state.hashSchuldatei;
		info.hashSchuldateiKataloge = state.hashSchuldateiKataloge;
		info.istSchulspezifisch = istSchulspezifisch;
		info.timestampResources = resourceState.timestamp;
		info.istAbrufMoeglich = !clock.instant().isBefore(SchuldateiTimestamp.parse(state.timestamp).plus(MIN_FETCH_INTERVAL));
		return info;
	}


	/**
	 * Liefert die Beschreibung des Datenstandes, der für die Schule gilt, für die Anzeige im Client. Ein veralteter
	 * Datenbankeintrag (z.B. nach einem neuen Release mit jüngerer mitgelieferter Schuldatei) wird dabei in derselben
	 * Transaktion entfernt, in der er gelesen wird.
	 *
	 * @return die Beschreibung des Datenstandes
	 */
	public @NotNull SchuldateiInfo getInfo() {
		final SchuldateiState resourceState = getResourceState();
		return transactional(() -> {
			final Optional<DTOSchuldateiState> entry = repository.findById(STATE_ID);
			if (entry.isPresent() && isNewer(entry.get(), resourceState)) {
				final DTOSchuldateiState dto = entry.get();
				return createInfo(resourceState, toState(dto), true);
			}
			if (entry.isPresent()) {
				deleteOrganisationseinheiten();
				repository.delete(entry.get());
			}
			return createInfo(resourceState, resourceState, false);
		});
	}


	/**
	 * Führt die Funktion auf der Quelle der Schuldatei aus, die für die Schule gilt: der Stand der Schule in der Datenbank, wenn dieser
	 * jünger ist als die Ressourcen, ansonsten die mit dem Server ausgelieferte Schuldatei. Der Stand und die Organisationseinheiten
	 * werden in einer Transaktion gelesen, damit sie zusammen passen.
	 *
	 * @param <T>        der Typ des Ergebnisses
	 * @param function   die Funktion
	 *
	 * @return das Ergebnis der Funktion
	 */
	private <T> T withSource(final @NotNull Function<SchuldateiSource, T> function) {
		final SchuldateiState resourceState = getResourceState();
		return transactional(() -> {
			final Optional<DTOSchuldateiState> state = findValidEntry(resourceState);
			return function.apply(state.isPresent() ? new SchuldateiDatabaseSource(oeRepository, state.get()) : RESOURCE_SOURCE);
		});
	}


	/**
	 * Liefert den JSON-Text der Konten (Export konten des Webservices), der für die Schule gilt. Bei einem Stand der Schule ist er
	 * inhaltlich gleich der abgerufenen Datei, aber nicht Zeichen für Zeichen (Reihenfolge nach Schulnummer, kompakte Schreibweise),
	 * der Hashwert hashSchuldatei des Datenstandes gilt für die abgerufene Datei.
	 *
	 * @return der JSON-Text der Konten
	 */
	public @NotNull String getJsonKonten() {
		return withSource(SchuldateiSource::getJsonKonten);
	}


	/**
	 * Liefert den JSON-Text der Kataloge (Export katalog des Webservices), der für die Schule gilt. Sein Hashwert
	 * ist der Wert hashSchuldateiKataloge des Datenstandes.
	 *
	 * @return der JSON-Text der Kataloge
	 */
	public @NotNull String getJsonKatalog() {
		return withSource(SchuldateiSource::getJsonKatalog);
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit zu der Schulnummer aus der Schuldatei, die für die Schule gilt. Es wird nur diese
	 * Organisationseinheit gelesen und nicht die gesamte Schuldatei.
	 *
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 *
	 * @return der JSON-Text der Organisationseinheit
	 */
	public @NotNull String getJsonOrganisationseinheit(final @NotNull String schulnummer) {
		final String json = withSource(source -> source.findJsonOrganisationseinheit(schulnummer));
		if (json == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Schulnummer " + schulnummer + " ist in der Schuldatei nicht vorhanden.");
		}
		return json;
	}


	/**
	 * Prüft, ob die Schulnummer zu einer Schule gehört (100000 bis 199999 oder SVWS-Testschule, siehe
	 * {@link SchuldateiUtils#istSchulnummerSchuleNRW(String)}).
	 *
	 * @param schulnummer   die Schulnummer der Schule
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST, falls die Schulnummer nicht im Bereich der Schulen liegt
	 */
	private static void checkSchulnummerSchule(final @NotNull String schulnummer) throws ApiOperationException {
		if (!SchuldateiUtils.istSchulnummerSchuleNRW(schulnummer)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Schulnummer " + schulnummer
					+ " liegt nicht im Bereich der Schulen (100000 bis 199999 oder SVWS-Testschule).");
		}
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit einer Schule aus der Schuldatei, die für die Schule gilt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return der JSON-Text der Organisationseinheit
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST bei einer Schulnummer außerhalb des Bereichs der Schulen und mit dem
	 *                                 Status NOT_FOUND, falls die Schule in der Schuldatei nicht vorhanden ist
	 */
	public @NotNull String getJsonSchule(final @NotNull String schulnummer) throws ApiOperationException {
		checkSchulnummerSchule(schulnummer);
		return getJsonOrganisationseinheit(schulnummer);
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit, auf die die Schule mit einem Verweis zeigt.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 * @param verweis       die Auswahl des Verweises
	 * @param keine         die Meldung mit dem passenden Artikel, falls kein Verweis vorhanden ist (z.B. "kein Schulträger")
	 * @param der           die Bezeichnung mit bestimmtem Artikel für die Meldung, falls die Organisationseinheit nicht vorhanden ist (z.B. "Der Schulträger")
	 *
	 * @return der JSON-Text der Organisationseinheit
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST bei einer Schulnummer außerhalb des Bereichs der Schulen und mit dem
	 *                                 Status NOT_FOUND, falls die Schule, der Verweis oder die Organisationseinheit, auf die er zeigt, nicht vorhanden ist
	 */
	private @NotNull String getJsonVerweis(final @NotNull String schulnummer, final @NotNull Function<SchuldateiVerweise, String> verweis,
			final @NotNull String keine, final @NotNull String der) throws ApiOperationException {
		checkSchulnummerSchule(schulnummer);
		// Alles wird in einem Lesezugriff auf dieselbe Quelle gelesen
		return withSource(source -> {
			final SchuldateiVerweise verweise = source.findVerweise(schulnummer);
			if (verweise == null) {
				throw new ApiOperationException(Status.NOT_FOUND, "Die Schulnummer " + schulnummer + " ist in der Schuldatei nicht vorhanden.");
			}
			final String ziel = verweis.apply(verweise);
			if ((ziel == null) || ziel.isBlank()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Für die Schule " + schulnummer + " ist in der Schuldatei " + keine + " angegeben.");
			}
			final String json = source.findJsonOrganisationseinheit(ziel);
			if (json == null) {
				throw new ApiOperationException(Status.NOT_FOUND, der + " der Schule " + schulnummer + " mit der Schulnummer " + ziel
						+ " ist in der Schuldatei nicht vorhanden.");
			}
			return json;
		});
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit des Schulträgers der Schule.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return der JSON-Text der Organisationseinheit des Schulträgers
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST bei einer Schulnummer außerhalb des Bereichs der Schulen und mit dem
	 *                                 Status NOT_FOUND, falls die Schule oder der Schulträger nicht vorhanden ist
	 */
	public @NotNull String getJsonSchultraeger(final @NotNull String schulnummer) throws ApiOperationException {
		return getJsonVerweis(schulnummer, SchuldateiVerweise::schultraeger, "kein Schulträger", "Der Schulträger");
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit der für die Schule zuständigen Schulaufsicht.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return der JSON-Text der Organisationseinheit der zuständigen Schulaufsicht
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST bei einer Schulnummer außerhalb des Bereichs der Schulen und mit dem
	 *                                 Status NOT_FOUND, falls die Schule oder die Schulaufsicht nicht vorhanden ist
	 */
	public @NotNull String getJsonSchulaufsicht(final @NotNull String schulnummer) throws ApiOperationException {
		return getJsonVerweis(schulnummer, SchuldateiVerweise::untereSchulaufsicht, "keine Schulaufsicht", "Die Schulaufsicht");
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit der zuständigen Bezirksregierung als obere Schulaufsicht der Schule.
	 *
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 *
	 * @return der JSON-Text der Organisationseinheit der Bezirksregierung
	 *
	 * @throws ApiOperationException   mit dem Status BAD_REQUEST bei einer Schulnummer außerhalb des Bereichs der Schulen und mit dem
	 *                                 Status NOT_FOUND, falls die Schule oder die Bezirksregierung nicht vorhanden ist
	 */
	public @NotNull String getJsonBezirksregierung(final @NotNull String schulnummer) throws ApiOperationException {
		return getJsonVerweis(schulnummer, SchuldateiVerweise::obereSchulaufsicht, "keine Bezirksregierung", "Die Bezirksregierung");
	}


	/**
	 * Liefert den JSON-Text der Organisationseinheit des Ministeriums als oberste Schulaufsichtsbehörde.
	 *
	 * @return der JSON-Text der Organisationseinheit des Ministeriums
	 *
	 * @throws ApiOperationException   mit dem Status NOT_FOUND, falls das Ministerium nicht vorhanden ist
	 */
	public @NotNull String getJsonMinisterium() throws ApiOperationException {
		return getJsonOrganisationseinheit(SCHULNUMMER_MINISTERIUM);
	}


	/**
	 * Erstellt den Eintrag einer Schule im Schulen-Katalog aus der mit dem Server ausgelieferten Schuldatei, ohne auf die Datenbank
	 * zuzugreifen. Dies wird für Schulen verwendet, die noch nicht in der Datenbank angelegt sind (z.B. beim Anlegen einer neuen Schule), für
	 * die es noch keinen Stand der Schule gibt und für die der Zugriff auf die Datenbank des Requests nicht möglich ist.
	 *
	 * @param schulnummer   die Schulnummer der Schule
	 * @param schuljahr     das Schuljahr, für das der Eintrag bestimmt wird
	 *
	 * @return der Eintrag oder null, wenn es keine Schule mit der Schulnummer gibt oder die Schule im Schuljahr aufgelöst ist
	 *
	 * @throws ApiOperationException   mit dem Status INTERNAL_SERVER_ERROR, falls die Schuldatei nicht gelesen werden kann
	 */
	public static SchulenKatalogEintrag findSchulenKatalogEintrag(final @NotNull String schulnummer, final int schuljahr) throws ApiOperationException {
		final String json = RESOURCE_SOURCE.findJsonOrganisationseinheit(schulnummer);
		if (json == null) {
			return null;
		}
		try {
			final SchuldateiOrganisationseinheit oe = READER_ORGANISATIONSEINHEIT.readValue(json);
			if ((!istSchuleImKatalog(oe, schuljahr)) || (!SchulenKatalogEintragMapper.isActive(oe, schuljahr))) {
				return null;
			}
			return SchulenKatalogEintragMapper.map(oe, schuljahr);
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Die Schule " + schulnummer + " der Schuldatei kann nicht gelesen werden.");
		}
	}


	/**
	 * Bestimmt das Schuljahr des aktuellen Tages (Schuljahresbeginn am 1. August, Zeitzone Europe/Berlin).
	 *
	 * @param clock   die Uhr für den aktuellen Zeitpunkt
	 *
	 * @return das Schuljahr
	 */
	public static int getCurrentSchuljahr(final @NotNull Clock clock) {
		final LocalDate today = clock.instant().atZone(ZoneId.of("Europe/Berlin")).toLocalDate();
		return (today.getMonthValue() > 7) ? today.getYear() : (today.getYear() - 1);
	}


	/**
	 * Erstellt den Schulen-Katalog aus der Schuldatei, die für die Schule gilt, im Aufbau des Schulverzeichnisses (CSV-Datei). Der Katalog
	 * enthält die Schulen (Art 1) und die SVWS-Testschulen, die im aktuellen Schuljahr nicht aufgelöst sind, sortiert nach der Schulnummer.
	 * Adresse, Schulform und Merkmale gelten für das aktuelle Schuljahr. Felder ohne Entsprechung in der Schuldatei sind null.
	 *
	 * @return der Schulen-Katalog
	 */
	public @NotNull List<SchulenKatalogEintrag> getSchulenKatalog() {
		final int schuljahr = getCurrentSchuljahr(clock);
		final List<String> jsons = withSource(source -> {
			final List<String> result = new ArrayList<>(source.findJsonOrganisationseinheiten(ART_SCHULE));
			result.addAll(source.findJsonOrganisationseinheiten(ART_TESTSCHULE));
			return result;
		});
		return createSchulenKatalog(jsons, schuljahr);
	}


	/**
	 * Erstellt den Schulen-Katalog aus der mit dem Server ausgelieferten Schuldatei, ohne auf die Datenbank zuzugreifen. Dies wird verwendet, wenn es
	 * noch keine Schule gibt (z.B. bei der Auswahl der Schule beim Initialisieren eines Schemas). Der Katalog enthält dieselben Schulen wie
	 * {@link #findSchulenKatalogEintrag(String, int)} für das aktuelle Schuljahr findet.
	 *
	 * @return der Schulen-Katalog
	 *
	 * @throws ApiOperationException   mit dem Status INTERNAL_SERVER_ERROR, falls die Schuldatei nicht gelesen werden kann
	 */
	public static @NotNull List<SchulenKatalogEintrag> getSchulenKatalogAusRessourcen() throws ApiOperationException {
		final List<String> jsons = new ArrayList<>(RESOURCE_SOURCE.findJsonOrganisationseinheiten(ART_SCHULE));
		jsons.addAll(RESOURCE_SOURCE.findJsonOrganisationseinheiten(ART_TESTSCHULE));
		return createSchulenKatalog(jsons, getCurrentSchuljahr(Clock.systemUTC()));
	}


	/**
	 * Prüft, ob die Organisationseinheit in den Schulen-Katalog gehört. Dies sind die Schulen (Art 1) und die SVWS-Testschulen.
	 *
	 * @param oe          die Organisationseinheit
	 * @param schuljahr   das Schuljahr
	 *
	 * @return true, wenn die Organisationseinheit in den Schulen-Katalog gehört, und ansonsten false
	 */
	private static boolean istSchuleImKatalog(final @NotNull SchuldateiOrganisationseinheit oe, final int schuljahr) {
		return String.valueOf(ART_SCHULE).equals(oe.oeart) || SchuldateiUtils.istTestschuleSVWS(oe, schuljahr);
	}


	/**
	 * Erstellt den Schulen-Katalog aus den JSON-Texten der Schulen.
	 *
	 * @param jsons       die JSON-Texte der Schulen (Art 1) und der Testschulen (Art 15)
	 * @param schuljahr   das Schuljahr, für das der Katalog bestimmt wird
	 *
	 * @return der Schulen-Katalog der nicht aufgelösten Schulen, sortiert nach der Schulnummer
	 *
	 * @throws ApiOperationException   mit dem Status INTERNAL_SERVER_ERROR, falls eine Schule nicht gelesen werden kann
	 */
	private static @NotNull List<SchulenKatalogEintrag> createSchulenKatalog(final @NotNull List<String> jsons, final int schuljahr) throws ApiOperationException {
		try {
			final List<SchulenKatalogEintrag> result = new ArrayList<>();
			for (final String json : jsons) {
				final SchuldateiOrganisationseinheit oe = READER_ORGANISATIONSEINHEIT.readValue(json);
				if (istSchuleImKatalog(oe, schuljahr) && SchulenKatalogEintragMapper.isActive(oe, schuljahr)) {
					result.add(SchulenKatalogEintragMapper.map(oe, schuljahr));
				}
			}
			result.sort(Comparator.comparing((final SchulenKatalogEintrag e) -> e.SchulNr));
			return result;
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Die Schulen der Schuldatei können nicht gelesen werden.");
		}
	}


	/**
	 * Wandelt ein Datum der Schuldatei (Format DD.MM.YYYY) in das Format des SVWS-Servers (ISO 8601, yyyy-MM-dd) um.
	 *
	 * @param date   das Datum der Schuldatei
	 *
	 * @return das Datum im Format des SVWS-Servers oder null, wenn es leer oder fehlerhaft ist
	 */
	private static String toIsoDate(final String date) {
		if ((date == null) || date.isBlank()) {
			return null;
		}
		final String[] dmy = date.split("\\.");
		if (dmy.length != 3) {
			return null;
		}
		try {
			return "%04d-%02d-%02d".formatted(Integer.parseInt(dmy[2]), Integer.parseInt(dmy[1]), Integer.parseInt(dmy[0]));
		} catch (@SuppressWarnings("unused") final NumberFormatException e) {
			return null;
		}
	}


	/**
	 * Liefert die Teilstandorte einer Schule, welche in dem Schuljahr des Schuljahresabschnitts gültig sind. Teilstandorte sind die
	 * in dem Schuljahr gültigen Adressen der Organisationseinheit in der Schuldatei. Der Hauptstandort ist auch ein Teilstandort und
	 * ist mit istHauptstandort gekennzeichnet. Ist die Kennzeichnung in der Schuldatei fehlerhaft, ist kein Teilstandort gekennzeichnet.
	 * Die Gültigkeit wird wie in der Schuldatei üblich für das Schuljahr bestimmt, der Halbjahresabschnitt spielt keine Rolle.
	 * Es wird nur die Organisationseinheit zu der Schulnummer gelesen und nicht die gesamte Schuldatei.
	 *
	 * @param schulnummer              die Schulnummer der Schule
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Teilstandorte
	 */
	public @NotNull List<SchuldateiTeilstandort> getTeilstandorte(final @NotNull String schulnummer, final long idSchuljahresabschnitt) {
		final int schuljahr = abschnittRepository.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Es wurde kein Schuljahresabschnitt mit der ID " + idSchuljahresabschnitt + " gefunden.")).Jahr;
		final String json = getJsonOrganisationseinheit(schulnummer);
		final SchuldateiOrganisationseinheit oe;
		try {
			oe = READER_ORGANISATIONSEINHEIT.readValue(json);
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Die Organisationseinheit mit der Schulnummer " + schulnummer + " kann nicht gelesen werden.");
		}
		// Eine Adresse mit fehlerhafter Datumsangabe lässt sich keinem Schuljahr zuordnen und wird nicht geliefert
		final List<SchuldateiOrganisationseinheitAdresse> adressen = SchuldateiOrganisationseinheitUtils.getValidAdressen(oe, schuljahr);
		if (adressen.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, "Es konnten keine Adressen für das Schuljahr " + schuljahr + "/" + (schuljahr + 1) + " gefunden werden.");
		}
		final SchuldateiOrganisationseinheitAdresse hauptstandort = SchuldateiOrganisationseinheitUtils.findHauptstandort(adressen);
		final List<SchuldateiTeilstandort> result = new ArrayList<>();
		for (final SchuldateiOrganisationseinheitAdresse adresse : adressen) {
			final SchuldateiTeilstandort teilstandort = new SchuldateiTeilstandort();
			teilstandort.id = adresse.id;
			teilstandort.schulnummer = adresse.schulnummer;
			teilstandort.liegenschaft = adresse.liegenschaft;
			teilstandort.strasse = adresse.strasse;
			teilstandort.postleitzahl = adresse.postleitzahl;
			teilstandort.ort = adresse.ort;
			teilstandort.regionalschluessel = adresse.regionalschluessel;
			teilstandort.istHauptstandort = (adresse == hauptstandort);
			teilstandort.gueltigAb = toIsoDate(adresse.gueltigab);
			teilstandort.gueltigBis = toIsoDate(adresse.gueltigbis);
			result.add(teilstandort);
		}
		result.sort((a, b) -> (a.liegenschaft != b.liegenschaft) ? Integer.compare(a.liegenschaft, b.liegenschaft) : Integer.compare(a.id, b.id));
		return result;
	}


	/**
	 * Ruft die Schuldatei beim Webservice ab und speichert sie als Stand der Schule.
	 *
	 * @param force   true, wenn die Mindestwartezeit seit dem aktuellen Stand bewusst umgangen werden soll
	 *
	 * @return die Beschreibung des neuen Datenstandes
	 */
	public @NotNull SchuldateiInfo fetch(final boolean force) {
		final Instant now = clock.instant();
		if (!force) {
			final Instant next = SchuldateiTimestamp.parse(getState().timestamp).plus(MIN_FETCH_INTERVAL);
			if (now.isBefore(next)) {
				throw new ApiOperationException(Status.TOO_MANY_REQUESTS,
						"Die Schuldatei wurde zuletzt vor weniger als %d Stunden abgerufen. Der nächste Abruf ist ab %s (UTC) möglich. Ein früherer Abruf muss bewusst erzwungen werden."
								.formatted(MIN_FETCH_INTERVAL.toHours(), SchuldateiTimestamp.format(next)));
			}
		}
		final SchuldateiFetchResult result;
		try {
			result = fetcher.fetch();
		} catch (final SchuldateiWebserviceException e) {
			throw new ApiOperationException(Status.BAD_GATEWAY, e, "Der Abruf der Schuldatei ist fehlgeschlagen: " + e.getMessage());
		}
		return store(result.jsonKonten(), result.jsonKatalog(), result.state(), Status.BAD_GATEWAY, null);
	}


	/**
	 * Speichert die übergebenen JSON-Texte der Schuldatei als Stand der Schule. Die Texte werden auf
	 * Kompatibilität geprüft. Der Stand muss jünger sein als der Stand, der für die Schule gilt (die mitgelieferten Ressourcen oder der Stand der Schule).
	 *
	 * @param jsonKonten    der JSON-Text der Konten (Export konten des Webservices)
	 * @param jsonKatalog   der JSON-Text der Kataloge (Export katalog des Webservices)
	 * @param timestamp     der Abrufzeitpunkt der Dateien (UTC, Format yyyy-MM-dd HH:mm:ss.SSS)
	 *
	 * @return die Beschreibung des neuen Datenstandes
	 */
	public @NotNull SchuldateiInfo upload(final String jsonKonten, final String jsonKatalog, final String timestamp) {
		if ((timestamp == null) || timestamp.isBlank()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Abrufzeitpunkt der Dateien muss angegeben werden.");
		}
		final Instant retrieved;
		try {
			retrieved = SchuldateiTimestamp.parse(timestamp);
		} catch (final IllegalArgumentException e) {
			throw new ApiOperationException(Status.BAD_REQUEST, e, "Der Abrufzeitpunkt '%s' hat nicht das Format yyyy-MM-dd HH:mm:ss.SSS (UTC).".formatted(timestamp));
		}
		if (retrieved.isAfter(clock.instant())) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Abrufzeitpunkt der Dateien darf nicht in der Zukunft liegen.");
		}
		if ((jsonKonten == null) || (jsonKatalog == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es müssen beide Dateien der Schuldatei übergeben werden.");
		}
		checkJuengerAlsGeltenderStand(retrieved);
		try {
			SchuldateiJsonChecker.checkAndReadSchuldatei(jsonKonten, "Upload der Schuldatei");
			SchuldateiJsonChecker.checkAndReadKataloge(jsonKatalog, "Upload der Kataloge der Schuldatei");
		} catch (final SchuldateiFormatException e) {
			throw new ApiOperationException(Status.BAD_REQUEST, e, "Die Dateien passen nicht zum Format der Schuldatei: " + e.getMessage());
		}
		return store(jsonKonten, jsonKatalog,
				new SchuldateiState(SchuldateiTimestamp.format(retrieved), SchuldateiHash.sha256(jsonKonten), SchuldateiHash.sha256(jsonKatalog)), Status.BAD_REQUEST,
				retrieved);
	}


	/**
	 * Prüft, dass der Abrufzeitpunkt jünger ist als der Stand der Schuldatei, der gilt. Es gilt der Stand mit dem jüngeren Abrufzeitpunkt: Ein
	 * Upload muss jünger sein als der geltende Stand (die Ressourcen oder der Stand der Schule), da er sonst nie verwendet würde oder einen
	 * jüngeren Stand der Schule durch einen älteren ersetzen würde.
	 *
	 * @param retrieved   der Abrufzeitpunkt der Dateien
	 *
	 * @throws ApiOperationException   mit dem Status CONFLICT, falls der Abrufzeitpunkt nicht jünger ist
	 */
	private void checkJuengerAlsGeltenderStand(final @NotNull Instant retrieved) throws ApiOperationException {
		final SchuldateiState current = getState();
		if (!retrieved.isAfter(SchuldateiTimestamp.parse(current.timestamp))) {
			throw new ApiOperationException(Status.CONFLICT, "Der Abrufzeitpunkt ist nicht jünger als der Stand der Schuldatei, die gilt (" + current.timestamp
					+ " UTC), die Dateien würden daher nicht verwendet oder würden einen jüngeren Stand ersetzen.");
		}
	}


	/**
	 * Entfernt den Stand der Schule, sodass wieder die mitgelieferte Schuldatei gilt.
	 *
	 * @return die Beschreibung des dann geltenden Datenstandes
	 */
	public @NotNull SchuldateiInfo reset() {
		final SchuldateiState resourceState = getResourceState();
		final ReentrantLock lock = getStateLock();
		lock.lock();
		try {
			return transactional(() -> {
				deleteOrganisationseinheiten();
				repository.findById(STATE_ID).ifPresent(repository::delete);
				return createInfo(resourceState, resourceState, false);
			});
		} finally {
			lock.unlock();
		}
	}


	/** Der Name des Katalogs mit den Arten der Organisationseinheiten in den Katalogen der Schuldatei */
	private static final String KATALOG_ART = "OrganisationseinheitArt";

	/** Die maximale Länge der Bezeichnung einer Art in der Datenbank */
	private static final int MAX_LENGTH_BEZEICHNUNG_ART = 255;


	/**
	 * Bestimmt die Arten der Organisationseinheiten aus dem Katalog der Schuldatei. Verweist eine Organisationseinheit auf eine Art, die der
	 * Katalog nicht enthält, wird für diese eine Art ohne Bezeichnung des Kataloges ergänzt, damit die Abfrage der Schuldatei nicht an einer
	 * Änderung des Kataloges scheitert.
	 *
	 * @param jsonKatalog   der JSON-Text der Kataloge
	 * @param parts         die Organisationseinheiten
	 * @param statusFormat  der Status, wenn die Kataloge nicht gelesen werden können
	 *
	 * @return die Bezeichnungen der Arten je Code
	 */
	private static @NotNull Map<Long, String> createArten(final @NotNull String jsonKatalog, final @NotNull Collection<SchuldateiJsonSplitter.Part> parts,
			final @NotNull Status statusFormat) {
		final Map<Long, String> result = new TreeMap<>();
		try {
			for (final SchuldateiKatalogeintrag eintrag : SchuldateiReader.readKataloge(jsonKatalog).katalog) {
				if (!KATALOG_ART.equals(eintrag.katalog)) {
					continue;
				}
				try {
					result.putIfAbsent(Long.parseLong(eintrag.wert.trim()), (eintrag.bezeichnung.length() > MAX_LENGTH_BEZEICHNUNG_ART)
							? eintrag.bezeichnung.substring(0, MAX_LENGTH_BEZEICHNUNG_ART) : eintrag.bezeichnung);
				} catch (@SuppressWarnings("unused") final NumberFormatException e) {
					// Ein Eintrag mit einem nicht numerischen Code lässt sich keiner Organisationseinheit zuordnen
				}
			}
		} catch (final IOException e) {
			throw new ApiOperationException(statusFormat, e, "Die Kataloge der Schuldatei können nicht gelesen werden: " + e.getMessage());
		}
		for (final SchuldateiJsonSplitter.Part part : parts) {
			result.putIfAbsent(part.art(), "Unbekannte Art " + part.art());
		}
		return result;
	}


	/**
	 * Speichert den Stand in der Datenbank. Ein vorhandener Stand wird ersetzt. Die Organisationseinheiten werden dazu aus dem JSON-Text der
	 * Konten herausgelöst und einzeln abgelegt. Die Arten werden vor den Organisationseinheiten angelegt, da diese darauf verweisen. Das Speichern
	 * läuft unter der Sperre {@link #STATE_LOCKS} des Schemas.
	 *
	 * @param jsonKonten    der JSON-Text der Konten
	 * @param jsonKatalog   der JSON-Text der Kataloge
	 * @param state         der Datenstand
	 * @param statusFormat  der Status, wenn die Texte nicht gelesen werden können (BAD_REQUEST beim Upload, BAD_GATEWAY beim Abruf)
	 * @param juengerAls    der Abrufzeitpunkt, der bei einem Upload in der Transaktion erneut gegen den geltenden Stand geprüft wird, damit ein
	 *                      zwischenzeitlich gespeicherter jüngerer Stand nicht überschrieben wird, sonst null
	 *
	 * @return die Beschreibung des gespeicherten Datenstandes
	 */
	private @NotNull SchuldateiInfo store(final @NotNull String jsonKonten, final @NotNull String jsonKatalog, final @NotNull SchuldateiState state,
			final @NotNull Status statusFormat, final Instant juengerAls) {
		final Map<String, SchuldateiJsonSplitter.Part> parts;
		try {
			parts = SchuldateiJsonSplitter.split(jsonKonten);
		} catch (final IOException e) {
			throw new ApiOperationException(statusFormat, e, "Die Konten der Schuldatei können nicht gelesen werden: " + e.getMessage());
		}
		final List<DTOSchuldateiOrganisationseinheitArt> arten = createArten(jsonKatalog, parts.values(), statusFormat).entrySet().stream()
				.map(e -> new DTOSchuldateiOrganisationseinheitArt(e.getKey(), e.getValue())).toList();
		final List<DTOSchuldateiOrganisationseinheit> eintraege = parts.values().stream().map(part -> {
			final DTOSchuldateiOrganisationseinheit dto = new DTOSchuldateiOrganisationseinheit(part.schulnummer(), part.art(), part.json());
			dto.schulnummerSchulaufsicht = part.schulnummerSchulaufsicht();
			dto.schulnummerObereSchulaufsicht = part.schulnummerObereSchulaufsicht();
			dto.schulnummerTraeger = part.schulnummerTraeger();
			return dto;
		}).toList();
		final SchuldateiState resourceState = getResourceState();
		final ReentrantLock lock = getStateLock();
		lock.lock();
		try {
			return transactional(() -> {
				if (juengerAls != null) {
					checkJuengerAlsGeltenderStand(juengerAls);
				}
				deleteOrganisationseinheiten();
				final Optional<DTOSchuldateiState> existing = repository.findById(STATE_ID);
				if (existing.isPresent()) {
					final DTOSchuldateiState dto = existing.get();
					dto.timestamp = state.timestamp;
					dto.hashSchuldatei = state.hashSchuldatei;
					dto.hashSchuldateiKataloge = state.hashSchuldateiKataloge;
					dto.schuldateiKataloge = jsonKatalog;
					repository.update(dto);
				} else {
					repository.create(new DTOSchuldateiState(STATE_ID, state.timestamp, state.hashSchuldatei, state.hashSchuldateiKataloge, jsonKatalog));
				}
				artRepository.create(arten);
				// Die Arten müssen in der Datenbank stehen, bevor die Organisationseinheiten auf sie verweisen
				artRepository.flush();
				oeRepository.insertAll(eintraege);
				return createInfo(resourceState, state, true);
			});
		} finally {
			lock.unlock();
		}
	}

}
