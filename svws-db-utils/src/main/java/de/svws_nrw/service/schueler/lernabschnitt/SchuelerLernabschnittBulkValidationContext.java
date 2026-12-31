package de.svws_nrw.service.schueler.lernabschnitt;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.foerderschwerpunkt.FoerderschwerpunktRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.schuelerschwerpunkt.SchuelerschwerpunktRepository;
import org.openapitools.jackson.nullable.JsonNullable;


/**
 * Enthält die gesammelt geladenen Daten für die Prüfung der Referenzen beim Anlegen und Ändern von Lernabschnitten
 * (siehe {@link SchuelerLernabschnittService#create}, {@link SchuelerLernabschnittService#patch} und
 * {@link SchuelerLernabschnittService#patchMultiple}). Je Referenztyp erfolgt höchstens eine Datenbankabfrage.
 *
 * @param existingLehrerIds                die Menge der in der DB vorhandenen Lehrer-IDs
 * @param klasseById                       die in der DB vorhandenen Klassen zu ihrer ID
 * @param existingFoerderschwerpunktIds    die Menge der in der DB vorhandenen Förderschwerpunkt-IDs
 * @param existingSchuelerschwerpunktIds   die Menge der in der DB vorhandenen Schülerschwerpunkt-IDs
 * @param existingFachklasseIds            die Menge der in der DB vorhandenen Fachklassen-IDs
 * @param jahrgangById                     die in der DB vorhandenen Jahrgänge zu ihrer ID, auch die Jahrgänge der Klassen
 * @param abschnittById                    die Schuljahresabschnitte der Lernabschnitte zu ihrer ID
 */
record SchuelerLernabschnittBulkValidationContext(
		Set<Long> existingLehrerIds,
		Map<Long, DTOKlassen> klasseById,
		Set<Long> existingFoerderschwerpunktIds,
		Set<Long> existingSchuelerschwerpunktIds,
		Set<Long> existingFachklasseIds,
		Map<Long, DTOJahrgang> jahrgangById,
		Map<Long, DTOSchuljahresabschnitte> abschnittById
) {

	/**
	 * Erstellt einen {@link SchuelerLernabschnittBulkValidationContext} für das Anlegen eines Lernabschnitts.
	 *
	 * @param dto                             der Request zum Anlegen
	 * @param abschnittById                   der bereits geladene Schuljahresabschnitt des Lernabschnitts zu seiner ID
	 * @param lehrerRepository                {@link LehrerRepository}
	 * @param klassenRepository               {@link KlassenRepository}
	 * @param foerderschwerpunktRepository    {@link FoerderschwerpunktRepository}
	 * @param schuelerschwerpunktRepository   {@link SchuelerschwerpunktRepository}
	 * @param fachklasseRepository            {@link FachklasseRepository}
	 * @param jahrgangRepository              {@link JahrgangRepository}
	 *
	 * @return den befüllten {@link SchuelerLernabschnittBulkValidationContext}
	 */
	static SchuelerLernabschnittBulkValidationContext load(
			final SchuelerLernabschnittCreateRequest dto,
			final Map<Long, DTOSchuljahresabschnitte> abschnittById,
			final LehrerRepository lehrerRepository,
			final KlassenRepository klassenRepository,
			final FoerderschwerpunktRepository foerderschwerpunktRepository,
			final SchuelerschwerpunktRepository schuelerschwerpunktRepository,
			final FachklasseRepository fachklasseRepository,
			final JahrgangRepository jahrgangRepository) {
		final var ids = new ReferenceIds();
		ids.add(ids.lehrer, dto.tutorID);
		ids.add(ids.lehrer, dto.sonderpaedagogeID);
		ids.add(ids.klassen, dto.klassenID);
		ids.add(ids.klassen, dto.folgeklassenID);
		ids.add(ids.foerderschwerpunkte, dto.foerderschwerpunkt1ID);
		ids.add(ids.foerderschwerpunkte, dto.foerderschwerpunkt2ID);
		ids.add(ids.schuelerschwerpunkte, dto.schwerpunktID);
		ids.add(ids.fachklassen, dto.fachklasseID);
		ids.add(ids.jahrgaenge, dto.jahrgangID);
		return load(ids, abschnittById, lehrerRepository, klassenRepository, foerderschwerpunktRepository, schuelerschwerpunktRepository, fachklasseRepository,
				jahrgangRepository);
	}

	/**
	 * Erstellt einen {@link SchuelerLernabschnittBulkValidationContext} für das Ändern von Lernabschnitten. Neben den Referenzen
	 * der Requests werden auch die Klassen und Jahrgänge der zu ändernden Lernabschnitte geladen, da sie für die Prüfung der
	 * Kompatibilität von Klasse und Jahrgang benötigt werden, wenn ein Request nur eins von beiden ändert.
	 *
	 * @param dtos                            die Patch-Requests
	 * @param entities                        die zu ändernden Lernabschnitte
	 * @param abschnittById                   die bereits geladenen Schuljahresabschnitte der Lernabschnitte zu ihrer ID
	 * @param lehrerRepository                {@link LehrerRepository}
	 * @param klassenRepository               {@link KlassenRepository}
	 * @param foerderschwerpunktRepository    {@link FoerderschwerpunktRepository}
	 * @param schuelerschwerpunktRepository   {@link SchuelerschwerpunktRepository}
	 * @param fachklasseRepository            {@link FachklasseRepository}
	 * @param jahrgangRepository              {@link JahrgangRepository}
	 *
	 * @return den befüllten {@link SchuelerLernabschnittBulkValidationContext}
	 */
	static SchuelerLernabschnittBulkValidationContext load(
			final List<? extends SchuelerLernabschnittsdatenPatchRequest> dtos,
			final Collection<DTOSchuelerLernabschnittsdaten> entities,
			final Map<Long, DTOSchuljahresabschnitte> abschnittById,
			final LehrerRepository lehrerRepository,
			final KlassenRepository klassenRepository,
			final FoerderschwerpunktRepository foerderschwerpunktRepository,
			final SchuelerschwerpunktRepository schuelerschwerpunktRepository,
			final FachklasseRepository fachklasseRepository,
			final JahrgangRepository jahrgangRepository) {
		final var ids = new ReferenceIds();
		for (final var dto : dtos) {
			ids.add(ids.lehrer, dto.tutorID);
			ids.add(ids.lehrer, dto.sonderpaedagogeID);
			ids.add(ids.klassen, dto.klassenID);
			ids.add(ids.klassen, dto.folgeklassenID);
			ids.add(ids.foerderschwerpunkte, dto.foerderschwerpunkt1ID);
			ids.add(ids.foerderschwerpunkte, dto.foerderschwerpunkt2ID);
			ids.add(ids.schuelerschwerpunkte, dto.schwerpunktID);
			ids.add(ids.fachklassen, dto.fachklasseID);
			ids.add(ids.jahrgaenge, dto.jahrgangID);
		}
		for (final var entity : entities) {
			ids.add(ids.klassen, entity.Klassen_ID);
			ids.add(ids.jahrgaenge, entity.Jahrgang_ID);
		}
		return load(ids, abschnittById, lehrerRepository, klassenRepository, foerderschwerpunktRepository, schuelerschwerpunktRepository, fachklasseRepository,
				jahrgangRepository);
	}

	private static SchuelerLernabschnittBulkValidationContext load(
			final ReferenceIds ids,
			final Map<Long, DTOSchuljahresabschnitte> abschnittById,
			final LehrerRepository lehrerRepository,
			final KlassenRepository klassenRepository,
			final FoerderschwerpunktRepository foerderschwerpunktRepository,
			final SchuelerschwerpunktRepository schuelerschwerpunktRepository,
			final FachklasseRepository fachklasseRepository,
			final JahrgangRepository jahrgangRepository) {
		final Map<Long, DTOKlassen> klasseById = klassenRepository.findMapByIds(ids.klassen);
		// Die Jahrgänge der Klassen werden für die Prüfung der Kompatibilität von Klasse und Jahrgang benötigt
		klasseById.values().forEach(klasse -> ids.add(ids.jahrgaenge, klasse.Jahrgang_ID));
		return new SchuelerLernabschnittBulkValidationContext(
				lehrerRepository.existsByIds(ids.lehrer),
				klasseById,
				foerderschwerpunktRepository.findMapByIds(ids.foerderschwerpunkte).keySet(),
				schuelerschwerpunktRepository.findMapByIds(ids.schuelerschwerpunkte).keySet(),
				fachklasseRepository.findMapByIds(ids.fachklassen).keySet(),
				jahrgangRepository.findMapByIds(ids.jahrgaenge),
				abschnittById
		);
	}

	/**
	 * Bestimmt die Klasse zu der ID.
	 *
	 * @param idKlasse   die ID der Klasse
	 *
	 * @return die Klasse oder ein leeres Optional, wenn sie nicht existiert
	 */
	Optional<DTOKlassen> findKlasse(final Long idKlasse) {
		return Optional.ofNullable(klasseById.get(idKlasse));
	}

	/**
	 * Bestimmt den ASD-Jahrgang zu der ID eines Jahrgangs.
	 *
	 * @param idJahrgang   die ID des Jahrgangs oder null
	 *
	 * @return der ASD-Jahrgang oder null, wenn keine ID angegeben ist oder der Jahrgang nicht existiert
	 */
	String getASDJahrgang(final Long idJahrgang) {
		if (idJahrgang == null) {
			return null;
		}
		final var jahrgang = jahrgangById.get(idJahrgang);
		return (jahrgang == null) ? null : jahrgang.ASDJahrgang;
	}

	/**
	 * Sammelt die IDs der Referenzen je Referenztyp.
	 */
	private static final class ReferenceIds {

		private final Set<Long> lehrer = new HashSet<>();
		private final Set<Long> klassen = new HashSet<>();
		private final Set<Long> foerderschwerpunkte = new HashSet<>();
		private final Set<Long> schuelerschwerpunkte = new HashSet<>();
		private final Set<Long> fachklassen = new HashSet<>();
		private final Set<Long> jahrgaenge = new HashSet<>();

		private void add(final Set<Long> ids, final Long id) {
			if (id != null) {
				ids.add(id);
			}
		}

		private void add(final Set<Long> ids, final JsonNullable<Long> id) {
			if (id.isPresent()) {
				add(ids, id.get());
			}
		}

	}

}
