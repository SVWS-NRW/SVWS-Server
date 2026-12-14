package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.data.schule.NationalitaetenKatalogEintrag;
import de.svws_nrw.asd.data.schule.VerkehrsspracheKatalogEintrag;
import de.svws_nrw.asd.types.schule.Nationalitaeten;
import de.svws_nrw.asd.types.schule.Verkehrssprache;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf den Migrationshintergrund eines Schülers aus.
 */
public final class ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination extends Validator {

	/** Geburtsland */
	private final @NotNull Supplier<@AllowNull Long> _idGeburtsland;
	/** geburtslandMutter */
	private final @NotNull Supplier<@AllowNull Long> _idGeburtslandMutter;
	/** geburtslandVater */
	private final @NotNull Supplier<@AllowNull Long> _idGeburtslandVater;
	/** verkehrssprache */
	private final @NotNull Supplier<@AllowNull Long> _idVerkehrsspracheFamilie;
	/** hat Migrationshintergrund */
	private final @NotNull Supplier<@AllowNull Boolean> _hatMigrationshintergrund;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGeburtsland             die ID des Geburtslandes
	 * @param idGeburtslandMutter       die ID des Geburtslandes der Mutter
	 * @param idGeburtslandVater        die ID des Geburtslandes des Vaters
	 * @param idVerkehrsspracheFamilie  die Verkehrssprache der Familie
	 * @param hatMigrationshintergrund  Gibt an, ob ein Migrationshintergrund vorhanden ist
	 * @param kontext                   der Kontext des Validators
	 */
	public ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination(
			final @NotNull Supplier<@AllowNull Long> idGeburtsland,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandMutter,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandVater,
			final @NotNull Supplier<@AllowNull Long> idVerkehrsspracheFamilie,
			final @NotNull Supplier<@AllowNull Boolean> hatMigrationshintergrund,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idGeburtsland = idGeburtsland;
		_idGeburtslandMutter = idGeburtslandMutter;
		_idGeburtslandVater = idGeburtslandVater;
		_idVerkehrsspracheFamilie = idVerkehrsspracheFamilie;
		_hatMigrationshintergrund = hatMigrationshintergrund;
	}


	@Override
	protected boolean pruefe() {
		final @AllowNull Boolean hatMigrationshintergrundZwisch = _hatMigrationshintergrund.get();
		final @NotNull Boolean hatMigrationshintergrund = hatMigrationshintergrundZwisch == null ? false : hatMigrationshintergrundZwisch;

		@NotNull String geburtsland;
		@AllowNull NationalitaetenKatalogEintrag nationalitaetEintrag = Nationalitaeten.data().getEintragByID(_idGeburtsland.get());
		if (nationalitaetEintrag != null) {
			geburtsland = nationalitaetEintrag.kuerzel;
		} else {
			geburtsland = "DEU";
		}

		@NotNull String geburtslandMutter;
		nationalitaetEintrag = Nationalitaeten.data().getEintragByID(_idGeburtslandMutter.get());
		if (nationalitaetEintrag != null) {
			geburtslandMutter = nationalitaetEintrag.kuerzel;
		} else {
			geburtslandMutter = "DEU";
		}

		@NotNull String geburtslandVater;
		nationalitaetEintrag = Nationalitaeten.data().getEintragByID(_idGeburtslandVater.get());
		if (nationalitaetEintrag != null) {
			geburtslandVater = nationalitaetEintrag.kuerzel;
		} else {
			geburtslandVater = "DEU";
		}

		@NotNull String verkehrsspracheFamilie;
		@AllowNull VerkehrsspracheKatalogEintrag verkehrsspracheEintrag = Verkehrssprache.data().getEintragByID(_idVerkehrsspracheFamilie.get());
		if (verkehrsspracheEintrag != null) {
			verkehrsspracheFamilie = verkehrsspracheEintrag.kuerzel;
		} else {
			verkehrsspracheFamilie = "de";
		}

		if (hatMigrationshintergrund) {
			if ("DEU".equalsIgnoreCase(geburtsland)
					&& "DEU".equalsIgnoreCase(geburtslandMutter)
					&& "DEU".equalsIgnoreCase(geburtslandVater)
					&& "de".equalsIgnoreCase(verkehrsspracheFamilie)) {
				addFehler(0, "Migrationshintergrund des Schülers: Wenn ein Migrationshintergrund vorhanden ist, dürfen die Felder 'Geburtsland', 'Geburtsland Mutter', 'Geburtsland Vater' und 'Verkehrssprache' nicht allesamt mit Deutschland bzw. Deutsch belegt sein.");
				return false;
			}
		}
		return true;
	}
}
