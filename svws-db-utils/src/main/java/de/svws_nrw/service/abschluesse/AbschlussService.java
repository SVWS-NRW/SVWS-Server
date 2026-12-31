package de.svws_nrw.service.abschluesse;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.Arrays;
import java.util.List;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.abschluss.rs.RSAbschlussManager;
import de.svws_nrw.core.data.abschluss.Abschlussdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;


/**
 * Ein Service für den Zugriff auf die Abschlüsse
 */
public final class AbschlussService {

	/** Die Prüfungsordnung der Realschule, wie sie bei den Lernabschnitten gespeichert wird */
	private static final String PRUEFORDNUNG_REALSCHULE = "R/APO-SI05/5-10";

	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final EigeneSchuleRepository schuleRepository;
	private final SchuelerLernabschnittRepository schuelerLernabschnittRepository;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param schuljahresabschnitteRepository   das Repository für die Schuljahresabschnitte
	 * @param schuleRepository                  das Repository für die Informationen zur Schule
	 * @param schuelerLernabschnittRepository   das Repository für die Schülerlernabschnitte
	 * @param benutzerKompetenzService          der Service für die Prüfung der Benutzerkompetenzen
	 */
	public AbschlussService(final SchuljahresabschnitteRepository schuljahresabschnitteRepository,
			final EigeneSchuleRepository schuleRepository,
			final SchuelerLernabschnittRepository schuelerLernabschnittRepository,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.schuljahresabschnitteRepository = schuljahresabschnitteRepository;
		this.schuleRepository = schuleRepository;
		this.schuelerLernabschnittRepository = schuelerLernabschnittRepository;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}


	private static String toApiPruefOrdnungGesamtschule(final String val) {
		if (val == null) {
			return null;
		}
		return switch (val) {
			case "GE/APO-SI05/5-10" -> "APO-SI05";
			case "GE/APO-SI20/5-10" -> "APO-SI20";
			default -> null;
		};
	}


	private static String toApiPruefOrdnungRealschule(final String val) {
		return PRUEFORDNUNG_REALSCHULE.equals(val) ? "APO-SI05" : null;
	}


	private static Long toApiSchulabschlussAllgemeinbildend(final String praefix, final String pruefungsOrdnung, final int schuljahr,
			final String val) {
		if ((pruefungsOrdnung == null) || (val == null)) {
			return null;
		}
		final String[] tmp = val.split("/");
		if ((tmp.length != 3) || (!praefix.equals(tmp[0]))) {
			return null;
		}
		return SchulabschlussAllgemeinbildend.data().getIDByWertAndSchuljahr(getSchulabschlussAllgemeinbildend(val), schuljahr);
	}


	/**
	 * Bestimmt den Abschluss aus der Angabe in einem Lernabschnitt, z.B. R/APO-SI05/ESA. Dabei werden auch die älteren Kürzel
	 * berücksichtigt, die in vorhandenen Daten noch vorkommen können (z.B. HA für den ESA und FOR für den MSA).
	 *
	 * @param val   die Angabe in dem Lernabschnitt
	 *
	 * @return der Abschluss oder null, wenn keiner angegeben oder dieser nicht bekannt ist
	 */
	static SchulabschlussAllgemeinbildend getSchulabschlussAllgemeinbildend(final String val) {
		if (val == null) {
			return null;
		}
		return switch (val.substring(val.lastIndexOf('/') + 1)) {
			case "OA" -> SchulabschlussAllgemeinbildend.OA;
			case "ESA", "HA" -> SchulabschlussAllgemeinbildend.HA9;
			case "EESA", "HA10" -> SchulabschlussAllgemeinbildend.HA10;
			case "MSA", "FOR" -> SchulabschlussAllgemeinbildend.MSA;
			case "MSAQ-E", "FORQ-E" -> SchulabschlussAllgemeinbildend.MSA_Q;
			case "MSAQ-Q", "FORQ-Q" -> SchulabschlussAllgemeinbildend.MSA_Q1;
			default -> null;
		};
	}

	private static Abschlussdaten toApiGesamtschule(final DTOSchuelerLernabschnittsdaten dto, final Schulform schulform,
			final DTOSchuljahresabschnitte schuljahresabschnitt) {
		// Bestimme den Jahrgang des Lernabschnittes
		final var jahrgang = Jahrgaenge.data().getBySchuljahrAndSchulformAndSchluessel(schuljahresabschnitt.Jahr, schulform, dto.ASDJahrgang);
		if (jahrgang == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Jahrgang, welcher sich aus den Daten des Schülerlernabschnittes ergibt ist nicht gültig (%s).".formatted(dto.ASDJahrgang));
		}

		// Für die Oberstufe wird die Schnittstelle aktuell noch nicht unterstützt
		if (jahrgang.istGymOb()) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Gymnasiale Oberstufe an der Gesamtschule wird aktuell von dieser API-Methode noch nicht unterstützt.");
		}

		// Bestimme das Schuljahr des Abschlusses. Eine Prognose im neunten Jahrgang bezieht sich auf das Ende des zehnten Jahrgangs
		final int abschlussSchuljahr = switch (jahrgang) {
			case JAHRGANG_09 -> Boolean.TRUE.equals(dto.AbschlIstPrognose) ? (schuljahresabschnitt.Jahr + 1) : schuljahresabschnitt.Jahr;
			case JAHRGANG_10 -> schuljahresabschnitt.Jahr + 0;
			default -> throw new ApiOperationException(Status.BAD_REQUEST, "Für den Jahrgang wird die Abschlussberechnung aktuell nicht unterstützt.");
		};

		return toApi(dto, "GE", toApiPruefOrdnungGesamtschule(dto.PruefOrdnung), abschlussSchuljahr, schuljahresabschnitt.Jahr);
	}


	/**
	 * Erstellt die Abschlussdaten zu einem Lernabschnitt an einer Realschule.
	 *
	 * @param dto         der Lernabschnitt
	 * @param schuljahr   das Schuljahr des Lernabschnittes
	 *
	 * @return die Abschlussdaten
	 */
	static Abschlussdaten toApiRealschule(final DTOSchuelerLernabschnittsdaten dto, final int schuljahr) {
		return toApi(dto, "R", toApiPruefOrdnungRealschule(dto.PruefOrdnung), schuljahr, schuljahr);
	}


	private static Abschlussdaten toApi(final DTOSchuelerLernabschnittsdaten dto, final String praefix, final String pruefungsordnung,
			final int abschlussSchuljahr, final int schuljahr) {
		final var daten = new Abschlussdaten();
		daten.idLernabschnitt = dto.ID;
		daten.idSchueler = dto.Schueler_ID;
		daten.pruefungsordnung = pruefungsordnung;
		daten.idAbschluss = toApiSchulabschlussAllgemeinbildend(praefix, pruefungsordnung, abschlussSchuljahr, dto.Abschluss);
		daten.kuerzelAbschlussNichtZugeordnet = ((daten.idAbschluss != null) || (dto.Abschluss == null) || dto.Abschluss.isBlank()) ? null : dto.Abschluss;
		daten.idAbschlussQuartalsprognose = toApiSchulabschlussAllgemeinbildend(praefix, pruefungsordnung, abschlussSchuljahr, dto.PrognoseAbschluss);
		daten.idAbschlussBerufsbildend = null;
		daten.istAbschlussPrognose = (dto.AbschlIstPrognose != null) && dto.AbschlIstPrognose;
		daten.idAbschlussart = (dto.AbschlussArt == null) ? null : dto.AbschlussArt.longValue();
		final var vermerk = (dto.VersetzungKrz == null) ? null : Versetzungsvermerk.data().getWertByKuerzel(dto.VersetzungKrz);
		daten.idVersetzungsvermerk = ((vermerk == null) || (vermerk.daten(schuljahr) == null)) ? null : vermerk.daten(schuljahr).id;
		if (dto.MoeglNPFaecher != null) {
			daten.npFaecher.addAll(Arrays.stream(dto.MoeglNPFaecher.split(",")).map(String::trim).filter(f -> !f.isEmpty()).toList());
		}
		daten.textErgebnisPruefungsalgorithmus = dto.PruefAlgoErgebnis;
		daten.textErgebniseQuartalsprognose = dto.PrognoseLog;
		return daten;
	}


	private Abschlussdaten getBySchulform(final DTOSchuelerLernabschnittsdaten lernabschnittsdaten) {
		final var schulformKuerzel = schuleRepository.getFirst().SchulformKuerzel;
		final var schulform = Schulform.data().getWertByKuerzelOrException(schulformKuerzel);
		final var schuljahresabschnitt = schuljahresabschnitteRepository.getById(lernabschnittsdaten.Schuljahresabschnitts_ID);
		return switch (schulform) {
			case GE, SK, PS -> toApiGesamtschule(lernabschnittsdaten, schulform, schuljahresabschnitt);
			case R -> toApiRealschule(lernabschnittsdaten, schuljahresabschnitt.Jahr);
			default -> throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Schulform %s wird aktuell von der API noch nicht unterstützt.".formatted(schulformKuerzel));
		};
	}



	/**
	 * Ermittelt die Abschlussinformationen für den angegebenen Lernabschnitt
	 *
	 * @param idLernabschnitt   die ID des Schülerlernabschnittes
	 *
	 * @return die Abschlussinformationen
	 */
	public Abschlussdaten getByIdLernabschnitt(final long idLernabschnitt) {
		final var lernabschnittsdaten = schuelerLernabschnittRepository.findById(idLernabschnitt).orElseThrow(
				() -> new ApiOperationException(Status.BAD_REQUEST, "Es konnte kein Lernabschnitt mit der ID %d gefunden werden.".formatted(idLernabschnitt)));
		return getBySchulform(lernabschnittsdaten);
	}


	/**
	 * Ermittelt die Abschlussinformationen für den angebenen Schüler in dem angegebenen Schuljahrsabschnitt
	 *
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Abschlussinformationen
	 */
	public Abschlussdaten getByIdSchuelerAndIdSchuljahresabschnitt(final long idSchueler, final long idSchuljahresabschnitt) {
		final var mapLernabschnitte = schuelerLernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(idSchueler), idSchuljahresabschnitt);
		if (mapLernabschnitte.size() != 1) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Es konnte kein Lernabschnitt für den Schüler mit der ID %d und den Schuljahresabschnitt mir der ID %d gefunden werden."
							.formatted(idSchueler, idSchuljahresabschnitt));
		}
		return getBySchulform(mapLernabschnitte.values().iterator().next());
	}


	private static String fromApiSchulabschlussAllgemeinbildend(final String praefix, final String pruefungsOrdnung, final int schuljahr,
			final Long val) {
		if (val ==  null) {
			return null;
		}
		final StringBuilder sb = new StringBuilder(praefix).append("/");
		if ("APO-SI05".equals(pruefungsOrdnung)) {
			sb.append("APO-SI05");
		} else if ("APO-SI20".equals(pruefungsOrdnung)) {
			sb.append("APO-SI20");
		} else {
			return null;
		}
		final var katalog = SchulabschlussAllgemeinbildend.data();
		if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.OA, schuljahr))) {
			sb.append("/OA");
		} else if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.HA9, schuljahr))) {
			sb.append("/ESA");
		} else if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.HA10, schuljahr))) {
			sb.append("/EESA");
		} else if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.MSA, schuljahr))) {
			sb.append("/MSA");
		} else if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.MSA_Q, schuljahr))) {
			sb.append("/MSAQ-E");
		} else if (val.equals(katalog.getIDByWertAndSchuljahr(SchulabschlussAllgemeinbildend.MSA_Q1, schuljahr))) {
			sb.append("/MSAQ-Q");
		} else {
			return null;
		}
		return sb.toString();
	}


	private static void patchGesamtschule(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform,
			final DTOSchuljahresabschnitte schuljahresabschnitt, final AbschlussPatchRequest patch) {
		// Bestimme den Jahrgang des Lernabschnittes
		final var jahrgang = Jahrgaenge.data().getBySchuljahrAndSchulformAndSchluessel(schuljahresabschnitt.Jahr, schulform, entity.ASDJahrgang);
		if (jahrgang == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Jahrgang, welcher sich aus den Daten des Schülerlernabschnittes ergibt ist nicht gültig (%s).".formatted(entity.ASDJahrgang));
		}

		// Für die Oberstufe wird die Schnittstelle aktuell noch nicht unterstützt
		if (jahrgang.istGymOb()) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Gymnasiale Oberstufe an der Gesamtschule wird aktuell von dieser API-Methode noch nicht unterstützt.");
		}

		int jahreBisAbschluss = 0;
		patch.istAbschlussPrognose.ifPresent(val -> entity.AbschlIstPrognose = val);
		if (Boolean.TRUE.equals(entity.AbschlIstPrognose)) {
			switch (jahrgang) {
				case JAHRGANG_09 -> jahreBisAbschluss++;
				case JAHRGANG_10 -> {
					/* do nothing */ }
				default -> throw new ApiOperationException(Status.BAD_REQUEST, "Für den Jahrgang wird die Abschlussberechnung aktuell nicht unterstützt.");
			}
		}
		final int schuljahr = schuljahresabschnitt.Jahr + jahreBisAbschluss;

		patch.pruefungsordnung.ifPresent(val -> {
			switch (val) {
				case "APO-SI05" -> entity.PruefOrdnung = "GE/APO-SI05/5-10";
				case "APO-SI20" -> entity.PruefOrdnung = "GE/APO-SI20/5-10";
				default -> throw new ApiOperationException(Status.BAD_REQUEST, "Die Prüfungsordnung wird aktuell für diese Schulform nicht unterstützt.");
			}
		});
		final var pruefOrdnung = toApiPruefOrdnungGesamtschule(entity.PruefOrdnung);

		patch.idAbschlussBerufsbildend.ifPresent(val -> {
			if (val != null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "An einer Gesamtschule kann kein allgemeinbildender Abschluss erworben werden.");
			}
			entity.Abschluss_B = null;
		});
		patchAbschluss(entity, "GE", pruefOrdnung, schuljahr, patch);
		patchVersetzung(entity, schulform, schuljahresabschnitt.Jahr, patch);
	}


	private static void patchRealschule(final DTOSchuelerLernabschnittsdaten entity, final int schuljahr, final AbschlussPatchRequest patch) {
		patch.istAbschlussPrognose.ifPresent(val -> entity.AbschlIstPrognose = val);
		patch.pruefungsordnung.ifPresent(val -> {
			if (!"APO-SI05".equals(val)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die Prüfungsordnung wird aktuell für diese Schulform nicht unterstützt.");
			}
			entity.PruefOrdnung = PRUEFORDNUNG_REALSCHULE;
		});
		patch.idAbschluss.ifPresent(val -> validateAbschlussRealschule(entity, entity.Abschluss, val, schuljahr));
		patch.idAbschlussQuartalsprognose.ifPresent(val -> validateAbschlussRealschule(entity, entity.PrognoseAbschluss, val, schuljahr));
		patch.idAbschlussBerufsbildend.ifPresent(val -> {
			if (val != null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "An einer Realschule kann kein berufsbildender Abschluss erworben werden.");
			}
			entity.Abschluss_B = null;
		});
		patchAbschluss(entity, "R", toApiPruefOrdnungRealschule(entity.PruefOrdnung), schuljahr, patch);
		patchVersetzung(entity, Schulform.R, schuljahr, patch);
	}


	/**
	 * Prüft, ob der Abschluss in dem Jahrgang des Lernabschnittes an der Realschule erworben werden kann. Ein bereits eingetragener
	 * Abschluss bleibt gültig.
	 *
	 * @param entity        der Lernabschnitt
	 * @param bisher        die bisherige Angabe zu dem Abschluss in dem Lernabschnitt
	 * @param idAbschluss   die ID des neuen Abschlusses oder null, wenn der Abschluss entfernt wird
	 * @param schuljahr     das Schuljahr des Lernabschnittes
	 */
	private static void validateAbschlussRealschule(final DTOSchuelerLernabschnittsdaten entity, final String bisher, final Long idAbschluss,
			final int schuljahr) {
		if (idAbschluss == null) {
			return;
		}
		final String pruefungsordnung = toApiPruefOrdnungRealschule(entity.PruefOrdnung);
		if (pruefungsordnung == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Ein Abschluss kann nur zusammen mit einer gültigen Prüfungsordnung angegeben werden.");
		}
		if (idAbschluss.equals(toApiSchulabschlussAllgemeinbildend("R", pruefungsordnung, schuljahr, bisher))) {
			return;
		}
		final var abschluss = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(idAbschluss);
		final boolean istZulaessig = RSAbschlussManager.getAbschluesse(entity.ASDJahrgang).contains(abschluss);
		if (!istZulaessig || !idAbschluss.equals(SchulabschlussAllgemeinbildend.data().getIDByWertAndSchuljahr(abschluss, schuljahr))) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Der Abschluss mit der ID %d kann im Schuljahr %d im Jahrgang %s an einer Realschule nicht erworben werden."
							.formatted(idAbschluss, schuljahr, entity.ASDJahrgang));
		}
	}


	private static void patchAbschluss(final DTOSchuelerLernabschnittsdaten entity, final String praefix, final String pruefOrdnung,
			final int schuljahr, final AbschlussPatchRequest patch) {
		patch.idAbschluss.ifPresent(val -> entity.Abschluss = fromApiSchulabschlussAllgemeinbildend(praefix, pruefOrdnung, schuljahr, val));
		patch.idAbschlussart.ifPresent(val -> entity.AbschlussArt = (val == null) ? null : val.intValue());
		patch.textErgebnisPruefungsalgorithmus.ifPresent(val -> entity.PruefAlgoErgebnis = val);
		patch.idAbschlussQuartalsprognose
				.ifPresent(val -> entity.PrognoseAbschluss = fromApiSchulabschlussAllgemeinbildend(praefix, pruefOrdnung, schuljahr, val));
		patch.textErgebniseQuartalsprognose.ifPresent(val -> entity.PrognoseLog = val);
	}


	private static void patchVersetzung(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform, final int schuljahr,
			final AbschlussPatchRequest patch) {
		patch.idVersetzungsvermerk.ifPresent(val -> {
			final var vermerk = (val == null) ? null : Versetzungsvermerk.data().getWertByIDOrNull(val);
			if ((val != null) && ((vermerk == null) || !Versetzungsvermerk.data().hatSchulform(schuljahr, schulform, vermerk))) {
				throw new ApiOperationException(Status.BAD_REQUEST,
						"Es existiert kein gültiger Versetzungsvermerk mit der ID %d im Schuljahr %d für die Schulform %s."
								.formatted(val, schuljahr, schulform.name()));
			}
			entity.VersetzungKrz = (vermerk == null) ? null : vermerk.daten(schuljahr).kuerzel;
		});
		patch.npFaecher.ifPresent(val -> {
			if ((val != null) && val.stream().anyMatch(f -> (f == null) || f.isBlank() || f.contains(","))) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Nachprüfungsfächer enthält ein ungültiges Kürzel.");
			}
			entity.MoeglNPFaecher = toNPFaecher(val);
		});
	}


	private static String toNPFaecher(final List<String> kuerzel) {
		return ((kuerzel == null) || kuerzel.isEmpty()) ? null : String.join(",", kuerzel);
	}


	/**
	 * Überträgt die Ergebnisse einer Abschlussberechnung an der Realschule in den Lernabschnitt. Der Versetzungsvermerk wird nur
	 * verändert, wenn die Berechnung einen neuen ergeben hat, d.h. nicht vor dem Ende des Schuljahres.
	 *
	 * @param entity      der Lernabschnitt
	 * @param daten       die Ergebnisse
	 * @param schuljahr   das Schuljahr des Lernabschnittes
	 */
	static void applyRealschule(final DTOSchuelerLernabschnittsdaten entity, final Abschlussdaten daten, final int schuljahr) {
		entity.PruefOrdnung = PRUEFORDNUNG_REALSCHULE;
		entity.Abschluss = fromApiSchulabschlussAllgemeinbildend("R", daten.pruefungsordnung, schuljahr, daten.idAbschluss);
		entity.AbschlussArt = (daten.idAbschlussart == null) ? null : daten.idAbschlussart.intValue();
		entity.AbschlIstPrognose = daten.istAbschlussPrognose;
		entity.PruefAlgoErgebnis = daten.textErgebnisPruefungsalgorithmus;
		entity.MoeglNPFaecher = toNPFaecher(daten.npFaecher);
		if (daten.idVersetzungsvermerk != null) {
			entity.VersetzungKrz = Versetzungsvermerk.data().getEintragByID(daten.idVersetzungsvermerk).kuerzel;
		}
	}


	/**
	 * Wendet den Patch auf den Lernabschnitt an und gibt die angepassten Abschlussinformationen zurück, damit die Schule und der
	 * Schuljahresabschnitt dafür nicht erneut aus der Datenbank geladen werden müssen.
	 *
	 * @param entity   der Lernabschnitt
	 * @param patch    der Patch
	 *
	 * @return die angepassten Abschlussinformationen
	 */
	private Abschlussdaten patchBySchulform(final DTOSchuelerLernabschnittsdaten entity, final AbschlussPatchRequest patch) {
		final var schulformKuerzel = schuleRepository.getFirst().SchulformKuerzel;
		final var schulform = Schulform.data().getWertByKuerzelOrException(schulformKuerzel);
		final var schuljahresabschnitt = schuljahresabschnitteRepository.getById(entity.Schuljahresabschnitts_ID);
		return switch (schulform) {
			case GE, SK, PS -> {
				patchGesamtschule(entity, schulform, schuljahresabschnitt, patch);
				yield toApiGesamtschule(entity, schulform, schuljahresabschnitt);
			}
			case R -> {
				patchRealschule(entity, schuljahresabschnitt.Jahr, patch);
				yield toApiRealschule(entity, schuljahresabschnitt.Jahr);
			}
			default -> throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Schulform %s wird aktuell von der API noch nicht unterstützt.".formatted(schulformKuerzel));
		};
	}


	/**
	 * Führt einen Patch auf dem Unterrichtsfach mit der angegebenen ID aus.
	 *
	 * @param idLernabschnitt   die ID des Lernabschnittes
	 * @param patch             der Patch
	 *
	 * @return die gepatchten Abschlussinformationen
	 */
	public Abschlussdaten patch(final long idLernabschnitt, final AbschlussPatchRequest patch) {
		return transactional(() -> {
			final var entity = schuelerLernabschnittRepository.findById(idLernabschnitt).orElseThrow(
					() -> new ApiOperationException(Status.BAD_REQUEST,
							"Es konnte kein Lernabschnitt mit der ID %d gefunden werden.".formatted(idLernabschnitt)));
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(entity.Klassen_ID);
			final var result = patchBySchulform(entity, patch);
			schuelerLernabschnittRepository.update(entity);
			schuelerLernabschnittRepository.flush();
			return result;
		});
	}

}
