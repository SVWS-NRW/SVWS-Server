package de.svws_nrw.mapper.schule.katalog.floskel;

import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.service.schule.katalog.floskel.FloskelJahrgangZuordnungCreateRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FloskelJahrgangZuordnungMapperTest {

	private final FloskelJahrgangZuordnungMapper mapper = FloskelJahrgangZuordnungMapper.INSTANCE;

	@Test
	@DisplayName("toApi | mappt alle Felder")
	void toApi() {
		assertThat(mapper.toApi(new DTOFloskelnJahrgaenge(1L, 2L, 3L)))
				.extracting(r -> r.id, r -> r.idFloskel, r -> r.idJahrgang)
				.containsExactly(1L, 2L, 3L);
	}

	@Test
	@DisplayName("toApi | null liefert null")
	void toApi_null() {
		assertThat(mapper.toApi(null)).isNull();
	}

	@Test
	@DisplayName("toDomain | mappt Floskel und Jahrgang ohne ID")
	void toDomain() {
		final var request = new FloskelJahrgangZuordnungCreateRequest();
		request.idFloskel = 2L;
		request.idJahrgang = 3L;

		assertThat(mapper.toDomain(request))
				.extracting(r -> r.id, r -> r.idFloskel, r -> r.idJahrgang)
				.containsExactly(0L, 2L, 3L);
	}

	@Test
	@DisplayName("toDomain | null liefert null")
	void toDomain_null() {
		assertThat(mapper.toDomain(null)).isNull();
	}

}
