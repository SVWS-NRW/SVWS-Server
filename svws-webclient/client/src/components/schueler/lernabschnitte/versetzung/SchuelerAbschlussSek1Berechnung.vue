<template>
	<svws-ui-content-card v-if="abschluss.daten !== null" :title="`Berechnung nach der APO-S I für ${(abschluss.bereich === 'Gymnasium') ? 'das' : 'die'} ${abschluss.bereich}`">
		<p v-if="abschluss.faecher === null" class="text-ui-secondary">
			Die Berechnung ist nur für den aktuellen Lernabschnitt des Schuljahresabschnittes möglich, nicht für Lernabschnitte vor einem Wechsel.
		</p>
		<div v-else class="flex flex-col gap-4">
			<p v-if="abschlussBisher !== null">Bisher erworbener Abschluss: {{ abschlussBisher }}</p>
			<ui-table-grid name="Fächer der Abschlussberechnung" :manager="() => gridManager" hide-selection class="w-full max-w-full">
				<template #header>
					<th v-for="col of gridManager.cols.values()" :key="col.name" :title="col.name" class="text-left">{{ col.kuerzel }}</th>
				</template>
				<template #default="{ row: { fach } }">
					<td class="text-left" :class="getBackgroundClass(fach)" :title="fach.bezeichnung ?? undefined">{{ Sek1AbschlussManager.getKuerzelSchule(fach) }}</td>
					<td class="text-left" :class="getBackgroundClass(fach)">{{ fach.kuerzel }}</td>
					<td class="text-left" :class="getBackgroundClass(fach)">{{ fach.kursart || "—" }}</td>
					<td class="text-left" :class="[getBackgroundClass(fach), { 'font-bold text-ui-danger': fach.note > 4 }]">{{ formatNote(fach.note) }}</td>
					<td class="text-left" :class="getBackgroundClass(fach)">{{ formatNote(fach.noteHalbjahr) }}</td>
					<td class="text-left" :class="getBackgroundClass(fach)">{{ (fach.istGemahnt === null) ? "—" : (fach.istGemahnt ? "ja" : "nein") }}</td>
				</template>
				<template #footer v-if="rows.length === 0">
					<td class="col-span-full text-left text-ui-secondary">Es sind keine Leistungsdaten für die Berechnung vorhanden.</td>
				</template>
			</ui-table-grid>
			<p class="text-ui-secondary">Grau hinterlegt: {{ hinweisFaechergruppe }}. Die Noten können unter „Leistungsdaten“ bearbeitet werden.</p>
			<template v-if="abschluss.hatKompetenzUpdate">
				<svws-ui-checkbox type="toggle" v-model="mahnungen" title="Nicht ausreichende Leistungen, die nicht gemahnt wurden, können bei der Versetzung unberücksichtigt bleiben (§ 7 Abs. 4 APO-S I)">
					Fehlende Mahnungen bei der Versetzung berücksichtigen
				</svws-ui-checkbox>
				<div>
					<svws-ui-button :disabled="isPending" @click="startBerechnung">Versetzung und Abschluss berechnen</svws-ui-button>
				</div>
				<div v-if="hinweise.length > 0" class="text-ui-danger" role="alert">
					<p class="font-bold">Die Berechnung war nicht möglich, es wurde nichts geändert.</p>
					<p v-for="(hinweis, index) of hinweise" :key="index">{{ hinweis }}</p>
				</div>
			</template>
		</div>
	</svws-ui-content-card>
	<svws-ui-modal v-model:show="showModal">
		<template #modalTitle>Erneut berechnen</template>
		<template #modalDescription>
			Zu dem Lernabschnitt sind bereits Angaben zur Versetzung oder zum Abschluss eingetragen. Sollen diese durch das Ergebnis der Berechnung ersetzt werden?
			<template v-if="abschluss.hatAnderePruefungsordnung">
				Dabei wird auch die Prüfungsordnung {{ lernabschnitte.lernabschnitt.pruefungsOrdnung }} ersetzt.
			</template>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="showModal = false">Abbrechen</svws-ui-button>
			<svws-ui-button @click="berechne">Berechnen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, ref, watch } from "vue";

	import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
	import { RSAbschlussManager } from "@core/core/abschluss/rs/RSAbschlussManager";
	import { Sek1AbschlussManager } from "@core/core/abschluss/sek1/Sek1AbschlussManager";
	import type { AbschlussFach } from "@core/core/data/abschluss/AbschlussFach";
	import { GridManager } from "@ui/ui/controls/tablegrid/GridManager";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	/** Eine Zeile der Tabelle. Ein Fach kann bei fehlerhaften Leistungsdaten mehrfach vorkommen, daher wird der Index als Schlüssel verwendet. */
	interface FachRow {
		index: number;
		fach: AbschlussFach;
	}

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const abschluss = lernabschnitte.abschluss;

	/** Gibt an, ob nicht gemahnte Leistungen nach § 7 Abs. 4 APO-S I unberücksichtigt bleiben können */
	const mahnungen = ref<boolean>(true);

	/** Gibt an, ob die Rückfrage vor dem Überschreiben vorhandener Angaben angezeigt wird */
	const showModal = ref<boolean>(false);

	const isPending = ref<boolean>(false);

	/** Die Gründe, warum die letzte Berechnung nicht möglich war */
	const hinweise = ref<string[]>([]);

	const rows = computed<FachRow[]>(() => abschluss.faecherSortiert.map((fach, index) => ({ index, fach })));

	const abschlussBisher = computed<string | null>(() => {
		const id = abschluss.faecher?.idAbschlussBisher ?? null;
		return (id === null) ? null : SchulabschlussAllgemeinbildend.data().getEintragByID(id)?.text ?? null;
	});

	/** Die Regelungen, nach denen sich die grau hinterlegten Fächer richten */
	const hinweisFaechergruppe = computed<string>(() => {
		if (abschluss.bereich === "Gymnasium") {
			return "Fächergruppe nach § 27 APO-S I mit der ersten und zweiten Fremdsprache" + ((abschluss.faecher?.jahrgang === "10") ? " (Versetzung und MSA)" : " (Versetzung)");
		}
		const istRealschule = (abschluss.bereich === "Realschule");
		if (istRealschule && !RSAbschlussManager.istHauptschulbildungsgang(abschluss.faecher?.schulgliederung ?? null)) {
			return "Fächergruppe nach § 26 APO-S I (Versetzung und MSA)";
		}
		switch (abschluss.faecher?.jahrgang) {
			case "09": return "Fächergruppe nach § 25 APO-S I, für die Voraussetzungen der Klasse 10 Typ B zählt auch Englisch dazu (§ 25 Abs. 3)";
			case "10": return istRealschule ? "Fächergruppe für den EESA nach § 41 APO-S I" : "Fächergruppe für den Abschluss der Klasse 10, beim Typ A für den EESA nach § 41 und beim Typ B für den MSA nach § 42 APO-S I";
			default: return "Fächergruppe nach § 25 APO-S I (Versetzung)";
		}
	});

	const gridManager = new GridManager<number, FachRow, FachRow[]>({
		daten: rows,
		getRowKey: row => row.index,
		columns: [
			{ kuerzel: "Fach", name: "Kürzel des Faches an der Schule", width: "minmax(4rem, 1fr)" },
			{ kuerzel: "Gewertet als", name: "Fach, als welches die Note in die Berechnung eingeht", width: "minmax(5.5rem, 1fr)" },
			{ kuerzel: "Kursart", name: "Kursart", width: "5rem" },
			{ kuerzel: "Note", name: "Note", width: "3rem" },
			{ kuerzel: "Halbjahr", name: "Note im Halbjahreszeugnis", width: "4.5rem" },
			{ kuerzel: "Gemahnt", name: "Nicht ausreichende Leistung wurde gemahnt", width: "4.5rem" },
		],
	});

	// Die Rückfrage und die Hinweise gehören zu dem Lernabschnitt, für den die Berechnung gestartet wurde
	watch(() => abschluss.faecher, () => {
		showModal.value = false;
		hinweise.value = [];
	});

	function getBackgroundClass(fach: AbschlussFach): string {
		return abschluss.istFaechergruppe1(fach) ? "bg-ui-50" : "";
	}

	function formatNote(note: number | null): string {
		return ((note === null) || (note < 1)) ? "—" : note.toString();
	}

	async function startBerechnung(): Promise<void> {
		if (abschluss.hatEintraege) {
			showModal.value = true;
			return;
		}
		await berechne();
	}

	async function berechne(): Promise<void> {
		showModal.value = false;
		isPending.value = true;
		try {
			const ergebnis = await abschluss.berechne(mahnungen.value);
			// Trennlinien aus dem Log werden nicht angezeigt
			hinweise.value = ((ergebnis === null) || ergebnis.istBerechnet) ? [] : [...ergebnis.log].filter(zeile => !/^[_=\s]*$/.test(zeile));
		} finally {
			isPending.value = false;
		}
	}

</script>
