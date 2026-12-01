package de.svws_nrw.core.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;


/**
 * Eine Antwort auf eine Operation im Server, die sich auf ein Objekt mit
 * einer ID in Form einer Zeichenkette bezieht.
 */
@XmlRootElement(name = "StringIdOperationResponse")
@Schema(name = "Operation-Antwort-String-ID", description = "die Antwort bei einer Operation auf ein Objekt mit einer Zeichenkette als ID mit dem Log der Operation.")
@TranspilerDTO
public class StringIdOperationResponse extends OperationResponse {

	/** ID des zugehörigen Objektes. */
	@Schema(description = "ID des zugehörigen Objektes.", example = "client-4711")
	public String id = null;

	/**
	 * Erstellt eine erfolgreiche {@link StringIdOperationResponse}.
	 *
	 * @param id die ID des betroffenen Objektes
	 *
	 * @return eine erfolgreiche Response
	 */
	public static @NotNull StringIdOperationResponse ofSuccess(final @NotNull String id) {
		final var response = new StringIdOperationResponse();
		response.id = id;
		response.success = true;

		return response;
	}

	/**
	 * Erstellt eine fehlerhafte {@link StringIdOperationResponse}.
	 *
	 * @param id      die ID des betroffenen Objektes
	 * @param message die Fehlermeldung
	 *
	 * @return eine fehlerhafte Response
	 */
	public static @NotNull StringIdOperationResponse ofError(final @NotNull String id, final @NotNull String message) {
		final var response = new StringIdOperationResponse();
		response.id = id;
		response.success = false;
		response.log.add(message);

		return response;
	}

}
