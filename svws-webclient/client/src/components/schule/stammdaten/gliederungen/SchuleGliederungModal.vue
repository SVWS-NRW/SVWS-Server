<template>
	<svws-ui-modal :show @update:show="emit('closeModal')">
		<template #modalTitle>{{ isPatch ? "Gliederung bearbeiten" : "Gliederung hinzufügen" }}</template>
		<template #modalContent>
			<svws-ui-input-wrapper :grid="1" class="text-left">
				<ui-select label="Gliederung"
					v-model="auswahl"
					:manager="selectManager"
					:readonly="isPatch"
					:removable="false"
					required statistics />
				<svws-ui-checkbox v-if="mitDoppelqualifikation" v-model="data.proxy.istDoppelqualifikation">
					Doppelqualifikation
				</svws-ui-checkbox>
				<svws-ui-input-number placeholder="Sortierung"
					v-model="data.proxy.sortierung"
					:validation="() => data.getFehler('sortierung')"
					:min="0" :removeable="false" required />
				<svws-ui-checkbox v-model="data.proxy.istSichtbar">Sichtbar</svws-ui-checkbox>
			</svws-ui-input-wrapper>
		</template>
		<template #modalActions>
			<svws-ui-button type="secondary" @click="emit('closeModal')">Abbrechen</svws-ui-button>
			<svws-ui-button @click="emit('save')" :disabled="saveDisabled">Speichern</svws-ui-button>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import type { SchuleSchulgliederungModelProxy } from "~/components/schule/stammdaten/gliederungen/modelproxy/SchuleSchulgliederungModelProxy";

	const props = defineProps<{
		data: SchuleSchulgliederungModelProxy;
		show: boolean;
		isPatch: boolean;
		mitDoppelqualifikation: boolean;
		getAuswahl: () => SchulgliederungKatalogEintrag[];
	}>();

	const emit = defineEmits<{
		'closeModal': [];
		'save': [];
	}>();

	const auswahl = computed<SchulgliederungKatalogEintrag | null>({
		get: () => Schulgliederung.data().getEintragByID(props.data.proxy.idSchulgliederung),
		set: (value) => props.data.proxy.idSchulgliederung = value?.id ?? -1,
	});

	// Beim Bearbeiten steht nur die vorhandene Gliederung zur Auswahl, beim Hinzufügen die noch nicht vorhandenen
	const selectManager = new SelectManager({
		options: computed<SchulgliederungKatalogEintrag[]>(() => (props.isPatch && (auswahl.value !== null)) ? [auswahl.value] : props.getAuswahl()),
		optionDisplayText: eintrag => `${eintrag.kuerzel}: ${eintrag.text}`,
		selectionDisplayText: eintrag => `${eintrag.kuerzel}: ${eintrag.text}`,
	});

	const saveDisabled = computed<boolean>(() => (props.data.proxy.idSchulgliederung < 0) || props.data.hatBlockierendeFehler());

</script>
