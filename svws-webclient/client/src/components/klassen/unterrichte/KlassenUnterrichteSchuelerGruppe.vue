<template>
	<div class="flex flex-col gap-2">
		<div class="flex gap-1 items-center font-bold" :class="{ 'text-ui-warning': gruppe.istHinweis }">
			<span v-if="gruppe.istHinweis" class="icon i-ri-question-fill icon-ui-warning shrink-0" />
			{{ gruppe.titel }} ({{ gruppe.schueler.length }})
		</div>
		<ul class="flex flex-col gap-1">
			<li v-for="eintrag in gruppe.schueler" :key="eintrag.schueler.id" class="flex gap-2 items-center">
				<svws-ui-checkbox v-if="aktion !== null" :model-value="ausgewaehlt.has(eintrag.schueler.id)" :disabled="!isSelectable(eintrag.schueler) || istBestaetigung || isLoading"
					:title="`${getName(eintrag.schueler)} auswählen`" @update:model-value="value => setSelected(eintrag.schueler.id, value)" />
				<button type="button" class="inline-flex items-center gap-1 text-left"
					:title="`Zu den Leistungsdaten von ${getName(eintrag.schueler)}`" @click="gotoLeistungsdaten(eintrag.schueler)">
					<span class="icon-sm i-ri-link" />
					{{ getName(eintrag.schueler) }}
				</button>
				<span v-if="eintrag.leistungsdaten !== null" class="text-ui-secondary">
					{{ eintrag.abweichung ?? [eintrag.leistungsdaten.kursart, unterrichtsdaten.getKuerzelLehrer(eintrag.leistungsdaten.idLehrer)].filter(Boolean).join(", ") }}
				</span>
				<span v-if="aktion?.gesperrt?.has(eintrag.schueler.id)" class="text-ui-secondary">– {{ aktion.gesperrt.get(eintrag.schueler.id) }}</span>
				<span v-else-if="aktion?.hinweise?.has(eintrag.schueler.id)" class="inline-flex gap-1 items-center text-ui-warning">
					<span class="icon-sm i-ri-question-fill icon-ui-warning shrink-0" />
					{{ aktion.hinweise.get(eintrag.schueler.id) }}
				</span>
			</li>
		</ul>
		<template v-if="aktion !== null">
			<div v-if="aktion.hinweis !== undefined" class="flex gap-1 items-start text-ui-warning">
				<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
				<span>{{ aktion.hinweis }}</span>
			</div>
			<div v-if="istBestaetigung" class="flex flex-col gap-2">
				<div class="flex gap-1 items-start text-ui-danger">
					<span class="icon i-ri-error-warning-line icon-ui-danger shrink-0" />
					<span>{{ aktion.bestaetigung }}</span>
				</div>
				<div class="flex gap-2">
					<svws-ui-button type="secondary" @click="istBestaetigung = false" :disabled="isLoading">Abbrechen</svws-ui-button>
					<svws-ui-button type="danger" @click="execute" :disabled="isLoading">Endgültig {{ aktion.label.toLowerCase() }} ({{ ausgewaehlt.size }})</svws-ui-button>
				</div>
			</div>
			<div v-else class="flex gap-2">
				<svws-ui-button type="secondary" @click="start" :disabled="(ausgewaehlt.size === 0) || isLoading">{{ aktion.label }} ({{ ausgewaehlt.size }})</svws-ui-button>
				<svws-ui-button v-if="aktion.bestaetigung === undefined" type="transparent" @click="selectAll" :disabled="isLoading">Alle auswählen</svws-ui-button>
			</div>
		</template>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { Schueler } from "@core/asd/data/schueler/Schueler";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenUnterrichtSchuelerAktion, KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

	const props = defineProps<{
		/** Die Gruppe der Schüler */
		gruppe: KlassenUnterrichtSchuelerGruppe;
	}>();

	const emit = defineEmits<{
		/** Es wird zu den Leistungsdaten eines Schülers gewechselt */
		'leistungsdaten': [];
	}>();

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Die Aktion für ausgewählte Schüler oder null, wenn die Gruppe nur angezeigt wird */
	const aktion = computed<KlassenUnterrichtSchuelerAktion | null>(() => props.gruppe.aktion ?? null);

	/** Die IDs der gewählten Schüler, zu Beginn ist niemand gewählt */
	const auswahl = ref<Set<number>>(new Set());

	/** Die IDs der gewählten Schüler, die noch zu der Gruppe gehören und wählbar sind */
	const ausgewaehlt = computed<Set<number>>(() => new Set(
		props.gruppe.schueler.filter(e => auswahl.value.has(e.schueler.id) && isSelectable(e.schueler)).map(e => e.schueler.id)));

	/** Gibt an, ob die Aktion noch zu bestätigen ist */
	const istBestaetigung = ref<boolean>(false);
	const isLoading = ref<boolean>(false);

	function getName(schueler: Schueler): string {
		return `${schueler.nachname}, ${schueler.vorname}`;
	}

	/** Solange die Prüfung noch läuft, ist kein Schüler wählbar */
	function isSelectable(schueler: Schueler): boolean {
		const gesperrt = aktion.value?.gesperrt ?? null;
		return (gesperrt !== null) && !gesperrt.has(schueler.id);
	}

	function setSelected(idSchueler: number, value: boolean): void {
		const neu = new Set(auswahl.value);
		if (value) {
			neu.add(idSchueler);
		} else {
			neu.delete(idSchueler);
		}
		auswahl.value = neu;
	}

	function selectAll(): void {
		auswahl.value = new Set(props.gruppe.schueler.map(e => e.schueler.id));
	}

	async function start(): Promise<void> {
		if (aktion.value?.bestaetigung === undefined) {
			await execute();
		} else {
			istBestaetigung.value = true;
		}
	}

	async function execute(): Promise<void> {
		if ((aktion.value === null) || (ausgewaehlt.value.size === 0) || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			await aktion.value.execute([...ausgewaehlt.value]);
			auswahl.value = new Set();
		} finally {
			istBestaetigung.value = false;
			isLoading.value = false;
		}
	}

	async function gotoLeistungsdaten(schueler: Schueler): Promise<void> {
		emit('leistungsdaten');
		await unterrichtsdaten.gotoLeistungsdaten(schueler.id);
	}

</script>
