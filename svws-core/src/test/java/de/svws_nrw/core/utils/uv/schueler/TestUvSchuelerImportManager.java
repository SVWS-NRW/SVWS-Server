package de.svws_nrw.core.utils.uv.schueler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

class TestUvSchuelerImportManager {

	/* Prüft auf der JVM, dass Anlage und Änderung dieselbe Klassenreferenz und alle erlaubten Jahrgänge erhalten. */
	@Test
	void gemeinsameKlasseMitWiderspruechlichenVorlagen() {
		final var anlage = new UvSchuelerZielauswahl();
		anlage.idSchueler = 1L;
		anlage.idJahrgang = 5L;
		anlage.kuerzelNeueKlasse = "05a";
		anlage.idsJahrgaengeErlaubt.add(5L);
		anlage.idVorlagenklasse = 7L;
		final var aenderung = new UvSchuelerZielauswahl();
		aenderung.idSchueler = 2L;
		aenderung.imPlan = true;
		aenderung.idJahrgang = 6L;
		aenderung.kuerzelNeueKlasse = "05A";
		aenderung.idsJahrgaengeErlaubt.addAll(List.of(5L, 6L));
		aenderung.idVorlagenklasse = 8L;

		final var auftrag = UvSchuelerImportManager.erstelleSyncAuftrag(1L, 2L, List.of(anlage, aenderung), List.of());

		assertEquals(1, auftrag.neueKlassen.size());
		final var klasse = auftrag.neueKlassen.getFirst();
		assertEquals(klasse.id, auftrag.anlagen.getFirst().idKlasse);
		assertEquals(klasse.id, auftrag.aenderungen.getFirst().idKlasse);
		assertEquals(List.of(5L, 6L), klasse.idsJahrgaengeErlaubt);
		assertNull(klasse.idVorlagenklasse);
	}

}
