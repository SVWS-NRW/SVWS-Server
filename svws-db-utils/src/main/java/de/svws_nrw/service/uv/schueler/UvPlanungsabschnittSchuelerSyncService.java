package de.svws_nrw.service.uv.schueler;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.core.data.uv.UvKlasse;
import de.svws_nrw.core.data.uv.UvKlasseAnlageRequest;
import de.svws_nrw.core.data.uv.UvPlanungsabschnitt;
import de.svws_nrw.core.data.uv.UvPlanungsabschnittsdatenBundle;
import de.svws_nrw.core.data.uv.UvSchuelergruppe;
import de.svws_nrw.core.data.uv.UvSchuelergruppeCreateRequest;
import de.svws_nrw.core.data.uv.UvSchuelergruppeSchueler;
import de.svws_nrw.core.data.uv.UvSchuelergruppeSchuelerCreateRequest;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage;
import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncZielzuordnung;
import de.svws_nrw.core.utils.uv.UvManager;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchuelerPK;
import de.svws_nrw.db.dto.current.uv.DTOUvSchuelergruppeSchuelerPK;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.uv.schueler.UvPlanungsabschnittSchuelerRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.uv.UvUnterrichtsstrukturService;
import de.svws_nrw.service.uv.klassen.UvKlasseService;
import de.svws_nrw.service.uv.planungsabschnitte.UvPlanungsabschnittService;
import jakarta.ws.rs.core.Response.Status;

/** Übernimmt die bestätigten Schülerzuordnungen atomar in den UV-Zielplan. */
public final class UvPlanungsabschnittSchuelerSyncService {

	private final SchuljahresabschnittService schuljahresabschnittService;
	private final JahrgangRepository jahrgangRepository;
	private final KlassenRepository klassenRepository;
	private final UvPlanungsabschnittSchuelerRepository schuelerRepository;
	private final UvPlanungsabschnittService planungsabschnittService;
	private final UvPlanungsabschnittSchuelerService planungsabschnittSchuelerService;
	private final UvKlasseService klassenService;
	private final UvUnterrichtsstrukturService unterrichtsstrukturService;
	private final UvSchuelergruppeService gruppenService;
	private final UvSchuelergruppeSchuelerService schuelergruppeSchuelerService;

	/**
	 * Initialisiert den Service mit den Abhängigkeiten für die Prüfung und Speicherung der Schülerzuordnungen.
	 *
	 * @param schuljahresabschnittService        der Service für Schuljahresabschnitte
	 * @param jahrgangRepository                 das Repository für Jahrgänge
	 * @param klassenRepository                  das Repository für bestätigte Klassenvorlagen
	 * @param schuelerRepository                 das Repository für Schülerzuordnungen
	 * @param planungsabschnittService           der Service für UV-Planungsabschnitte
	 * @param planungsabschnittSchuelerService   der Service für Schülerzuordnungen
	 * @param klassenService                     der Service für UV-Klassen
	 * @param unterrichtsstrukturService         der Service für die gemeinsame Anlage von Klassen und Gruppen
	 * @param gruppenService                     der Service für Schülergruppen
	 * @param schuelergruppeSchuelerService      der Service für Gruppenzuordnungen
	 */
	public UvPlanungsabschnittSchuelerSyncService(final SchuljahresabschnittService schuljahresabschnittService,
			final JahrgangRepository jahrgangRepository,
			final KlassenRepository klassenRepository,
			final UvPlanungsabschnittSchuelerRepository schuelerRepository,
			final UvPlanungsabschnittService planungsabschnittService,
			final UvPlanungsabschnittSchuelerService planungsabschnittSchuelerService,
			final UvKlasseService klassenService,
			final UvUnterrichtsstrukturService unterrichtsstrukturService,
			final UvSchuelergruppeService gruppenService,
			final UvSchuelergruppeSchuelerService schuelergruppeSchuelerService) {
		this.schuljahresabschnittService = schuljahresabschnittService;
		this.jahrgangRepository = jahrgangRepository;
		this.klassenRepository = klassenRepository;
		this.schuelerRepository = schuelerRepository;
		this.planungsabschnittService = planungsabschnittService;
		this.planungsabschnittSchuelerService = planungsabschnittSchuelerService;
		this.klassenService = klassenService;
		this.unterrichtsstrukturService = unterrichtsstrukturService;
		this.gruppenService = gruppenService;
		this.schuelergruppeSchuelerService = schuelergruppeSchuelerService;
	}

	/* Gespeicherte Daten des Zielplans vor Beginn der Änderungen. */
	private record Planungsstand(UvPlanungsabschnitt plan, Map<Long, UvKlasse> klassenById,
			Map<Long, UvSchuelergruppe> gruppenById, Map<Long, DTOUvPlanungsabschnittSchueler> schuelerById) {
	}

	/* Klassenkürzel innerhalb eines Schuljahresabschnitts im Zielplan. */
	private record Klassenschluessel(long idSchuljahresabschnitt, String kuerzel) {
	}

	/* Änderungen der Gruppenzuordnungen und die für die Client-Aktualisierung benötigten erhaltenen Einträge. */
	private record Gruppenzuordnungsaenderungen(List<DTOUvSchuelergruppeSchuelerPK> entfernungen,
			List<UvSchuelergruppeSchuelerCreateRequest> anlagen, List<UvSchuelergruppeSchueler> unveraendert) {
	}

	/**
	 * Synchronisiert den Schülerbestand des Zielplans. Die Prüfung und alle Änderungen an Klassen,
	 * Schülern und Gruppenzuordnungen erfolgen in einer gemeinsamen Transaktion.
	 *
	 * @param idPlanungsabschnitt   die ID des UV-Zielplans
	 * @param auftrag               die bestätigten Schülerzuordnungen
	 *
	 * @return die angelegten und aktualisierten Planungsdaten mit Gruppenzuordnungen
	 */
	public UvPlanungsabschnittsdatenBundle synchronisiereSchueler(final long idPlanungsabschnitt, final UvSchuelerSyncRequest auftrag) {
		return transactional(() -> uebernehmeZuordnungen(idPlanungsabschnitt, auftrag));
	}

	/*
	 * Prüft die bestätigten Zuordnungen anhand des aktuellen Planungsstands und legt benötigte Klassen an.
	 * Ermittelt danach die Änderungen an den Gruppenzuordnungen und speichert sie zusammen mit den Schülerdaten.
	 */
	private UvPlanungsabschnittsdatenBundle uebernehmeZuordnungen(final long idPlanungsabschnitt, final UvSchuelerSyncRequest auftrag) {
		final Planungsstand stand = ladePlanungsstand(idPlanungsabschnitt);
		final var zuordnungen = ermittleZielzuordnungen(stand, auftrag);
		pruefeSchuelerUndJahrgaenge(auftrag, zuordnungen, stand.schuelerById());
		final var jahrgaengeByReferenz = pruefeZielklassen(zuordnungen, stand.klassenById(), stand.gruppenById());

		final var result = new UvPlanungsabschnittsdatenBundle();
		result.planungsabschnitt = stand.plan();
		final var neueKlassen = legeNeueKlassenAn(auftrag.neueKlassen, jahrgaengeByReferenz, stand, result);
		final var zielklassen = ermittleZielklassen(zuordnungen, stand.klassenById(), neueKlassen);
		final var gruppenzuordnungenBySchueler = schuelergruppeSchuelerService.getListByPlanungsabschnitt(idPlanungsabschnitt).stream()
				.collect(Collectors.groupingBy(gruppenzuordnung -> gruppenzuordnung.idSchueler));
		final var aenderungen = ermittleGruppenzuordnungen(stand, zielklassen, auftrag.idsZuEntfernen, gruppenzuordnungenBySchueler);
		speichereAenderungen(auftrag, zielklassen, aenderungen, result);
		return result;
	}

	/* Lädt den Zielplan und ordnet seine Klassen, Schülergruppen und Schülerzuordnungen nach ihren jeweiligen IDs. */
	private Planungsstand ladePlanungsstand(final long idPlan) {
		final var plan = planungsabschnittService.get(idPlan);
		final var klassenById = klassenService.getListByPlanungsabschnitt(idPlan).stream()
				.collect(Collectors.toMap(klasse -> klasse.id, Function.identity()));
		final var gruppenById = gruppenService.getListByPlanungsabschnitt(idPlan).stream()
				.collect(Collectors.toMap(gruppe -> gruppe.id, Function.identity()));
		final var schuelerById = schuelerRepository.getListByPlanungsabschnitt(idPlan).stream()
				.collect(Collectors.toMap(person -> person.Schueler_ID, Function.identity()));
		return new Planungsstand(plan, klassenById, gruppenById, schuelerById);
	}

	/*
	 * Prüft, ob Anlagen und Änderungen zum Schülerbestand des Zielplans passen.
	 * Ergänzt bei Änderungen die im Patch ausgelassenen Angaben zu Jahrgang und Klasse aus dem bisherigen Stand.
	 */
	private static List<UvSchuelerSyncZielzuordnung> ermittleZielzuordnungen(final Planungsstand stand, final UvSchuelerSyncRequest auftrag) {
		final long idPlan = stand.plan().id;
		final var schuelerById = stand.schuelerById();
		final List<UvSchuelerSyncZielzuordnung> ziele = new ArrayList<>();
		for (final UvPlanungsabschnittSchuelerCreateRequest anlage : auftrag.anlagen) {
			if ((anlage.idPlanungsabschnitt != idPlan) || schuelerById.containsKey(anlage.idSchueler)) {
				throw new ApiOperationException(Status.CONFLICT, "Eine Schüleranlage passt nicht zum aktuellen UV-Zielplan.");
			}
			ziele.add(erstelleZielzuordnung(idPlan, anlage.idSchueler, anlage.idJahrgang, anlage.idKlasse));
		}
		for (final UvPlanungsabschnittSchuelerPatchRequest patch : auftrag.aenderungen) {
			final DTOUvPlanungsabschnittSchueler bisher = schuelerById.get(patch.idSchueler);
			if ((patch.idPlanungsabschnitt != idPlan) || (bisher == null)) {
				throw new ApiOperationException(Status.CONFLICT, "Eine Schüleränderung passt nicht zum aktuellen UV-Zielplan.");
			}
			final long idJahrgang = patch.idJahrgang.orElse(bisher.Jahrgang_ID);
			final Long idKlasse = patch.idKlasse.orElse(bisher.Klasse_ID);
			ziele.add(erstelleZielzuordnung(idPlan, patch.idSchueler, idJahrgang, idKlasse));
		}
		return ziele;
	}

	/* Fasst die vollständigen Zielwerte einer Anlage oder eines ergänzten Patches für die gemeinsame Prüfung zusammen. */
	private static UvSchuelerSyncZielzuordnung erstelleZielzuordnung(final long idPlan, final long idSchueler, final long idJahrgang, final Long idKlasse) {
		final var ziel = new UvSchuelerSyncZielzuordnung();
		ziel.idPlanungsabschnitt = idPlan;
		ziel.idSchueler = idSchueler;
		ziel.idJahrgang = idJahrgang;
		ziel.idKlasse = idKlasse;
		return ziel;
	}

	/*
	 * Prüft die Klassenentwürfe, lädt ihre Vorlagen und legt die Klassen samt Schülergruppen an.
	 * Ergänzt das Ergebnis und ordnet jeder temporären Referenz die gespeicherte Klasse zu.
	 */
	private Map<Long, UvKlasse> legeNeueKlassenAn(final List<UvSchuelerSyncKlassenanlage> vorschlaege,
			final Map<Long, Set<Long>> jahrgaengeByReferenz, final Planungsstand stand, final UvPlanungsabschnittsdatenBundle result) {
		final Map<Long, UvKlasse> klassenByReferenz = new LinkedHashMap<>();
		final var referenzenByKlasse = pruefeKlassenentwuerfe(stand, vorschlaege, jahrgaengeByReferenz);
		if (vorschlaege.isEmpty()) {
			return klassenByReferenz;
		}

		final Set<Long> vorlagenIds = vorschlaege.stream().map(vorschlag -> vorschlag.idVorlagenklasse)
				.filter(id -> id != null).collect(Collectors.toSet());
		final Map<Long, DTOKlassen> vorlagen = vorlagenIds.isEmpty() ? Map.of() : klassenRepository.findMapByIds(vorlagenIds);
		if (vorlagen.size() != vorlagenIds.size()) {
			throw new ApiOperationException(Status.CONFLICT, "Eine Klassenvorlage ist nicht mehr verfügbar. Bitte die Vorschau neu laden.");
		}
		final var angelegt = unterrichtsstrukturService.createKlassenMitSchuelergruppen(vorschlaege.stream()
				.map(vorschlag -> neueKlasse(stand.plan().id, vorschlag,
						(vorschlag.idVorlagenklasse == null) ? null : vorlagen.get(vorschlag.idVorlagenklasse)))
				.toList());
		result.klassen.addAll(angelegt.klassen);
		result.schuelergruppen.addAll(angelegt.schuelergruppen);
		for (final UvKlasse klasse : angelegt.klassen) {
			final Long referenz = referenzenByKlasse.get(klassenschluessel(klasse.idSchuljahresabschnitt, klasse.kuerzel));
			if (referenz != null) {
				klassenByReferenz.put(referenz, klasse);
			}
		}
		if (klassenByReferenz.size() != referenzenByKlasse.size()) {
			throw new ApiOperationException(Status.CONFLICT, "Mindestens eine neue Zielklasse konnte nicht zugeordnet werden.");
		}
		return klassenByReferenz;
	}

	/*
	 * Prüft Schuljahr, Kürzel und temporäre Referenzen der Klassenentwürfe und schließt doppelte Klassen aus.
	 * Ordnet jedem Klassenschlüssel die im Auftrag verwendete Referenz zu.
	 */
	private Map<Klassenschluessel, Long> pruefeKlassenentwuerfe(final Planungsstand stand, final List<UvSchuelerSyncKlassenanlage> vorschlaege,
			final Map<Long, Set<Long>> jahrgaengeByReferenz) {
		final Map<Klassenschluessel, Long> referenzenByKlasse = new LinkedHashMap<>();
		final Set<Klassenschluessel> vorhandeneSchluessel = stand.klassenById().values().stream()
				.map(klasse -> klassenschluessel(klasse.idSchuljahresabschnitt, klasse.kuerzel)).collect(Collectors.toSet());
		final Set<Long> passendeAbschnitte = new HashSet<>();
		final Set<Long> referenzen = new HashSet<>();
		for (final UvSchuelerSyncKlassenanlage vorschlag : vorschlaege) {
			if ((vorschlag.id >= 0) || !referenzen.add(vorschlag.id) || !jahrgaengeByReferenz.containsKey(vorschlag.id)
					|| vorschlag.kuerzel.isBlank() || !vorschlag.kuerzel.equals(vorschlag.kuerzel.strip())) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Ein Entwurf für eine neue Zielklasse ist ungültig oder wird nicht verwendet.");
			}
			final var erlaubt = vorschlag.idsJahrgaengeErlaubt;
			if (!erlaubt.isEmpty() && !erlaubt.containsAll(jahrgaengeByReferenz.get(vorschlag.id))) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die neue Zielklasse lässt nicht alle ausgewählten Jahrgänge zu.");
			}
			final long idAbschnitt = vorschlag.idSchuljahresabschnitt;
			if (passendeAbschnitte.add(idAbschnitt) && (schuljahresabschnittService.getById(idAbschnitt).schuljahr != stand.plan().schuljahr)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Neue Klassen benötigen einen Schuljahresabschnitt im Schuljahr des UV-Zielplans.");
			}
			final Klassenschluessel schluessel = klassenschluessel(idAbschnitt, vorschlag.kuerzel);
			if (vorhandeneSchluessel.contains(schluessel)) {
				throw new ApiOperationException(Status.CONFLICT, "Eine vorgesehene neue Zielklasse ist bereits vorhanden. Bitte die Vorschau neu laden.");
			}
			if (referenzenByKlasse.putIfAbsent(schluessel, vorschlag.id) != null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Eine neue Zielklasse wurde mehrfach angegeben.");
			}
		}
		if (!referenzen.equals(jahrgaengeByReferenz.keySet())) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Eine Referenz auf eine neue Zielklasse ist ungültig.");
		}
		return referenzenByKlasse;
	}

	/* Bildet aus Schuljahresabschnitt und kleingeschriebenem Kürzel einen Schlüssel für den Vergleich von Klassen. */
	private static Klassenschluessel klassenschluessel(final long idAbschnitt, final String kuerzel) {
		return new Klassenschluessel(idAbschnitt, UvManager.normalisiereKlassenkuerzel(kuerzel));
	}

	/*
	 * Ermittelt pro Schüler die Zielklasse anhand der vorhandenen Klassen und der aufgelösten Importreferenzen.
	 * Bei einer Zuordnung ohne Klasse enthält der Eintrag den Wert null.
	 */
	private static Map<Long, UvKlasse> ermittleZielklassen(final List<UvSchuelerSyncZielzuordnung> zuordnungen,
			final Map<Long, UvKlasse> klassenById, final Map<Long, UvKlasse> neueKlassenByReferenz) {
		final Map<Long, UvKlasse> zielklassen = new LinkedHashMap<>();
		for (final var ziel : zuordnungen) {
			final Long id = ziel.idKlasse;
			final UvKlasse klasse = ((id != null) && (id < 0)) ? neueKlassenByReferenz.get(id) : klassenById.get(id);
			zielklassen.put(ziel.idSchueler, klasse);
		}
		return zielklassen;
	}

	/*
	 * Vergleicht die bisherigen Gruppenzuordnungen mit der Zielklasse jedes Schülers.
	 * Bei einem Klassenwechsel bleiben andere Gruppen erhalten. Beim Entfernen aus dem Plan entfallen alle Gruppenzuordnungen.
	 */
	private static Gruppenzuordnungsaenderungen ermittleGruppenzuordnungen(final Planungsstand stand,
			final Map<Long, UvKlasse> zielklassen, final List<Long> idsZuEntfernen,
			final Map<Long, List<UvSchuelergruppeSchueler>> gruppenzuordnungenBySchueler) {
		final List<DTOUvSchuelergruppeSchuelerPK> entfernungen = new ArrayList<>();
		final List<UvSchuelergruppeSchuelerCreateRequest> anlagen = new ArrayList<>();
		final List<UvSchuelergruppeSchueler> unveraendert = new ArrayList<>();
		for (final var eintrag : zielklassen.entrySet()) {
			final long idSchueler = eintrag.getKey();
			final UvKlasse ziel = eintrag.getValue();
			final var bisher = stand.schuelerById().get(idSchueler);
			final UvKlasse alt = (bisher == null) ? null : stand.klassenById().get(bisher.Klasse_ID);
			boolean bereitsZugeordnet = false;
			for (final var gruppenzuordnung : gruppenzuordnungenBySchueler.getOrDefault(idSchueler, List.of())) {
				if ((ziel != null) && (gruppenzuordnung.idSchuelergruppe == ziel.idSchuelergruppe)) {
					bereitsZugeordnet = true;
				} else if ((alt != null) && (gruppenzuordnung.idSchuelergruppe == alt.idSchuelergruppe)) {
					entfernungen.add(new DTOUvSchuelergruppeSchuelerPK(gruppenzuordnung.idSchuelergruppe, idSchueler));
					continue;
				}
				unveraendert.add(gruppenzuordnung);
			}
			if ((ziel != null) && !bereitsZugeordnet) {
				final var gruppenzuordnung = new UvSchuelergruppeSchuelerCreateRequest();
				gruppenzuordnung.idPlanungsabschnitt = stand.plan().id;
				gruppenzuordnung.idSchuelergruppe = ziel.idSchuelergruppe;
				gruppenzuordnung.idSchueler = idSchueler;
				anlagen.add(gruppenzuordnung);
			}
		}
		for (final long id : idsZuEntfernen) {
			for (final var gruppenzuordnung : gruppenzuordnungenBySchueler.getOrDefault(id, List.of())) {
				entfernungen.add(new DTOUvSchuelergruppeSchuelerPK(gruppenzuordnung.idSchuelergruppe, id));
			}
		}
		return new Gruppenzuordnungsaenderungen(entfernungen, anlagen, unveraendert);
	}

	/*
	 * Entfernt zuerst entfallene Gruppenzuordnungen und Schüler aus dem Plan. Speichert anschließend die Anlagen
	 * und Änderungen mit den aufgelösten Klassen-IDs und ergänzt das Ergebnis um Schüler und Gruppenzuordnungen.
	 */
	private void speichereAenderungen(final UvSchuelerSyncRequest auftrag, final Map<Long, UvKlasse> zielklassen,
			final Gruppenzuordnungsaenderungen aenderungen, final UvPlanungsabschnittsdatenBundle result) {
		final long idPlan = result.planungsabschnitt.id;
		if (!aenderungen.entfernungen().isEmpty()) {
			schuelergruppeSchuelerService.deleteMultiple(aenderungen.entfernungen());
		}
		if (!auftrag.idsZuEntfernen.isEmpty()) {
			planungsabschnittSchuelerService.deleteMultiple(auftrag.idsZuEntfernen.stream().map(id -> new DTOUvPlanungsabschnittSchuelerPK(idPlan, id)).toList());
		}

		// Eigene Requests bewahren die temporären Klassen-IDs im Originalauftrag auch bei einem Rollback.
		final var anlagen = auftrag.anlagen.stream().map(anlage -> {
			final var kopie = new UvPlanungsabschnittSchuelerCreateRequest();
			kopie.idPlanungsabschnitt = idPlan;
			kopie.idSchueler = anlage.idSchueler;
			kopie.idJahrgang = anlage.idJahrgang;
			final UvKlasse ziel = zielklassen.get(anlage.idSchueler);
			kopie.idKlasse = (ziel == null) ? null : ziel.id;
			return kopie;
		}).toList();
		final var patches = auftrag.aenderungen.stream().map(patch -> {
			final var kopie = new UvPlanungsabschnittSchuelerPatchRequest();
			kopie.idPlanungsabschnitt = idPlan;
			kopie.idSchueler = patch.idSchueler;
			kopie.idJahrgang = patch.idJahrgang;
			if (patch.idKlasse.isPresent()) {
				final UvKlasse ziel = zielklassen.get(patch.idSchueler);
				kopie.idKlasse = JsonNullable.of((ziel == null) ? null : ziel.id);
			}
			return kopie;
		}).toList();

		result.planungsabschnittschueler.addAll(planungsabschnittSchuelerService.createMultiple(anlagen));
		result.planungsabschnittschueler.addAll(planungsabschnittSchuelerService.patchMultiple(patches));
		result.schuelergruppenschueler.addAll(aenderungen.unveraendert());
		result.schuelergruppenschueler.addAll(schuelergruppeSchuelerService.createMultiple(aenderungen.anlagen()));
	}

	/*
	 * Weist leere Aufträge und mehrfach angegebene Schüler zurück. Prüft die zu entfernenden Zuordnungen im Zielplan
	 * sowie die Verfügbarkeit der Schüler und Jahrgänge für Anlagen und Änderungen.
	 */
	private void pruefeSchuelerUndJahrgaenge(final UvSchuelerSyncRequest auftrag, final List<UvSchuelerSyncZielzuordnung> zuordnungen,
			final Map<Long, DTOUvPlanungsabschnittSchueler> schuelerById) {
		final Set<Long> schuelerIds = new HashSet<>();
		final Set<Long> jahrgangIds = new HashSet<>();
		for (final UvSchuelerSyncZielzuordnung eintrag : zuordnungen) {
			if (!schuelerIds.add(eintrag.idSchueler)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Ein Schüler wurde mehrfach ausgewählt.");
			}
			jahrgangIds.add(eintrag.idJahrgang);
		}
		final Set<Long> entfernteIds = new HashSet<>();
		for (final long idSchueler : auftrag.idsZuEntfernen) {
			if (schuelerIds.contains(idSchueler) || !entfernteIds.add(idSchueler)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Ein Schüler wurde mehrfach ausgewählt.");
			}
			if (!schuelerById.containsKey(idSchueler)) {
				throw new ApiOperationException(Status.CONFLICT, "Eine zu entfernende Schülerzuordnung fehlt. Bitte die Vorschau neu laden.");
			}
		}
		if (schuelerIds.isEmpty()) {
			if (entfernteIds.isEmpty()) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Es wurden keine Änderungen ausgewählt.");
			}
			return;
		}
		final long verfuegbareSchueler = schuelerRepository.getSchuelerByIds(schuelerIds).stream()
				.filter(person -> !Boolean.TRUE.equals(person.hatLoeschvermerk)).count();
		if (verfuegbareSchueler != schuelerIds.size()) {
			throw new ApiOperationException(Status.CONFLICT, "Mindestens ein Schüler ist nicht mehr vorhanden. Bitte die Vorschau neu laden.");
		}
		for (final var klasse : auftrag.neueKlassen) {
			final var erlaubt = new HashSet<>(klasse.idsJahrgaengeErlaubt);
			if (erlaubt.size() != klasse.idsJahrgaengeErlaubt.size()) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Ein Jahrgang wurde für eine neue Zielklasse mehrfach angegeben.");
			}
			jahrgangIds.addAll(erlaubt);
		}
		if (!jahrgangRepository.findMapByIds(jahrgangIds).keySet().containsAll(jahrgangIds)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Mindestens ein Zieljahrgang ist ungültig.");
		}
	}

	/*
	 * Prüft bei bestehenden Zielklassen, ob ihre Schülergruppe den Zieljahrgang zulässt.
	 * Sammelt für jede neue Klasse die Jahrgänge der ihr zugeordneten Schüler.
	 */
	private static Map<Long, Set<Long>> pruefeZielklassen(final List<UvSchuelerSyncZielzuordnung> zuordnungen,
			final Map<Long, UvKlasse> klassenById, final Map<Long, UvSchuelergruppe> gruppenById) {
		final Map<Long, Set<Long>> jahrgaengeByReferenz = new LinkedHashMap<>();
		for (final UvSchuelerSyncZielzuordnung eintrag : zuordnungen) {
			if ((eintrag.idKlasse != null) && (eintrag.idKlasse < 0)) {
				jahrgaengeByReferenz.computeIfAbsent(eintrag.idKlasse, referenz -> new LinkedHashSet<>()).add(eintrag.idJahrgang);
			} else if (eintrag.idKlasse != null) {
				final UvKlasse klasse = klassenById.get(eintrag.idKlasse);
				final UvSchuelergruppe gruppe = (klasse == null) ? null : gruppenById.get(klasse.idSchuelergruppe);
				if (gruppe == null) {
					throw new ApiOperationException(Status.CONFLICT, "Eine Zielklasse ist im UV-Zielplan nicht mehr verfügbar. Bitte die Vorschau neu laden.");
				}
				if (!UvManager.istJahrgangInSchuelergruppeZulaessig(gruppe.idsJahrgaengeErlaubt, eintrag.idJahrgang)) {
					throw new ApiOperationException(Status.CONFLICT, "Eine Zielklasse ist für den ausgewählten Jahrgang nicht verfügbar.");
				}
			}
		}
		return jahrgaengeByReferenz;
	}

	/*
	 * Erstellt den Anlageauftrag für eine Klasse und ihre Schülergruppe. Leitet die Parallelität aus dem Kürzel ab,
	 * übernimmt verfügbare Stammdaten aus der Vorlage und setzt die erlaubten Jahrgänge der Gruppe.
	 */
	private static UvKlasseAnlageRequest neueKlasse(final long idPlanungsabschnitt, final UvSchuelerSyncKlassenanlage anlage,
			final DTOKlassen vorlage) {
		final UvKlasse klasse = new UvKlasse();
		klasse.idPlanungsabschnitt = idPlanungsabschnitt;
		klasse.idSchuljahresabschnitt = anlage.idSchuljahresabschnitt;
		klasse.kuerzel = anlage.kuerzel;
		klasse.bezeichnung = anlage.kuerzel;
		final int letzteStelle = klasse.kuerzel.length() - 1;
		if ((letzteStelle > 0) && Character.isLetter(klasse.kuerzel.charAt(letzteStelle))) {
			klasse.parallelitaet = klasse.kuerzel.substring(letzteStelle);
		}

		if (vorlage != null) {
			if (klasse.kuerzel.equals(vorlage.Klasse)) {
				klasse.bezeichnung = vorlage.Bezeichnung;
			}
			klasse.orgFormKrz = vorlage.OrgFormKrz;
			klasse.idFachklasse = vorlage.Fachklasse_ID;
			klasse.asdSchulformNr = vorlage.ASDSchulformNr;
		}

		final UvSchuelergruppeCreateRequest gruppe = new UvSchuelergruppeCreateRequest();
		gruppe.idPlanungsabschnitt = idPlanungsabschnitt;
		gruppe.bezeichnung = "Klasse " + klasse.kuerzel;
		gruppe.idsJahrgaengeErlaubt.addAll(anlage.idsJahrgaengeErlaubt);

		final UvKlasseAnlageRequest request = new UvKlasseAnlageRequest();
		request.klasse = klasse;
		request.schuelergruppe = gruppe;
		return request;
	}

}
