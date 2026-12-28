package de.svws_nrw.service.schule.katalog.stundentafel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import de.svws_nrw.asd.data.kurse.ZulaessigeKursartKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulgliederungKatalogEintrag;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.stundentafel.StundentafelMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelFachRepository;
import de.svws_nrw.repo.schule.kataloge.stundentafel.StundentafelRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service verwaltet die Stundentafeln und ihre Fächer. Bei einer Stundentafel eines Jahrgangs
 * werden ASD-Jahrgang und Schulgliederung aus dem Jahrgang übernommen. Eine allgemeine Stundentafel
 * hat keinen Jahrgang, ihre Schulgliederung ist frei wählbar oder leer.
 */
public final class StundentafelService {

	private static final Comparator<DTOStundentafel> COMPARATOR_STUNDENTAFEL = Comparator
			.comparing((final DTOStundentafel t) -> (t.Sortierung == null) ? Integer.MAX_VALUE : t.Sortierung)
			.thenComparingLong(t -> t.ID);

	private static final Comparator<DTOStundentafelFaecher> COMPARATOR_FACH = Comparator
			.comparing((final DTOStundentafelFaecher f) -> (f.Sortierung == null) ? Integer.MAX_VALUE : f.Sortierung)
			.thenComparingLong(f -> f.ID);

	private static final String SCHULGLIEDERUNG_AUS_JAHRGANG = "Die Schulgliederung einer Stundentafel eines Jahrgangs ergibt sich aus dem Jahrgang.";

	private final StundentafelRepository repository;
	private final StundentafelFachRepository fachRepository;
	private final JahrgangRepository jahrgangRepository;
	private final FachklasseRepository fachklasseRepository;
	private final FachRepository faecherRepository;
	private final LehrerRepository lehrerRepository;
	private final EigeneSchuleService eigeneSchuleService;
	private final StundentafelMapper mapper;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param repository             das Repository für die Stundentafeln
	 * @param fachRepository         das Repository für die Fächer der Stundentafeln
	 * @param jahrgangRepository     das Repository für die Jahrgänge
	 * @param fachklasseRepository   das Repository für die Fachklassen
	 * @param faecherRepository      das Repository für die Fächer der Schule
	 * @param lehrerRepository       das Repository für die Lehrer
	 * @param eigeneSchuleService    der Service für die Daten der eigenen Schule
	 * @param mapper                 der Mapper
	 */
	public StundentafelService(final StundentafelRepository repository, final StundentafelFachRepository fachRepository,
			final JahrgangRepository jahrgangRepository, final FachklasseRepository fachklasseRepository, final FachRepository faecherRepository,
			final LehrerRepository lehrerRepository, final EigeneSchuleService eigeneSchuleService, final StundentafelMapper mapper) {
		this.repository = repository;
		this.fachRepository = fachRepository;
		this.jahrgangRepository = jahrgangRepository;
		this.fachklasseRepository = fachklasseRepository;
		this.faecherRepository = faecherRepository;
		this.lehrerRepository = lehrerRepository;
		this.eigeneSchuleService = eigeneSchuleService;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Stundentafeln mit ihren Fächern zurück, jeweils sortiert nach Sortierung und ID.
	 *
	 * @return die Liste der Stundentafeln
	 */
	public List<Stundentafel> getAll() {
		final int schuljahr = eigeneSchuleService.getSchuljahr();
		final Schulform schulform = eigeneSchuleService.getSchulform();
		final List<DTOStundentafel> stundentafeln = repository.getAll().stream().sorted(COMPARATOR_STUNDENTAFEL).toList();
		final Map<Long, List<StundentafelFach>> faecherByStundentafel = new HashMap<>();
		fachRepository.getAll().stream()
				.sorted(COMPARATOR_FACH)
				.forEach(f -> faecherByStundentafel.computeIfAbsent(f.Stundentafel_ID, id -> new ArrayList<>()).add(mapper.toApi(f)));
		return stundentafeln.stream().map(t -> toApi(t, faecherByStundentafel.getOrDefault(t.ID, List.of()), schuljahr, schulform)).toList();
	}

	/**
	 * Legt eine neue Stundentafel mit den angegebenen Fächern an. Ist eine der Angaben ungültig, so wird nichts angelegt. Ist ein Jahrgang angegeben, so wird die Schulgliederung aus dem Jahrgang
	 * übernommen, ansonsten wird eine allgemeine Stundentafel mit der angegebenen Schulgliederung angelegt.
	 *
	 * @param request   die Daten der Stundentafel
	 *
	 * @return die angelegte Stundentafel
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn der Jahrgang oder die Fachklasse nicht existiert, die Schulgliederung
	 *                                 ungültig ist oder bei einer Stundentafel eines Jahrgangs angegeben wurde oder wenn eines der
	 *                                 Fächer, seine Kursart oder Lehrkraft ungültig oder ein Fach mehrfach angegeben ist
	 */
	public Stundentafel create(final StundentafelCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			final int schuljahr = eigeneSchuleService.getSchuljahr();
			final Schulform schulform = eigeneSchuleService.getSchulform();
			DTOJahrgang jahrgang = null;
			String sgl = null;
			if (request.idJahrgang != null) {
				jahrgang = jahrgangRepository.findById(request.idJahrgang)
						.orElseThrow(() -> new ApiOperationException(Status.BAD_REQUEST, "Kein Jahrgang mit der ID %d gefunden.".formatted(request.idJahrgang)));
				if (request.idSchulgliederung != null) {
					throw new ApiOperationException(Status.BAD_REQUEST, SCHULGLIEDERUNG_AUS_JAHRGANG);
				}
			} else {
				sgl = getSchulgliederungKuerzel(request.idSchulgliederung, schuljahr, schulform);
			}
			validateFachklasse(request.idFachklasse);
			final List<StundentafelFachCreateRequest> faecher = Objects.requireNonNullElse(request.faecher, List.of());
			validateFaecher(faecher);
			final DTOStundentafel created = repository.create(mapper.toDomain(request, jahrgang, sgl));
			return toApi(created, createFaecher(created.ID, faecher), schuljahr, schulform);
		});
	}

	/**
	 * Ändert die im Request gesetzten Felder der Stundentafel.
	 *
	 * @param id        die ID der Stundentafel
	 * @param request   die zu ändernden Felder
	 *
	 * @return die geänderte Stundentafel mit ihren Fächern
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn die Stundentafel nicht existiert, (BAD_REQUEST) wenn die Fachklasse nicht existiert
	 *                                 oder die Schulgliederung ungültig ist oder bei einer Stundentafel eines Jahrgangs geändert werden soll
	 */
	public Stundentafel patch(final long id, final StundentafelPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final DTOStundentafel entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Keine Stundentafel mit der ID %d gefunden.".formatted(id)));
			final int schuljahr = eigeneSchuleService.getSchuljahr();
			final Schulform schulform = eigeneSchuleService.getSchulform();
			if (request.idFachklasse.isPresent()) {
				validateFachklasse(request.idFachklasse.get());
			}
			if (request.idSchulgliederung.isPresent()) {
				if (entity.Jahrgang_ID != null) {
					throw new ApiOperationException(Status.BAD_REQUEST, SCHULGLIEDERUNG_AUS_JAHRGANG);
				}
				entity.SGL = getSchulgliederungKuerzel(request.idSchulgliederung.get(), schuljahr, schulform);
			}
			mapper.patch(request, entity);
			repository.update(entity);
			final List<StundentafelFach> faecher = fachRepository.findListByStundentafeln(List.of(id)).stream()
					.sorted(COMPARATOR_FACH).map(mapper::toApi).toList();
			return toApi(entity, faecher, schuljahr, schulform);
		});
	}

	/**
	 * Löscht mehrere Stundentafeln einschließlich ihrer Fächer.
	 *
	 * @param ids   die IDs der Stundentafeln
	 *
	 * @return die Ergebnisse der Löschoperationen, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> ids) {
		return TransactionSupport.transactional(() -> BulkDeleteUtils.delete(ids, repository, t -> t.ID, "Stundentafel", BulkDeleteUtils.LONG_ID));
	}

	/**
	 * Fügt der Stundentafel ein Fach hinzu.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 * @param request          die Daten des Faches
	 *
	 * @return das angelegte Fach der Stundentafel
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn die Stundentafel nicht existiert, (BAD_REQUEST) wenn das Fach, die Kursart oder die
	 *                                 Lehrkraft ungültig ist oder das Fach bereits in der Stundentafel enthalten ist
	 */
	public StundentafelFach createFach(final long idStundentafel, final StundentafelFachCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			if (repository.findById(idStundentafel).isEmpty()) {
				throw new ApiOperationException(Status.NOT_FOUND, "Keine Stundentafel mit der ID %d gefunden.".formatted(idStundentafel));
			}
			validateFach(idStundentafel, request.idFach);
			validateKursart(request.kursartAllg);
			validateLehrer(request.idLehrer);
			return mapper.toApi(fachRepository.create(mapper.toDomain(request, idStundentafel)));
		});
	}

	/**
	 * Ändert die im Request gesetzten Felder eines Faches der Stundentafel.
	 *
	 * @param id        die ID des Faches der Stundentafel
	 * @param request   die zu ändernden Felder
	 *
	 * @return das geänderte Fach der Stundentafel
	 *
	 * @throws ApiOperationException   (NOT_FOUND) wenn der Eintrag nicht existiert, (BAD_REQUEST) wenn das Fach, die Kursart oder
	 *                                 die Lehrkraft ungültig ist oder das Fach bereits in der Stundentafel enthalten ist
	 */
	public StundentafelFach patchFach(final long id, final StundentafelFachPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final DTOStundentafelFaecher entity = fachRepository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, "Kein Fach der Stundentafel mit der ID %d gefunden.".formatted(id)));
			if (request.idFach.isPresent() && (request.idFach.get() != entity.Fach_ID)) {
				validateFach(entity.Stundentafel_ID, request.idFach.get());
			}
			// Eine unveränderte Kursart wird nicht geprüft, damit Fächer mit einer bereits gespeicherten, unzulässigen Kursart weiter bearbeitet werden können
			if (request.kursartAllg.isPresent() && !Objects.equals(request.kursartAllg.get(), entity.KursartAllg)) {
				validateKursart(request.kursartAllg.get());
			}
			if (request.idLehrer.isPresent()) {
				validateLehrer(request.idLehrer.get());
			}
			mapper.patch(request, entity);
			fachRepository.update(entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Entfernt mehrere Fächer aus Stundentafeln.
	 *
	 * @param ids   die IDs der Fächer der Stundentafeln
	 *
	 * @return die Ergebnisse der Löschoperationen, sortiert nach ID
	 */
	public List<LongIdOperationResponse> deleteFaecher(final List<Long> ids) {
		return TransactionSupport.transactional(() -> BulkDeleteUtils.delete(ids, fachRepository, f -> f.ID, "Fach der Stundentafel",
				BulkDeleteUtils.LONG_ID));
	}

	private List<StundentafelFach> createFaecher(final long idStundentafel, final List<StundentafelFachCreateRequest> faecher) {
		if (faecher.isEmpty()) {
			return List.of();
		}
		repository.flush();
		return fachRepository.create(faecher.stream().map(f -> mapper.toDomain(f, idStundentafel)).toList()).stream()
				.sorted(COMPARATOR_FACH).map(mapper::toApi).toList();
	}

	private Stundentafel toApi(final DTOStundentafel entity, final List<StundentafelFach> faecher, final int schuljahr, final Schulform schulform) {
		final Stundentafel result = mapper.toApi(entity);
		result.idSchulgliederung = getSchulgliederungID(entity, schuljahr, schulform);
		result.faecher.addAll(faecher);
		return result;
	}

	/**
	 * Bestimmt die ID der Schulgliederung der Stundentafel. Bei einer Stundentafel eines Jahrgangs ohne Schulgliederung
	 * wird wie beim Jahrgang die Standard-Schulgliederung der Schulform angenommen. Bei einer allgemeinen Stundentafel
	 * bedeutet eine fehlende Schulgliederung, dass sie zu allen Schulgliederungen passt. Eine im Schuljahr ausgelaufene
	 * Schulgliederung behält die ID ihres letzten Historieneintrags, ein unbekanntes Kürzel wird auf -1 abgebildet, damit
	 * solche Stundentafeln nicht zu allen Schulgliederungen passen.
	 *
	 * @param entity      die Stundentafel
	 * @param schuljahr   das Schuljahr der Schule
	 * @param schulform   die Schulform der Schule
	 *
	 * @return die ID der Schulgliederung oder null
	 */
	private static Long getSchulgliederungID(final DTOStundentafel entity, final int schuljahr, final Schulform schulform) {
		final Schulgliederung gliederung = (entity.SGL != null) ? Schulgliederung.data().getWertByKuerzel(entity.SGL)
				: ((entity.Jahrgang_ID != null) ? Schulgliederung.getDefault(schulform) : null);
		if (gliederung == null) {
			return (entity.SGL == null) ? null : -1L;
		}
		final SchulgliederungKatalogEintrag eintrag = gliederung.daten(schuljahr);
		return (eintrag != null) ? eintrag.id : gliederung.historie().getLast().id;
	}

	/**
	 * Prüft die Schulgliederung einer allgemeinen Stundentafel und gibt ihr Kürzel zurück.
	 *
	 * @param idSchulgliederung   die ID der Schulgliederung oder null
	 * @param schuljahr           das Schuljahr der Schule
	 * @param schulform           die Schulform der Schule
	 *
	 * @return das Kürzel der Schulgliederung oder null
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Schulgliederung nicht existiert oder nicht zur Schulform passt
	 */
	private static String getSchulgliederungKuerzel(final Long idSchulgliederung, final int schuljahr, final Schulform schulform) {
		if (idSchulgliederung == null) {
			return null;
		}
		if (Schulgliederung.data().getEintragByID(idSchulgliederung) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Keine Schulgliederung mit der ID %d gefunden.".formatted(idSchulgliederung));
		}
		final Schulgliederung gliederung = Schulgliederung.data().getWertByID(idSchulgliederung);
		if (!gliederung.hatSchulform(schuljahr, schulform)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Schulgliederung ist für diese Schulform nicht gültig.");
		}
		return gliederung.daten(schuljahr).kuerzel;
	}

	private void validateFachklasse(final Long idFachklasse) {
		if ((idFachklasse != null) && !fachklasseRepository.existsById(idFachklasse)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Keine Fachklasse mit der ID %d gefunden.".formatted(idFachklasse));
		}
	}

	/**
	 * Prüft die Fächer, die mit einer neuen Stundentafel angelegt werden, mit je einer Abfrage für alle Fächer und alle Lehrkräfte.
	 *
	 * @param faecher   die Fächer
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn ein Fach, eine Kursart oder eine Lehrkraft ungültig oder ein Fach mehrfach
	 *                                 angegeben ist
	 */
	private void validateFaecher(final List<StundentafelFachCreateRequest> faecher) {
		if (faecher.isEmpty()) {
			return;
		}
		final Set<Long> idsFaecher = new HashSet<>();
		final Set<Long> idsLehrer = new HashSet<>();
		for (final StundentafelFachCreateRequest fach : faecher) {
			if (!idsFaecher.add(fach.idFach)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Das Fach mit der ID %d ist mehrfach angegeben.".formatted(fach.idFach));
			}
			if (fach.idLehrer != null) {
				idsLehrer.add(fach.idLehrer);
			}
		}
		idsFaecher.removeAll(faecherRepository.findMapByIds(idsFaecher).keySet());
		if (!idsFaecher.isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Keine Fächer mit den IDs %s gefunden.".formatted(idsFaecher));
		}
		if (!idsLehrer.isEmpty()) {
			idsLehrer.removeAll(lehrerRepository.existsByIds(idsLehrer));
		}
		if (!idsLehrer.isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Keine Lehrer mit den IDs %s gefunden.".formatted(idsLehrer));
		}
		faecher.stream().map(f -> f.kursartAllg).filter(Objects::nonNull).distinct().forEach(this::validateKursart);
	}

	private void validateFach(final long idStundentafel, final long idFach) {
		if (faecherRepository.findById(idFach).isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Kein Fach mit der ID %d gefunden.".formatted(idFach));
		}
		if (fachRepository.existsByStundentafelAndFach(idStundentafel, idFach)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Das Fach mit der ID %d ist bereits in der Stundentafel enthalten.".formatted(idFach));
		}
	}

	/**
	 * Prüft, ob die allgemeine Kursart im Schuljahr der Schule gültig und an deren Schulform zulässig ist. Zulässig sind
	 * die allgemeinen Kürzel (z. B. GK oder LK) und die Kürzel der Kursarten ohne allgemeine Kursart. Die Kursarten E und G
	 * sind zusätzlich zu ihrer allgemeinen Kursart DK auch selbst als allgemeine Kursarten zulässig (vgl.
	 * {@link ZulaessigeKursart#getByAllgemeinerKursart(int, String)}). Spezielle Kursarten wie GKM oder LK1 sind nicht zulässig.
	 *
	 * @param kursartAllg   die allgemeine Kursart oder null
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Kursart nicht zulässig ist
	 */
	private void validateKursart(final String kursartAllg) {
		if (kursartAllg == null) {
			return;
		}
		final int schuljahr = eigeneSchuleService.getSchuljahr();
		final Schulform schulform = eigeneSchuleService.getSchulform();
		final boolean zulaessig = (schulform != null) && ZulaessigeKursart.data().getWerteBySchuljahr(schuljahr).stream()
				.anyMatch(kursart -> isAllgemeineKursart(kursart, kursart.daten(schuljahr), kursartAllg) && kursart.hatSchulform(schuljahr, schulform));
		if (!zulaessig) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Kursart %s ist im Schuljahr %d/%02d an der Schulform %s nicht als allgemeine Kursart zulässig."
					.formatted(kursartAllg, schuljahr, (schuljahr + 1) % 100, (schulform == null) ? "-" : schulform.name()));
		}
	}

	private static boolean isAllgemeineKursart(final ZulaessigeKursart kursart, final ZulaessigeKursartKatalogEintrag daten, final String kursartAllg) {
		if (daten == null) {
			return false;
		}
		if (kursartAllg.equals(daten.kuerzelAllg)) {
			return true;
		}
		return kursartAllg.equals(daten.kuerzel) && ((daten.kuerzelAllg == null) || (kursart == ZulaessigeKursart.E) || (kursart == ZulaessigeKursart.G));
	}

	private void validateLehrer(final Long idLehrer) {
		if ((idLehrer != null) && !lehrerRepository.existsById(idLehrer)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Kein Lehrer mit der ID %d gefunden.".formatted(idLehrer));
		}
	}

}
