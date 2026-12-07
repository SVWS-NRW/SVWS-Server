package de.svws_nrw.service.benutzer;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für den Zugriff und die Verwaltung der Benutzerkompetenzen des aktuellen Benutzers
 */
public class BenutzerKompetenzService {

	private final BenutzerAllgemeinRepository benutzerRepository;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param benutzerRepository   das Repository für den Zugriff auf die Benutzerdaten des angemeldeten Benutzers
	 */
	public BenutzerKompetenzService(final BenutzerAllgemeinRepository benutzerRepository) {
		this.benutzerRepository = benutzerRepository;
	}


	/**
	 * Prüft, anhand der übergebenen Kompetenzen bzw. Kompetenzmengen, ob der Benutzer ausschließlich eine funktionsbezogene
	 * Kompetenz besitzt und nicht noch zusätzlich eine übergreifendere Kompetenz.
	 *
	 * @param kompetenzFunktionsbezogen   die zu prüfenden funktionsbezogenen Kompetenzen
	 * @param kompetenzenUebergreifend    die zu prüfenden übergreifenden Kompetenzen
	 *
	 * @return <code>true</code>, wenn der Benutzer ausschließlich die funktionsbezogene Kompetenz besitzt. Ansonsten <code>false</code> wenn der Benutzer
	 *   eine übergreifende Kompetenz besitzt, bei der eine weiterführende Prüfung nicht mehr notwendig ist. <br>
	 *
	 * @throws IllegalArgumentException wenn einer der Methodenparameter fehlt.
	 */
	private boolean hatBenutzerNurFunktionsbezogeneKompetenz(final @NotNull Collection<BenutzerKompetenz> kompetenzFunktionsbezogen,
			final @NotNull Set<BenutzerKompetenz> kompetenzenUebergreifend) throws IllegalArgumentException {
		if ((kompetenzFunktionsbezogen == null) || (kompetenzenUebergreifend == null) || kompetenzenUebergreifend.isEmpty()) {
			throw new IllegalArgumentException("Die Parameter kompetenzFunktionsbezogen und kompetenzenUebergreifend dürfen nicht null oder leer sein.");
		}

		final Benutzer benutzer = benutzerRepository.getAktuellerBenutzer();
		final boolean hatUebergreifendeKompetenz = kompetenzenUebergreifend.stream().anyMatch(benutzer::hatVerwendeteKompetenz);
		if (hatUebergreifendeKompetenz) {
			return false;
		}

		for (final BenutzerKompetenz kompetenz : kompetenzFunktionsbezogen) {
			if (benutzer.hatVerwendeteKompetenz(kompetenz)) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Prüft, ob der Benutzer bei dem angegeben Abiturjahrgang als Beratungslehrer funktionsbezogene Rechte hat oder nicht.
	 *
	 * @param abijahrgang   der zu prüfende Abiturjahrgang
	 *
	 * @throws ApiOperationException   wenn der Benutzer nicht die Kompetenz für den funktionsbezogenen Zugriff auf die Daten des Abiturjahrganges hat (403 - FORBIDDEN).
	 */
	private void pruefeBeratungslehrerKompetenz(final Integer abijahrgang) throws ApiOperationException {
		if (abijahrgang == null) {
			throw new ApiOperationException(Status.FORBIDDEN,
					"Der Benutzer kann keine funktionsbezogene Kompetenz nutzen, um auf Daten zuzugreifen, die keinem Abiturjahrgang zugeordnet sind.");
		}
		final boolean hatKompetenzFuerAbijahrgang = benutzerRepository.getAktuellerBenutzer().getAbiturjahrgaenge().contains(abijahrgang);
		if (!hatKompetenzFuerAbijahrgang) {
			throw new ApiOperationException(Status.FORBIDDEN,
					"Der Benutzer hat keine funktionsbezogene Kompetenz für den Zugriff als Beratungslehrer auf den Abiturjahrgang " + abijahrgang);
		}
	}


	/**
	 * Prüft, ob der Benutzer eine allgemeine oder funktionsbezogene Kompetenz für die Laufbahnplanung
	 * bei dem Abiturjahrgangs hat. Ist dies nicht der Fall, so ist der Zugriff verboten und es wird eine
	 * {@link ApiOperationException} mit dem Status FORBIDDEN erzeugt.
	 *
	 * @param abiturjahrgang   der Abiturjahrgang, für welchen die Kompetenzen geprüft werden sollen
	 *
	 * @throws ApiOperationException wenn der Benutzer keine Kompetenz für den Zugriff auf die Laufbahnplanung besitzt.
	 */
	public void pruefeKompetenzLaufbahnplanung(final Integer abiturjahrgang) throws ApiOperationException {
		final Set<BenutzerKompetenz> funktionsbezogeneKompetenzen = Set.of(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN);
		final Set<BenutzerKompetenz> allgemeineKompetenzen = Set.of(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN);
		if (hatBenutzerNurFunktionsbezogeneKompetenz(funktionsbezogeneKompetenzen, allgemeineKompetenzen)) {
			pruefeBeratungslehrerKompetenz(abiturjahrgang);
		}
	}

	/**
	 * Prüft, ob der Benutzer eine allgemeine oder funktionsbezogene Kompetenz für die Gymnasiale Oberstufe
	 * bei dem Abiturjahrgangs hat. Ist dies nicht der Fall, so ist der Zugriff verboten und es wird eine
	 * {@link ApiOperationException} mit dem Status FORBIDDEN erzeugt.
	 *
	 * @param abiturjahrgang   der Abiturjahrgang, für welchen die Kompetenzen geprüft werden sollen
	 *
	 * @throws ApiOperationException wenn der Benutzer keine Kompetenz für den Zugriff auf die Laufbahnplanung besitzt.
	 */
	public void pruefeKompetenzGost(final Integer abiturjahrgang) throws ApiOperationException {
		final Set<BenutzerKompetenz> funktionsbezogeneKompetenzen = Set.of(
				BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN,
				BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_FUNKTIONSBEZOGEN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_ANSEHEN_FUNKTION
		);
		final Set<BenutzerKompetenz> allgemeineKompetenzen = Set.of(
				BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_ANSEHEN_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_AENDERN
		);
		if (hatBenutzerNurFunktionsbezogeneKompetenz(funktionsbezogeneKompetenzen, allgemeineKompetenzen)) {
			pruefeBeratungslehrerKompetenz(abiturjahrgang);
		}
	}

	/**
	 * Prüft, ob der Benutzer als Beratungslehrer bei mindestens einem der angegebenen Abiturjahrgänge funktionsbezogene Rechte hat.
	 * Das betrifft Schüler mit einer Wiederholung, die bis zum Wechsel zu zwei Abiturjahrgängen gehören.
	 *
	 * @param abijahrgaenge   die zu prüfenden Abiturjahrgänge, null-Einträge werden ignoriert
	 *
	 * @throws ApiOperationException   wenn der Benutzer bei keinem der Abiturjahrgänge die Kompetenz hat (403 - FORBIDDEN).
	 */
	private void pruefeBeratungslehrerKompetenzEinerVon(final @NotNull Collection<Integer> abijahrgaenge) throws ApiOperationException {
		final Benutzer benutzer = benutzerRepository.getAktuellerBenutzer();
		for (final Integer abijahrgang : abijahrgaenge) {
			if ((abijahrgang != null) && benutzer.getAbiturjahrgaenge().contains(abijahrgang)) {
				return;
			}
		}
		throw new ApiOperationException(Status.FORBIDDEN,
				"Der Benutzer hat keine funktionsbezogene Kompetenz für den Zugriff als Beratungslehrer auf die Abiturjahrgänge " + abijahrgaenge);
	}


	/**
	 * Prüft, ob der Benutzer eine allgemeine Kompetenz für die Laufbahnplanung hat oder eine funktionsbezogene Kompetenz bei
	 * mindestens einem der angegebenen Abiturjahrgänge. Ist dies nicht der Fall, so ist der Zugriff verboten.
	 *
	 * @param abiturjahrgaenge   die Abiturjahrgänge, von denen einer genügt
	 *
	 * @throws ApiOperationException wenn der Benutzer keine Kompetenz für den Zugriff auf die Laufbahnplanung besitzt.
	 */
	public void pruefeKompetenzLaufbahnplanung(final @NotNull Collection<Integer> abiturjahrgaenge) throws ApiOperationException {
		final Set<BenutzerKompetenz> funktionsbezogeneKompetenzen = Set.of(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN);
		final Set<BenutzerKompetenz> allgemeineKompetenzen = Set.of(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN);
		if (hatBenutzerNurFunktionsbezogeneKompetenz(funktionsbezogeneKompetenzen, allgemeineKompetenzen)) {
			pruefeBeratungslehrerKompetenzEinerVon(abiturjahrgaenge);
		}
	}


	/**
	 * Prüft, ob der Benutzer eine allgemeine Kompetenz für die Gymnasiale Oberstufe hat oder eine funktionsbezogene Kompetenz bei
	 * mindestens einem der angegebenen Abiturjahrgänge. Ist dies nicht der Fall, so ist der Zugriff verboten.
	 *
	 * @param abiturjahrgaenge   die Abiturjahrgänge, von denen einer genügt
	 *
	 * @throws ApiOperationException wenn der Benutzer keine Kompetenz für den Zugriff besitzt.
	 */
	public void pruefeKompetenzGost(final @NotNull Collection<Integer> abiturjahrgaenge) throws ApiOperationException {
		final Set<BenutzerKompetenz> funktionsbezogeneKompetenzen = Set.of(
				BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN,
				BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_FUNKTIONSBEZOGEN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_ANSEHEN_FUNKTION
		);
		final Set<BenutzerKompetenz> allgemeineKompetenzen = Set.of(
				BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_ANSEHEN_ALLGEMEIN,
				BenutzerKompetenz.OBERSTUFE_KLAUSURPLANUNG_AENDERN
		);
		if (hatBenutzerNurFunktionsbezogeneKompetenz(funktionsbezogeneKompetenzen, allgemeineKompetenzen)) {
			pruefeBeratungslehrerKompetenzEinerVon(abiturjahrgaenge);
		}
	}

	/**
	 * Bestimmt, ob der Benutzer auf die Abiturdaten eines Schülers zugreifen darf. Besitzt der Benutzer nur die funktionsbezogene
	 * Kompetenz, so muss er für die Klasse des Schülers zuständig oder Beratungslehrer in einem seiner Abiturjahrgänge sein.
	 *
	 * @param idKlasse           die ID der aktuellen Klasse des Schülers oder null
	 * @param abiturjahrgaenge   bestimmt bei Bedarf die Abiturjahrgänge des Schülers
	 *
	 * @return true, wenn der Benutzer auf die Abiturdaten zugreifen darf
	 */
	public boolean hatKompetenzAbitur(final Long idKlasse, final @NotNull Supplier<List<Integer>> abiturjahrgaenge) {
		if (!hatBenutzerNurFunktionsbezogeneKompetenz(
				Set.of(BenutzerKompetenz.ABITUR_ANSEHEN_FUNKTIONSBEZOGEN, BenutzerKompetenz.ABITUR_AENDERN_FUNKTIONSBEZOGEN),
				Set.of(BenutzerKompetenz.ABITUR_ANSEHEN_ALLGEMEIN, BenutzerKompetenz.ABITUR_AENDERN_ALLGEMEIN))) {
			return true;
		}
		final Benutzer benutzer = benutzerRepository.getAktuellerBenutzer();
		return ((idKlasse != null) && benutzer.getKlassenIDs().contains(idKlasse))
				|| abiturjahrgaenge.get().stream().anyMatch(benutzer.getAbiturjahrgaenge()::contains);
	}

	/**
	 * Prüft, ob der Benutzer die Leistungsdaten der übergebenen Klassen ändern darf. Besitzt der Benutzer nur die
	 * funktionsbezogene Kompetenz, so muss er für jede der Klassen zuständig sein (z.B. als Klassenlehrer). Ist dies
	 * nicht der Fall, so wird eine {@link ApiOperationException} mit dem Status FORBIDDEN erzeugt.
	 *
	 * @param idsKlassen die IDs der Klassen, für welche die Kompetenz geprüft werden soll
	 *
	 * @throws ApiOperationException wenn der Benutzer keine Kompetenz für eine der Klassen besitzt
	 */
	public void pruefeKompetenzLeistungsdatenAendernKlassen(final Long... idsKlassen) throws ApiOperationException {
		if (!hatBenutzerNurFunktionsbezogeneKompetenz(Set.of(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN),
				Set.of(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN))) {
			return;
		}
		final Set<Long> klassenDesBenutzers = benutzerRepository.getAktuellerBenutzer().getKlassenIDs();
		for (final Long idKlasse : idsKlassen) {
			if (idKlasse == null) {
				throw new ApiOperationException(Status.FORBIDDEN,
						"Der Benutzer kann keine funktionsbezogene Kompetenz nutzen, um auf Daten zuzugreifen, die keiner Klasse zugeordnet sind.");
			}
			if (!klassenDesBenutzers.contains(idKlasse)) {
				throw new ApiOperationException(Status.FORBIDDEN,
						"Der Benutzer hat keine funktionsbezogene Kompetenz für den Zugriff auf die Daten der Klasse mit der ID %d.".formatted(idKlasse));
			}
		}
	}

	/**
	 * Prüft, ob der Benutzer Leistungsdaten ändern darf, bei denen er ggf. als Fachlehrer eingetragen ist. Ist der Benutzer
	 * der Fachlehrer und ist die Fachlehrer-Regel anwendbar, so genügt die funktionsbezogene Kompetenz ohne Prüfung der Klassen.
	 * Andernfalls wird wie bei {@link #pruefeKompetenzLeistungsdatenAendernKlassen(Long...)} geprüft, ob der Benutzer für die
	 * Klassen zuständig ist.
	 *
	 * @param idFachlehrer             die ID des Fachlehrers der Leistungsdaten oder null, wenn keiner eingetragen ist
	 * @param fachlehrerRegelAnwendbar gibt an, ob die Änderung im aktuellen Schuljahresabschnitt erfolgt und nur Attribute betrifft,
	 *                                 die ein Fachlehrer ändern darf
	 * @param idsKlassen               die IDs der Klassen, für welche die Kompetenz geprüft werden soll, wenn die Fachlehrer-Regel nicht greift
	 */
	public void checkKompetenzLeistungsdatenAendern(final Long idFachlehrer, final boolean fachlehrerRegelAnwendbar, final Long... idsKlassen) {
		if (fachlehrerRegelAnwendbar && istBenutzerLehrer(idFachlehrer)) {
			return;
		}
		pruefeKompetenzLeistungsdatenAendernKlassen(idsKlassen);
	}

	private boolean istBenutzerLehrer(final Long idLehrer) {
		final Long idLehrerBenutzer = benutzerRepository.getAktuellerBenutzer().getIdLehrer();

		return (idLehrerBenutzer != null) && idLehrerBenutzer.equals(idLehrer);
	}

	/**
	 * Prüft, ob der aktuelle Benutzer die übergebene Kompetenz hat.
	 *
	 * @param kompetenz die zu prüfende Kompetenz
	 *
	 * @return true, falls eine der Kompetenzen vorhanden ist, sonst false
	 */
	public boolean hatBenutzerKompetenz(final BenutzerKompetenz kompetenz) {
		final Benutzer benutzer = benutzerRepository.getAktuellerBenutzer();
		return benutzer.pruefeKompetenz(kompetenz);
	}
}
