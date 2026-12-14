package de.svws_nrw.service.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import de.svws_nrw.core.data.schule.SchuldateiInfo;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.core.data.schule.SchuldateiTeilstandort;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheitArt;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitArtRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepository;
import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiHash;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.SchuldateiTimestamp;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiState;
import de.svws_nrw.schulen.v1.webservice.SchuldateiConnectionException;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFetchResult;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFormatException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den Zugriff einer Schule auf die abgerufene Schuldatei (Auswahl des Datenstandes, Abruf, Upload, Zurücksetzen, Teilstandorte).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Teste den Service für den Zugriff einer Schule auf die abgerufene Schuldatei")
class SchuldateiServiceTest {

	/** Die Anzahl der Organisationseinheiten im verkürzten Testdatensatz */
	private static final int ANZAHL_OE = 5;

	/** Die Schulnummern der Organisationseinheiten, die in den Tests einzeln genutzt werden */
	private static final List<String> EINZELN_GENUTZTE_SCHULNUMMERN = List.of("2501", "3001", "100000");

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/** Der JSON-Text der Konten mit den ersten Organisationseinheiten der Ressource */
	private static String jsonKonten;
	private static String jsonKatalog;
	private static SchuldateiState resourceState;
	/** Der JSON-Text der Organisationseinheit 2501: Hauptstandort seit 1973 (Liegenschaft 1) und ein Teilstandort seit 02.01.2001 (Liegenschaft 2) */
	private static String json2501;
	/** Der JSON-Text der Organisationseinheit 3001: der Hauptstandort wechselt am 11.08.2025 (Liegenschaft 1 bis 10.08.2025, Liegenschaft 2 danach) */
	private static String json3001;
	/** Der JSON-Text der Schule 100000 */
	private static String json100000;

	@Mock
	private SchuldateiStateRepository repository;

	@Mock
	private SchuldateiOrganisationseinheitRepository oeRepository;

	@Mock
	private SchuldateiOrganisationseinheitArtRepository artRepository;

	@Mock
	private SchuljahresabschnitteRepository abschnittRepository;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	/**
	 * Lässt die Transaktionen ohne Datenbank direkt ausführen. Das Mocken statischer Methoden gilt nur für den Thread, der es einrichtet.
	 *
	 * @param mock   der Mock der Transaktionen im aktuellen Thread
	 */
	private static void passThroughTransactions(final MockedStatic<TransactionSupport> mock) {
		mock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any())).thenAnswer(invocation -> {
			final Supplier<?> supplier = invocation.getArgument(0);
			return supplier.get();
		});
		mock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Runnable>any())).thenAnswer(invocation -> {
			final Runnable runnable = invocation.getArgument(0);
			runnable.run();
			return null;
		});
	}

	@BeforeEach
	void mockTransactions() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		passThroughTransactions(transactionSupportMock);
	}

	@AfterEach
	void closeTransactionMock() {
		transactionSupportMock.close();
	}

	@BeforeAll
	static void loadResources() throws IOException {
		final Map<String, SchuldateiJsonSplitter.Part> all = SchuldateiJsonSplitter.split(readKontenAusschnitt());
		jsonKonten = SchuldateiJsonSplitter.assemble(all.values().stream().limit(ANZAHL_OE).map(SchuldateiJsonSplitter.Part::json).toList());
		json2501 = all.get("2501").json();
		json3001 = all.get("3001").json();
		json100000 = all.get("100000").json();
		jsonKatalog = ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge);
		resourceState = SchuldateiReader.getLocalState();
	}

	/**
	 * Setzt die Konten nur aus den ersten Organisationseinheiten des Verweis-Index und den in den Tests einzeln genutzten
	 * Organisationseinheiten zusammen. Die vollständigen Konten aus über 8000 Ressourcen werden für die Tests nicht benötigt.
	 *
	 * @return der JSON-Text der Konten
	 *
	 * @throws IOException   falls der Verweis-Index nicht gelesen werden kann
	 */
	private static String readKontenAusschnitt() throws IOException {
		final var ersteSchulnummern = SchuldateiResources.readVerweise().stream()
				.limit(ANZAHL_OE)
				.map(SchuldateiResources.Verweis::schulnummer);
		final var organisationseinheiten = Stream.concat(ersteSchulnummern, EINZELN_GENUTZTE_SCHULNUMMERN.stream())
				.distinct()
				.map(schulnummer -> Objects.requireNonNull(SchuldateiResources.readOrganisationseinheit(schulnummer),
						() -> "Die Organisationseinheit " + schulnummer + " der Schuldatei ist nicht vorhanden."))
				.collect(Collectors.joining(","));
		return "{\"organisationseinheit\":[" + organisationseinheiten + "]}";
	}

	/**
	 * Erzeugt einen Service mit einer festen Uhr.
	 *
	 * @param now       der aktuelle Zeitpunkt
	 * @param fetcher   der Abruf der Schuldatei
	 *
	 * @return der Service
	 */
	private SchuldateiService service(final Instant now, final SchuldateiService.Fetcher fetcher) {
		return service(now, fetcher, "test");
	}

	private SchuldateiService service(final Instant now, final SchuldateiService.Fetcher fetcher, final String schema) {
		return new SchuldateiService(repository, oeRepository, artRepository, abschnittRepository, fetcher, Clock.fixed(now, ZoneOffset.UTC), () -> schema);
	}

	private static SchuldateiService.Fetcher noFetch() {
		return () -> {
			throw new AssertionError("Es darf kein Abruf erfolgen.");
		};
	}

	private static Instant resourceTime() {
		return SchuldateiTimestamp.parse(resourceState.timestamp);
	}

	private static DTOSchuldateiState dbState(final Instant timestamp) {
		return new DTOSchuldateiState(1L, SchuldateiTimestamp.format(timestamp), SchuldateiHash.sha256(jsonKonten), SchuldateiHash.sha256(jsonKatalog), jsonKatalog);
	}

	private static List<DTOSchuldateiOrganisationseinheit> rows(final String json) {
		try {
			return SchuldateiJsonSplitter.split(json).values().stream().map(SchuldateiServiceTest::toDto).toList();
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static DTOSchuldateiOrganisationseinheit toDto(final SchuldateiJsonSplitter.Part part) {
		final DTOSchuldateiOrganisationseinheit dto = new DTOSchuldateiOrganisationseinheit(part.schulnummer(), part.art(), part.json());
		dto.schulnummerSchulaufsicht = part.schulnummerSchulaufsicht();
		dto.schulnummerObereSchulaufsicht = part.schulnummerObereSchulaufsicht();
		dto.schulnummerTraeger = part.schulnummerTraeger();
		return dto;
	}

	private static SchuldateiFetchResult fetchResult(final Instant timestamp) {
		return new SchuldateiFetchResult(jsonKonten, jsonKatalog, null, null,
				new SchuldateiState(SchuldateiTimestamp.format(timestamp), SchuldateiHash.sha256(jsonKonten), SchuldateiHash.sha256(jsonKatalog)));
	}

	private void givenDb(final DTOSchuldateiState dto) {
		lenient().when(repository.findById(1L)).thenReturn(Optional.ofNullable(dto));
	}

	/**
	 * Stellt einen jüngeren Stand der Schule mit den Organisationseinheiten bereit.
	 *
	 * @param rows   die Organisationseinheiten des Standes
	 *
	 * @return der Zeitpunkt, an dem der Stand abgerufen wurde
	 */
	private Instant givenDbWithRows(final List<DTOSchuldateiOrganisationseinheit> rows) {
		final Instant newer = resourceTime().plus(Duration.ofDays(1));
		givenDb(dbState(newer));
		lenient().when(oeRepository.getAll()).thenReturn(rows);
		for (final DTOSchuldateiOrganisationseinheit row : rows) {
			lenient().when(oeRepository.findById(row.schulnummer)).thenReturn(Optional.of(row));
		}
		return newer;
	}

	/**
	 * Erzeugt den JSON-Text der Konten, in dem die erste Organisationseinheit noch einmal vorkommt.
	 *
	 * @return der JSON-Text der Konten mit dem Duplikat
	 */
	private static String withDuplicate() {
		try {
			final List<String> teile = new ArrayList<>(SchuldateiJsonSplitter.split(jsonKonten).values().stream().map(SchuldateiJsonSplitter.Part::json).toList());
			teile.add(teile.getFirst());
			return SchuldateiJsonSplitter.assemble(teile);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private void verifyNothingStored() {
		verify(repository, never()).create(ArgumentMatchers.<DTOSchuldateiState>any());
		verify(repository, never()).update(ArgumentMatchers.<DTOSchuldateiState>any());
		verify(oeRepository, never()).insertAll(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheit>>any());
		verify(artRepository, never()).create(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheitArt>>any());
	}

	@Test
	@DisplayName("Ohne Datenbankeintrag gilt der Stand der mitgelieferten Ressourcen")
	void testStateWithoutDatabase() throws ApiOperationException {
		givenDb(null);
		assertThat(service(resourceTime(), noFetch()).getState().timestamp).isEqualTo(resourceState.timestamp);
	}

	@Test
	@DisplayName("Die Info ohne Datenbankeintrag beschreibt den Stand der Ressourcen")
	void testInfoWithoutDatabase() {
		givenDb(null);
		final SchuldateiInfo info = service(resourceTime(), noFetch()).getInfo();
		assertThat(info.istSchulspezifisch).isFalse();
		assertThat(info.timestamp).isEqualTo(resourceState.timestamp);
		assertThat(info.timestampResources).isEqualTo(resourceState.timestamp);
		assertThat(info.hashSchuldatei).isEqualTo(resourceState.hashSchuldatei);
		assertThat(info.hashSchuldateiKataloge).isEqualTo(resourceState.hashSchuldateiKataloge);
	}

	@Test
	@DisplayName("Die Info gibt mit der Uhr des Servers an, ob ein Abruf ohne force möglich ist: erst nach der Mindestwartezeit")
	void testInfoFetchPossible() {
		givenDb(null);

		assertThat(service(resourceTime().plus(Duration.ofHours(23)).plusSeconds(59), noFetch()).getInfo().istAbrufMoeglich).isFalse();
		assertThat(service(resourceTime().plus(Duration.ofHours(24)), noFetch()).getInfo().istAbrufMoeglich).isTrue();
		assertThat(service(resourceTime().plus(Duration.ofDays(30)), noFetch()).getInfo().istAbrufMoeglich).isTrue();
	}

	@Test
	@DisplayName("Bei einem Stand der Schule beginnt die Mindestwartezeit mit dessen Abrufzeitpunkt")
	void testInfoFetchPossibleWithDatabase() {
		final Instant retrieved = resourceTime().plus(Duration.ofDays(10));
		givenDb(dbState(retrieved));

		assertThat(service(retrieved.plus(Duration.ofHours(1)), noFetch()).getInfo().istAbrufMoeglich).isFalse();
		assertThat(service(retrieved.plus(Duration.ofHours(24)), noFetch()).getInfo().istAbrufMoeglich).isTrue();
	}

	@Test
	@DisplayName("Die Info mit jüngerem Datenbankeintrag beschreibt den Stand der Schule")
	void testInfoWithDatabase() {
		final Instant newer = resourceTime().plus(Duration.ofDays(10));
		givenDb(dbState(newer));
		final SchuldateiInfo info = service(newer, noFetch()).getInfo();
		assertThat(info.istSchulspezifisch).isTrue();
		assertThat(info.timestamp).isEqualTo(SchuldateiTimestamp.format(newer));
		assertThat(info.timestampResources).isEqualTo(resourceState.timestamp);
	}

	@Test
	@DisplayName("Der Zeitstempel eines Datenbankeintrags wird im Format der Schuldatei geliefert, auch wenn die Datenbank die Nullen am Ende weglässt")
	void testTimestampOfDatabaseIsNormalized() {
		final Instant newer = resourceTime().plus(Duration.ofDays(1)).truncatedTo(ChronoUnit.SECONDS);
		final String ohneNullen = SchuldateiTimestamp.format(newer).replace(".000", ".0");
		for (final String roh : List.of(ohneNullen, SchuldateiTimestamp.format(newer.plusMillis(530)).replace(".530", ".53"), SchuldateiTimestamp.format(newer))) {
			givenDb(new DTOSchuldateiState(1L, roh, SchuldateiHash.sha256(jsonKonten), SchuldateiHash.sha256(jsonKatalog), jsonKatalog));

			final SchuldateiService service = service(newer.plus(Duration.ofDays(2)), noFetch());

			assertThat(service.getState().timestamp).as("Zeitstempel %s", roh).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}");
			assertThat(service.getInfo().timestamp).as("Info zum Zeitstempel %s", roh).isEqualTo(service.getState().timestamp);
		}
		assertThat(service(newer.plus(Duration.ofDays(2)), noFetch()).getState().timestamp).isEqualTo(SchuldateiTimestamp.format(newer));
	}

	@Test
	@DisplayName("Ein jüngerer Datenbankeintrag gilt vor den Ressourcen")
	void testNewerDatabaseWins() throws ApiOperationException {
		final Instant newer = resourceTime().plus(Duration.ofDays(10));
		givenDb(dbState(newer));
		final SchuldateiState state = service(newer, noFetch()).getState();
		assertThat(state.timestamp).isEqualTo(SchuldateiTimestamp.format(newer));
		assertThat(state.hashSchuldatei).isEqualTo(SchuldateiHash.sha256(jsonKonten));
	}

	@Test
	@DisplayName("Ein älterer Datenbankeintrag (z.B. nach einem neuen Release) wird ignoriert")
	void testOlderDatabaseIsIgnored() throws ApiOperationException {
		givenDb(dbState(resourceTime().minus(Duration.ofDays(10))));
		assertThat(service(resourceTime(), noFetch()).getState().timestamp).isEqualTo(resourceState.timestamp);
	}

	@Test
	@DisplayName("Ein veralteter Datenbankeintrag wird beim Lesen nicht gelöscht")
	void testObsoleteStateIsNotRemovedWhileReading() throws ApiOperationException {
		givenDb(dbState(resourceTime().minus(Duration.ofDays(10))));
		final SchuldateiService service = service(resourceTime(), noFetch());
		service.getState();
		service.getJsonKatalog();
		verify(repository, never()).delete(ArgumentMatchers.<DTOSchuldateiState>any());
		verify(oeRepository, never()).deleteAll();
	}

	@Test
	@DisplayName("Ein veralteter Datenbankeintrag wird beim Abruf der Info mit seinen Organisationseinheiten in derselben Transaktion gelöscht")
	void testObsoleteStateIsRemoved() throws ApiOperationException {
		final DTOSchuldateiState obsolete = dbState(resourceTime().minus(Duration.ofDays(10)));
		givenDb(obsolete);
		final SchuldateiInfo info = service(resourceTime(), noFetch()).getInfo();
		final InOrder order = inOrder(oeRepository, artRepository, repository);
		order.verify(oeRepository).deleteAll();
		order.verify(artRepository).deleteAll();
		order.verify(repository).delete(obsolete);
		assertThat(info.istSchulspezifisch).isFalse();
		assertThat(info.timestamp).isEqualTo(resourceState.timestamp);
	}

	@Test
	@DisplayName("Ein gültiger Datenbankeintrag wird beim Abruf der Info nicht gelöscht")
	void testValidStateIsNotRemoved() throws ApiOperationException {
		givenDb(dbState(resourceTime().plus(Duration.ofDays(1))));
		service(resourceTime(), noFetch()).getInfo();
		verify(repository, never()).delete(ArgumentMatchers.<DTOSchuldateiState>any());
		verify(oeRepository, never()).deleteAll();
		verify(artRepository, never()).deleteAll();
	}

	@Test
	@DisplayName("Ohne Datenbankeintrag werden die JSON-Texte der mitgelieferten Ressourcen geliefert, ihr Hashwert passt zum Datenstand")
	void testJsonFromResources() {
		givenDb(null);
		final SchuldateiService service = service(resourceTime(), noFetch());
		assertThat(SchuldateiHash.sha256(service.getJsonKonten())).isEqualTo(resourceState.hashSchuldatei);
		assertThat(SchuldateiHash.sha256(service.getJsonKatalog())).isEqualTo(resourceState.hashSchuldateiKataloge);
	}

	@Test
	@DisplayName("Mit jüngerem Datenbankeintrag werden die Kataloge der Schule und die aus den Organisationseinheiten zusammengesetzten Konten geliefert")
	void testJsonFromDatabase() throws IOException {
		final Instant newer = givenDbWithRows(rows(jsonKonten));
		final SchuldateiService service = service(newer, noFetch());
		assertThat(MAPPER.readTree(service.getJsonKonten())).isEqualTo(MAPPER.readTree(jsonKonten));
		assertThat(service.getJsonKatalog()).isEqualTo(jsonKatalog);
	}

	@Test
	@DisplayName("Die zusammengesetzten Konten sind nach Schulnummer sortiert, unabhängig von der Reihenfolge der Datenbank")
	void testJsonFromDatabaseIsSorted() throws IOException {
		final List<DTOSchuldateiOrganisationseinheit> reversed = rows(jsonKonten).reversed();
		final Instant newer = givenDbWithRows(reversed);
		final JsonNode konten = MAPPER.readTree(service(newer, noFetch()).getJsonKonten()).get("organisationseinheit");
		String last = "";
		for (final JsonNode oe : konten) {
			assertThat(oe.get("schulnummer").asText()).isGreaterThan(last);
			last = oe.get("schulnummer").asText();
		}
		assertThat(konten).hasSize(ANZAHL_OE);
	}

	@Test
	@DisplayName("Ein veralteter Datenbankeintrag wird beim Lesen der JSON-Texte ignoriert")
	void testJsonIgnoresObsoleteEntry() {
		givenDb(dbState(resourceTime().minus(Duration.ofDays(1))));
		assertThat(SchuldateiHash.sha256(service(resourceTime(), noFetch()).getJsonKatalog())).isEqualTo(resourceState.hashSchuldateiKataloge);
	}

	@Test
	@DisplayName("Ein Abruf innerhalb der Mindestwartezeit seit dem aktuellen Stand wird abgelehnt, ohne den Webservice zu fragen")
	void testFetchWithinWaitingTimeIsRejected() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofHours(23));
		assertThatThrownBy(() -> service(now, noFetch()).fetch(false))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.TOO_MANY_REQUESTS);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Abruf nach der Mindestwartezeit speichert den Stand und jede Organisationseinheit einzeln in der Datenbank")
	void testFetchAfterWaitingTime() throws Exception {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofHours(24));
		final SchuldateiInfo info = service(now, () -> fetchResult(now)).fetch(false);
		assertThat(info.timestamp).isEqualTo(SchuldateiTimestamp.format(now));
		assertThat(info.istSchulspezifisch).isTrue();
		final ArgumentCaptor<DTOSchuldateiState> captor = ArgumentCaptor.forClass(DTOSchuldateiState.class);
		verify(repository).create(captor.capture());
		final DTOSchuldateiState dto = captor.getValue();
		assertThat(dto.ID).isEqualTo(1L);
		assertThat(dto.timestamp).isEqualTo(SchuldateiTimestamp.format(now));
		assertThat(dto.hashSchuldatei).isEqualTo(SchuldateiHash.sha256(jsonKonten));
		assertThat(dto.schuldateiKataloge).isEqualTo(jsonKatalog);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<DTOSchuldateiOrganisationseinheit>> rowsCaptor = ArgumentCaptor.forClass(List.class);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<DTOSchuldateiOrganisationseinheitArt>> artenCaptor = ArgumentCaptor.forClass(List.class);
		// Beim Leeren zuerst die Organisationseinheiten, beim Befüllen zuerst die Arten, auf die sie verweisen
		final InOrder order = inOrder(oeRepository, artRepository);
		order.verify(oeRepository).deleteAll();
		order.verify(artRepository).deleteAll();
		order.verify(artRepository).create(artenCaptor.capture());
		order.verify(artRepository).flush();
		order.verify(oeRepository).insertAll(rowsCaptor.capture());
		assertThat(rowsCaptor.getValue()).hasSize(ANZAHL_OE);
		assertThat(rowsCaptor.getValue()).allSatisfy(row -> {
			assertThat(row.json).contains("\"schulnummer\":\"" + row.schulnummer + "\"");
			assertThat(artenCaptor.getValue()).extracting(a -> a.art).contains(row.art);
		});
		// Die Arten stammen aus dem Katalog der Schuldatei
		assertThat(artenCaptor.getValue()).hasSize(15);
		assertThat(artenCaptor.getValue()).filteredOn(a -> a.art == 1L).extracting(a -> a.bezeichnung).containsExactly("Schule");
	}

	@Test
	@DisplayName("Verweist eine Organisationseinheit auf eine Art, die der Katalog nicht enthält, wird die Art ergänzt, damit der Abruf nicht scheitert")
	void testFetchUnknownArt() throws Exception {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(5));
		final String konten = "{\"organisationseinheit\":[{\"schulnummer\":\"100001\",\"oeart\":\"99\",\"grunddaten\":{\"schultraegernummer\":\"10100\"}}]}";
		final SchuldateiFetchResult result = new SchuldateiFetchResult(konten, jsonKatalog, null, null,
				new SchuldateiState(SchuldateiTimestamp.format(now), SchuldateiHash.sha256(konten), SchuldateiHash.sha256(jsonKatalog)));

		service(now, () -> result).fetch(false);

		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<DTOSchuldateiOrganisationseinheitArt>> artenCaptor = ArgumentCaptor.forClass(List.class);
		verify(artRepository).create(artenCaptor.capture());
		assertThat(artenCaptor.getValue()).filteredOn(a -> a.art == 99L).extracting(a -> a.bezeichnung).containsExactly("Unbekannte Art 99");
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<DTOSchuldateiOrganisationseinheit>> rowsCaptor = ArgumentCaptor.forClass(List.class);
		verify(oeRepository).insertAll(rowsCaptor.capture());
		assertThat(rowsCaptor.getValue()).hasSize(1);
		assertThat(rowsCaptor.getValue().get(0).art).isEqualTo(99L);
		assertThat(rowsCaptor.getValue().get(0).schulnummerTraeger).isEqualTo("10100");
		assertThat(rowsCaptor.getValue().get(0).schulnummerSchulaufsicht).isNull();
	}

	@Test
	@DisplayName("Ein Upload, der nicht jünger ist als der Stand der Schule in der Datenbank, wird mit 409 abgelehnt, auch bei gleichem Zeitpunkt, und ersetzt nichts")
	void testUploadNotNewerThanDatabase() {
		final Instant stand = resourceTime().plus(Duration.ofDays(10));
		givenDb(dbState(stand));

		for (final Instant zeitpunkt : List.of(stand, stand.minusSeconds(1), resourceTime().plus(Duration.ofDays(5)))) {
			assertThatThrownBy(() -> service(stand.plus(Duration.ofDays(1)), noFetch()).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(zeitpunkt)))
					.as("Abrufzeitpunkt %s", zeitpunkt)
					.isInstanceOf(ApiOperationException.class)
					.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.CONFLICT);
		}
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Upload, der jünger ist als der Stand der Schule in der Datenbank, ersetzt diesen")
	void testUploadNewerThanDatabase() {
		final Instant stand = resourceTime().plus(Duration.ofDays(10));
		givenDb(dbState(stand));
		final Instant neuer = stand.plusSeconds(1);

		final SchuldateiInfo info = service(neuer.plusSeconds(5), noFetch()).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(neuer));

		assertThat(info.timestamp).isEqualTo(SchuldateiTimestamp.format(neuer));
		assertThat(info.istSchulspezifisch).isTrue();
	}

	@Test
	@DisplayName("Ein Upload mit gleichem Abrufzeitpunkt wie die mitgelieferte Schuldatei wird mit 409 abgelehnt")
	void testUploadSameAsResources() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(3));
		assertThatThrownBy(() -> service(now, noFetch()).upload(jsonKonten, jsonKatalog, resourceState.timestamp))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.CONFLICT);
	}

	@Test
	@DisplayName("Ein Upload mit einer ungültigen Schulnummer (mehr als sechs Ziffern) wird mit 400 abgelehnt und nichts gespeichert")
	void testUploadInvalidSchulnummer() {
		givenDb(null);
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		final String konten = jsonKonten.replaceFirst("\"schulnummer\":\"[0-9]+\"", "\"schulnummer\":\"12345678\"");
		assertThat(konten).isNotEqualTo(jsonKonten);
		assertThatThrownBy(() -> service(timestamp.plusSeconds(5), noFetch()).upload(konten, jsonKatalog, SchuldateiTimestamp.format(timestamp)))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("Schulnummer")
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Upload mit doppelter Schulnummer wird mit 400 abgelehnt, ein Abruf mit 502, und nichts wird gespeichert")
	void testDuplicateSchulnummer() {
		givenDb(null);
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		final String konten = withDuplicate();
		assertThat(konten).isNotEqualTo(jsonKonten);
		assertThatThrownBy(() -> service(timestamp.plusSeconds(5), noFetch()).upload(konten, jsonKatalog, SchuldateiTimestamp.format(timestamp)))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("Schulnummer")
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		assertThatThrownBy(() -> service(timestamp.plusSeconds(5), () -> new SchuldateiFetchResult(konten, jsonKatalog, null, null,
				new SchuldateiState(SchuldateiTimestamp.format(timestamp), SchuldateiHash.sha256(konten), SchuldateiHash.sha256(jsonKatalog)))).fetch(true))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_GATEWAY);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Wird zwischen der ersten Prüfung und dem Speichern ein jüngerer Stand gespeichert, lehnt der Upload in der Transaktion mit 409 ab und ersetzt ihn nicht")
	void testUploadRacesWithNewerState() {
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		// Beim ersten Lesen gilt noch der Stand der Ressourcen, beim zweiten (in der Transaktion) ist ein jüngerer Stand gespeichert
		when(repository.findById(1L)).thenReturn(Optional.empty(), Optional.of(dbState(timestamp.plusSeconds(10))));

		assertThatThrownBy(() -> service(timestamp.plusSeconds(60), noFetch()).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(timestamp)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.CONFLICT);
		verifyNothingStored();
		verify(oeRepository, never()).deleteAll();
	}

	private SchuldateiInfo uploadInOwnThread(final Instant now, final Instant timestamp) {
		return uploadInOwnThread(now, timestamp, "test");
	}

	private SchuldateiInfo uploadInOwnThread(final Instant now, final Instant timestamp, final String schema) {
		try (MockedStatic<TransactionSupport> mock = mockStatic(TransactionSupport.class)) {
			passThroughTransactions(mock);
			return service(now, noFetch(), schema).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(timestamp));
		}
	}

	@Test
	@DisplayName("Der Schulen-Katalog aus den Ressourcen enthält genau die Schulen, die findSchulenKatalogEintrag für das aktuelle Schuljahr findet")
	void testSchulenKatalogAusRessourcen() {
		final int schuljahr = SchuldateiService.getCurrentSchuljahr(Clock.systemUTC());
		final List<SchulenKatalogEintrag> katalog = SchuldateiService.getSchulenKatalogAusRessourcen();

		assertThat(katalog).hasSizeGreaterThan(4000);
		assertThat(katalog).extracting(e -> e.SchulNr).isSorted().doesNotHaveDuplicates().contains("100000", "593001", "593018")
				.doesNotContain("143273", "590200", "593000");
		for (final SchulenKatalogEintrag eintrag : katalog) {
			final SchulenKatalogEintrag gefunden = SchuldateiService.findSchulenKatalogEintrag(eintrag.SchulNr, schuljahr);
			assertThat(gefunden).as("Schule %s", eintrag.SchulNr).isNotNull();
			assertThat(gefunden.SF).as("Schulform der Schule %s", eintrag.SchulNr).isEqualTo(eintrag.SF);
		}
	}

	@Test
	@DisplayName("Uploads in verschiedenen Schemata blockieren sich nicht gegenseitig")
	void testUploadsOfDifferentSchemasDoNotBlock() throws Exception {
		final Instant base = resourceTime();
		final Instant now = base.plus(Duration.ofDays(3));
		when(repository.findById(1L)).thenReturn(Optional.empty());
		final CountDownLatch ersterSpeichertNoch = new CountDownLatch(1);
		final CountDownLatch ersterIstImSpeichern = new CountDownLatch(1);
		final AtomicBoolean ersterAufruf = new AtomicBoolean(true);
		doAnswer(invocation -> {
			if (ersterAufruf.getAndSet(false)) {
				ersterIstImSpeichern.countDown();
				assertThat(ersterSpeichertNoch.await(10, TimeUnit.SECONDS)).isTrue();
			}
			return null;
		}).when(oeRepository).insertAll(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheit>>any());
		final ExecutorService executor = Executors.newFixedThreadPool(2);
		try {
			final Future<SchuldateiInfo> erster = executor.submit(() -> uploadInOwnThread(now, base.plus(Duration.ofDays(2)), "schema_a"));
			assertThat(ersterIstImSpeichern.await(10, TimeUnit.SECONDS)).isTrue();
			final Future<SchuldateiInfo> zweiter = executor.submit(() -> uploadInOwnThread(now, base.plus(Duration.ofDays(1)), "SCHEMA_B"));

			// Der Upload in einem anderen Schema wird fertig, obwohl der erste noch speichert
			assertThat(zweiter.get(10, TimeUnit.SECONDS).istSchulspezifisch).isTrue();
			assertThat(erster.isDone()).isFalse();
			ersterSpeichertNoch.countDown();
			assertThat(erster.get(10, TimeUnit.SECONDS).istSchulspezifisch).isTrue();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	@DisplayName("Zwei gleichzeitige Uploads werden nacheinander gespeichert: der ältere sieht den bereits gespeicherten jüngeren Stand und wird mit 409 abgelehnt")
	void testConcurrentUploadsAreSerialized() throws Exception {
		final Instant base = resourceTime();
		final Instant neuer = base.plus(Duration.ofDays(2));
		final Instant aelter = base.plus(Duration.ofDays(1));
		final Instant now = base.plus(Duration.ofDays(3));
		final AtomicReference<Optional<DTOSchuldateiState>> stand = new AtomicReference<>(Optional.empty());
		when(repository.findById(1L)).thenAnswer(invocation -> stand.get());
		final CountDownLatch ersterSpeichertNoch = new CountDownLatch(1);
		final CountDownLatch ersterIstImSpeichern = new CountDownLatch(1);
		doAnswer(invocation -> {
			ersterIstImSpeichern.countDown();
			assertThat(ersterSpeichertNoch.await(10, TimeUnit.SECONDS)).isTrue();
			stand.set(Optional.of(dbState(neuer)));
			return null;
		}).when(oeRepository).insertAll(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheit>>any());
		final ExecutorService executor = Executors.newFixedThreadPool(2);
		try {
			final Future<SchuldateiInfo> erster = executor.submit(() -> uploadInOwnThread(now, neuer));
			assertThat(ersterIstImSpeichern.await(10, TimeUnit.SECONDS)).isTrue();
			final Future<SchuldateiInfo> zweiter = executor.submit(() -> uploadInOwnThread(now, aelter));
			// Der zweite Upload besteht die erste Prüfung (es gilt noch der Stand der Ressourcen) und muss dann auf die Sperre warten
			Thread.sleep(500);
			assertThat(zweiter.isDone()).isFalse();
			ersterSpeichertNoch.countDown();

			assertThat(erster.get(10, TimeUnit.SECONDS).timestamp).isEqualTo(SchuldateiTimestamp.format(neuer));
			assertThatThrownBy(() -> zweiter.get(10, TimeUnit.SECONDS)).hasCauseInstanceOf(ApiOperationException.class)
					.extracting(e -> ((ApiOperationException) e.getCause()).getStatus()).isEqualTo(Status.CONFLICT);
		} finally {
			executor.shutdownNow();
		}
		verify(oeRepository, times(1)).insertAll(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheit>>any());
	}

	@Test
	@DisplayName("Ein Upload mit Katalogen, die kein gültiges JSON sind, wird mit 400 abgelehnt und nichts gespeichert")
	void testUploadInvalidKatalog() {
		givenDb(null);
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		assertThatThrownBy(() -> service(timestamp.plusSeconds(5), noFetch()).upload(jsonKonten, "{ kein json", SchuldateiTimestamp.format(timestamp)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Mit dem force-Flag wird die Mindestwartezeit bewusst umgangen")
	void testFetchWithForce() throws Exception {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofMinutes(5));
		service(now, () -> fetchResult(now)).fetch(true);
		verify(repository).create(any(DTOSchuldateiState.class));
	}

	@Test
	@DisplayName("Ein vorhandener Datenbankeintrag wird beim Abruf aktualisiert und seine Organisationseinheiten ersetzt")
	void testFetchUpdatesExistingEntry() throws Exception {
		final DTOSchuldateiState existing = dbState(resourceTime().plus(Duration.ofDays(2)));
		givenDb(existing);
		final Instant now = resourceTime().plus(Duration.ofDays(5));
		service(now, () -> fetchResult(now)).fetch(false);
		verify(repository).update(existing);
		verify(oeRepository).deleteAll();
		verify(artRepository).deleteAll();
		assertThat(existing.timestamp).isEqualTo(SchuldateiTimestamp.format(now));
	}

	@Test
	@DisplayName("Ein nicht erreichbarer Webservice führt zu 502 und es wird nichts gespeichert")
	void testFetchConnectionError() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(5));
		assertThatThrownBy(() -> service(now, () -> {
			throw new SchuldateiConnectionException("https://example.org", 503);
		}).fetch(false)).isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_GATEWAY);
		verifyNothingStored();
		verify(oeRepository, never()).deleteAll();
	}

	@Test
	@DisplayName("Inkompatible Daten des Webservices führen zu 502 mit den gefundenen Problemen und es wird nichts gespeichert")
	void testFetchFormatError() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(5));
		assertThatThrownBy(() -> service(now, () -> {
			throw new SchuldateiFormatException("https://example.org", List.of("Feld x fehlt"));
		}).fetch(false)).isInstanceOf(ApiOperationException.class)
				.satisfies(e -> {
					assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_GATEWAY);
					assertThat(String.valueOf(((ApiOperationException) e).getBody())).contains("Feld x fehlt");
				});
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Upload speichert die Dateien mit dem angegebenen Abrufzeitpunkt")
	void testUpload() throws Exception {
		givenDb(null);
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		final SchuldateiInfo info = service(timestamp.plusSeconds(5), noFetch()).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(timestamp));
		assertThat(info.timestamp).isEqualTo(SchuldateiTimestamp.format(timestamp));
		assertThat(info.hashSchuldateiKataloge).isEqualTo(SchuldateiHash.sha256(jsonKatalog));
		assertThat(info.istSchulspezifisch).isTrue();
		verify(repository).create(any(DTOSchuldateiState.class));
		verify(oeRepository).insertAll(ArgumentMatchers.<Collection<DTOSchuldateiOrganisationseinheit>>any());
	}

	@Test
	@DisplayName("Ein Upload ohne oder mit ungültigem Abrufzeitpunkt wird mit 400 abgelehnt")
	void testUploadWithoutValidTimestamp() {
		givenDb(null);
		final SchuldateiService service = service(resourceTime().plus(Duration.ofDays(3)), noFetch());
		for (final String timestamp : new String[] { null, "", "gestern" }) {
			assertThatThrownBy(() -> service.upload(jsonKonten, jsonKatalog, timestamp))
					.isInstanceOf(ApiOperationException.class)
					.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		}
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Upload mit einem Abrufzeitpunkt in der Zukunft wird mit 400 abgelehnt")
	void testUploadFromTheFuture() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(3));
		assertThatThrownBy(() -> service(now, noFetch()).upload(jsonKonten, jsonKatalog, SchuldateiTimestamp.format(now.plus(Duration.ofDays(1)))))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Ein Upload, der nicht jünger als der mitgelieferte Stand ist, wird mit 409 abgelehnt, da er nie verwendet würde")
	void testUploadNotNewerThanResources() {
		givenDb(null);
		final Instant now = resourceTime().plus(Duration.ofDays(3));
		assertThatThrownBy(() -> service(now, noFetch()).upload(jsonKonten, jsonKatalog, resourceState.timestamp))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.CONFLICT);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Ein Upload mit inkompatiblen Daten wird mit 400 abgelehnt und nichts gespeichert")
	void testUploadIncompatible() {
		givenDb(null);
		final Instant timestamp = resourceTime().plus(Duration.ofDays(3));
		assertThatThrownBy(() -> service(timestamp.plusSeconds(5), noFetch()).upload("{\"organisationseinheit\": 5}", jsonKatalog, SchuldateiTimestamp.format(timestamp)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		verifyNothingStored();
	}

	@Test
	@DisplayName("Das Zurücksetzen entfernt den Datenbankeintrag und seine Organisationseinheiten, sodass wieder die Ressourcen gelten")
	void testReset() {
		final DTOSchuldateiState dto = dbState(resourceTime().plus(Duration.ofDays(3)));
		givenDb(dto);
		final SchuldateiInfo info = service(resourceTime(), noFetch()).reset();
		final InOrder order = inOrder(oeRepository, artRepository, repository);
		order.verify(oeRepository).deleteAll();
		order.verify(artRepository).deleteAll();
		order.verify(repository).delete(dto);
		assertThat(info.istSchulspezifisch).isFalse();
		assertThat(info.timestamp).isEqualTo(resourceState.timestamp);
	}

	@Test
	@DisplayName("Das Zurücksetzen ohne Datenbankeintrag ist wirkungslos")
	void testResetWithoutEntry() {
		givenDb(null);
		service(resourceTime(), noFetch()).reset();
		verify(repository, never()).delete(ArgumentMatchers.<DTOSchuldateiState>any());
	}

	/**
	 * Stellt den Schuljahresabschnitt 11 mit dem Schuljahr bereit.
	 *
	 * @param schuljahr   das Schuljahr des Schuljahresabschnitts mit der ID 11
	 */
	private void givenAbschnitt(final int schuljahr) {
		lenient().when(abschnittRepository.findById(11L)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(11L, schuljahr, 1)));
	}

	/**
	 * Liefert die Teilstandorte der Schule aus dem Stand der Schule in der Datenbank.
	 *
	 * @param json          der JSON-Text der Organisationseinheit
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 * @param schuljahr     das Schuljahr des Schuljahresabschnitts mit der ID 11
	 *
	 * @return die Teilstandorte
	 */
	private List<SchuldateiTeilstandort> teilstandorteFromDatabase(final String json, final String schulnummer, final int schuljahr) {
		final Instant newer = givenDbWithRows(List.of(new DTOSchuldateiOrganisationseinheit(schulnummer, 1L, json)));
		givenAbschnitt(schuljahr);
		return service(newer, noFetch()).getTeilstandorte(schulnummer, 11L);
	}

	private static String withHauptstandortFlags(final String json, final String... flags) throws IOException {
		final ObjectNode oe = (ObjectNode) MAPPER.readTree(json);
		for (int i = 0; i < flags.length; i++) {
			((ObjectNode) oe.get("adressen").get(i)).put("hauptstandortadresse", flags[i]);
		}
		return oe.toString();
	}

	@Test
	@DisplayName("Die Teilstandorte sind alle gültigen Adressen der Schule, der Hauptstandort ist gekennzeichnet")
	void testTeilstandorte() {
		final List<SchuldateiTeilstandort> teilstandorte = teilstandorteFromDatabase(json2501, "2501", 2025);

		assertThat(teilstandorte).hasSize(2);
		final SchuldateiTeilstandort haupt = teilstandorte.get(0);
		assertThat(haupt.id).isEqualTo(7);
		assertThat(haupt.liegenschaft).isEqualTo(1);
		assertThat(haupt.istHauptstandort).isTrue();
		assertThat(haupt.gueltigAb).isEqualTo("1973-08-01");
		final SchuldateiTeilstandort teil = teilstandorte.get(1);
		assertThat(teil.id).isEqualTo(8);
		assertThat(teil.schulnummer).isEqualTo("2501");
		assertThat(teil.liegenschaft).isEqualTo(2);
		assertThat(teil.strasse).isEqualTo("Goebenstr. 25");
		assertThat(teil.istHauptstandort).isFalse();
		assertThat(teil.gueltigAb).isEqualTo("2001-01-02");
		assertThat(teil.gueltigBis).isEqualTo("9999-12-31");
	}

	@Test
	@DisplayName("Vor dem Beginn der Gültigkeit eines Teilstandortes wird er nicht geliefert")
	void testTeilstandorteBeforeValidity() {
		final List<SchuldateiTeilstandort> teilstandorte = teilstandorteFromDatabase(json2501, "2501", 1999);

		assertThat(teilstandorte).extracting(t -> t.id).containsExactly(7);
		assertThat(teilstandorte.get(0).istHauptstandort).isTrue();
	}

	@Test
	@DisplayName("Wechselt der Hauptstandort im Schuljahr, ist die Adresse mit der längsten Gültigkeit der Hauptstandort")
	void testTeilstandorteHauptstandortChange() {
		final List<SchuldateiTeilstandort> teilstandorte = teilstandorteFromDatabase(json3001, "3001", 2025);

		assertThat(teilstandorte).hasSize(2);
		assertThat(teilstandorte).filteredOn(t -> t.istHauptstandort).extracting(t -> t.liegenschaft).containsExactly(2);
	}

	@Test
	@DisplayName("Ist kein Hauptstandort gekennzeichnet, ist auch kein Teilstandort als Hauptstandort markiert")
	void testTeilstandorteWithoutHauptstandort() throws IOException {
		final List<SchuldateiTeilstandort> teilstandorte = teilstandorteFromDatabase(withHauptstandortFlags(json2501, "0", "0"), "2501", 2025);

		assertThat(teilstandorte).hasSize(2);
		assertThat(teilstandorte).noneMatch(t -> t.istHauptstandort);
	}

	@Test
	@DisplayName("Sind mehrere Adressen mit gleichem Ende der Gültigkeit als Hauptstandort gekennzeichnet, ist keine als Hauptstandort markiert")
	void testTeilstandorteAmbiguousHauptstandort() throws IOException {
		final List<SchuldateiTeilstandort> teilstandorte = teilstandorteFromDatabase(withHauptstandortFlags(json2501, "1", "1"), "2501", 2025);

		assertThat(teilstandorte).hasSize(2);
		assertThat(teilstandorte).noneMatch(t -> t.istHauptstandort);
	}

	@Test
	@DisplayName("Ohne Stand der Schule werden die Teilstandorte aus den mitgelieferten Ressourcen geliefert")
	void testTeilstandorteFromResources() {
		givenDb(null);
		givenAbschnitt(2025);

		final List<SchuldateiTeilstandort> teilstandorte = service(resourceTime(), noFetch()).getTeilstandorte("2501", 11L);

		assertThat(teilstandorte).extracting(t -> t.id).containsExactly(7, 8);
		assertThat(teilstandorte.get(0).istHauptstandort).isTrue();
		verify(oeRepository, never()).findById(ArgumentMatchers.anyString());
	}

	/**
	 * Erzeugt einen Service mit einer festen Uhr an dem angegebenen Tag.
	 *
	 * @param date   der Tag im Format yyyy-MM-dd
	 *
	 * @return der Service
	 */
	private SchuldateiService serviceAt(final String date) {
		return service(java.time.LocalDate.parse(date).atTime(12, 0).toInstant(ZoneOffset.UTC), noFetch());
	}

	@Test
	@DisplayName("Ohne Stand der Schule wird der Schulen-Katalog aus den mitgelieferten Ressourcen erstellt: nur aktive Schulen, sortiert nach Schulnummer")
	void testSchulenKatalogFromResources() {
		givenDb(null);

		final List<SchulenKatalogEintrag> katalog = serviceAt("2025-11-27").getSchulenKatalog();

		assertThat(katalog.size()).isBetween(5400, 5500);
		assertThat(katalog).extracting(e -> e.SchulNr).isSorted().contains("100000", "593001").doesNotContain("100050", "100072", "2501", "590200");
		assertThat(katalog).filteredOn(e -> e.SchulNr.equals("100000")).singleElement().satisfies(e -> {
			assertThat(e.Ort).isEqualTo("Bochum");
			assertThat(e.SF).isEqualTo("25");
		});
		verify(oeRepository, never()).findByArt(ArgumentMatchers.anyLong());
	}

	@Test
	@DisplayName("Mit Stand der Schule wird der Schulen-Katalog aus den Schulen (Art 1) in der Datenbank erstellt")
	void testSchulenKatalogFromDatabase() {
		final Instant newer = resourceTime().plus(Duration.ofDays(1));
		givenDb(dbState(newer));
		final DTOSchuldateiOrganisationseinheit schule = new DTOSchuldateiOrganisationseinheit("100000", 1L, json100000);
		lenient().when(oeRepository.findByArt(1L)).thenReturn(List.of(schule));

		final List<SchulenKatalogEintrag> katalog = service(newer, noFetch()).getSchulenKatalog();

		assertThat(katalog).extracting(e -> e.SchulNr).containsExactly("100000");
	}

	@Test
	@DisplayName("Mit Stand der Schule enthält der Schulen-Katalog aus der Datenbank auch die SVWS-Testschulen, aber keine anderen Testschulen (Art 15)")
	void testSchulenKatalogFromDatabaseTestschulen() {
		final Instant newer = resourceTime().plus(Duration.ofDays(1));
		givenDb(dbState(newer));
		final DTOSchuldateiOrganisationseinheit schule = new DTOSchuldateiOrganisationseinheit("100000", 1L, json100000);
		final DTOSchuldateiOrganisationseinheit testschuleSVWS = new DTOSchuldateiOrganisationseinheit("593001", 15L,
				SchuldateiResources.readOrganisationseinheit("593001"));
		final DTOSchuldateiOrganisationseinheit testschuleDZP = new DTOSchuldateiOrganisationseinheit("590200", 15L,
				SchuldateiResources.readOrganisationseinheit("590200"));
		lenient().when(oeRepository.findByArt(1L)).thenReturn(List.of(schule));
		lenient().when(oeRepository.findByArt(15L)).thenReturn(List.of(testschuleSVWS, testschuleDZP));

		final List<SchulenKatalogEintrag> katalog = service(newer, noFetch()).getSchulenKatalog();

		assertThat(katalog).extracting(e -> e.SchulNr).containsExactly("100000", "593001");
	}

	@Test
	@DisplayName("Das Schuljahr ergibt sich aus dem Datum: Eine zum 31.07. aufgelöste Schule ist bis dahin im Katalog, danach nicht mehr")
	void testSchulenKatalogSchuljahr() throws IOException {
		final Instant newer = resourceTime().plus(Duration.ofDays(1));
		givenDb(dbState(newer));
		final ObjectNode oe = (ObjectNode) MAPPER.readTree(json100000);
		oe.put("aufloesung", "31.07.2026");
		lenient().when(oeRepository.findByArt(1L)).thenReturn(List.of(new DTOSchuldateiOrganisationseinheit("100000", 1L, oe.toString())));

		assertThat(serviceAt("2026-03-01").getSchulenKatalog()).hasSize(1);
		assertThat(serviceAt("2026-07-31").getSchulenKatalog()).hasSize(1);
		assertThat(serviceAt("2026-08-01").getSchulenKatalog()).isEmpty();
	}

	@Test
	@DisplayName("Ein Stand der Schule mit nicht lesbarer Organisationseinheit führt beim Erstellen des Schulen-Kataloges zu einem Serverfehler")
	void testSchulenKatalogCorrupt() {
		final Instant newer = resourceTime().plus(Duration.ofDays(1));
		givenDb(dbState(newer));
		lenient().when(oeRepository.findByArt(1L)).thenReturn(List.of(new DTOSchuldateiOrganisationseinheit("100000", 1L, "{ kein json")));

		assertThatThrownBy(() -> service(newer, noFetch()).getSchulenKatalog())
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR);
	}

	@Test
	@DisplayName("Die Organisationseinheit zu einer Schulnummer wird bei einem Stand der Schule aus der Datenbank geliefert, ohne die anderen zu lesen")
	void testOrganisationseinheitFromDatabase() {
		final Instant newer = givenDbWithRows(List.of(new DTOSchuldateiOrganisationseinheit("100000", 1L, json100000)));

		assertThat(service(newer, noFetch()).getJsonOrganisationseinheit("100000")).isEqualTo(json100000);
		verify(oeRepository, never()).getAll();
	}

	@Test
	@DisplayName("Ohne Stand der Schule wird die Organisationseinheit zu einer Schulnummer aus den mitgelieferten Ressourcen geliefert")
	void testOrganisationseinheitFromResources() {
		givenDb(null);

		assertThat(service(resourceTime(), noFetch()).getJsonOrganisationseinheit("100000")).isEqualTo(json100000);
		verify(oeRepository, never()).findById(ArgumentMatchers.anyString());
	}

	@Test
	@DisplayName("Für eine unbekannte Schulnummer wird beim Lesen der Organisationseinheit 404 geliefert")
	void testOrganisationseinheitUnknown() {
		givenDb(null);

		assertThatThrownBy(() -> service(resourceTime(), noFetch()).getJsonOrganisationseinheit("999999"))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
	}

	private static DTOSchuldateiOrganisationseinheit dto(final String schulnummer, final long art, final String json, final String untere, final String obere,
			final String traeger) {
		final DTOSchuldateiOrganisationseinheit dto = new DTOSchuldateiOrganisationseinheit(schulnummer, art, json);
		dto.schulnummerSchulaufsicht = untere;
		dto.schulnummerObereSchulaufsicht = obere;
		dto.schulnummerTraeger = traeger;
		return dto;
	}

	private static void assertStatus(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable, final Status status) {
		assertThatThrownBy(callable).isInstanceOf(ApiOperationException.class).extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(status);
	}

	@Test
	@DisplayName("Die Organisationseinheit einer Schule wird ohne Stand der Schule aus den Ressourcen geliefert")
	void testSchuleFromResources() {
		givenDb(null);

		assertThat(service(resourceTime(), noFetch()).getJsonSchule("100012")).isEqualTo(SchuldateiResources.readOrganisationseinheit("100012"));
	}

	@Test
	@DisplayName("Als Schule sind nur Schulnummern von 100000 bis 199999 und die der SVWS-Testschulen zulässig")
	void testSchuleOutOfRange() {
		givenDb(null);
		final SchuldateiService service = service(resourceTime(), noFetch());

		for (final String schulnummer : List.of("99999", "200000", "2501", "1000000", "abc", "", "10 000", "../1000", "593000", "593019", "590200")) {
			assertStatus(() -> service.getJsonSchule(schulnummer), Status.BAD_REQUEST);
			assertStatus(() -> service.getJsonSchultraeger(schulnummer), Status.BAD_REQUEST);
			assertStatus(() -> service.getJsonSchulaufsicht(schulnummer), Status.BAD_REQUEST);
			assertStatus(() -> service.getJsonBezirksregierung(schulnummer), Status.BAD_REQUEST);
		}
		// Die Grenzen des Bereichs sind zulässig: Die Schule 100000 gibt es, die Schule 199999 nicht (404 statt 400)
		assertThat(service.getJsonSchule("100000")).isNotNull();
		assertStatus(() -> service.getJsonSchule("199999"), Status.NOT_FOUND);
		// Die SVWS-Testschulen sind wie Schulen zulässig, einschließlich der Verweise auf Schulträger und Schulaufsicht
		assertThat(service.getJsonSchule("593001")).contains("\"schulnummer\":\"593001\"");
		assertThat(service.getJsonSchultraeger("593001")).isNotNull();
		assertThat(service.getJsonSchulaufsicht("593001")).isNotNull();
		assertThat(service.getJsonBezirksregierung("593001")).isNotNull();
	}

	@Test
	@DisplayName("Eine unbekannte Schule liefert 404")
	void testSchuleUnknown() {
		givenDb(null);
		final SchuldateiService service = service(resourceTime(), noFetch());

		assertStatus(() -> service.getJsonSchule("199999"), Status.NOT_FOUND);
		assertStatus(() -> service.getJsonSchultraeger("199999"), Status.NOT_FOUND);
		assertStatus(() -> service.getJsonSchulaufsicht("199999"), Status.NOT_FOUND);
		assertStatus(() -> service.getJsonBezirksregierung("199999"), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Aus den Ressourcen werden Schulträger, zuständige Schulaufsicht und Bezirksregierung der Schule geliefert")
	void testVerweiseFromResources() {
		givenDb(null);
		final SchuldateiService service = service(resourceTime(), noFetch());

		assertThat(service.getJsonSchultraeger("100012")).isEqualTo(SchuldateiResources.readOrganisationseinheit("10080"));
		assertThat(service.getJsonSchulaufsicht("100012")).isEqualTo(SchuldateiResources.readOrganisationseinheit("3049"));
		assertThat(service.getJsonBezirksregierung("100012")).isEqualTo(SchuldateiResources.readOrganisationseinheit("2203"));
		verify(oeRepository, never()).findById(ArgumentMatchers.anyString());
	}

	@Test
	@DisplayName("Aus dem Stand der Schule werden Schulträger, zuständige Schulaufsicht und Bezirksregierung über die Verweise geliefert")
	void testVerweiseFromDatabase() {
		final Instant newer = givenDbWithRows(List.of(
				dto("100012", 1L, json100000, "3001", "2501", "10080"),
				dto("3001", 3L, json3001, null, null, null),
				dto("2501", 3L, json2501, null, null, null),
				dto("10080", 2L, "{\"schulnummer\":\"10080\"}", null, null, null)));
		final SchuldateiService service = service(newer, noFetch());

		assertThat(service.getJsonSchule("100012")).isEqualTo(json100000);
		assertThat(service.getJsonSchultraeger("100012")).isEqualTo("{\"schulnummer\":\"10080\"}");
		assertThat(service.getJsonSchulaufsicht("100012")).isEqualTo(json3001);
		assertThat(service.getJsonBezirksregierung("100012")).isEqualTo(json2501);
		verify(oeRepository, never()).getAll();
	}

	@Test
	@DisplayName("Fehlt der Verweis der Schule, liefert die Abfrage 404 mit dem Hinweis, was fehlt")
	void testVerweisMissing() {
		final Instant newer = givenDbWithRows(List.of(dto("100012", 1L, json100000, null, null, null)));
		final SchuldateiService service = service(newer, noFetch());

		assertThat(service.getJsonSchule("100012")).isEqualTo(json100000);
		assertStatus(() -> service.getJsonSchultraeger("100012"), Status.NOT_FOUND);
		assertStatus(() -> service.getJsonSchulaufsicht("100012"), Status.NOT_FOUND);
		assertStatus(() -> service.getJsonBezirksregierung("100012"), Status.NOT_FOUND);
		// Die Artikel passen zum Geschlecht des Wortes: ein Schulträger, aber eine Schulaufsicht und eine Bezirksregierung
		assertThatThrownBy(() -> service.getJsonSchultraeger("100012")).hasMessageContaining("kein Schulträger angegeben");
		assertThatThrownBy(() -> service.getJsonSchulaufsicht("100012")).hasMessageContaining("keine Schulaufsicht angegeben");
		assertThatThrownBy(() -> service.getJsonBezirksregierung("100012")).hasMessageContaining("keine Bezirksregierung angegeben");
	}

	@Test
	@DisplayName("Zeigt der Verweis auf eine Organisationseinheit, die es nicht gibt, liefert die Abfrage 404")
	void testVerweisDangling() {
		final Instant newer = givenDbWithRows(List.of(dto("100012", 1L, json100000, "3001", "2501", "10080")));
		lenient().when(oeRepository.findById("10080")).thenReturn(Optional.empty());

		assertStatus(() -> service(newer, noFetch()).getJsonSchultraeger("100012"), Status.NOT_FOUND);
		assertThatThrownBy(() -> service(newer, noFetch()).getJsonSchultraeger("100012")).hasMessageContaining("Der Schulträger der Schule 100012 mit der Schulnummer 10080");
	}

	@Test
	@DisplayName("Die Organisationseinheit des Ministeriums kommt aus den Ressourcen bzw. aus dem Stand der Schule")
	void testMinisterium() {
		givenDb(null);
		assertThat(service(resourceTime(), noFetch()).getJsonMinisterium()).isEqualTo(SchuldateiResources.readOrganisationseinheit("1016"));

		final Instant newer = givenDbWithRows(List.of(dto("1016", 3L, "{\"schulnummer\":\"1016\"}", null, null, null)));
		assertThat(service(newer, noFetch()).getJsonMinisterium()).isEqualTo("{\"schulnummer\":\"1016\"}");
	}

	@Test
	@DisplayName("Der Eintrag einer Schule im Schulen-Katalog wird ohne Datenbankzugriff aus den mitgelieferten Ressourcen erstellt")
	void testFindSchulenKatalogEintrag() {
		final SchulenKatalogEintrag eintrag = SchuldateiService.findSchulenKatalogEintrag("100000", 2025);

		assertThat(eintrag).isNotNull();
		assertThat(eintrag.SchulNr).isEqualTo("100000");
		assertThat(eintrag.ABez1).isEqualTo("Studienkolleg des Ökumenischen");
		assertThat(eintrag.SF).isEqualTo("25");
	}

	@Test
	@DisplayName("Eine SVWS-Testschule hat wie eine Schule einen Eintrag, eine andere Testschule (Art 15) nicht")
	void testFindSchulenKatalogEintragTestschule() {
		final SchulenKatalogEintrag eintrag = SchuldateiService.findSchulenKatalogEintrag("593001", 2025);

		assertThat(eintrag).isNotNull();
		assertThat(eintrag.SchulNr).isEqualTo("593001");
		assertThat(eintrag.SF).isEqualTo("02");
		assertThat(SchuldateiService.findSchulenKatalogEintrag("590200", 2025)).isNull();
	}

	@Test
	@DisplayName("Auch eine neu errichtete Schule, die in der CSV-Datei noch fehlt, hat einen Eintrag")
	void testFindSchulenKatalogEintragNeueSchule() {
		final SchulenKatalogEintrag eintrag = SchuldateiService.findSchulenKatalogEintrag("100258", 2026);

		assertThat(eintrag).isNotNull();
		assertThat(eintrag.SchulNr).isEqualTo("100258");
		assertThat(eintrag.SF).isNotBlank();
		assertThat(eintrag.Ort).isNotBlank();
	}

	@Test
	@DisplayName("Für eine unbekannte Schulnummer, eine Organisationseinheit, die keine Schule ist, und eine ungültige Schulnummer gibt es keinen Eintrag")
	void testFindSchulenKatalogEintragKeineSchule() {
		assertThat(SchuldateiService.findSchulenKatalogEintrag("199999", 2025)).isNull();
		assertThat(SchuldateiService.findSchulenKatalogEintrag("2501", 2025)).isNull();
		assertThat(SchuldateiService.findSchulenKatalogEintrag("abc", 2025)).isNull();
		assertThat(SchuldateiService.findSchulenKatalogEintrag("", 2025)).isNull();
	}

	@Test
	@DisplayName("Eine im Schuljahr aufgelöste Schule hat keinen Eintrag, wie sie auch nicht im Schulen-Katalog steht")
	void testFindSchulenKatalogEintragAufgeloest() throws IOException {
		final String aufgeloest = SchuldateiResources.readOrganisationseinheiten(1L).stream()
				.map(json -> {
					try {
						return SchuldateiReader.createObjectMapper().readValue(json, SchuldateiOrganisationseinheit.class);
					} catch (final IOException e) {
						throw new UncheckedIOException(e);
					}
				}).filter(oe -> oe.aufloesung.endsWith("2019")).findFirst().orElseThrow().schulnummer;

		assertThat(SchuldateiService.findSchulenKatalogEintrag(aufgeloest, 2025)).isNull();
	}

	@Test
	@DisplayName("Für eine unbekannte Schulnummer wird 404 geliefert")
	void testTeilstandorteUnknownSchulnummer() {
		givenDbWithRows(rows(jsonKonten));
		givenAbschnitt(2025);
		lenient().when(oeRepository.findById("999999")).thenReturn(Optional.empty());
		final SchuldateiService service = service(resourceTime().plus(Duration.ofDays(1)), noFetch());
		assertThatThrownBy(() -> service.getTeilstandorte("999999", 11L))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Für einen unbekannten Schuljahresabschnitt wird 404 geliefert")
	void testTeilstandorteUnknownAbschnitt() {
		final Instant newer = givenDbWithRows(List.of(new DTOSchuldateiOrganisationseinheit("2501", 3L, json2501)));
		lenient().when(abschnittRepository.findById(12L)).thenReturn(Optional.empty());
		assertThatThrownBy(() -> service(newer, noFetch()).getTeilstandorte("2501", 12L))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Hat die Schule im Schuljahr keine Adressen, wird 404 geliefert")
	void testTeilstandorteNoAddresses() {
		assertThatThrownBy(() -> teilstandorteFromDatabase(json2501, "2501", 1950))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
	}

}
