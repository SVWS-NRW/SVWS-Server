package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf den Migrationshintergrund eines Schülers aus.
 */
public final class ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination extends Validator {

	/** Geburtsland */
	private final @NotNull Supplier<@AllowNull Long> idGeburtsland;
	/** geburtslandMutter */
	private final @NotNull Supplier<@AllowNull Long> idGeburtslandMutter;
	/** geburtslandVater */
	private final @NotNull Supplier<@AllowNull Long> idGeburtslandVater;
	/** verkehrssprache */
	private final @NotNull Supplier<@AllowNull Long> idVerkehrsspracheFamilie;
	/** hat Migrationshintergrund */
	private final @NotNull Supplier<@AllowNull Boolean> hatMigrationshintergrund;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGeburtsland               die idGeburtsland
	 * @param idGeburtslandMutter         die idGeburtslandM der Mutter
	 * @param idGeburtslandVater          die idGeburtslandM des Vaters
	 * @param idVerkehrsspracheFamilie    die idVerkehrssprache der Familie
	 * @param hatMigrationshintergrund    Migrationshintergrund vorhanden
	 * @param kontext                     der Kontext des Validators
	 */
	public ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(
			final @NotNull Supplier<@AllowNull Long> idGeburtsland,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandMutter,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandVater,
			final @NotNull Supplier<@AllowNull Long> idVerkehrsspracheFamilie,
			final @NotNull Supplier<@AllowNull Boolean> hatMigrationshintergrund,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idGeburtsland = idGeburtsland;
		this.idGeburtslandMutter = idGeburtslandMutter;
		this.idGeburtslandVater = idGeburtslandVater;
		this.idVerkehrsspracheFamilie = idVerkehrsspracheFamilie;
		this.hatMigrationshintergrund = hatMigrationshintergrund;
	}


	@Override
	protected boolean pruefe() {
		final @AllowNull Boolean hatMigrationshintergrundZwisch = this.hatMigrationshintergrund.get();
		final @NotNull Boolean hatMigrationshintergrundBoolean = hatMigrationshintergrundZwisch == null ? false : hatMigrationshintergrundZwisch;

		if (hatMigrationshintergrundBoolean && this.idGeburtsland.get() == null && this.idGeburtslandMutter.get() == null && this.idGeburtslandVater.get() == null && this.idVerkehrsspracheFamilie.get() == null) {
			addFehler(0, "Migrationshintergrund des Schülers: Wenn ein Migrationshintergrund vorhanden ist, dürfen die Felder 'Geburtsland', 'Geburtsland Mutter', 'Geburtsland Vater' und 'Verkehrssprache' nicht allesamt leer sein.");
			return false;
		}
		return true;
	}
}
