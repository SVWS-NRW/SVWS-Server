package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import java.util.Optional;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NeuaufnahmeTargetServiceTest {

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@InjectMocks
	private NeuaufnahmeTargetService service;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	private static Schuljahresabschnitt abschnitt(final long id, final int schuljahr, final int halbjahr) {
		final Schuljahresabschnitt abschnitt = new Schuljahresabschnitt();
		abschnitt.id = id;
		abschnitt.schuljahr = schuljahr;
		abschnitt.abschnitt = halbjahr;
		return abschnitt;
	}

	@Test
	@DisplayName("determineNeuaufnahmeTarget: Gymnasium liefert den ersten Abschnitt des nächsten Schuljahres und den Jahrgang 05")
	void determineNeuaufnahmeTarget_gymnasium_returnsJahrgang05() {
		when(eigeneSchuleService.getSchuljahr()).thenReturn(2026);
		when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.GY);
		when(schuljahresabschnittService.findBySchuljahrAndAbschnitt(2027, 1)).thenReturn(Optional.of(abschnitt(77L, 2027, 1)));
		when(jahrgangRepository.findFirstByAsdJahrgang("05")).thenReturn(Optional.of(new DTOJahrgang(505L)));

		final NeuaufnahmeTarget target = service.determineNeuaufnahmeTarget();

		assertThat(target).isEqualTo(new NeuaufnahmeTarget(77L, 2027, 505L));
	}

	@Test
	@DisplayName("determineNeuaufnahmeTarget: fehlender Schuljahresabschnitt führt zu CONFLICT mit Schuljahr und Abschnitt in der Meldung")
	void determineNeuaufnahmeTarget_schuljahresabschnittMissing_throwsConflict() {
		when(eigeneSchuleService.getSchuljahr()).thenReturn(2026);
		when(schuljahresabschnittService.findBySchuljahrAndAbschnitt(2027, 1)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.determineNeuaufnahmeTarget())
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e.getStatus()).isEqualTo(Status.CONFLICT);
					assertThat(e.getBody()).isEqualTo("Der erste Schuljahresabschnitt des Schuljahres 2027 existiert noch nicht. "
							+ "Die Schüler können erst angelegt werden, wenn er angelegt ist.");
				});
		verifyNoInteractions(jahrgangRepository);
	}

	@Test
	@DisplayName("determineNeuaufnahmeTarget: Grundschule hat keinen Nachfolger-Jahrgang, die Jahrgangs-ID ist null")
	void determineNeuaufnahmeTarget_grundschule_noSuccessor_idJahrgangNull() {
		when(eigeneSchuleService.getSchuljahr()).thenReturn(2026);
		when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.G);
		when(schuljahresabschnittService.findBySchuljahrAndAbschnitt(2027, 1)).thenReturn(Optional.of(abschnitt(77L, 2027, 1)));

		final NeuaufnahmeTarget target = service.determineNeuaufnahmeTarget();

		assertThat(target).isEqualTo(new NeuaufnahmeTarget(77L, 2027, null));
		verifyNoInteractions(jahrgangRepository);
	}

	@Test
	@DisplayName("determineNeuaufnahmeTarget: hat die Schule keinen Jahrgang zum Nachfolger, ist die Jahrgangs-ID null")
	void determineNeuaufnahmeTarget_noJahrgangOfSchuleForSuccessor_idJahrgangNull() {
		when(eigeneSchuleService.getSchuljahr()).thenReturn(2026);
		when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.GY);
		when(schuljahresabschnittService.findBySchuljahrAndAbschnitt(2027, 1)).thenReturn(Optional.of(abschnitt(77L, 2027, 1)));
		when(jahrgangRepository.findFirstByAsdJahrgang("05")).thenReturn(Optional.empty());

		final NeuaufnahmeTarget target = service.determineNeuaufnahmeTarget();

		assertThat(target).isEqualTo(new NeuaufnahmeTarget(77L, 2027, null));
	}

}
