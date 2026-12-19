package de.svws_nrw.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.svws_nrw.controller.klassen.KlassenControllerImpl;
import de.svws_nrw.controller.kurse.KursControllerImpl;
import de.svws_nrw.controller.kurse.KurslehrerControllerImpl;
import de.svws_nrw.controller.lehrer.anrechnung.LehrerAnrechnungsstundenControllerImpl;
import de.svws_nrw.controller.lehrer.funktion.LehrerFunktionControllerImpl;
import de.svws_nrw.controller.lehrer.mehrleistung.LehrerMehrleistungControllerImpl;
import de.svws_nrw.controller.lehrer.minderleistung.LehrerMinderleistungControllerImpl;
import de.svws_nrw.controller.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenControllerImpl;
import de.svws_nrw.controller.lehrer.personaldaten.LehrerPersonaldatenControllerImpl;
import de.svws_nrw.controller.lehrer.stammdaten.LehrerStammdatenControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsfach.LehrerUnterrichtsfachControllerImpl;
import de.svws_nrw.controller.schueler.leistungsdaten.SchuelerLeistungsdatenControllerImpl;
import de.svws_nrw.controller.schueler.lernabschnitt.SchuelerLernabschnittControllerImpl;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerBisherigeSchuleControllerImpl;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerSchulbesuchControllerImpl;
import de.svws_nrw.controller.schueler.stammdaten.SchuelerStammdatenControllerImpl;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangControllerImpl;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.klassen.KlassenService;
import de.svws_nrw.service.kurse.KursService;
import de.svws_nrw.service.kurse.KurslehrerService;
import de.svws_nrw.service.lehrer.anrechnung.LehrerAnrechnungsstundeService;
import de.svws_nrw.service.lehrer.funktion.LehrerFunktionService;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungService;
import de.svws_nrw.service.lehrer.minderleistung.LehrerMinderleistungService;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenService;
import de.svws_nrw.service.lehrer.personaldaten.LehrerPersonaldatenService;
import de.svws_nrw.service.lehrer.stammdaten.LehrerStammdatenService;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachService;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittService;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerBisherigeSchuleService;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerSchulbesuchService;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenService;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft für alle Controller-Methoden, die eine Liste von Requests validieren, dass ein Request-Body mit dem Inhalt null zu dem
 * Status 400 führt. Der {@link de.svws_nrw.validation.BeanValidator} wird hier bewusst nicht gemockt.
 */
@DisplayName("Batch-Methoden der Controller mit fehlender Liste")
class BatchNullBodyTest {

	private static Stream<Arguments> batchMethods() {
		return Stream.of(
				batch(KlassenService.class, KlassenControllerImpl::new, KlassenControllerImpl::patchMultiple, "KlassenControllerImpl.patchMultiple"),
				batch(KursService.class, KursControllerImpl::new, KursControllerImpl::patchMultiple, "KursControllerImpl.patchMultiple"),
				batch(KurslehrerService.class, KurslehrerControllerImpl::new, KurslehrerControllerImpl::createMultiple, "KurslehrerControllerImpl.createMultiple"),
				batch(KurslehrerService.class, KurslehrerControllerImpl::new, KurslehrerControllerImpl::patchMultiple, "KurslehrerControllerImpl.patchMultiple"),
				batch(KurslehrerService.class, KurslehrerControllerImpl::new, KurslehrerControllerImpl::deleteMultiple, "KurslehrerControllerImpl.deleteMultiple"),
				batch(LehrerAnrechnungsstundeService.class, LehrerAnrechnungsstundenControllerImpl::new, LehrerAnrechnungsstundenControllerImpl::createMultiple, "LehrerAnrechnungsstundenControllerImpl.createMultiple"),
				batch(LehrerFunktionService.class, LehrerFunktionControllerImpl::new, LehrerFunktionControllerImpl::createMultiple, "LehrerFunktionControllerImpl.createMultiple"),
				batch(LehrerFunktionService.class, LehrerFunktionControllerImpl::new, LehrerFunktionControllerImpl::patchMultiple, "LehrerFunktionControllerImpl.patchMultiple"),
				batch(LehrerMehrleistungService.class, LehrerMehrleistungControllerImpl::new, LehrerMehrleistungControllerImpl::createMultiple, "LehrerMehrleistungControllerImpl.createMultiple"),
				batch(LehrerMinderleistungService.class, LehrerMinderleistungControllerImpl::new, LehrerMinderleistungControllerImpl::patchMultiple, "LehrerMinderleistungControllerImpl.patchMultiple"),
				batch(LehrerMinderleistungService.class, LehrerMinderleistungControllerImpl::new, LehrerMinderleistungControllerImpl::createMultiple, "LehrerMinderleistungControllerImpl.createMultiple"),
				batch(LehrerPersonalabschnittsdatenService.class, LehrerPersonalabschnittsdatenControllerImpl::new, LehrerPersonalabschnittsdatenControllerImpl::createMultiple, "LehrerPersonalabschnittsdatenControllerImpl.createMultiple"),
				batch(LehrerPersonalabschnittsdatenService.class, LehrerPersonalabschnittsdatenControllerImpl::new, LehrerPersonalabschnittsdatenControllerImpl::patchMultiple, "LehrerPersonalabschnittsdatenControllerImpl.patchMultiple"),
				batch(LehrerPersonaldatenService.class, LehrerPersonaldatenControllerImpl::new, LehrerPersonaldatenControllerImpl::patchMultiple, "LehrerPersonaldatenControllerImpl.patchMultiple"),
				batch(LehrerStammdatenService.class, LehrerStammdatenControllerImpl::new, LehrerStammdatenControllerImpl::patchMultiple, "LehrerStammdatenControllerImpl.patchMultiple"),
				batch(LehrerUnterrichtsfachService.class, LehrerUnterrichtsfachControllerImpl::new, LehrerUnterrichtsfachControllerImpl::createMultiple, "LehrerUnterrichtsfachControllerImpl.createMultiple"),
				batch(LehrerUnterrichtsfachService.class, LehrerUnterrichtsfachControllerImpl::new, LehrerUnterrichtsfachControllerImpl::patchMultiple, "LehrerUnterrichtsfachControllerImpl.patchMultiple"),
				batch(SchuelerLeistungsdatenService.class, SchuelerLeistungsdatenControllerImpl::new, SchuelerLeistungsdatenControllerImpl::createMultiple, "SchuelerLeistungsdatenControllerImpl.createMultiple"),
				batch(SchuelerLernabschnittService.class, SchuelerLernabschnittControllerImpl::new, SchuelerLernabschnittControllerImpl::patchMultiple, "SchuelerLernabschnittControllerImpl.patchMultiple"),
				batch(SchuelerBisherigeSchuleService.class, SchuelerBisherigeSchuleControllerImpl::new, SchuelerBisherigeSchuleControllerImpl::createMultiple, "SchuelerBisherigeSchuleControllerImpl.createMultiple"),
				batch(SchuelerSchulbesuchService.class, SchuelerSchulbesuchControllerImpl::new, SchuelerSchulbesuchControllerImpl::patchMultiple, "SchuelerSchulbesuchControllerImpl.patchMultiple"),
				batch(SchuelerStammdatenService.class, SchuelerStammdatenControllerImpl::new, SchuelerStammdatenControllerImpl::patchMultiple, "SchuelerStammdatenControllerImpl.patchMultiple"),
				batch(AnkreuzkompetenzJahrgangService.class, AnkreuzkompetenzJahrgangControllerImpl::new, AnkreuzkompetenzJahrgangControllerImpl::createMultiple, "AnkreuzkompetenzJahrgangControllerImpl.createMultiple"));
	}

	/**
	 * Erstellt die Argumente für eine Batch-Methode.
	 *
	 * @param <S>            der Typ des Service
	 * @param <C>            der Typ des Controllers
	 * @param <R>            der Typ der Requests
	 * @param serviceClass   die Klasse des Service, der gemockt wird
	 * @param factory        erstellt den Controller mit dem Service
	 * @param method         die Batch-Methode
	 * @param name           der Name der Batch-Methode für die Anzeige
	 *
	 * @return die Argumente
	 */
	private static <S, C, R> Arguments batch(final Class<S> serviceClass, final Function<S, C> factory, final BiConsumer<C, List<R>> method,
			final String name) {
		final S service = mock(serviceClass);
		final C controller = factory.apply(service);
		final Runnable call = () -> method.accept(controller, null);
		return Arguments.of(name, service, call);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("batchMethods")
	@DisplayName("Fehlt die Liste (null), so wird 400 geliefert und der Service nicht aufgerufen")
	void nullBody_badRequest(final String name, final Object service, final Runnable call) {
		assertThatThrownBy(call::run)
				.as(name)
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Der Request darf nicht null sein.")
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		verifyNoInteractions(service);
	}

}
