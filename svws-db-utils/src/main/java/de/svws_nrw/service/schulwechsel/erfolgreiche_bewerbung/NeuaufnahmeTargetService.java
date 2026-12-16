package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service, der das Ziel einer Neuaufnahme bestimmt: den Schuljahresabschnitt, in dem der Schüler angelegt wird,
 * und den Jahrgang, dem er zugeordnet wird.
 */
public final class NeuaufnahmeTargetService {

	/** Das Schuljahr der Neuaufnahme liegt ein Schuljahr nach dem aktuellen Schuljahr der Schule. */
	private static final int SCHULJAHR_OFFSET_NEUAUFNAHME = 1;

	/** Die Nummer des ersten Abschnitts eines Schuljahres (bei Halbjahresabschnitten das erste Halbjahr). */
	private static final int ERSTER_SCHULJAHRESABSCHNITT = 1;

	private static final String SCHULJAHRESABSCHNITT_MISSING_MESSAGE =
			"Der erste Schuljahresabschnitt des Schuljahres %d existiert noch nicht. "
					+ "Die Schüler können erst angelegt werden, wenn er angelegt ist.";

	private static final String JAHRGANG_MISSING_LOG_MESSAGE =
			"Für die Neuaufnahme wurde kein Jahrgang bestimmt, der Schüler wird ohne Jahrgang angelegt.";

	/**
	 * Die Jahrgangsstufe der abgebenden Schule, aus der der Jahrgang der Neuaufnahme abgeleitet wird.
	 * <p>
	 * Dies ist ein Platzhalter, bis das XSchule-Dokument die Jahrgangsstufe liefert und die XÖV-Codeliste abgestimmt ist.
	 * Das Beispieldokument enthält keine Jahrgangsstufe. Das Modell kennt sie in {@code aufnehmendeSchule/aufnahme/jahrgang}
	 * und in {@code besuchteSchule/schuljahrgang/jahrgangsstufe}.
	 */
	private static final String JAHRGANGSSTUFE_ABGEBENDE_SCHULE = "04";

	private final EigeneSchuleService eigeneSchuleService;
	private final SchuljahresabschnittService schuljahresabschnittService;
	private final JahrgangRepository jahrgangRepository;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param eigeneSchuleService           der Service für die Daten der eigenen Schule
	 * @param schuljahresabschnittService   der Service für die Schuljahresabschnitte der Schule
	 * @param jahrgangRepository            das Repository für die Jahrgänge der Schule
	 */
	public NeuaufnahmeTargetService(
			final EigeneSchuleService eigeneSchuleService,
			final SchuljahresabschnittService schuljahresabschnittService,
			final JahrgangRepository jahrgangRepository
	) {
		this.eigeneSchuleService = eigeneSchuleService;
		this.schuljahresabschnittService = schuljahresabschnittService;
		this.jahrgangRepository = jahrgangRepository;
	}

	/**
	 * Bestimmt das Ziel einer Neuaufnahme.
	 * <p>
	 * Der Schüler wird im ersten Schuljahresabschnitt des nächsten Schuljahres angelegt. Dabei wird angenommen, dass der
	 * Halbjahresabschnitt 1 der erste Abschnitt eines Schuljahres ist. Ob dies auch für Quartalsmodelle gilt, ist offen.
	 * <p>
	 * Der Jahrgang ist der Nachfolger der Jahrgangsstufe {@code JAHRGANGSSTUFE_ABGEBENDE_SCHULE} innerhalb der Schulform
	 * der Schule. Gibt es keinen solchen Nachfolger oder hat die Schule keinen Jahrgang dazu, ist die Jahrgangs-ID {@code null}
	 * und es wird ein Hinweis protokolliert.
	 * <p>
	 * Existiert der erste Schuljahresabschnitt des nächsten Schuljahres noch nicht, wird eine {@link ApiOperationException}
	 * geworfen.
	 *
	 * @return das Ziel der Neuaufnahme
	 */
	public NeuaufnahmeTarget determineNeuaufnahmeTarget() {
		final int neuaufnahmeSchuljahr = eigeneSchuleService.getSchuljahr() + SCHULJAHR_OFFSET_NEUAUFNAHME;
		final var abschnitt = schuljahresabschnittService
				.findBySchuljahrAndAbschnitt(neuaufnahmeSchuljahr, ERSTER_SCHULJAHRESABSCHNITT)
				.orElseThrow(() -> new ApiOperationException(Status.CONFLICT, SCHULJAHRESABSCHNITT_MISSING_MESSAGE.formatted(neuaufnahmeSchuljahr)));
		final Long idJahrgang = findIdJahrgang(neuaufnahmeSchuljahr, eigeneSchuleService.getSchulform());
		if (idJahrgang == null) {
			Logger.global().logLn(LogLevel.INFO, JAHRGANG_MISSING_LOG_MESSAGE);
		}
		return new NeuaufnahmeTarget(abschnitt.id, neuaufnahmeSchuljahr, idJahrgang);
	}

	/**
	 * Bestimmt die ID des Jahrgangs der Schule, der in der Schulform Nachfolger der abgebenden Jahrgangsstufe ist.
	 *
	 * @param schuljahr   das Schuljahr der Neuaufnahme
	 * @param schulform   die Schulform der Schule
	 *
	 * @return die ID des Jahrgangs oder {@code null}, wenn kein Nachfolger oder kein Jahrgang der Schule dazu existiert
	 */
	private Long findIdJahrgang(final int schuljahr, final Schulform schulform) {
		final var abgebend = Jahrgaenge.data().getWertBySchluessel(JAHRGANGSSTUFE_ABGEBENDE_SCHULE);
		if ((abgebend == null) || (schulform == null)) {
			return null;
		}
		return Jahrgaenge.getListBySchuljahrAndSchulform(schuljahr, schulform).stream()
				.filter(jahrgang -> jahrgang.isMoeglicherNachfolgerVon(abgebend))
				.findFirst()
				.map(jahrgang -> jahrgang.daten(schuljahr))
				.flatMap(entry -> jahrgangRepository.findFirstByAsdJahrgang(entry.kuerzel))
				.map(dto -> dto.ID)
				.orElse(null);
	}

}
