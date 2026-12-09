package de.svws_nrw.mapper.schulwechsel.erfolgreiche_bewerbung;

import java.util.Optional;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.core.utils.AdressenUtils;
import de.svws_nrw.mapping.XSchuleSchuelerData;
import de.svws_nrw.service.schueler.create.SchuelerCreateRequest;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenPatchRequest;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.NeuaufnahmeTarget;

/**
 * Übersetzt die Schülerdaten aus einem XSchule-Dokument (Schulwechsel, erfolgreiche Bewerbung) in die Requests,
 * mit denen der Schüler angelegt und um Geburtsort und Anschrift ergänzt wird.
 * <p>
 * Die Klasse ist bewusst kein MapStruct-Mapper: Sie übersetzt Daten aus einem externen XML-Dokument mit Logik (Aufteilen der
 * Straße, "nicht gesetzt" bei fehlenden Angaben, Wahl zwischen Rufname und erstem Vornamen) in Requests und bildet
 * nicht zwei DTOs 1:1 aufeinander ab.
 * <p>
 * Die Klasse verlässt sich darauf, dass die Textangaben in {@link XSchuleSchuelerData} bereits normalisiert sind: Sie sind
 * {@code null} oder nicht leer. Die Normalisierung geschieht an genau einer Stelle, im {@code XSchuleMapper}.
 */
public final class SchulwechselSchuelerRequestAssembler {

	/**
	 * Der Konstruktor ist privat, da die Klasse nur statische Methoden bereitstellt.
	 */
	private SchulwechselSchuelerRequestAssembler() {
		throw new IllegalStateException("Instanziierung nicht erlaubt");
	}

	/**
	 * Erzeugt aus den Bewerbungsdaten den Request zum Anlegen des Schülers. Als Vorname wird der Rufname
	 * übernommen, sofern einer angegeben ist, da SVWS den Vornamen als Rufname anzeigt.
	 * <p>
	 * Die Angabe aller Vornamen wird nur übernommen, wenn sie sich vom übernommenen Vornamen unterscheidet,
	 * andernfalls bleibt sie {@code null}.
	 * Das Feld Zusatz (AlleVornamen) enthält alle gültigen Vornamen nur, wenn mehrere vorhanden sind. Bei nur einem
	 * Vornamen bleibt das Feld leer und der Vorname wird genutzt.
	 *
	 * @param data   die Schülerdaten aus dem XSchule-Dokument
	 * @param target das Ziel der Neuaufnahme mit Schuljahresabschnitt und Jahrgang
	 * @param status die ID des Schülerstatus, mit dem der Schüler angelegt wird
	 *
	 * @return der Request zum Anlegen des Schülers
	 */
	public static SchuelerCreateRequest toCreateRequest(final XSchuleSchuelerData data, final NeuaufnahmeTarget target, final int status) {
		final var request = new SchuelerCreateRequest();
		request.nachname = data.nachname();
		request.vorname = (data.rufname() != null) ? data.rufname() : data.vorname();
		// Bestandskonvention: Nur setzen, wenn die Angabe vom Vornamen abweicht, sonst null (nicht leerer String).
		request.alleVornamen = !data.alleVornamen().equals(request.vorname) ? data.alleVornamen() : null;
		request.geschlecht = data.geschlecht();
		request.geburtsdatum = data.geburtsdatum();
		request.status = status;
		request.idSchuljahresabschnitt = target.idSchuljahresabschnitt();
		request.idJahrgang = target.idJahrgang();
		return request;
	}

	/**
	 * Erzeugt aus den Bewerbungsdaten den Request zum Ergänzen der Stammdaten des angelegten Schülers um
	 * Geburtsort, Straße, Hausnummer, Hausnummerzusatz und Wohnort. Nur Angaben, die vorhanden sind, werden
	 * übernommen. Die Textangaben sind bereits normalisiert (siehe {@link XSchuleSchuelerData}), fehlende Angaben sind
	 * {@code null}. Nur die Teile der Straße werden nach dem Aufteilen erneut bereinigt: Auch nach dem Kürzen zu langer
	 * Angaben bleibt kein Leerzeichen am Ende zurück, und leere Teile gelten als nicht gesetzt.
	 * Straße und Hausnummer werden mit {@link AdressenUtils} zusammengeführt und neu
	 * aufgeteilt, damit auch Angaben wie {@code 0b} oder {@code 12-14} in Hausnummer und Zusatz getrennt werden.
	 * Ohne Straße werden auch Hausnummer und Zusatz nicht übernommen.
	 *
	 * @param data      die Schülerdaten aus dem XSchule-Dokument
	 * @param idWohnort die ID des ermittelten Wohnortes oder {@code null}, wenn keiner gefunden wurde
	 *
	 * @return der Request zum Ergänzen der Stammdaten oder {@link Optional#empty()}, wenn nichts zu setzen ist
	 */
	public static Optional<SchuelerStammdatenPatchRequest> toPatchRequest(final XSchuleSchuelerData data, final Long idWohnort) {
		final var request = new SchuelerStammdatenPatchRequest();
		request.geburtsort = toValueIfNotNull(data.geburtsort());
		final var anschrift = data.anschrift();
		if ((anschrift != null) && (anschrift.strasse() != null)) {
			final var parts = AdressenUtils.splitAndTrimStrasse(AdressenUtils.combineStrasse(anschrift.strasse(), anschrift.hausnummer(), null));
			// Das Kürzen auf die Maximallänge kann ein Leerzeichen am Ende eines Teils hinterlassen.
			request.strassenname = toValueIfNotEmpty(parts[0].strip());
			request.hausnummer = toValueIfNotEmpty(parts[1].strip());
			request.hausnummerZusatz = toValueIfNotEmpty(parts[2].strip());
		}
		if (idWohnort != null) {
			request.wohnortID = JsonNullable.of(idWohnort);
		}
		return Optional.of(request).filter(SchulwechselSchuelerRequestAssembler::hasAnyValue);
	}

	/**
	 * Übernimmt eine Textangabe, sofern sie vorhanden ist.
	 *
	 * @param text die Textangabe, kann {@code null} sein
	 *
	 * @return die Angabe als Wert, oder nicht definiert ({@link JsonNullable#undefined()}), wenn sie {@code null} ist
	 */
	private static JsonNullable<String> toValueIfNotNull(final String text) {
		return (text != null) ? JsonNullable.of(text) : JsonNullable.undefined();
	}

	/**
	 * Übernimmt eine Textangabe, sofern sie nicht leer ist.
	 *
	 * @param text die Textangabe, nicht {@code null}
	 *
	 * @return die Angabe als Wert, oder nicht definiert ({@link JsonNullable#undefined()}), wenn sie leer ist
	 */
	private static JsonNullable<String> toValueIfNotEmpty(final String text) {
		return !text.isEmpty() ? JsonNullable.of(text) : JsonNullable.undefined();
	}

	/**
	 * Prüft, ob der Request mindestens einen Wert enthält.
	 *
	 * @param request der zu prüfende Request
	 *
	 * @return {@code true}, wenn mindestens ein Feld einen Wert hat, sonst {@code false}
	 */
	private static boolean hasAnyValue(final SchuelerStammdatenPatchRequest request) {
		return request.geburtsort.isPresent() || request.strassenname.isPresent() || request.hausnummer.isPresent()
				|| request.hausnummerZusatz.isPresent() || request.wohnortID.isPresent();
	}

}
