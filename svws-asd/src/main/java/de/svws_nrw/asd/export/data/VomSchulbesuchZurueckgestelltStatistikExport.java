package de.svws_nrw.asd.export.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird für den Export der Anzahl vom Schulbesuch zurückgestellter Kinder verwendet (Satzart S43)
 *
 */
@XmlRootElement
@Schema(description = "Diese Klasse wird für den Export der Anzahl vom Schulbesuch zurückgestellter Kinder verwendet (Satzart S43)")
@TranspilerDTO
public class VomSchulbesuchZurueckgestelltStatistikExport {

	/** Die Anzahl der Schulanmeldungen nach § 35 SchulG */
	@Schema(description = "die Anzahl der Schulanmeldungen nach § 35 SchulG", example = "113")
	public int schulanmeldungen = 0;

	/** Die Anzahl der Zurückstellungsverfahren im Zuge der Anmeldungen */
	@Schema(description = "die Anzahl der Zurückstellungsverfahren im Zuge der Anmeldungen", example = "17")
	public int zurueckstellungsverfahren = 0;

	/** Die Anzahl der tatsächliche zurückgestellten Kinder insgesamt. */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder insgesamt", example = "15")
	public int zurueckgestelltInsgesamtZusammen = 0;

	/** Die Anzahl der tatsächlich zurückgestellten Kinder insgesamt Weiblich. */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder insgesamt weiblich", example = "8")
	public int zurueckgestelltInsgesamtWeiblich = 0;

	/** Die Anzahl der tatsächlich zurückgestellten ausländischen Kinder zusammen. */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten ausländischen Kinder zusammen", example = "5")
	public int zurueckgestelltAuslaenderZusammen = 0;

	/** Die Anzahl der tatsächlich zurückgestellten ausländischen Kinder weiblich. */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten ausländischen Kinder weiblich", example = "3")
	public int zurueckgestelltAuslaenderWeiblich = 0;

	/** Die Anzahl der tatsächlich zurückgestellten Kinder, die im 1. Quartal des Erhebungsjahres 6 Jahre alt geworden sind */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder, die im 1. Quartal des Erhebungsjahres 6 Jahre alt geworden sind", example = "3")
	public int zurueckstellungenInsgesamtQuartal1 = 0;

	/** Die Anzahl der tatsächlich zurückgestellten Kinder, die im 2. Quartal des Erhebungsjahres 6 Jahre alt geworden sind */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder, die im 2. Quartal des Erhebungsjahres 6 Jahre alt geworden sind", example = "4")
	public int zurueckstellungenInsgesamtQuartal2 = 0;

	/** Die Anzahl der tatsächlich zurückgestellten Kinder, die im 3. Quartal des Erhebungsjahres 6 Jahre alt geworden sind */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder, die im 3. Quartal des Erhebungsjahres 6 Jahre alt geworden sind", example = "6")
	public int zurueckstellungenInsgesamtQuartal3 = 0;

	/** Die Anzahl der tatsächlich zurückgestellten Kinder, die im 4. Quartal des Erhebungsvorjahres 6 Jahre alt geworden sind */
	@Schema(description = "die Anzahl der tatsächlich zurückgestellten Kinder, die im 4. Quartal des Vorjahres 6 Jahre alt geworden sind", example = "2")
	public int zurueckstellungenInsgesamtQuartal4 = 0;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public VomSchulbesuchZurueckgestelltStatistikExport() {
		// leer
	}

}
