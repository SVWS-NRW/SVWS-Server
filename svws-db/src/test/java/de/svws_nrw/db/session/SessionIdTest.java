package de.svws_nrw.db.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link SessionId}.
 */
@DisplayName("SessionId")
class SessionIdTest {

	@Test
	@DisplayName("generate() erzeugt 43 Zeichen aus dem Base64url-Alphabet")
	void generate_hasLength43AndBase64urlCharacters() {
		assertTrue(SessionId.generate().value().matches("[A-Za-z0-9_-]{43}"));
	}

	@Test
	@DisplayName("generate() liefert bei zwei Aufrufen unterschiedliche Werte")
	void generate_returnsDifferentValues_whenCalledTwice() {
		assertNotEquals(SessionId.generate(), SessionId.generate());
	}

	@Test
	@DisplayName("toString() enthält den Wert nicht, aber den Fingerprint")
	void toString_doesNotContainValue() {
		final SessionId id = SessionId.generate();
		assertFalse(id.toString().contains(id.value()));
		assertTrue(id.toString().contains(id.fingerprint()));
		assertEquals("SessionId[" + id.fingerprint() + "]", id.toString());
		assertTrue(id.fingerprint().matches("[0-9a-f]{8}"));
	}

	@Test
	@DisplayName("parse() lehnt ungültige Formate ab und akzeptiert gültige")
	void parse_rejectsInvalidAndAcceptsValidFormats() {
		assertEquals(Optional.empty(), SessionId.parse(null));
		assertEquals(Optional.empty(), SessionId.parse(""));
		assertEquals(Optional.empty(), SessionId.parse("abc"));
		assertEquals(Optional.empty(), SessionId.parse("x".repeat(44)));
		assertEquals(Optional.empty(), SessionId.parse("!".repeat(43)));
		final SessionId id = SessionId.generate();
		assertEquals(Optional.of(id), SessionId.parse(id.value()));
	}

}
