package de.svws_nrw.core.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;


/**
 * Eine Antwort auf eine Operation im Server, die sich auf ein Objekt mit
 * einer numerischen ID bezieht.
 */
@XmlRootElement(name = "LongIdOperationResponse")
@Schema(name = "Operation-Antwort-Long-ID", description = "die Antwort bei einer Operation auf ein Objekt mit numerischer ID mit dem Log der Operation.")
@TranspilerDTO
public class LongIdOperationResponse extends OperationResponse {

	/** ID des zugehörigen Objektes. */
	@Schema(description = "ID des zugehörigen Objektes.", example = "11")
	public Long id = null;

	/**
	 * Erstellt eine erfolgreiche {@link LongIdOperationResponse}.
	 *
	 * @param id die ID des betroffenen Objektes
	 *
	 * @return eine erfolgreiche Response
	 */
	public static @NotNull LongIdOperationResponse ofSuccess(final long id) {
		final var response = new LongIdOperationResponse();
		response.id = id;
		response.success = true;

		return response;
	}

	/**
	 * Erstellt eine fehlerhafte {@link LongIdOperationResponse}.
	 *
	 * @param id      die ID des betroffenen Objektes
	 * @param message die Fehlermeldung
	 *
	 * @return eine fehlerhafte Response
	 */
	public static @NotNull LongIdOperationResponse ofError(final long id, final @NotNull String message) {
		final var response = new LongIdOperationResponse();
		response.id = id;
		response.success = false;
		response.log.add(message);

		return response;
	}

}
