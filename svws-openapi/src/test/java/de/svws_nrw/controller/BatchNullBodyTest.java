package de.svws_nrw.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.svws_nrw.controller.gost.GostLaufbahnplanungControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenKlausurdatenControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenKursklausurControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenKursklausurWorkflowControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenRaumzuweisungControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenSchuelerklausurWorkflowControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenSchuelerklausurterminWorkflowControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenTerminControllerImpl;
import de.svws_nrw.controller.gost.klausuren.GostKlausurenVorgabeControllerImpl;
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
import de.svws_nrw.controller.uv.faecher.UvFachControllerImpl;
import de.svws_nrw.controller.uv.klassen.UvKlasseControllerImpl;
import de.svws_nrw.controller.uv.kurse.UvKursControllerImpl;
import de.svws_nrw.controller.uv.lehrer.UvLehrerControllerImpl;
import de.svws_nrw.controller.uv.lehrer.UvPlanungsabschnittLehrerControllerImpl;
import de.svws_nrw.controller.uv.lerngruppen.UvLerngruppeControllerImpl;
import de.svws_nrw.controller.uv.lerngruppen.UvLerngruppenLehrerControllerImpl;
import de.svws_nrw.controller.uv.planungsabschnitte.UvPlanungsabschnittControllerImpl;
import de.svws_nrw.controller.uv.raeume.UvRaumControllerImpl;
import de.svws_nrw.controller.uv.raeume.UvRaumgruppeControllerImpl;
import de.svws_nrw.controller.uv.schienen.UvSchieneControllerImpl;
import de.svws_nrw.controller.uv.schueler.UvPlanungsabschnittSchuelerControllerImpl;
import de.svws_nrw.controller.uv.schueler.UvSchuelergruppeControllerImpl;
import de.svws_nrw.controller.uv.schueler.UvSchuelergruppeSchuelerControllerImpl;
import de.svws_nrw.controller.uv.stundentafeln.UvStundentafelControllerImpl;
import de.svws_nrw.controller.uv.stundentafeln.UvStundentafelFachControllerImpl;
import de.svws_nrw.controller.uv.unterrichte.UvUnterrichtControllerImpl;
import de.svws_nrw.controller.uv.zeitraster.UvPlanungsabschnittZeitrasterControllerImpl;
import de.svws_nrw.controller.uv.zeitraster.UvZeitrasterControllerImpl;
import de.svws_nrw.controller.uv.zeitraster.UvZeitrasterEintragControllerImpl;
import de.svws_nrw.controller.wiedervorlage.WiedervorlageController;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.gost.GostLaufbahnplanungExportV2Service;
import de.svws_nrw.service.gost.klausuren.GostKlausurenAllDataService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenKursklausurPatchService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenKursklausurService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenRaumzuweisungService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenSchuelerklausurCreationService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenSchuelerklausurterminWorkflowService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenTerminService;
import de.svws_nrw.service.gost.klausuren.GostKlausurenVorgabeService;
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
import de.svws_nrw.service.uv.UvPlanungsabschnittServiceFactory;
import de.svws_nrw.service.uv.faecher.UvFachService;
import de.svws_nrw.service.uv.klassen.UvKlasseService;
import de.svws_nrw.service.uv.kurse.UvKursService;
import de.svws_nrw.service.uv.lehrer.UvLehrerService;
import de.svws_nrw.service.uv.lehrer.UvPlanungsabschnittLehrerService;
import de.svws_nrw.service.uv.lerngruppen.UvLerngruppeService;
import de.svws_nrw.service.uv.lerngruppen.UvLerngruppenLehrerService;
import de.svws_nrw.service.uv.planungsabschnitte.UvPlanungsabschnittService;
import de.svws_nrw.service.uv.raeume.UvRaumService;
import de.svws_nrw.service.uv.raeume.UvRaumgruppeService;
import de.svws_nrw.service.uv.schienen.UvSchieneService;
import de.svws_nrw.service.uv.schueler.UvPlanungsabschnittSchuelerService;
import de.svws_nrw.service.uv.schueler.UvSchuelergruppeSchuelerService;
import de.svws_nrw.service.uv.schueler.UvSchuelergruppeService;
import de.svws_nrw.service.uv.stundentafeln.UvStundentafelFachService;
import de.svws_nrw.service.uv.stundentafeln.UvStundentafelService;
import de.svws_nrw.service.uv.unterrichte.UvUnterrichtService;
import de.svws_nrw.service.uv.zeitraster.UvPlanungsabschnittZeitrasterService;
import de.svws_nrw.service.uv.zeitraster.UvZeitrasterEintragService;
import de.svws_nrw.service.uv.zeitraster.UvZeitrasterService;
import de.svws_nrw.service.wiedervorlage.WiedervorlageService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft für die Controller-Methoden, die eine Liste benötigen, dass ein Request-Body mit dem Inhalt null zu dem Status 400 führt. Der {@link de.svws_nrw.validation.BeanValidator} wird hier bewusst nicht gemockt.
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
				batch(AnkreuzkompetenzJahrgangService.class, AnkreuzkompetenzJahrgangControllerImpl::new, AnkreuzkompetenzJahrgangControllerImpl::createMultiple, "AnkreuzkompetenzJahrgangControllerImpl.createMultiple"),
				batch(KursService.class, KursControllerImpl::new, (c, ids) -> c.getSchuelerMitDoppeltemFach(1L, null), "KursControllerImpl.getSchuelerMitDoppeltemFach"),
				batch(LehrerAnrechnungsstundeService.class, LehrerAnrechnungsstundenControllerImpl::new, LehrerAnrechnungsstundenControllerImpl::patchMultiple, "LehrerAnrechnungsstundenControllerImpl.patchMultiple"),
				batch(LehrerMehrleistungService.class, LehrerMehrleistungControllerImpl::new, LehrerMehrleistungControllerImpl::patchMultiple, "LehrerMehrleistungControllerImpl.patchMultiple"),
				batch(SchuelerStammdatenService.class, SchuelerStammdatenControllerImpl::new, SchuelerStammdatenControllerImpl::softDelete, "SchuelerStammdatenControllerImpl.softDelete"),
				batch(GostLaufbahnplanungExportV2Service.class, service -> new GostLaufbahnplanungControllerImpl(null, null, null, null, null, null, null, null, service, null, null), (c, ids) -> c.exportGZip(null), "GostLaufbahnplanungControllerImpl.exportGZip"),
				batch(WiedervorlageService.class, WiedervorlageController::new, (c, ids) -> c.delete(null), "WiedervorlageController.delete"));
	}

	private static Stream<Arguments> gostKlausurenMethods() {
		return Stream.of(
				batch(GostKlausurenAllDataService.class, service -> new GostKlausurenKlausurdatenControllerImpl(service, null, null), GostKlausurenKlausurdatenControllerImpl::getAllData, "GostKlausurenKlausurdatenControllerImpl.getAllData"),
				batch(GostKlausurenAllDataService.class, service -> new GostKlausurenKlausurdatenControllerImpl(service, null, null), GostKlausurenKlausurdatenControllerImpl::getAllDataGZip, "GostKlausurenKlausurdatenControllerImpl.getAllDataGZip"),
				batch(GostKlausurenKursklausurService.class, GostKlausurenKursklausurControllerImpl::new, GostKlausurenKursklausurControllerImpl::deleteMultiple, "GostKlausurenKursklausurControllerImpl.deleteMultiple"),
				batch(GostKlausurenKursklausurPatchService.class, service -> new GostKlausurenKursklausurWorkflowControllerImpl(service, null, null), GostKlausurenKursklausurWorkflowControllerImpl::patchMultiple, "GostKlausurenKursklausurWorkflowControllerImpl.patchMultiple"),
				batch(GostKlausurenRaumzuweisungService.class, GostKlausurenRaumzuweisungControllerImpl::new, GostKlausurenRaumzuweisungControllerImpl::setzeRaumzuweisungenFuerSchuelerklausurtermine, "GostKlausurenRaumzuweisungControllerImpl.setzeRaumzuweisungenFuerSchuelerklausurtermine"),
				batch(GostKlausurenRaumzuweisungService.class, GostKlausurenRaumzuweisungControllerImpl::new, GostKlausurenRaumzuweisungControllerImpl::ersetzeRaumzuweisungenFuerSchuelerklausurtermine, "GostKlausurenRaumzuweisungControllerImpl.ersetzeRaumzuweisungenFuerSchuelerklausurtermine"),
				batch(GostKlausurenRaumzuweisungService.class, GostKlausurenRaumzuweisungControllerImpl::new, GostKlausurenRaumzuweisungControllerImpl::loescheRaumzuweisungenFuerSchuelerklausurtermine, "GostKlausurenRaumzuweisungControllerImpl.loescheRaumzuweisungenFuerSchuelerklausurtermine"),
				batch(GostKlausurenSchuelerklausurterminWorkflowService.class, service -> new GostKlausurenSchuelerklausurterminWorkflowControllerImpl(service, null), GostKlausurenSchuelerklausurterminWorkflowControllerImpl::patchMultiple, "GostKlausurenSchuelerklausurterminWorkflowControllerImpl.patchMultiple"),
				batch(GostKlausurenSchuelerklausurCreationService.class, GostKlausurenSchuelerklausurWorkflowControllerImpl::new, GostKlausurenSchuelerklausurWorkflowControllerImpl::createMultiple, "GostKlausurenSchuelerklausurWorkflowControllerImpl.createMultiple"),
				batch(GostKlausurenTerminService.class, GostKlausurenTerminControllerImpl::new, GostKlausurenTerminControllerImpl::deleteMultiple, "GostKlausurenTerminControllerImpl.deleteMultiple"),
				batch(GostKlausurenVorgabeService.class, service -> new GostKlausurenVorgabeControllerImpl(service, null), GostKlausurenVorgabeControllerImpl::createMultiple, "GostKlausurenVorgabeControllerImpl.createMultiple"));
	}

	private static Stream<Arguments> uvMethods() {
		return Stream.of(
				batch(UvFachService.class, UvFachControllerImpl::new, UvFachControllerImpl::createMultiple, "UvFachControllerImpl.createMultiple"),
				batch(UvFachService.class, UvFachControllerImpl::new, UvFachControllerImpl::patchMultiple, "UvFachControllerImpl.patchMultiple"),
				batch(UvKlasseService.class, UvKlasseControllerImpl::new, UvKlasseControllerImpl::patchMultiple, "UvKlasseControllerImpl.patchMultiple"),
				batch(UvKursService.class, UvKursControllerImpl::new, UvKursControllerImpl::patchMultiple, "UvKursControllerImpl.patchMultiple"),
				batch(UvLehrerService.class, UvLehrerControllerImpl::new, UvLehrerControllerImpl::createMultiple, "UvLehrerControllerImpl.createMultiple"),
				batch(UvLerngruppeService.class, UvLerngruppeControllerImpl::new, UvLerngruppeControllerImpl::patchMultiple, "UvLerngruppeControllerImpl.patchMultiple"),
				batch(UvLerngruppenLehrerService.class, UvLerngruppenLehrerControllerImpl::new, UvLerngruppenLehrerControllerImpl::createMultiple, "UvLerngruppenLehrerControllerImpl.createMultiple"),
				batch(UvLerngruppenLehrerService.class, UvLerngruppenLehrerControllerImpl::new, UvLerngruppenLehrerControllerImpl::patchMultiple, "UvLerngruppenLehrerControllerImpl.patchMultiple"),
				batch(UvPlanungsabschnittLehrerService.class, UvPlanungsabschnittLehrerControllerImpl::new, UvPlanungsabschnittLehrerControllerImpl::createMultiple, "UvPlanungsabschnittLehrerControllerImpl.createMultiple"),
				batch(UvPlanungsabschnittSchuelerService.class, UvPlanungsabschnittSchuelerControllerImpl::new, UvPlanungsabschnittSchuelerControllerImpl::createMultiple, "UvPlanungsabschnittSchuelerControllerImpl.createMultiple"),
				batch(UvPlanungsabschnittZeitrasterService.class, UvPlanungsabschnittZeitrasterControllerImpl::new, UvPlanungsabschnittZeitrasterControllerImpl::createMultiple, "UvPlanungsabschnittZeitrasterControllerImpl.createMultiple"),
				batch(UvPlanungsabschnittService.class, BatchNullBodyTest::createUvPlanungsabschnittController, UvPlanungsabschnittControllerImpl::patchMultiple, "UvPlanungsabschnittControllerImpl.patchMultiple"),
				batch(UvRaumService.class, UvRaumControllerImpl::new, UvRaumControllerImpl::createMultiple, "UvRaumControllerImpl.createMultiple"),
				batch(UvRaumService.class, UvRaumControllerImpl::new, UvRaumControllerImpl::patchMultiple, "UvRaumControllerImpl.patchMultiple"),
				batch(UvRaumgruppeService.class, UvRaumgruppeControllerImpl::new, UvRaumgruppeControllerImpl::patchMultiple, "UvRaumgruppeControllerImpl.patchMultiple"),
				batch(UvSchieneService.class, UvSchieneControllerImpl::new, UvSchieneControllerImpl::patchMultiple, "UvSchieneControllerImpl.patchMultiple"),
				batch(UvSchuelergruppeService.class, UvSchuelergruppeControllerImpl::new, UvSchuelergruppeControllerImpl::patchMultiple, "UvSchuelergruppeControllerImpl.patchMultiple"),
				batch(UvSchuelergruppeSchuelerService.class, UvSchuelergruppeSchuelerControllerImpl::new, UvSchuelergruppeSchuelerControllerImpl::createMultiple, "UvSchuelergruppeSchuelerControllerImpl.createMultiple"),
				batch(UvStundentafelService.class, service -> new UvStundentafelControllerImpl(service, null), UvStundentafelControllerImpl::patchMultiple, "UvStundentafelControllerImpl.patchMultiple"),
				batch(UvStundentafelFachService.class, UvStundentafelFachControllerImpl::new, UvStundentafelFachControllerImpl::patchMultiple, "UvStundentafelFachControllerImpl.patchMultiple"),
				batch(UvUnterrichtService.class, UvUnterrichtControllerImpl::new, UvUnterrichtControllerImpl::patchMultiple, "UvUnterrichtControllerImpl.patchMultiple"),
				batch(UvZeitrasterService.class, UvZeitrasterControllerImpl::new, UvZeitrasterControllerImpl::patchMultiple, "UvZeitrasterControllerImpl.patchMultiple"),
				batch(UvZeitrasterEintragService.class, UvZeitrasterEintragControllerImpl::new, UvZeitrasterEintragControllerImpl::createMultiple, "UvZeitrasterEintragControllerImpl.createMultiple"),
				batch(UvZeitrasterEintragService.class, UvZeitrasterEintragControllerImpl::new, UvZeitrasterEintragControllerImpl::patchMultiple, "UvZeitrasterEintragControllerImpl.patchMultiple"));
	}

	/* Der Controller bezieht seine Services aus der Factory. */
	private static UvPlanungsabschnittControllerImpl createUvPlanungsabschnittController(final UvPlanungsabschnittService service) {
		final var serviceFactory = mock(UvPlanungsabschnittServiceFactory.class);
		when(serviceFactory.getUvPlanungsabschnittService()).thenReturn(service);
		return new UvPlanungsabschnittControllerImpl(serviceFactory);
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
	@MethodSource({ "batchMethods", "gostKlausurenMethods", "uvMethods" })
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
