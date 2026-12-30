<template>
	<svws-ui-content-card title="Erziehungsberechtigte" class="col-span-full">
		<schueler-erziehungsberechtigte-table ref="erzieherTable" :data="props.data"
			:hat-kompetenz-update
			v-model:erzieher="erzieher"
			@delete-erzieher="deleteErzieherRequest"
			@add-modal="addModal"
			@open-modal-for-pos2="openModalForPos2" />
		<schueler-erziehungsberechtigte-patch-form v-if="erzieher !== undefined" :key="erzieher.id"
			v-bind="props"
			:erzieher
			:schuljahr
			:hat-kompetenz-update
			:patch="props.patchErzieher" />
		<!-- Modal zum Hinzufügen eines zweiten Erziehungsberechtigten (Position 2) über den "+"-Button -->
		<schueler-erziehungsberechtigte-patch-pos2-modal :key="pos2SourceId"
			v-bind="props"
			:show="showPatchPosModal"
			:zweiter-erz
			:pos2-source-id
			:schuljahr
			:hat-kompetenz-update
			:patch-erzieher-an-position="patchErzieherAnPositionAndSelect"
			@close-modal="closeModal" />
		<schueler-erziehungsberechtigte-create-form v-bind="props"
			:schuljahr
			:create-modal-is-open
			:add-erzieher="addErzieherAndSelect"
			:patch-erzieher-an-position="patchErzieherAnPositionAndSelect"
			@close-modal="closeCreateModal" />
	</svws-ui-content-card>
</template>

<script setup lang="ts">

	import { computed, ref, useTemplateRef, watch } from "vue";

	import { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";

	import type { SchuelerErziehungsberechtigteProps } from "./SchuelerErziehungsberechtigteProps";

	const props = defineProps<SchuelerErziehungsberechtigteProps>();
	const benutzerState = useBenutzerState();
	const abschnittState = useAbschnittState();

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN));
	const schuljahr = computed<number>(() => abschnittState.auswahl.schuljahr);
	const erzieher = ref<ErzieherStammdaten | undefined>();
	const zweiterErz = ref<ErzieherStammdaten>(new ErzieherStammdaten());
	const createModalIsOpen = ref(false);
	const showPatchPosModal = ref(false);
	const pos2SourceId = ref(0);
	const erzieherTable = useTemplateRef<{ scrollToRow: (id: number) => Promise<void> }>("erzieherTable");

	function addModal() {
		createModalIsOpen.value = true;
	}

	function closeCreateModal() {
		createModalIsOpen.value = false;
	}

	async function openModalForPos2(item: ErzieherStammdaten) {
		pos2SourceId.value = item.id;
		zweiterErz.value = new ErzieherStammdaten();
		zweiterErz.value.idErzieherArt = item.idErzieherArt;
		zweiterErz.value.wohnortID = item.wohnortID;
		zweiterErz.value.ortsteilID = item.ortsteilID;
		zweiterErz.value.bemerkungen = item.bemerkungen;
		zweiterErz.value.strassenname = item.strassenname;
		zweiterErz.value.hausnummer = item.hausnummer;
		zweiterErz.value.hausnummerZusatz = item.hausnummerZusatz;
		showPatchPosModal.value = true;
	}

	function closeModal() {
		zweiterErz.value = new ErzieherStammdaten();
		showPatchPosModal.value = false;
	}

	async function addErzieherAndSelect(data: Partial<ErzieherStammdaten>, pos: number): Promise<ErzieherStammdaten> {
		const neu = await props.addErzieher(data, pos);
		await selectAndScrollTo(neu.id);
		return neu;
	}

	async function patchErzieherAnPositionAndSelect(data: Partial<ErzieherStammdaten>, id: number, pos: number): Promise<boolean> {
		const result = await props.patchErzieherAnPosition(data, id, pos);
		// Die ID der zweiten Person folgt direkt auf die ID der ersten Person (Suffix 1 bzw. 2)
		await selectAndScrollTo(id + 1);
		return result;
	}

	async function selectAndScrollTo(id: number): Promise<void> {
		erzieher.value = [...props.data()].find(e => e.id === id) ?? erzieher.value;
		await erzieherTable.value?.scrollToRow(id);
	}

	async function deleteErzieherRequest(items: ErzieherStammdaten[]) {
		if (items.length === 0) {
			return;
		}
		const ids = new ArrayList<number>();
		for (const s of items) {
			ids.add(s.id);
		}
		await props.deleteErzieher(ids);
	}

	watch(() => props.data(), (neu) => {
		if (neu.isEmpty()) {
			erzieher.value = undefined;
		} else if (erzieher.value === undefined) {
			erzieher.value = neu.getFirst();
		} else {
			const current = Array.from(neu).find(e => e.id === erzieher.value?.id);
			erzieher.value = current ?? neu.getFirst();
		}
	}, { immediate: true });

</script>
