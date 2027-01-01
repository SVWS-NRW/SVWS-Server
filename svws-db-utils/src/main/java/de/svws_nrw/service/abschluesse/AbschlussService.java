package de.svws_nrw.service.abschluesse;

import static de.svws_nrw.data.TransactionSupport.transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.abschluss.gy.GYAbschlussManager;
import de.svws_nrw.core.abschluss.hs.HSAbschlussManager;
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

	/** Die Prüfungsordnung am Gymnasium, wie sie bei dem Lernabschnitt gespeichert wird */
	private static final String PRUEFORDNUNG_GYMNASIUM = "GY/APO-SI05/5-10";

	/** Die Prüfungsordnung der Hauptschule bis zur Klasse 9 */
	private static final String PRUEFORDNUNG_HAUPTSCHULE = "H/APO-SI05/5-9";

	/** Die Prüfungsordnung der Hauptschule in der Klasse 10 Typ A */
	private static final String PRUEFORDNUNG_HAUPTSCHULE_10A = "H/APO-SI05/10A";

	/** Die Prüfungsordnung der Hauptschule in der Klasse 10 Typ B */
	private static final String PRUEFORDNUNG_HAUPTSCHULE_10B = "H/APO-SI05/10B";

	/** Die Angabe zu dem ESA am Gymnasium, wenn dieser am Ende der Klasse 9 ohne die Versetzung erworben wurde */
	private static final String ESA_GYMNASIUM_OHNE_VERSETZUNG = "GY/APO-SI05/ESA_OV";

	/** Die Jahrgänge der gymnasialen Oberstufe, für welche die APO-S I nicht gilt */
	private static final Set<String> JAHRGAENGE_GYMNASIALE_OBERSTUFE = Set.of("EF", "Q1", "Q2", "11", "12", "13");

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


	private static String toApiPruefOrdnungSek1(final Schulform schulform, final String val) {
		final var pruefOrdnungen = switch (schulform) {
			case H -> List.of(PRUEFORDNUNG_HAUPTSCHULE, PRUEFORDNUNG_HAUPTSCHULE_10A, PRUEFORDNUNG_HAUPTSCHULE_10B);
			case GY -> List.of(PRUEFORDNUNG_GYMNASIUM);
			default -> List.of(PRUEFORDNUNG_REALSCHULE);
		};
		return ((val != null) && pruefOrdnungen.contains(val)) ? "APO-SI05" : null;
	}


	/**
	 * Bestimmt anhand der Prüfungsordnung den Typ der Klasse 10 an der Hauptschule.
	 *
	 * @param val   die Prüfungsordnung, wie sie bei dem Lernabschnitt gespeichert ist
	 *
	 * @return der Typ oder null, wenn sich aus der Prüfungsordnung keiner ergibt
	 */
	static String getTypKlasse10(final String val) {
		return switch (val) {
			case PRUEFORDNUNG_HAUPTSCHULE_10A -> HSAbschlussManager.TYP_A;
			case PRUEFORDNUNG_HAUPTSCHULE_10B -> HSAbschlussManager.TYP_B;
			case null, default -> null;
		};
	}


	/**
	 * Bestimmt die Prüfungsordnung nach der APO-S I, die bei dem Lernabschnitt zu speichern ist. An der Hauptschule gibt diese in der Klasse 10
	 * auch den Typ an, der daher bereits eingetragen sein muss.
	 *
	 * @param entity      der Lernabschnitt
	 * @param schulform   die Schulform
	 *
	 * @return die Prüfungsordnung
	 */
	private static String getPruefOrdnungSek1(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform) {
		if (schulform != Schulform.H) {
			return (schulform == Schulform.GY) ? PRUEFORDNUNG_GYMNASIUM : PRUEFORDNUNG_REALSCHULE;
		}
		if (!"10".equals(entity.ASDJahrgang)) {
			return PRUEFORDNUNG_HAUPTSCHULE;
		}
		if (getTypKlasse10(entity.PruefOrdnung) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Bei dem Lernabschnitt muss zunächst die Prüfungsordnung für die Klasse 10 Typ A oder Typ B eingetragen werden.");
		}
		return entity.PruefOrdnung;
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
	 * berücksichtigt, die in vorhandenen Daten noch vorkommen können (z.B. HA für den ESA und FOR für den MSA). An der Hauptschule wird der
	 * ESA danach unterschieden, ob er mit der Berechtigung zum Besuch der Klasse 10 Typ B verbunden ist, am Gymnasium danach, ob er mit oder
	 * ohne die Versetzung (ESA_OV) erworben wurde.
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
			case "V9(10A)_ESA", "V9(10A)", "OA10A_ESA", "OA10A", "ESA_OV", "HA_OV" -> SchulabschlussAllgemeinbildend.HA9A;
			case "ESA", "HA", "V9(10B)_ESA", "V9(10B)", "OA10B" -> SchulabschlussAllgemeinbildend.HA9;
			case "EESA", "HA10", "SI_EESA", "SI" -> SchulabschlussAllgemeinbildend.HA10;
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
	 * Erstellt die Abschlussdaten zu einem Lernabschnitt an einer Schulform, an der in der Sekundarstufe I eine Versetzung erfolgt.
	 *
	 * @param dto         der Lernabschnitt
	 * @param schulform   die Schulform
	 * @param schuljahr   das Schuljahr des Lernabschnittes
	 *
	 * @return die Abschlussdaten
	 */
	static Abschlussdaten toApiSek1(final DTOSchuelerLernabschnittsdaten dto, final Schulform schulform, final int schuljahr) {
		return toApi(dto, schulform.name(), toApiPruefOrdnungSek1(schulform, dto.PruefOrdnung), schuljahr, schuljahr);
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


	private static void validateJahrgangSek1(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform) {
		if ((schulform == Schulform.GY) && (entity.ASDJahrgang != null) && JAHRGAENGE_GYMNASIALE_OBERSTUFE.contains(entity.ASDJahrgang)) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die Gymnasiale Oberstufe wird aktuell von dieser API-Methode noch nicht unterstützt.");
		}
	}


	private Abschlussdaten getBySchulform(final DTOSchuelerLernabschnittsdaten lernabschnittsdaten) {
		final var schulformKuerzel = schuleRepository.getFirst().SchulformKuerzel;
		final var schulform = Schulform.data().getWertByKuerzelOrException(schulformKuerzel);
		final var schuljahresabschnitt = schuljahresabschnitteRepository.getById(lernabschnittsdaten.Schuljahresabschnitts_ID);
		return switch (schulform) {
			case GE, SK, PS -> toApiGesamtschule(lernabschnittsdaten, schulform, schuljahresabschnitt);
			case H, R, GY -> {
				validateJahrgangSek1(lernabschnittsdaten, schulform);
				yield toApiSek1(lernabschnittsdaten, schulform, schuljahresabschnitt.Jahr);
			}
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


	/**
	 * Bestimmt die Angabe zu einem Abschluss, wie sie bei dem Lernabschnitt gespeichert wird. An der Hauptschule gibt es für den ESA mit und
	 * ohne Berechtigung zum Besuch der Klasse 10 Typ B sowie für die beiden Typen der Klasse 10 eigene Kürzel. Am Gymnasium gibt es für den
	 * ESA, der ohne die Versetzung erworben wird, ein eigenes Kürzel.
	 *
	 * @param schulform      die Schulform
	 * @param pruefOrdnung   die Prüfungsordnung, wie sie bei dem Lernabschnitt gespeichert ist
	 * @param schuljahr      das Schuljahr
	 * @param val            die ID des Abschlusses oder null
	 *
	 * @return die Angabe oder null, wenn kein Abschluss angegeben ist oder es zu diesem keine Angabe gibt
	 */
	private static String fromApiSchulabschlussSek1(final Schulform schulform, final String pruefOrdnung, final int schuljahr, final Long val) {
		final String kuerzel = fromApiSchulabschlussAllgemeinbildend(schulform.name(), toApiPruefOrdnungSek1(schulform, pruefOrdnung), schuljahr, val);
		if (schulform == Schulform.GY) {
			return (SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(val) == SchulabschlussAllgemeinbildend.HA9A) ? ESA_GYMNASIUM_OHNE_VERSETZUNG : kuerzel;
		}
		if (schulform != Schulform.H) {
			return kuerzel;
		}
		return switch (SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(val)) {
			case HA9A -> PRUEFORDNUNG_HAUPTSCHULE_10A.equals(pruefOrdnung) ? "H/APO-SI05/OA10A_ESA" : "H/APO-SI05/V9(10A)_ESA";
			case HA9 -> PRUEFORDNUNG_HAUPTSCHULE_10B.equals(pruefOrdnung) ? "H/APO-SI05/OA10B" : "H/APO-SI05/V9(10B)_ESA";
			case HA10 -> PRUEFORDNUNG_HAUPTSCHULE_10A.equals(pruefOrdnung) ? "H/APO-SI05/SI_EESA" : kuerzel;
			case null, default -> kuerzel;
		};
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
		patchAbschluss(entity, val -> fromApiSchulabschlussAllgemeinbildend("GE", pruefOrdnung, schuljahr, val), patch);
		patchVersetzung(entity, schulform, schuljahresabschnitt.Jahr, patch);
	}


	private static void patchSek1(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform, final int schuljahr,
			final AbschlussPatchRequest patch) {
		patch.istAbschlussPrognose.ifPresent(val -> entity.AbschlIstPrognose = val);
		patch.pruefungsordnung.ifPresent(val -> {
			if (!"APO-SI05".equals(val)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Die Prüfungsordnung wird aktuell für diese Schulform nicht unterstützt.");
			}
			entity.PruefOrdnung = getPruefOrdnungSek1(entity, schulform);
		});
		patch.idAbschluss.ifPresent(val -> validateAbschlussSek1(entity, schulform, entity.Abschluss, val, schuljahr));
		patch.idAbschlussQuartalsprognose.ifPresent(val -> validateAbschlussSek1(entity, schulform, entity.PrognoseAbschluss, val, schuljahr));
		patch.idAbschlussBerufsbildend.ifPresent(val -> {
			if (val != null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "An der Schulform %s kann kein berufsbildender Abschluss erworben werden.".formatted(schulform.name()));
			}
			entity.Abschluss_B = null;
		});
		patchAbschluss(entity, val -> fromApiSchulabschlussSek1(schulform, entity.PruefOrdnung, schuljahr, val), patch);
		patchVersetzung(entity, schulform, schuljahr, patch);
	}


	/**
	 * Prüft, ob der Abschluss in dem Jahrgang des Lernabschnittes an der Schulform erworben werden kann. Ein bereits eingetragener
	 * Abschluss bleibt gültig.
	 *
	 * @param entity        der Lernabschnitt
	 * @param schulform     die Schulform
	 * @param bisher        die bisherige Angabe zu dem Abschluss in dem Lernabschnitt
	 * @param idAbschluss   die ID des neuen Abschlusses oder null, wenn der Abschluss entfernt wird
	 * @param schuljahr     das Schuljahr des Lernabschnittes
	 */
	private static void validateAbschlussSek1(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform, final String bisher,
			final Long idAbschluss, final int schuljahr) {
		if (idAbschluss == null) {
			return;
		}
		final String pruefungsordnung = toApiPruefOrdnungSek1(schulform, entity.PruefOrdnung);
		if (pruefungsordnung == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Ein Abschluss kann nur zusammen mit einer gültigen Prüfungsordnung angegeben werden.");
		}
		if (idAbschluss.equals(toApiSchulabschlussAllgemeinbildend(schulform.name(), pruefungsordnung, schuljahr, bisher))) {
			return;
		}
		// Ein neuer Abschluss setzt an der Hauptschule in der Klasse 10 die Angabe des Typs voraus
		getPruefOrdnungSek1(entity, schulform);
		final var abschluss = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(idAbschluss);
		final var abschluesse = switch (schulform) {
			case H -> HSAbschlussManager.getAbschluesse(entity.ASDJahrgang, getTypKlasse10(entity.PruefOrdnung));
			case GY -> GYAbschlussManager.getAbschluesse(entity.ASDJahrgang);
			default -> RSAbschlussManager.getAbschluesse(entity.ASDJahrgang, entity.Schulgliederung);
		};
		final boolean istZulaessig = abschluesse.contains(abschluss);
		if (!istZulaessig || !idAbschluss.equals(SchulabschlussAllgemeinbildend.data().getIDByWertAndSchuljahr(abschluss, schuljahr))) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Der Abschluss mit der ID %d kann im Schuljahr %d im Jahrgang %s an der Schulform %s nicht erworben werden."
							.formatted(idAbschluss, schuljahr, entity.ASDJahrgang, schulform.name()));
		}
	}


	private static void patchAbschluss(final DTOSchuelerLernabschnittsdaten entity, final Function<Long, String> fromApiAbschluss,
			final AbschlussPatchRequest patch) {
		patch.idAbschluss.ifPresent(val -> entity.Abschluss = fromApiAbschluss.apply(val));
		patch.idAbschlussart.ifPresent(val -> entity.AbschlussArt = (val == null) ? null : val.intValue());
		patch.textErgebnisPruefungsalgorithmus.ifPresent(val -> entity.PruefAlgoErgebnis = val);
		patch.idAbschlussQuartalsprognose.ifPresent(val -> entity.PrognoseAbschluss = fromApiAbschluss.apply(val));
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
	 * Überträgt die Ergebnisse einer Abschlussberechnung nach der APO-S I in den Lernabschnitt. Der Versetzungsvermerk wird nur
	 * verändert, wenn die Berechnung einen neuen ergeben hat, d.h. nicht vor dem Ende des Schuljahres.
	 *
	 * @param entity      der Lernabschnitt
	 * @param schulform   die Schulform
	 * @param daten       die Ergebnisse
	 * @param schuljahr   das Schuljahr des Lernabschnittes
	 */
	static void applySek1(final DTOSchuelerLernabschnittsdaten entity, final Schulform schulform, final Abschlussdaten daten, final int schuljahr) {
		entity.PruefOrdnung = getPruefOrdnungSek1(entity, schulform);
		entity.Abschluss = fromApiSchulabschlussSek1(schulform, entity.PruefOrdnung, schuljahr, daten.idAbschluss);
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
			case H, R, GY -> {
				validateJahrgangSek1(entity, schulform);
				patchSek1(entity, schulform, schuljahresabschnitt.Jahr, patch);
				yield toApiSek1(entity, schulform, schuljahresabschnitt.Jahr);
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
