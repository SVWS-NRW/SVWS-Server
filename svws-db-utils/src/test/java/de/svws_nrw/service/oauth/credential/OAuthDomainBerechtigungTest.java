package de.svws_nrw.service.oauth.credential;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Set;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.internal.OAuthDomain;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("OAuthDomainBerechtigung")
class OAuthDomainBerechtigungTest {

	private static OAuthDomainBerechtigung berechtigungOhneAdmin(final boolean hatItNrwKompetenz, final boolean hatSchulbewerbungKompetenz) {
		final var benutzer = mock(Benutzer.class);
		when(benutzer.istAdmin()).thenReturn(false);
		when(benutzer.pruefeKompetenz(Set.of(BenutzerKompetenz.IT_NRW_ADMINISTRIEREN))).thenReturn(hatItNrwKompetenz);
		when(benutzer.pruefeKompetenz(Set.of(BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE))).thenReturn(hatSchulbewerbungKompetenz);

		return new OAuthDomainBerechtigung(benutzer);
	}

	private static OAuthDomainBerechtigung berechtigungAdmin() {
		final var benutzer = mock(Benutzer.class);
		when(benutzer.istAdmin()).thenReturn(true);

		return new OAuthDomainBerechtigung(benutzer);
	}

	@Test
	@DisplayName("alleKompetenzen | enthaelt die Kompetenzen aller Domaenen")
	void alleKompetenzen() {
		assertThat(OAuthDomainBerechtigung.alleKompetenzen())
				.containsExactlyInAnyOrder(BenutzerKompetenz.IT_NRW_ADMINISTRIEREN, BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE);
	}

	@Test
	@DisplayName("isErlaubt | IT.NRW nur mit der Kompetenz IT_NRW_ADMINISTRIEREN erlaubt")
	void isErlaubtMitKompetenzItNrw() {
		final var cut = berechtigungOhneAdmin(true, false);

		assertThat(cut.isErlaubt(OAuthDomain.IT_NRW)).isTrue();
		assertThat(cut.isErlaubt(OAuthDomain.WENOM)).isFalse();
		assertThat(cut.isErlaubt(OAuthDomain.SCHULBEWERBUNG)).isFalse();
	}

	@Test
	@DisplayName("isErlaubt | schulbewerbung.de nur mit der Kompetenz IMPORT_EXPORT_SCHULBEWERBUNG_DE erlaubt")
	void isErlaubtMitKompetenzSchulbewerbung() {
		final var cut = berechtigungOhneAdmin(false, true);

		assertThat(cut.isErlaubt(OAuthDomain.SCHULBEWERBUNG)).isTrue();
		assertThat(cut.isErlaubt(OAuthDomain.IT_NRW)).isFalse();
		assertThat(cut.isErlaubt(OAuthDomain.WENOM)).isFalse();
	}

	@Test
	@DisplayName("isErlaubt | ohne Kompetenz ist keine Domaene erlaubt")
	void isErlaubtOhneKompetenz() {
		final var cut = berechtigungOhneAdmin(false, false);

		assertThat(OAuthDomain.values()).allSatisfy(domain -> assertThat(cut.isErlaubt(domain)).isFalse());
	}

	@Test
	@DisplayName("isErlaubt | Administratoren duerfen alle Domaenen, auch ohne hinterlegte Kompetenz")
	void isErlaubtAdmin() {
		final var cut = berechtigungAdmin();

		assertThat(OAuthDomain.values()).allSatisfy(domain -> assertThat(cut.isErlaubt(domain)).isTrue());
	}

	@Test
	@DisplayName("checkDomain | wirft nichts bei erlaubter Domaene")
	void checkDomainErlaubt() {
		final var cut = berechtigungOhneAdmin(true, false);

		assertThatCode(() -> cut.checkDomain(OAuthDomain.IT_NRW)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("checkDomain | wirft nichts bei schulbewerbung.de mit passender Kompetenz")
	void checkDomainErlaubtSchulbewerbung() {
		final var cut = berechtigungOhneAdmin(false, true);

		assertThatCode(() -> cut.checkDomain(OAuthDomain.SCHULBEWERBUNG)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("checkDomain | FORBIDDEN bei schulbewerbung.de ohne passende Kompetenz")
	void checkDomainVerbotenSchulbewerbung() {
		final var cut = berechtigungOhneAdmin(true, false);

		assertThatThrownBy(() -> cut.checkDomain(OAuthDomain.SCHULBEWERBUNG))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("SCHULBEWERBUNG")
				.extracting("status")
				.isEqualTo(Response.Status.FORBIDDEN);
	}

	@Test
	@DisplayName("checkDomain | FORBIDDEN bei nicht erlaubter Domaene")
	void checkDomainVerboten() {
		final var cut = berechtigungOhneAdmin(true, false);

		assertThatThrownBy(() -> cut.checkDomain(OAuthDomain.WENOM))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("WENOM")
				.extracting("status")
				.isEqualTo(Response.Status.FORBIDDEN);
	}
}
