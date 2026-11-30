package de.svws_nrw.oauth.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit-Tests fuer {@link Credentials}.
 */
class CredentialsTest {

	@Test
	@DisplayName("<init> | der Komfort-Konstruktor setzt die ID auf null")
	void convenienceConstructorHasNoId() {
		final Credentials creds = new Credentials("client-id", "client-secret", OAuthDomain.IT_NRW);
		assertNotNull(creds);
		assertNull(creds.id());
		assertEquals(OAuthDomain.IT_NRW, creds.serviceDomain());
	}

	@Test
	@DisplayName("<init> | throws when clientId is null")
	void constructorThrowsWhenClientIdIsNull() {
		final NullPointerException ex = assertThrows(NullPointerException.class, () -> new Credentials(null, "client-secret", OAuthDomain.IT_NRW));
		assertEquals("clientId", ex.getMessage());
	}

	@Test
	@DisplayName("<init> | throws when clientSecret is null")
	void constructorThrowsWhenClientSecretIsNull() {
		final NullPointerException ex = assertThrows(NullPointerException.class, () -> new Credentials("client-id", null, OAuthDomain.IT_NRW));
		assertEquals("clientSecret", ex.getMessage());
	}

	@Test
	@DisplayName("toString | does not contain the client secret")
	void toStringDoesNotContainClientSecret() {
		final Credentials creds = new Credentials(1L, "client-id", "geheimes-secret", OAuthDomain.IT_NRW);
		assertFalse(creds.toString().contains("geheimes-secret"));
	}

	@Test
	@DisplayName("toString | contains the remaining fields and a masked secret")
	void toStringContainsRemainingFieldsAndMaskedSecret() {
		final Credentials creds = new Credentials(1L, "client-id", "geheimes-secret", OAuthDomain.IT_NRW);
		assertEquals("Credentials[id=1, clientId=client-id, clientSecret=*******, serviceDomain=IT_NRW]", creds.toString());
	}
}
