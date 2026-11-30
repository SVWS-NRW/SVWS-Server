package de.svws_nrw.service.schule.schuldatei;

import java.util.Comparator;
import java.util.List;

import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitRepository;
import jakarta.validation.constraints.NotNull;

/**
 * Der von der Schule abgerufene oder hochgeladene Stand der Schuldatei in der Datenbank. Die Organisationseinheiten stehen einzeln in
 * der Datenbank und werden über die Schulnummer gelesen.
 */
final class SchuldateiDatabaseSource implements SchuldateiSource {

	private final @NotNull SchuldateiOrganisationseinheitRepository oeRepository;

	private final @NotNull DTOSchuldateiState state;

	/**
	 * Erstellt die Quelle für den Stand der Schule.
	 *
	 * @param oeRepository   das Repository für die Organisationseinheiten
	 * @param state          der Datenbankeintrag des Standes
	 */
	SchuldateiDatabaseSource(final @NotNull SchuldateiOrganisationseinheitRepository oeRepository, final @NotNull DTOSchuldateiState state) {
		this.oeRepository = oeRepository;
		this.state = state;
	}

	/**
	 * Setzt die Organisationseinheiten zum JSON-Text der Konten zusammen. Der Text ist inhaltlich gleich der abgerufenen Datei, aber nicht
	 * Zeichen für Zeichen (Reihenfolge nach Schulnummer, kompakte Schreibweise).
	 */
	@Override
	public @NotNull String getJsonKonten() {
		return SchuldateiJsonSplitter.assemble(oeRepository.getAll().stream().sorted(Comparator.comparing((final DTOSchuldateiOrganisationseinheit e) -> e.schulnummer))
				.map(e -> e.json).toList());
	}

	@Override
	public @NotNull String getJsonKatalog() {
		return state.schuldateiKataloge;
	}

	@Override
	public String findJsonOrganisationseinheit(final @NotNull String schulnummer) {
		return oeRepository.findById(schulnummer).map(e -> e.json).orElse(null);
	}

	@Override
	public SchuldateiVerweise findVerweise(final @NotNull String schulnummer) {
		return oeRepository.findById(schulnummer)
				.map(e -> new SchuldateiVerweise(e.schulnummerSchulaufsicht, e.schulnummerObereSchulaufsicht, e.schulnummerTraeger)).orElse(null);
	}

	@Override
	public @NotNull List<String> findJsonOrganisationseinheiten(final long art) {
		return oeRepository.findByArt(art).stream().map(e -> e.json).toList();
	}

}
