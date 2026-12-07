package de.svws_nrw.service.schueler.abitur;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.types.gost.GostBesondereLernleistung;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft die Abiturdaten vor dem Speichern: die Wertebereiche, die von der Schulform abhängen, die Verweise auf andere Daten und
 * die Anforderungen der Statistik. Die Ergebnisse werden nicht nachgerechnet.
 */
final class SchuelerAbiturValidator {

	/** An Waldorfschulen umfasst die Abiturprüfung acht Fächer mit bis zu 900 Punkten, einen Block I gibt es dort nicht. */
	private static final Set<Schulform> SCHULFORMEN_WALDORF = Set.of(Schulform.FW, Schulform.WF);

	/** Die Schulformen, für die der Katalog der Fächer kaum Einträge enthält. */
	private static final Set<Schulform> SCHULFORMEN_OHNE_FACHKATALOG = Set.of(Schulform.FW, Schulform.WF, Schulform.HI);

	private final SchuelerAbiturRepositories repos;

	/**
	 * Erstellt einen neuen Validator.
	 *
	 * @param repos   die benötigten Repositories
	 */
	SchuelerAbiturValidator(final SchuelerAbiturRepositories repos) {
		this.repos = repos;
	}

	/**
	 * Prüft die vollständigen Abiturdaten eines Schülers.
	 *
	 * @param request   der Request
	 * @param daten     die gespeicherten Daten zu dem Request
	 */
	void validate(final SchuelerAbiturPutRequest request, final SchuelerAbiturImportdaten daten) {
		validateSchuljahresabschnitt(request.idSchuljahresabschnitt);
		validateBlock2PunktSumme(request.block2PunktSumme);
		final int maxPunkte = getMaxBlock2Punkte(request.faecher.stream().anyMatch(f -> (f.abiturFach != null) && (f.abiturFach == 5)),
				GostBesondereLernleistung.fromKuerzel(request.besondereLernleistungArt));
		final Set<Long> idsFaecher = new HashSet<>();
		for (final SchuelerAbiturFachPutRequest fach : request.faecher) {
			check(idsFaecher.add(fach.idFach), "Das Fach mit der ID %d ist mehrfach angegeben.", fach.idFach);
			final DTOFach dtoFach = daten.faecher().get(fach.idFach);
			check(dtoFach != null, "Ein Fach mit der ID %d existiert nicht.", fach.idFach);
			validateAbiturFach(fach.abiturFach, dtoFach, request.idSchuljahresabschnitt);
			validateBlock2Punkte(fach.block2PunkteZwischenstand, maxPunkte);
			validateBlock2Punkte(fach.block2Punkte, maxPunkte);
			validateKurs(fach.idKurs, daten.idsKurse()::contains);
			validateFachlehrer(fach.idFachlehrer, daten.idsLehrer()::contains);
			validateHalbjahre(fach.halbjahre);
		}
		validatePruefungsfaecher(request.faecher.stream().map(f -> f.abiturFach).filter(n -> n != null).sorted().toList());
	}

	/**
	 * Prüft die zu ändernden Abiturdaten zu einem Fach. Die Nummerierung der Abiturfächer darf dabei vorübergehend Lücken haben, damit
	 * sich Abiturfächer nacheinander tauschen lassen.
	 *
	 * @param request   der Request
	 * @param fach      die bisherigen Abiturdaten zu dem Fach
	 * @param faecher   die Abiturdaten zu allen Fächern des Schülers
	 * @param abitur    die Abiturdaten des Schülers oder null
	 */
	void validate(final SchuelerAbiturFachPatchRequest request, final DTOSchuelerAbiturFach fach, final List<DTOSchuelerAbiturFach> faecher,
			final DTOSchuelerAbitur abitur) {
		request.abiturFach.ifPresent(nummer -> {
			validateAbiturFach(nummer, repos.faecher().getById(fach.Fach_ID), (abitur == null) ? null : abitur.Schuljahresabschnitts_ID);
			check((nummer == null) || faecher.stream().noneMatch(f -> (f != fach) && nummer.equals(f.AbiturFach)),
					"Die Nummer %d ist bereits einem anderen Abiturfach zugeordnet.", nummer);
		});
		final Integer abiturFach = request.abiturFach.isPresent() ? request.abiturFach.get() : fach.AbiturFach;
		final int maxPunkte = getMaxBlock2Punkte(Integer.valueOf(5).equals(abiturFach)
				|| faecher.stream().anyMatch(f -> (f != fach) && Integer.valueOf(5).equals(f.AbiturFach)),
				(abitur == null) ? null : abitur.BesondereLernleistungArt);
		request.block2PunkteZwischenstand.ifPresent(punkte -> validateBlock2Punkte(punkte, maxPunkte));
		request.block2Punkte.ifPresent(punkte -> validateBlock2Punkte(punkte, maxPunkte));
		request.idKurs.ifPresent(id -> validateKurs(id, i -> repos.kurse().findById(i).isPresent()));
		request.idFachlehrer.ifPresent(id -> validateFachlehrer(id, repos.lehrer()::existsById));
		request.halbjahre.ifPresent(SchuelerAbiturValidator::validateHalbjahre);
	}

	private static void validatePruefungsfaecher(final List<Integer> nummern) {
		check(nummern.size() >= 4, "Es müssen mindestens vier Abiturfächer angegeben sein.");
		for (int i = 0; i < nummern.size(); i++) {
			check(nummern.get(i) == (i + 1), "Die Abiturfächer müssen eindeutig und lückenlos ab 1 nummeriert sein.");
		}
	}

	/**
	 * Prüft den Schuljahresabschnitt der Abiturprüfung. Außerhalb des Weiterbildungskollegs findet sie im zweiten Abschnitt statt, nur
	 * dieser wird von der Statistik berücksichtigt.
	 *
	 * @param id   die ID des Schuljahresabschnitts
	 */
	void validateSchuljahresabschnitt(final Long id) {
		final Benutzer benutzer = repos.benutzer().getAktuellerBenutzer();
		final Schuljahresabschnitt abschnitt = benutzer.schuleGetAbschnittById(id);
		check(abschnitt != null, "Ein Schuljahresabschnitt mit der ID %d existiert nicht.", id);
		check((abschnitt.abschnitt == 2) || (benutzer.schuleGetSchulform() == Schulform.WB),
				"Die Abiturprüfung muss dem zweiten Abschnitt eines Schuljahres zugeordnet sein.");
	}

	/**
	 * Prüft die Punktsumme aus den Abiturprüfungen.
	 *
	 * @param punkte   die Punktsumme oder null
	 */
	void validateBlock2PunktSumme(final Integer punkte) {
		check((punkte == null) || (punkte <= (istWaldorf() ? 900 : 300)), "Die Punktsumme %d ist in Block II nicht zulässig.", punkte);
	}

	/**
	 * Bestimmt die Höchstpunktzahl in einem Abiturfach. Außerhalb der Waldorfschulen zählen vier Prüfungen fünffach. Kommt ein
	 * fünftes Abiturfach oder eine besondere Lernleistung hinzu, so zählen alle Prüfungen vierfach.
	 *
	 * @param hatFuenftesFach   gibt an, ob es ein fünftes Abiturfach gibt
	 * @param bll               die Art der besonderen Lernleistung oder null
	 *
	 * @return die Höchstpunktzahl
	 */
	private int getMaxBlock2Punkte(final boolean hatFuenftesFach, final GostBesondereLernleistung bll) {
		if (istWaldorf()) {
			return 195;
		}
		final boolean hatFuenfPruefungen = hatFuenftesFach || ((bll != null) && (bll != GostBesondereLernleistung.KEINE));
		return hatFuenfPruefungen ? 60 : 75;
	}

	private static void validateBlock2Punkte(final Integer punkte, final int maxPunkte) {
		check((punkte == null) || (punkte <= maxPunkte), "Die Punktzahl %d ist in einem Abiturfach nicht zulässig, höchstens %d.", punkte, maxPunkte);
	}

	/**
	 * Prüft die Nummer des Abiturfaches und für die Statistik auch das Fach. Dessen Statistik-Kürzel muss im Schuljahr der Abiturprüfung
	 * gültig und bei der Schulform zulässig sein. Bei Waldorfschulen und der Hiberniaschule wird die Schulform nicht geprüft, weil der
	 * Katalog für sie kaum Fächer vorsieht. Ist kein Schuljahresabschnitt gespeichert, so muss das Kürzel nur bekannt sein.
	 *
	 * @param nummer        die Nummer des Abiturfaches oder null
	 * @param dtoFach       das Fach
	 * @param idAbschnitt   die ID des Schuljahresabschnitts der Abiturprüfung oder null
	 */
	private void validateAbiturFach(final Integer nummer, final DTOFach dtoFach, final Long idAbschnitt) {
		if (nummer == null) {
			return;
		}
		check((nummer <= 5) || istWaldorf(), "Die Nummer %d ist für ein Abiturfach nicht zulässig.", nummer);
		final String kuerzel = dtoFach.StatistikKuerzel;
		check(kuerzel != null, "Das Abiturfach mit der ID %d hat kein Statistik-Kürzel.", dtoFach.ID);
		final Fach fach = Fach.data().getWertBySchluessel(kuerzel);
		check(fach != null, "Das Statistik-Kürzel %s des Abiturfaches mit der ID %d ist unbekannt.", kuerzel, dtoFach.ID);
		if (idAbschnitt == null) {
			return;
		}
		final Benutzer benutzer = repos.benutzer().getAktuellerBenutzer();
		final int schuljahr = benutzer.schuleGetAbschnittById(idAbschnitt).schuljahr;
		check(Fach.data().getEintragBySchuljahrUndSchluessel(schuljahr, kuerzel) != null,
				"Das Statistik-Kürzel %s des Abiturfaches mit der ID %d ist im Schuljahr %d nicht gültig.", kuerzel, dtoFach.ID, schuljahr);
		final Schulform schulform = benutzer.schuleGetSchulform();
		check(SCHULFORMEN_OHNE_FACHKATALOG.contains(schulform) || Fach.data().hatSchulform(schuljahr, schulform, fach),
				"Das Statistik-Kürzel %s des Abiturfaches mit der ID %d ist bei der Schulform nicht zulässig.", kuerzel, dtoFach.ID);
	}

	private static void validateKurs(final Long id, final Predicate<Long> existiert) {
		check((id == null) || existiert.test(id), "Ein Kurs mit der ID %d existiert nicht.", id);
	}

	private static void validateFachlehrer(final Long id, final Predicate<Long> existiert) {
		check((id == null) || existiert.test(id), "Ein Lehrer mit der ID %d existiert nicht.", id);
	}

	/**
	 * Prüft die belegten Halbjahre eines Faches.
	 *
	 * @param halbjahre   die Halbjahre
	 */
	private static void validateHalbjahre(final List<SchuelerAbiturFachHalbjahrRequest> halbjahre) {
		final Set<String> kuerzel = new HashSet<>();
		for (final SchuelerAbiturFachHalbjahrRequest halbjahr : halbjahre) {
			check(kuerzel.add(halbjahr.halbjahr), "Das Halbjahr %s ist bei einem Fach mehrfach angegeben.", halbjahr.halbjahr);
			check(!halbjahr.halbjahr.startsWith("EF") || ((halbjahr.wochenstunden == null) && (halbjahr.markierung == null)),
					"Wochenstunden und Markierung sind nur in der Qualifikationsphase zulässig.");
		}
	}

	private boolean istWaldorf() {
		return SCHULFORMEN_WALDORF.contains(repos.benutzer().getAktuellerBenutzer().schuleGetSchulform());
	}

	private static void check(final boolean gueltig, final String meldung, final Object... args) {
		if (!gueltig) {
			throw new ApiOperationException(Status.BAD_REQUEST, meldung.formatted(args));
		}
	}

}
