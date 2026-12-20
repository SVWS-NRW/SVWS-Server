package de.svws_nrw.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import de.svws_nrw.controller.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenControllerImpl;
import de.svws_nrw.controller.lehrer.personaldaten.LehrerPersonaldatenControllerImpl;
import de.svws_nrw.controller.lehrer.stammdaten.LehrerStammdatenControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsfach.LehrerUnterrichtsfachControllerImpl;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerBisherigeSchuleControllerImpl;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerMerkmalControllerImpl;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerSchulbesuchControllerImpl;
import de.svws_nrw.controller.schueler.stammdaten.SchuelerStammdatenControllerImpl;
import de.svws_nrw.controller.uv.lehrer.UvLehrerAnrechnungsstundenControllerImpl;
import de.svws_nrw.controller.uv.lehrer.UvLehrerPflichtstundensollControllerImpl;
import de.svws_nrw.controller.uv.lerngruppen.UvLerngruppeKlassenImportControllerImpl;
import de.svws_nrw.controller.uv.unterrichte.UvUnterrichtLerngruppenCreateControllerImpl;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenService;
import de.svws_nrw.service.lehrer.personaldaten.LehrerPersonaldatenService;
import de.svws_nrw.service.lehrer.stammdaten.LehrerStammdatenService;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenService;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachService;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerBisherigeSchuleService;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerMerkmalService;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerSchulbesuchService;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenService;
import de.svws_nrw.service.uv.lehrer.UvLehrerAnrechnungsstundenImportService;
import de.svws_nrw.service.uv.lehrer.UvLehrerPflichtstundensollImportService;
import de.svws_nrw.service.uv.lerngruppen.UvLerngruppeKlassenImportService;
import de.svws_nrw.service.uv.unterrichte.UvUnterrichtLerngruppenCreateService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Hält für die Controller-Methoden, die eine fehlende Liste wie eine leere Liste behandeln, dieses Verhalten fest. Andere Nutzer der
 * API, z. B. Schild 3, können sich darauf verlassen. Eine Prüfung auf eine fehlende Liste darf hier daher nicht ergänzt werden.
 */
@DisplayName("Controller-Methoden, die eine fehlende Liste tolerieren")
class TolerantNullBodyTest {

	private static Stream<Arguments> tolerantMethods() {
		return Stream.of(
				tolerant(LehrerPersonalabschnittsdatenService.class, LehrerPersonalabschnittsdatenControllerImpl::new, LehrerPersonalabschnittsdatenControllerImpl::getList, Status.OK, "LehrerPersonalabschnittsdatenControllerImpl.getList"),
				tolerant(LehrerPersonaldatenService.class, LehrerPersonaldatenControllerImpl::new, LehrerPersonaldatenControllerImpl::getList, Status.OK, "LehrerPersonaldatenControllerImpl.getList"),
				tolerant(LehrerStammdatenService.class, LehrerStammdatenControllerImpl::new, LehrerStammdatenControllerImpl::getList, Status.OK, "LehrerStammdatenControllerImpl.getList"),
				tolerant(LehrerUnterrichtsdatenService.class, LehrerUnterrichtsdatenControllerImpl::new, (c, ids) -> c.getList(ids, 1L), Status.OK, "LehrerUnterrichtsdatenControllerImpl.getList"),
				tolerant(LehrerUnterrichtsfachService.class, LehrerUnterrichtsfachControllerImpl::new, LehrerUnterrichtsfachControllerImpl::getListByLehrerIds, Status.OK, "LehrerUnterrichtsfachControllerImpl.getListByLehrerIds"),
				tolerant(SchuelerBisherigeSchuleService.class, SchuelerBisherigeSchuleControllerImpl::new, SchuelerBisherigeSchuleControllerImpl::delete, Status.OK, "SchuelerBisherigeSchuleControllerImpl.delete"),
				tolerant(SchuelerMerkmalService.class, SchuelerMerkmalControllerImpl::new, SchuelerMerkmalControllerImpl::delete, Status.OK, "SchuelerMerkmalControllerImpl.delete"),
				tolerant(SchuelerSchulbesuchService.class, SchuelerSchulbesuchControllerImpl::new, SchuelerSchulbesuchControllerImpl::getListByIdsSchueler, Status.OK, "SchuelerSchulbesuchControllerImpl.getListByIdsSchueler"),
				tolerant(SchuelerStammdatenService.class, SchuelerStammdatenControllerImpl::new, SchuelerStammdatenControllerImpl::getList, Status.OK, "SchuelerStammdatenControllerImpl.getList"),
				tolerant(SchuelerStammdatenService.class, SchuelerStammdatenControllerImpl::new, SchuelerStammdatenControllerImpl::getListOhneFotos, Status.OK, "SchuelerStammdatenControllerImpl.getListOhneFotos"),
				tolerant(UvLehrerAnrechnungsstundenImportService.class, service -> new UvLehrerAnrechnungsstundenControllerImpl(null, service), UvLehrerAnrechnungsstundenControllerImpl::importFromPersonalabschnittsdaten, Status.CREATED, "UvLehrerAnrechnungsstundenControllerImpl.importFromPersonalabschnittsdaten"),
				tolerant(UvLehrerPflichtstundensollImportService.class, service -> new UvLehrerPflichtstundensollControllerImpl(null, service), UvLehrerPflichtstundensollControllerImpl::importFromPersonalabschnittsdaten, Status.CREATED, "UvLehrerPflichtstundensollControllerImpl.importFromPersonalabschnittsdaten"),
				tolerant(UvLerngruppeKlassenImportService.class, UvLerngruppeKlassenImportControllerImpl::new, UvLerngruppeKlassenImportControllerImpl::createByKlassen, Status.CREATED, "UvLerngruppeKlassenImportControllerImpl.createByKlassen"),
				tolerant(UvUnterrichtLerngruppenCreateService.class, UvUnterrichtLerngruppenCreateControllerImpl::new, UvUnterrichtLerngruppenCreateControllerImpl::createByLerngruppen, Status.CREATED, "UvUnterrichtLerngruppenCreateControllerImpl.createByLerngruppen"));
	}

	/**
	 * Erstellt die Argumente für eine tolerante Methode.
	 *
	 * @param <S>            der Typ des Service
	 * @param <C>            der Typ des Controllers
	 * @param serviceClass   die Klasse des Service, der gemockt wird
	 * @param factory        erstellt den Controller mit dem Service
	 * @param method         die Methode, die mit der fehlenden Liste aufgerufen wird
	 * @param status         der erwartete Status
	 * @param name           der Name der Methode für die Anzeige
	 *
	 * @return die Argumente
	 */
	private static <S, C> Arguments tolerant(final Class<S> serviceClass, final Function<S, C> factory,
			final BiFunction<C, List<Long>, Response> method, final Status status, final String name) {
		final S service = mock(serviceClass);
		final C controller = factory.apply(service);
		return Arguments.of(name, service, (Function<List<Long>, Response>) ids -> method.apply(controller, ids), status);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("tolerantMethods")
	@DisplayName("Fehlt die Liste (null), so wird sie ohne Fehler an den Service weitergegeben")
	void nullBody_accepted(final String name, final Object service, final Function<List<Long>, Response> call, final Status status) {
		try (Response response = call.apply(null)) {
			assertThat(response.getStatus()).as(name).isEqualTo(status.getStatusCode());
		}
		assertThat(Mockito.mockingDetails(service).getInvocations()).as(name).hasSize(1)
				.allSatisfy(invocation -> assertThat(invocation.getArguments()[0]).isNull());
	}

}
