package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import java.util.Optional;

import de.svws_nrw.asd.data.schueler.SchuelerStammdaten;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schulwechsel.erfolgreiche_bewerbung.SchulwechselSchuelerRequestAssembler;
import de.svws_nrw.mapping.XSchuleSchuelerData;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.create.SchuelerCreateService;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Legt aus den Daten eines XSchule-Dokuments einen Schüler an. Verknüpft die Bewerbung nicht, das übernimmt
 * {@link SchulwechselErfolgreicheBewerbungService}.
 */
public final class SchulwechselNeuaufnahmeService {

	private static final String DUPLICATE_MESSAGE = "Es existiert bereits ein Schüler mit demselben Namen und Geburtsdatum (ID %d).";
	private static final String KOMPETENZ_OHNE_KLASSE_MESSAGE =
			"Schüler aus Bewerbungen werden ohne Klasse angelegt. Dafür ist die Kompetenz zum Ändern der Leistungsdaten aller Schüler nötig.";
	private static final String ORT_NOT_FOUND_LOG_MESSAGE = "Kein Ort für die Postleitzahl und den Ortsnamen im Ort-Katalog gefunden.";

	private final SchuelerRepository schuelerRepository;
	private final OrtRepository ortRepository;
	private final SchuelerCreateService schuelerCreateService;
	private final SchuelerStammdatenService schuelerStammdatenService;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen {@code SchulwechselNeuaufnahmeService}.
	 *
	 * @param schuelerRepository         das Repository für den Zugriff auf Schüler
	 * @param ortRepository              das Repository für den Zugriff auf den Ort-Katalog
	 * @param schuelerCreateService      der Service zum Anlegen eines Schülers
	 * @param schuelerStammdatenService  der Service für die Stammdaten eines Schülers
	 * @param benutzerKompetenzService   der Service zur Prüfung der Kompetenzen des aktuellen Benutzers
	 */
	public SchulwechselNeuaufnahmeService(
			final SchuelerRepository schuelerRepository,
			final OrtRepository ortRepository,
			final SchuelerCreateService schuelerCreateService,
			final SchuelerStammdatenService schuelerStammdatenService,
			final BenutzerKompetenzService benutzerKompetenzService
	) {
		this.schuelerRepository = schuelerRepository;
		this.ortRepository = ortRepository;
		this.schuelerCreateService = schuelerCreateService;
		this.schuelerStammdatenService = schuelerStammdatenService;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Legt aus den Daten eines XSchule-Dokuments einen Schüler mit dem Status Neuaufnahme an und ergänzt seine
	 * Stammdaten um Geburtsort und Anschrift. Zuerst wird geprüft, ob der Benutzer Schüler ohne Klasse anlegen darf, dann,
	 * ob bereits ein Schüler mit demselben Nachnamen, Geburtsdatum und denselben vollständigen Vornamen existiert.
	 * Beide Requests werden vor dem ersten Schreibzugriff validiert.
	 * <p>
	 * Eine {@link ApiOperationException} wird geworfen, wenn der Benutzer nur die funktionsbezogene Kompetenz zum Ändern von
	 * Leistungsdaten besitzt (FORBIDDEN), bereits ein Schüler mit denselben Daten existiert (CONFLICT), die Daten ungültig
	 * sind (BAD_REQUEST) oder das Anlegen fehlschlägt.
	 *
	 * @param data   die Schülerdaten aus dem XSchule-Dokument
	 * @param target das Ziel der Neuaufnahme mit Schuljahresabschnitt, Schuljahr und Jahrgang
	 *
	 * @return die ID des neu angelegten Schülers
	 */
	public long create(final XSchuleSchuelerData data, final NeuaufnahmeTarget target) {
		validateKompetenzOhneKlasse();
		final var status = getStatusNeuaufnahme(target.schuljahr());
		validateNoDuplicate(data);
		final Optional<Long> idWohnort = findWohnort(data);
		final var createRequest = SchulwechselSchuelerRequestAssembler.toCreateRequest(data, target, status);
		final var patchRequest = SchulwechselSchuelerRequestAssembler.toPatchRequest(data, idWohnort.orElse(null));
		BeanValidator.validate(createRequest);
		patchRequest.ifPresent(BeanValidator::validate);

		final SchuelerStammdaten created = schuelerCreateService.create(createRequest);
		patchRequest.ifPresent(schuelerStammdatenPatchRequest -> schuelerStammdatenService.patch(created.id, schuelerStammdatenPatchRequest));
		return created.id;
	}

	/**
	 * Prüft, ob der Benutzer Schüler ohne Klasse anlegen darf. Schüler aus Bewerbungen erhalten keine Klasse, dafür ist die
	 * Kompetenz zum Ändern der Leistungsdaten aller Schüler nötig. Hat der Benutzer nur die funktionsbezogene Kompetenz, wird
	 * eine {@link ApiOperationException} mit dem Status FORBIDDEN und einer Meldung im Kontext der Neuaufnahme geworfen. Die
	 * Prüfung steht vor dem Anlegen, weil sonst erst der Lernabschnitt eine allgemeine Meldung liefert.
	 */
	private void validateKompetenzOhneKlasse() {
		try {
			// Ohne Klasse (null) schlägt die Prüfung genau dann fehl, wenn der Benutzer nur die funktionsbezogene Kompetenz hat.
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
		} catch (final ApiOperationException e) {
			throw new ApiOperationException(Status.FORBIDDEN, e, KOMPETENZ_OHNE_KLASSE_MESSAGE);
		}
	}

	/**
	 * Prüft, ob bereits ein Schüler mit demselben Nachnamen, Geburtsdatum und denselben vollständigen Vornamen wie im
	 * Dokument existiert. Einzelne Namensteile und der Rufname werden nicht verglichen, damit z. B. Zwillinge mit gleichem
	 * ersten Vornamen nicht als Dublette gelten. Existiert ein solcher Schüler, wird eine {@link ApiOperationException}
	 * mit dem Status CONFLICT geworfen.
	 *
	 * @param data die Schülerdaten aus dem XSchule-Dokument
	 */
	private void validateNoDuplicate(final XSchuleSchuelerData data) {
		final var existing = schuelerRepository.findByNachnameAndVornamenAndGeburtsdatum(data.nachname(), data.alleVornamen(),
				data.geburtsdatum());
		if (!existing.isEmpty()) {
			final var existingSchueler = existing.getFirst();
			throw new ApiOperationException(Status.CONFLICT, DUPLICATE_MESSAGE.formatted(existingSchueler.ID));
		}
	}

	/**
	 * Sucht den Wohnort im Ort-Katalog, sofern Postleitzahl und Ortsname im Dokument angegeben sind.
	 *
	 * @param data die Schülerdaten aus dem XSchule-Dokument
	 *
	 * @return die ID des gefundenen Ortes oder ein leeres Optional
	 */
	private Optional<Long> findWohnort(final XSchuleSchuelerData data) {
		if (!hasPlzAndOrtsname(data)) {
			return Optional.empty();
		}
		final var idOrt = ortRepository.findFirstByPlzAndOrtsname(data.anschrift().postleitzahl(), data.anschrift().ortsname()).map(ort -> ort.id);
		if (idOrt.isEmpty()) {
			Logger.global().logLn(LogLevel.INFO, ORT_NOT_FOUND_LOG_MESSAGE);
		}
		return idOrt;
	}

	private static boolean hasPlzAndOrtsname(final XSchuleSchuelerData data) {
		return (data.anschrift() != null) && (data.anschrift().postleitzahl() != null) && (data.anschrift().ortsname() != null);
	}

	/**
	 * Bestimmt die ID des Schülerstatus Neuaufnahme für das angegebene Schuljahr. Der Katalog definiert den Status ohne
	 * Gültigkeitszeitraum, daher gibt es für jedes Schuljahr einen Eintrag.
	 *
	 * @param schuljahr das Schuljahr, für das der Status bestimmt wird
	 *
	 * @return die ID des Schülerstatus Neuaufnahme
	 */
	private static int getStatusNeuaufnahme(final int schuljahr) {
		return (int) SchuelerStatus.NEUAUFNAHME.daten(schuljahr).id;
	}

}
