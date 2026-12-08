package de.svws_nrw.service.lehrer.personaldaten;

import java.util.List;
import java.util.Map;

import de.svws_nrw.asd.data.lehrer.LehrerLehramtEintrag;
import de.svws_nrw.asd.data.lehrer.LehrerPersonalabschnittsdaten;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrer;
import de.svws_nrw.mapper.lehrer.personaldaten.LehrerPersonaldatenMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.service.lehrer.lehramt.LehrerLehramtService;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests für das Laden der Personaldaten mehrerer Lehrkräfte.
 */
@ExtendWith(MockitoExtension.class)
class LehrerPersonaldatenGetListTest {

	@Mock
	private LehrerRepository repository;

	@Mock
	private LehrerPersonalabschnittsdatenService personalabschnittsdatenService;

	@Mock
	private LehrerLehramtService lehramtService;

	private LehrerPersonaldatenService service;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new LehrerPersonaldatenService(repository, Mappers.getMapper(LehrerPersonaldatenMapper.class), personalabschnittsdatenService, lehramtService);
	}

	@Test
	@DisplayName("liefert die Personaldaten mit den jeweils eigenen Abschnittsdaten und Lehrämtern, unbekannte IDs fehlen")
	void getList() {
		final var abschnitt = new LehrerPersonalabschnittsdaten();
		abschnitt.id = 11L;
		final var lehramt = new LehrerLehramtEintrag();
		when(repository.findListByIds(List.of(1L, 2L, 99L))).thenReturn(List.of(new DTOLehrer(1L, "MUS", "Mustermann"), new DTOLehrer(2L, "BEI", "Beispiel")));
		when(personalabschnittsdatenService.getMapByIdLehrer(List.of(1L, 2L))).thenReturn(Map.of(1L, List.of(abschnitt)));
		when(lehramtService.getMapByIdLehrer(List.of(1L, 2L))).thenReturn(Map.of(2L, List.of(lehramt)));

		final var result = service.getList(List.of(1L, 2L, 99L));

		assertThat(result).extracting(d -> d.id).containsExactly(1L, 2L);
		assertThat(result.get(0).abschnittsdaten).containsExactly(abschnitt);
		assertThat(result.get(0).lehraemter).isEmpty();
		assertThat(result.get(1).abschnittsdaten).isEmpty();
		assertThat(result.get(1).lehraemter).containsExactly(lehramt);
	}

	@Test
	@DisplayName("eine leere oder fehlende ID-Liste liefert eine leere Liste ohne Datenbankzugriff")
	void getListLeer() {
		assertThat(service.getList(null)).isEmpty();
		assertThat(service.getList(List.of())).isEmpty();
		verifyNoInteractions(repository, personalabschnittsdatenService, lehramtService);
	}

}
