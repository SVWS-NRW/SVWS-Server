package de.svws_nrw.controller.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussHA10;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussHA9;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussMSA;
import de.svws_nrw.core.abschluss.ge.ServiceGEBerechtigungMSAQ;
import de.svws_nrw.core.abschluss.ge.ServiceGEPrognose;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.types.ge.GELeistungsdifferenzierteKursart;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link GesamtschuleAbschlussberechnungControllerImpl} mit dem Service, da dieser nicht auf die Datenbank zugreift
 */
@DisplayName("Tests für den GesamtschuleAbschlussberechnungControllerImpl")
class GesamtschuleAbschlussberechnungControllerImplTest {

	private static final GesamtschuleAbschlussberechnungController CONTROLLER = AbschlussControllerFactory.getGesamtschuleAbschlussberechnungController();

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private static AbschlussFaecher createFaecher() {
		final var faecher = new AbschlussFaecher();
		faecher.schuljahr = 2025;
		faecher.abschnitt = 2;
		faecher.jahrgang = "09";
		faecher.faecher = List.of(
				AbschlussManager.erstelleAbschlussFach("D", "D", 3, GELeistungsdifferenzierteKursart.E, false),
				AbschlussManager.erstelleAbschlussFach("M", "M", 5, GELeistungsdifferenzierteKursart.G, false),
				AbschlussManager.erstelleAbschlussFach("E", "E", 3, GELeistungsdifferenzierteKursart.E, true),
				AbschlussManager.erstelleAbschlussFach("PH", "PH", 4, GELeistungsdifferenzierteKursart.G, false),
				AbschlussManager.erstelleAbschlussFach("WP", "FS", 2, GELeistungsdifferenzierteKursart.Sonstige, true),
				AbschlussManager.erstelleAbschlussFach("GE", "GE", 3, GELeistungsdifferenzierteKursart.Sonstige, false),
				AbschlussManager.erstelleAbschlussFach("SP", "SP", 2, GELeistungsdifferenzierteKursart.Sonstige, false));
		return faecher;
	}

	private static Arguments arguments(final String name, final BiFunction<GesamtschuleAbschlussberechnungController, AbschlussFaecher, Response> endpunkt,
			final Function<AbschlussFaecher, AbschlussErgebnis> erwartet) {
		return Arguments.of(name, endpunkt, erwartet);
	}

	private static Stream<Arguments> berechnungen() {
		return Stream.of(
				arguments("HA9", GesamtschuleAbschlussberechnungController::berechneHA9, f -> {
					final var service = new ServiceGEAbschlussHA9();
					final var ergebnis = service.berechne(f);
					ergebnis.log = service.getLog().getStrings();
					return ergebnis;
				}),
				arguments("HA10", GesamtschuleAbschlussberechnungController::berechneHA10, f -> {
					final var service = new ServiceGEAbschlussHA10();
					final var ergebnis = service.berechne(f);
					ergebnis.log = service.getLog().getStrings();
					return ergebnis;
				}),
				arguments("MSA", GesamtschuleAbschlussberechnungController::berechneMSA, f -> {
					final var service = new ServiceGEAbschlussMSA();
					final var ergebnis = service.berechne(f);
					ergebnis.log = service.getLog().getStrings();
					return ergebnis;
				}),
				arguments("MSAQ", GesamtschuleAbschlussberechnungController::berechneMSAQ, f -> {
					final var service = new ServiceGEBerechtigungMSAQ();
					final var ergebnis = service.berechne(f);
					ergebnis.log = service.getLog().getStrings();
					return ergebnis;
				}),
				arguments("Prognose", GesamtschuleAbschlussberechnungController::berechnePrognose, f -> {
					final var service = new ServiceGEPrognose();
					final var ergebnis = service.berechne(f);
					ergebnis.log = service.getLog().getStrings();
					return ergebnis;
				}));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("berechnungen")
	@DisplayName("Liefert das Ergebnis der Berechnung mit dem Log, ohne dass eine Datenbank-Verbindung besteht")
	void berechne(final String name, final BiFunction<GesamtschuleAbschlussberechnungController, AbschlussFaecher, Response> endpunkt,
			final Function<AbschlussFaecher, AbschlussErgebnis> erwartet) {
		try (var response = endpunkt.apply(CONTROLLER, createFaecher())) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).usingRecursiveComparison().isEqualTo(erwartet.apply(createFaecher()));
			assertThat(((AbschlussErgebnis) response.getEntity()).log).isNotEmpty();
		}
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("berechnungen")
	@DisplayName("Ohne Fächer - BAD_REQUEST")
	void berechneOhneFaecher(final String name, final BiFunction<GesamtschuleAbschlussberechnungController, AbschlussFaecher, Response> endpunkt,
			final Function<AbschlussFaecher, AbschlussErgebnis> erwartet) {
		assertThatThrownBy(() -> endpunkt.apply(CONTROLLER, null))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("berechnungen")
	@DisplayName("Ein Eintrag null in der Liste der Fächer - BAD_REQUEST, eine fehlende Kursart wird wie eine sonstige Kursart behandelt")
	void berechneUnvollstaendigeFaecher(final String name, final BiFunction<GesamtschuleAbschlussberechnungController, AbschlussFaecher, Response> endpunkt,
			final Function<AbschlussFaecher, AbschlussErgebnis> erwartet) {
		final var mitNull = createFaecher();
		mitNull.faecher = Arrays.asList(mitNull.faecher.getFirst(), null);
		assertThatThrownBy(() -> endpunkt.apply(CONTROLLER, mitNull))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));

		final var ohneKursart = createFaecher();
		ohneKursart.faecher.getLast().kursart = null;
		try (var response = endpunkt.apply(CONTROLLER, ohneKursart)) {
			assertThat(response.getEntity()).usingRecursiveComparison().isEqualTo(erwartet.apply(createFaecher()));
		}

		final var ohneListe = createFaecher();
		ohneListe.faecher = null;
		try (var response = endpunkt.apply(CONTROLLER, ohneListe)) {
			assertThat(((AbschlussErgebnis) response.getEntity()).erworben).isFalse();
		}
	}

}
