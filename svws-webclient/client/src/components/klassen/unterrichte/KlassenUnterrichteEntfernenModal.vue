<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>{{ title }} entfernen</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left overflow-y-auto -m-1 p-1">
				<div class="flex gap-1 items-start text-ui-secondary">
					<span class="icon i-ri-information-line shrink-0" />
					<span>{{ hint }}</span>
				</div>
				<div v-if="checkError !== null" class="flex gap-1 items-start text-ui-danger">
					<span class="icon i-ri-error-warning-line icon-ui-danger shrink-0" />
					<span>{{ checkError }}</span>
				</div>
				<div v-else-if="checkResult === null" class="text-ui-secondary">Prüfe die Leistungsdaten …</div>
				<div v-else-if="checkResult.idsSchuelerMitNoten.isEmpty()" class="flex flex-col gap-1">
					<div class="font-bold">Betroffene Schüler ({{ row.schueler.length }})</div>
					<div v-for="s in row.schueler" :key="s.schueler.id">{{ s.schueler.nachname }}, {{ s.schueler.vorname }}</div>
					<div v-if="numberFurther > 0" class="flex gap-1 items-start text-ui-warning">
						<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
						<span>
							Außerdem {{ (numberFurther === 1) ? "wird 1 Leistungsdatensatz" : `werden ${numberFurther} Leistungsdatensätze` }} gelöscht, die hier nicht
							angezeigt werden, z.B. aus früheren Lernabschnitten nach einem Klassenwechsel.
						</span>
					</div>
				</div>
				<div v-else class="flex flex-col gap-1 text-ui-danger">
					<div class="flex gap-1 items-center font-bold">
						<span class="icon i-ri-error-warning-line icon-ui-danger shrink-0" />
						Nicht möglich, bei diesen Schülern sind bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst ({{ checkResult.idsSchuelerMitNoten.size() }})
					</div>
					<div v-for="s in unterrichtsdaten.getSchuelerNames(checkResult.idsSchuelerMitNoten)" :key="s.id">{{ s.name }}</div>
				</div>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('update:show', false)" :disabled="isLoading">Abbrechen</svws-ui-button>
			<svws-ui-button type="danger" @click="execute" :disabled="!isValid || isLoading">Entfernen</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef } from "vue";

	import type { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
	import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";

	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import type { KlassenKursunterrichtRow, KlassenUnterrichtRow } from "~/states/klassen/KlassenUnterrichtsdatenState";

	const props = defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
		/** Die Zeile des Unterrichts, der entfernt wird */
		row: KlassenUnterrichtRow | KlassenKursunterrichtRow;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useKlassenAuswahlState().unterrichtsdaten;

	/** Das Ergebnis der Prüfung oder null, solange es nicht vorliegt */
	const checkResult = shallowRef<LehrerUnterrichtDeleteResponse | null>(null);
	/** Der Grund, weshalb der Unterricht nicht entfernt oder nicht geprüft werden konnte, oder null */
	const checkError = ref<string | null>(null);
	const isLoading = ref<boolean>(false);

	const isValid = computed<boolean>(() => (checkResult.value !== null) && checkResult.value.idsSchuelerMitNoten.isEmpty());

	/** Die Anzahl der Leistungsdaten, die außer denen der angezeigten Schüler entfernt werden, z.B. aus früheren Lernabschnitten */
	const numberFurther = computed<number>(() => {
		const ids = new Set(props.row.schueler.map(s => s.leistungsdaten?.id));
		return [...(checkResult.value?.idsLeistungsdaten ?? [])].filter(id => !ids.has(id)).length;
	});

	const title = computed<string>(() => {
		if ("kurs" in props.row) {
			return `Kurs ${props.row.kurs.kuerzel}`;
		}
		return `Klassenunterricht ${unterrichtsdaten.getKuerzelFach(props.row.idFach)}` + ((props.row.kursart === null) ? "" : ` (${props.row.kursart})`);
	});

	const hint = computed<string>(() => {
		if ("kurs" in props.row) {
			return "Die Leistungsdaten aller Schüler des Kurses und der Kurs werden gelöscht, mit dem Kurs auch seine Klausuren in der Klausurplanung der "
				+ "Oberstufe und sein Unterricht in den Stundenplänen.";
		}
		return (props.row.idLehrer === null)
			? "Die Leistungsdaten der Schüler der Klasse in diesem Fach mit dieser Kursart und ohne Lehrkraft werden gelöscht."
			: `Die Leistungsdaten der Schüler der Klasse in diesem Fach mit dieser Kursart bei ${unterrichtsdaten.getKuerzelLehrer(props.row.idLehrer)} werden gelöscht.`;
	});

	onMounted(async () => {
		try {
			checkResult.value = await unterrichtsdaten.checkDeleteUnterricht(unterrichtsdaten.createUnterrichtDelete(props.row));
		} catch (e) {
			if (e instanceof UserNotificationException) {
				checkError.value = e.message;
				return;
			}
			checkError.value = "Die Leistungsdaten konnten nicht geprüft werden.";
			throw e;
		}
	});

	async function execute(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			await unterrichtsdaten.deleteUnterricht(unterrichtsdaten.createUnterrichtDelete(props.row));
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
