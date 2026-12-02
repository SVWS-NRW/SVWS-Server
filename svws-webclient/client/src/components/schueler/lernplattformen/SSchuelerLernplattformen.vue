<template>
	<!-- Ohne geladene Lernplattformen, z.B. beim Verlassen der Ansicht nach dem Verwerfen der Daten, wird nichts angezeigt -->
	<div v-if="lernplattformen.hasDaten" class="page page-grid-cards">
		<svws-ui-content-card class="col-span-full">
			<svws-ui-table :items="lernplattformenProxies" :columns
				no-data-text="Aktuell gibt es keine Einträge im Katalog 'Lernplattformen'."
				:no-data="noEntries">
				<template #cell(idLernplattform)="{ rowData }">
					{{ getBezeichnungLernplattform(rowData.proxy.idLernplattform) }}
				</template>
				<template #cell(EinwilligungAbgefragt)="{ rowData }">
					<svws-ui-checkbox v-model="rowData.proxy.einwilligungAbgefragt" :readonly />
				</template>
				<template #cell(EinwilligungNutzung)="{ rowData }">
					<svws-ui-checkbox v-model="rowData.proxy.einwilligungNutzung" :readonly />
				</template>
				<template #cell(benutzername)="{ rowData }">
					{{ rowData.proxy.benutzername }}
				</template>
				<template #cell(initialKennwort)="{ rowData }">
					{{ rowData.proxy.initialKennwort }}
				</template>
			</svws-ui-table>
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">
	import { computed } from "vue";

	import type { SchuelerLernplattform } from "@core/core/data/schueler/SchuelerLernplattform";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useLernplattformenState } from "@ui/states/kataloge/LernplattformenState";
	import type { DataTableColumn } from "@ui/types";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	import { SchuelerLernplattformenModelProxy } from "./modelProxy/SchuelerLernplattformenModelProxy";

	const lernplattformen = useSchuelerAuswahlState().lernplattformen;
	const benutzerState = useBenutzerState();
	const lernplattformenState = useLernplattformenState();

	const hatKompetenzAendern = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN));
	const readonly = computed(() => !hatKompetenzAendern.value);
	const noEntries = computed<boolean>(() => lernplattformen.liste.entries.isEmpty());
	const lernplattformenProxies = computed(() => {
		const result = new ArrayList<SchuelerLernplattformenModelProxy>();
		for (const lernplattform of lernplattformen.liste.entries) {
			const modelProxy = new SchuelerLernplattformenModelProxy(() => lernplattform, (data: Partial<SchuelerLernplattform>) => lernplattformen.liste.patch(data, lernplattform.idLernplattform));
			result.add(modelProxy);
		}
		return result;
	});

	const columns: DataTableColumn[] = [
		{ key: "idLernplattform", label: "Lernplattform", sortable: true },
		{ key: "EinwilligungAbgefragt", label: "Einwilligung Abgefragt", sortable: true },
		{ key: "EinwilligungNutzung", label: "Einwilligung Nutzung", sortable: true },
		{ key: "benutzername", label: "Benutzername", sortable: true },
		{ key: "initialKennwort", label: "InitialKennwort", sortable: true },
	];

	function getBezeichnungLernplattform(idLernplattform: number): string {
		return lernplattformenState.lernplattformen.byId.get(idLernplattform)?.bezeichnung ?? "";
	}

</script>
