package de.svws_nrw.data.schule;

import java.io.InputStream;
import java.util.List;

import de.svws_nrw.base.CsvReader;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.data.DataManager;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse erweitert den abstrakten {@link DataManager} für den
 * Core-DTO {@link SchulenKatalogEintrag}.
 */
public final class DataKatalogSchulen extends DataManager<Long> {

	/**
	 * Erstellt einen neuen {@link DataManager} für den Core-DTO {@link SchulenKatalogEintrag}.
	 */
	public DataKatalogSchulen() {
		super(null);
	}

	@Override
	public Response getAll() throws ApiOperationException {
		final List<SchulenKatalogEintrag> katalog = getKatalogAusSchuldatei();
		if (katalog == null) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(katalog).build();
	}

	@Override
	public Response getList() throws ApiOperationException {
		return this.getAll();
	}

	@Override
	public Response get(final Long id) {
		throw new UnsupportedOperationException();
	}

	@Override
	public Response patch(final Long id, final InputStream is) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Bestimmt den Katalog der Schulen aus der mit dem Server ausgelieferten Schuldatei. Dies sind dieselben Schulen, die beim Initialisieren eines
	 * Schemas gefunden werden. Kann die Schuldatei nicht gelesen werden, wird der Katalog aus der CSV-Datei (Schulverzeichnis) verwendet.
	 *
	 * @return der Katalog der Schulen
	 */
	public static List<SchulenKatalogEintrag> getKatalogAusSchuldatei() {
		try {
			return SchuldateiService.getSchulenKatalogAusRessourcen();
		} catch (final RuntimeException e) {
			Logger.global().logLn(LogLevel.WARNING, "Der Katalog der Schulen kann nicht aus der Schuldatei erstellt werden, es wird der Katalog aus der CSV-Datei verwendet: " + e.getMessage());
			return getKatalog();
		}
	}

	/**
	 * Liest den Katalog der Schulen aus der CSV-Datei (Schulverzeichnis) ein.
	 *
	 * @return der Katalog der Schulen
	 */
	public static List<SchulenKatalogEintrag> getKatalog() {
		return CsvReader.fromResource("daten/csv/schulver/Schulen.csv", SchulenKatalogEintrag.class);
	}

}
