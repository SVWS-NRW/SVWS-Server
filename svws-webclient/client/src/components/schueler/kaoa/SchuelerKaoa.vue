<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe>
			<hilfe-schueler-kaoa />
		</svws-ui-modal-hilfe>
	</Teleport>


	<!-- Ohne geladene KAoA-Daten, z.B. beim Verlassen der Ansicht nach dem Verwerfen der Daten, wird nichts angezeigt -->
	<div v-if="kaoa.hasDaten" class="w-full overflow-y-auto">
		<div class="page page-grid-cards">
			<svws-ui-input-wrapper :grid="1">
				<svws-ui-content-card class="col-span-full">
					<!-- Anlegen Button !-->
					<div class="grid justify-items-end mr-2 pb-4">
						<svws-ui-button title="AddButton" class="contentFocusField min-h-8"
							@click="createAddModel"
							:disabled="!hatKompetenzUpdate || (createKaoaModel !== undefined)">
							<span class="icon i-ri-chat-new-line" />
							<span class="ml-2">Neuen Eintrag anlegen</span>
						</svws-ui-button>
					</div>

					<!-- UI Card zum Erstellen eines neuen Eintrags  !-->
					<div v-if="createKaoaModel !== undefined" class="pb-4">
						<ui-card :title="cardTitle(createKaoaModel)"
							:is-open="true"
							:collapsible="false">
							<template #info v-if="(abschnittState.auswahl)">
								{{ schuljahresabschnittText(abschnittState.auswahl) }}
							</template>
							<kaoa-form :model="createKaoaModel"
								:kaoa
								:readonly="!hatKompetenzUpdate" />
							<template #buttonFooterRight>
								<div class="mt-7 flex flex-row gap-4 justify-end">
									<svws-ui-button type="secondary"
										@click="resetCreateModel">
										Abbrechen
									</svws-ui-button>
									<svws-ui-button @click="addEntry"
										:disabled="createKaoaModel.hatBlockierendeFehler() || !hatKompetenzUpdate">
										Speichern
									</svws-ui-button>
								</div>
							</template>
						</ui-card>
					</div>

					<!-- UI Cards zum Anzeigen und Patchen !-->
					<div class="space-y-2!">
						<ui-card v-for="kaoaModel of patchKaoaModels" :key="kaoaModel.proxy.id"
							:title="cardTitle(kaoaModel)"
							:info="schuljahresabschnittText(kaoaModel.selectedSchuljahresabschnitt.value)">
							<kaoa-form :model="kaoaModel"
								:kaoa
								:readonly="!hatKompetenzUpdate" />
							<template #buttonFooterRight>
								<div class="mt-7 flex flex-row gap-4 justify-end">
									<svws-ui-button v-if="Object.keys(kaoaModel.pending).length > 0"
										@click="kaoaModel.patch"
										:disabled="kaoaModel.hatBlockierendeFehler() || !hatKompetenzUpdate">
										Änderung speichern
									</svws-ui-button>
									<svws-ui-button v-if="Object.keys(kaoaModel.pending).length > 0"
										type="secondary"
										@click="kaoaModel.pending = {}">
										Abbrechen
									</svws-ui-button>
									<svws-ui-button type="danger"
										@click="kaoa.daten.remove(kaoaModel.proxy.id)" :disabled="!hatKompetenzUpdate">
										Löschen
									</svws-ui-button>
								</div>
							</template>
						</ui-card>
					</div>
				</svws-ui-content-card>
			</svws-ui-input-wrapper>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed, shallowRef } from 'vue';

	import type { Schuljahresabschnitt } from '@core/asd/data/schule/Schuljahresabschnitt';
	import { Jahrgaenge } from '@core/asd/types/jahrgang/Jahrgaenge';
	import { SchuelerKAoADaten } from '@core/core/data/schueler/SchuelerKAoADaten';
	import { BenutzerKompetenz } from '@core/core/types/benutzer/BenutzerKompetenz';
	import { useModelProxyList } from '@ui/model/useModelProxyList';
	import { useAbschnittState } from '@ui/states/AbschnittState';
	import { useBenutzerState } from '@ui/states/BenutzerState';

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	import { SchuelerKaoaModelProxy } from "./modelproxy/SchuelerKaoaModelProxy";

	const kaoa = useSchuelerAuswahlState().kaoa;
	const benutzerState = useBenutzerState();
	const abschnittState = useAbschnittState();
	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN));

	const createKaoaModel = shallowRef<SchuelerKaoaModelProxy>();
	const patchKaoaModels = useModelProxyList(
		() => kaoa.daten.entries,
		(eintrag) => eintrag.id,
		(eintrag) => new SchuelerKaoaModelProxy(() => eintrag, kaoa, (data) => kaoa.daten.patch(data, eintrag.id))
	);

	function createAddModel() {
		const kaoaDaten = new SchuelerKAoADaten();
		const kuerzelJahrgang = kaoa.lernabschnitteBySchuljahr.get(abschnittState.auswahl.schuljahr)?.jahrgang ?? '';
		kaoaDaten.idJahrgang = Jahrgaenge.data().getWertByKuerzel(kuerzelJahrgang)?.daten(abschnittState.auswahl.schuljahr)?.id ?? -1;
		kaoaDaten.idSchuljahresabschnitt = abschnittState.auswahl.id;

		createKaoaModel.value = new SchuelerKaoaModelProxy(() => kaoaDaten, kaoa);
	}

	// --- header ---

	function schuljahresabschnittText(value: Schuljahresabschnitt | null) {
		if (value === null) {
			return "-";
		}
		return (value.schuljahr > 0) ? `${value.schuljahr}/${(value.schuljahr + 1) % 100}.${value.abschnitt}` : "Abschnitt";
	}

	function cardTitle(kaoaDaten: SchuelerKaoaModelProxy) {
		return getKuerzel(kaoaDaten) + " " + getBezeichnung(kaoaDaten);
	}

	function getKuerzel(kaoaDaten: SchuelerKaoaModelProxy | undefined): string {
		const eintrag = kaoaDaten?.selectedZusatzmerkmal.value
			?? kaoaDaten?.selectedMerkmal.value
			?? kaoaDaten?.selectedKategorie.value;
		return eintrag?.kuerzel ?? "SBO";
	}

	function getBezeichnung(kaoaDaten: SchuelerKaoaModelProxy) {
		return kaoaDaten.selectedKategorie.value?.text ?? "";
	}

	// --- api ---

	async function addEntry() {
		if (createKaoaModel.value === undefined) {
			return;
		}
		const { id, ...partialData } = createKaoaModel.value.proxy;
		await kaoa.daten.add(partialData);
		resetCreateModel();
	}

	function resetCreateModel() {
		createKaoaModel.value = undefined;
	}

</script>
