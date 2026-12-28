<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>{{ isKurs ? "Kursunterricht" : "Klassenunterricht" }} {{ title }}</template>
		<template #modalContent>
			<div class="flex flex-col gap-4 text-left">
				<div>{{ role }}</div>
				<svws-ui-radio-group>
					<svws-ui-radio-option v-model="option" value="remove" name="option" label="Lehrkraft austragen" :disabled="isLoading" />
					<svws-ui-radio-option v-model="option" value="replace" name="option" label="Lehrkraft durch andere ersetzen" :disabled="isLoading" />
					<svws-ui-radio-option v-if="canDelete" v-model="option" value="delete" name="option"
						:label="`${isKurs ? 'Kursunterricht' : 'Klassenunterricht'} komplett entfernen`" :disabled="isLoading" />
				</svws-ui-radio-group>
				<ui-select v-if="option === 'replace'" label="Neue Lehrkraft" v-model="replacement" :manager="lehrerManager" :removable="false" required
					:disabled="isLoading" />
				<div class="flex gap-1 items-start text-ui-secondary">
					<span class="icon i-ri-information-line shrink-0" />
					<span>{{ hint }}</span>
				</div>
				<template v-if="option === 'delete'">
					<div v-if="checkResult === null" class="text-ui-secondary">Prüfe die Leistungsdaten …</div>
					<div v-else-if="checkResult.idsSchuelerMitNoten.isEmpty()">
						Es {{ (checkResult.idsLeistungsdaten.size() === 1) ? "wird 1 Leistungsdatensatz" : `werden ${checkResult.idsLeistungsdaten.size()} Leistungsdatensätze` }} entfernt.
					</div>
					<div v-else class="flex flex-col gap-1 text-ui-danger">
						<div class="flex gap-1 items-center font-bold">
							<span class="icon i-ri-error-warning-line icon-ui-danger shrink-0" />
							Nicht möglich, bei diesen Schülern sind bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst ({{ checkResult.idsSchuelerMitNoten.size() }})
						</div>
						<div v-for="name in namesWithNoten" :key="name">{{ name }}</div>
					</div>
				</template>
			</div>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('update:show', false)" :disabled="isLoading">Abbrechen</svws-ui-button>
			<svws-ui-button @click="execute" :disabled="!isValid || isLoading">{{ textButton }}</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef, watch } from "vue";

	import type { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import type { LehrerUnterrichtKlasseRow, LehrerUnterrichtKursRow, LehrerUnterrichtReplacement } from "~/states/lehrer/LehrerUnterrichtsdatenState";

	const props = defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
		/** Die Zeile des Klassen- oder Kursunterrichts */
		row: LehrerUnterrichtKlasseRow | LehrerUnterrichtKursRow;
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const unterrichtsdaten = useLehrerAuswahlState().unterrichtsdaten;

	const option = ref<"remove" | "replace" | "delete">("remove");
	const lehrer = shallowRef<LehrerUnterrichtReplacement[]>([]);
	const replacement = shallowRef<LehrerUnterrichtReplacement | null>(null);
	const isLoading = ref<boolean>(false);

	/** Das Ergebnis der Prüfung beim Entfernen des Unterrichts oder null, solange es nicht vorliegt */
	const checkResult = shallowRef<LehrerUnterrichtDeleteResponse | null>(null);

	const canDelete = computed<boolean>(() => unterrichtsdaten.canDeleteUnterricht(props.row));

	const namesWithNoten = computed<string[]>(() => (checkResult.value === null) ? []
		: unterrichtsdaten.getSchuelerNames(props.row, [...checkResult.value.idsSchuelerMitNoten]));

	const textButton = computed<string>(() => {
		switch (option.value) {
			case "replace": return "Ersetzen";
			case "delete": return "Entfernen";
			default: return "Austragen";
		}
	});

	const isKurs = computed<boolean>(() => "kurs" in props.row);

	const title = computed<string>(() => ("kurs" in props.row) ? props.row.kurs.kuerzel
		: `${props.row.klasse.kuerzel ?? ""}, ${unterrichtsdaten.getKuerzelFach(props.row.idFach)}${(props.row.kursart === "") ? "" : ` (${props.row.kursart})`}`);

	const role = computed<string>(() => {
		if (!("kurs" in props.row)) {
			return `Die Lehrkraft ist ${props.row.istZusatzkraft ? "Zusatzkraft" : "Fachlehrer"} in diesem Unterricht.`;
		}
		if (props.row.istNurInLeistungsdaten) {
			return `Die Lehrkraft ist nur in Leistungsdaten von Schülern dieses Kurses als Fachlehrer eingetragen.`;
		}
		return `Die Lehrkraft ist ${props.row.istZusatzkraft ? "weitere Lehrkraft" : "Kursleitung"} in diesem Kurs.`;
	});

	const hint = computed<string>(() => {
		const isReplace = option.value === "replace";
		if (option.value === "delete") {
			return ("kurs" in props.row) ? "Die Leistungsdaten aller Schüler des Kurses und der Kurs werden gelöscht, mit dem Kurs auch seine Klausuren in der "
				+ "Klausurplanung der Oberstufe und sein Unterricht in den Stundenplänen."
				: "Die Leistungsdaten der Schüler der Klasse in diesem Fach mit dieser Kursart, in denen die Lehrkraft Fachlehrer ist, werden gelöscht.";
		}
		if (!("kurs" in props.row)) {
			if (props.row.istZusatzkraft) {
				return isReplace ? "Die Zusatzkraft wird in den Leistungsdaten ersetzt, die Wochenstunden der Zusatzkraft bleiben erhalten."
					: "Die Zusatzkraft wird aus den Leistungsdaten ausgetragen und ihre Wochenstunden auf 0 gesetzt.";
			}
			return isReplace ? "Der Fachlehrer wird in den Leistungsdaten ersetzt." : "Der Fachlehrer wird aus den Leistungsdaten ausgetragen.";
		}
		if (props.row.istNurInLeistungsdaten) {
			return `Der Fachlehrer wird in den Leistungsdaten ${isReplace ? "ersetzt" : "ausgetragen"}, der Kurs bleibt unverändert.`;
		}
		if (props.row.istZusatzkraft) {
			return isReplace ? "Die weitere Lehrkraft wird im Kurs und als Zusatzkraft in den Leistungsdaten ersetzt."
				: "Die weitere Lehrkraft wird aus dem Kurs und als Zusatzkraft aus den Leistungsdaten ausgetragen, die Wochenstunden der Zusatzkraft werden auf 0 gesetzt.";
		}
		return isReplace ? "Die Kursleitung wird ersetzt, ebenso in den Leistungsdaten, in denen sie Fachlehrer ist. Abweichende Fachlehrer bleiben erhalten."
			: "Der Kurs hat danach keine Kursleitung. In den Leistungsdaten, in denen sie Fachlehrer ist, wird sie ebenfalls ausgetragen.";
	});

	const isValid = computed<boolean>(() => {
		switch (option.value) {
			case "replace": return replacement.value !== null;
			case "delete": return (checkResult.value !== null) && checkResult.value.idsSchuelerMitNoten.isEmpty();
			default: return true;
		}
	});

	// Die Reihenfolge aus dem State (Lehrkräfte mit Unterrichtsfach zuerst) bleibt erhalten
	const lehrerManager = new SelectManager<LehrerUnterrichtReplacement>({
		options: lehrer,
		sort: "unsorted",
		optionDisplayText: e => `${e.lehrer.kuerzel} (${e.lehrer.nachname}, ${e.lehrer.vorname})${e.hasUnterrichtsfach ? " – Unterrichtsfach" : ""}`,
		selectionDisplayText: e => `${e.lehrer.kuerzel} (${e.lehrer.nachname}, ${e.lehrer.vorname})`,
	});

	onMounted(async () => {
		const idFach = ("kurs" in props.row) ? props.row.kurs.idFach : props.row.idFach;
		lehrer.value = await unterrichtsdaten.loadLehrerReplacements(idFach, unterrichtsdaten.getLehrerExcluded(props.row));
	});

	// Prüft beim ersten Wählen des Entfernens, welche Leistungsdaten entfernt würden und bei welchen Schülern bereits Daten erfasst sind
	watch(option, async value => {
		if ((value === "delete") && (checkResult.value === null)) {
			checkResult.value = await unterrichtsdaten.checkDeleteUnterricht(unterrichtsdaten.createUnterrichtDelete(props.row));
		}
	});

	async function execute(): Promise<void> {
		if (!isValid.value || isLoading.value) {
			return;
		}
		isLoading.value = true;
		try {
			if (option.value === "delete") {
				await unterrichtsdaten.deleteUnterricht(unterrichtsdaten.createUnterrichtDelete(props.row));
				emit('update:show', false);
				return;
			}
			const idLehrerNeu = (option.value === "replace") ? (replacement.value?.lehrer.id ?? null) : null;
			await unterrichtsdaten.patchLehrer(("kurs" in props.row) ? unterrichtsdaten.createLehrerPatchKurs(props.row, idLehrerNeu)
				: unterrichtsdaten.createLehrerPatchKlasse(props.row, idLehrerNeu));
			emit('update:show', false);
		} finally {
			isLoading.value = false;
		}
	}

</script>
