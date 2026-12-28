<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe>
			<hilfe-klassen-unterrichte />
		</svws-ui-modal-hilfe>
	</Teleport>
	<Teleport v-if="klassenState.stundentafeln.isAvailable || klassenState.unterrichtsdaten.hatKompetenzStundentafel" to=".svws-sub-nav-target" defer>
		<svws-ui-sub-nav>
			<div class="flex gap-2 items-center">
				<div class="text-button font-normal">Stundentafel:</div>
				<stundentafel-zuweisen-modal v-if="klassenState.stundentafeln.isAvailable" :stundentafeln :liste="klassenState.stundentafeln" :target="`der Schüler der Klasse ${klasse.kuerzel ?? ''}`"
					:assign="klassenState.assignStundentafel" v-slot="{ openModal }">
					<svws-ui-button type="transparent" class="subNavigationFocusField" :disabled="(stundentafeln.length === 0) || !klassenState.stundentafeln.hatKompetenzKlasse(klasse.id)" @click="openModal()"
						title="Übernimmt die Fächer einer Stundentafel des Jahrgangs in die Leistungsdaten der Schüler der Klasse">
						<span class="icon-sm i-ri-table-line" /> Zuweisen
					</svws-ui-button>
				</stundentafel-zuweisen-modal>
				<svws-ui-button v-if="klassenState.unterrichtsdaten.hatKompetenzStundentafel" type="transparent" class="subNavigationFocusField"
					:disabled="!canCreateStundentafel" @click="showModalStundentafel = true"
					title="Erstellt aus dem Unterricht der Klasse eine neue Stundentafel für den Jahrgang der Klasse">
					<span class="icon-sm i-ri-add-line" /> Aus Unterricht erstellen
				</svws-ui-button>
			</div>
		</svws-ui-sub-nav>
	</Teleport>
	<klassen-unterrichte-stundentafel-modal v-if="showModalStundentafel" :show="true" @update:show="showModalStundentafel = false" />
	<div class="page page-flex-row">
		<div class="flex flex-col gap-y-16 lg:gap-y-20 h-full overflow-y-auto pr-4 scrollbar-thin w-full max-w-280">
			<svws-ui-content-card title="Klassenunterricht">
				<klassen-unterrichte-klassenunterricht />
			</svws-ui-content-card>
			<svws-ui-content-card title="Kursunterricht">
				<klassen-unterrichte-kursunterricht />
			</svws-ui-content-card>
			<svws-ui-content-card v-if="klassenState.unterrichtsdaten.kursgruppen.length > 0" title="Kursgruppen">
				<klassen-unterrichte-kursgruppen />
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
	import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const klassenState = useKlassenAuswahlState();

	/** Gibt an, ob das Modal zum Erstellen einer Stundentafel angezeigt wird */
	const showModalStundentafel = ref<boolean>(false);

	const klasse = computed<KlassenDaten>(() => klassenState.stammdaten.datenOrException());

	// Die Schulgliederung -1 bedeutet, dass der Klasse keine eindeutige Schulgliederung zugeordnet ist
	const stundentafeln = computed<Stundentafel[]>(() => klassenState.stundentafeln.getStundentafeln(klasse.value.idJahrgang,
		(klasse.value.idSchulgliederung < 0) ? null : klasse.value.idSchulgliederung, klasse.value.idFachklasse));

	/** Eine Stundentafel wird für den Jahrgang der Klasse erstellt, daher muss dieser eindeutig sein */
	const canCreateStundentafel = computed<boolean>(() => (klasse.value.idJahrgang !== null)
		&& ((klassenState.unterrichtsdaten.klassenunterricht.length > 0) || (klassenState.unterrichtsdaten.kursunterricht.length > 0)));

</script>
