package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Prüfung auf den Migrationshintergrund der Schülerstammdaten aus.
 */
public final class ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination extends Validator {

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
	public ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination(
			final @NotNull Supplier<@AllowNull Long> idGeburtsland,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandMutter,
			final @NotNull Supplier<@AllowNull Long> idGeburtslandVater,
			final @NotNull Supplier<@AllowNull Long> idVerkehrsspracheFamilie,
			final @NotNull Supplier<@AllowNull Boolean> hatMigrationshintergrund,
			final @NotNull ValidatorKontext kontext) {

		super(kontext);

		_validatoren.add(new ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination(idGeburtsland, idGeburtslandMutter, idGeburtslandVater, idVerkehrsspracheFamilie, hatMigrationshintergrund, kontext));
		_validatoren.add(new ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(idGeburtsland, idGeburtslandMutter, idGeburtslandVater, idVerkehrsspracheFamilie, hatMigrationshintergrund, kontext));

	}

	@Override
	protected boolean pruefe() {

		return true;
	}
}
