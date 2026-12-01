package de.svws_nrw.core.data;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;


/**
 * Eine Klasse mit einer einfachen Antwort auf eine Anfrage für das Ausführen einer
 * Operation im Server, welche angibt, ob die Operation erfolgreich war und ein
 * Log der Operation zurückgibt. Ist der Operation ein Objekt mit einer ID zugeordnet,
 * so werden die Unterklassen {@link LongIdOperationResponse} bzw.
 * {@link StringIdOperationResponse} verwendet.
 */
@XmlRootElement(name = "OperationResponse")
@Schema(name = "Operation-Antwort", description = "die Antwort bei einer Operation mit dem Log der Operation.")
@TranspilerDTO
public class OperationResponse {

	/** Gibt an, ob die Operation erfolgreich war. */
	@Schema(description = "Gibt an, ob die Operation erfolgreich war.", example = "true")
	public boolean success = false;

	/** Das Log der Operation. */
	@ArraySchema(schema = @Schema(implementation = String.class))
	public @NotNull List<String> log = new ArrayList<>();

}
