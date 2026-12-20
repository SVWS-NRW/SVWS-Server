package de.svws_nrw.validation;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.ws.rs.core.Response;

/**
 * Utility Klasse für manuelle jakarta bean validation mit Hilfe von Jakarta Validation Constraints.
 * Siehe <a href="https://jakarta.ee/specifications/bean-validation/3.1/apidocs/jakarta/validation/constraints/package-summary">Jakarta Validation Constraints</a>
 */
public final class BeanValidator {

	private static final String REQUEST_NICHT_NULL = "Der Request darf nicht null sein.";

	private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
	private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

	private BeanValidator() {
		//static only
	}

	/**
	 * Prüft nur, ob ein Request vorhanden ist, ohne dessen Inhalt zu validieren. Ein fehlender Request (null), z. B. durch einen
	 * Request-Body mit dem Inhalt null, führt zu einer Antwort mit dem Status 400 (Bad Request).
	 *
	 * @param request der zu überprüfende Request, z. B. eine Liste von IDs
	 */
	public static void validateNotNull(final Object request) {
		if (request == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, REQUEST_NICHT_NULL);
		}
	}

	/**
	 * Validiert das übergebene DTO gegen die jakarta bean validation. Ein fehlendes DTO (null), z. B. durch einen leeren Request-Body,
	 * führt zu einer Antwort mit dem Status 400 (Bad Request).
	 *
	 * @param input zu überprüfendes DTO
	 * @param <T> Generic Type
	 */
	public static <T> void validate(final T input) {
		validateNotNull(input);
		final Set<ConstraintViolation<T>> violations = VALIDATOR.validate(input);
		if (!violations.isEmpty()) {
			final List<String> errors = violations.stream()
					.map(v -> String.format("%s: %s.", v.getPropertyPath(), v.getMessage()))
					.sorted()
					.toList();

			throw new ApiOperationException(Response.Status.BAD_REQUEST, String.join(" ", errors));
		}
	}

	/**
	 * Validiert alle übergebenen DTOs mit {@link #validate(Object)}. Eine fehlende Liste (null), z. B. durch einen Request-Body mit dem
	 * Inhalt null, führt ebenso zu einer Antwort mit dem Status 400 (Bad Request) wie ein fehlendes DTO in der Liste. Eine leere Liste
	 * ist zulässig.
	 *
	 * @param inputs die zu überprüfenden DTOs
	 * @param <T> Generic Type
	 */
	public static <T> void validateAll(final Collection<T> inputs) {
		validateNotNull(inputs);
		inputs.forEach(BeanValidator::validate);
	}

}
