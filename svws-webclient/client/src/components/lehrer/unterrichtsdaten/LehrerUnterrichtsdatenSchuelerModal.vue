<template>
	<svws-ui-modal :show @update:show="value => emit('update:show', value)" size="medium">
		<template #modalTitle>{{ titel }}</template>
		<template #modalContent>
			<div class="flex flex-col gap-6 text-left">
				<template v-for="gruppe in gruppen" :key="gruppe.titel">
					<div v-if="gruppe.schueler.length > 0" class="flex flex-col gap-1">
						<div class="font-bold" :class="{ 'text-ui-warning': gruppe.istHinweis }">
							{{ gruppe.titel }} ({{ gruppe.schueler.length }})
						</div>
						<ul class="flex flex-col gap-1">
							<li v-for="eintrag in gruppe.schueler" :key="eintrag.schueler.id" class="flex gap-2 items-center">
								<button v-if="eintrag.lernabschnitt !== null" type="button" class="underline decoration-dotted text-left"
									:title="`Zu den Leistungsdaten von ${name(eintrag)}`" @click="gotoLeistungsdaten(eintrag)">
									{{ name(eintrag) }}
								</button>
								<span v-else>{{ name(eintrag) }}</span>
								<span v-if="eintrag.leistungsdaten !== null" class="text-ui-secondary">
									{{ lehrerAuswahlState.unterrichtsdaten.getKuerzelLehrer(eintrag.leistungsdaten.lehrerID) }}
								</span>
							</li>
						</ul>
					</div>
				</template>
			</div>
		</template>
	</svws-ui-modal>
</template>

<script setup lang="ts">

	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import type { LehrerUnterrichtSchueler } from "~/states/lehrer/LehrerUnterrichtsdatenState";

	defineProps<{
		/** Gibt an, ob das Modal angezeigt wird */
		show: boolean;
		/** Der Titel des Modals */
		titel: string;
		/** Die Gruppen der Schüler, z.B. mit Leistungsdaten und ohne; leere Gruppen werden nicht angezeigt */
		gruppen: { titel: string, schueler: LehrerUnterrichtSchueler[], istHinweis: boolean }[];
	}>();

	const emit = defineEmits<{
		'update:show': [value: boolean];
	}>();

	const lehrerAuswahlState = useLehrerAuswahlState();

	function name(eintrag: LehrerUnterrichtSchueler): string {
		return `${eintrag.schueler.nachname}, ${eintrag.schueler.vorname}`;
	}

	async function gotoLeistungsdaten(eintrag: LehrerUnterrichtSchueler): Promise<void> {
		if (eintrag.lernabschnitt === null) {
			return;
		}
		emit('update:show', false);
		await lehrerAuswahlState.unterrichtsdaten.gotoLeistungsdaten(eintrag.lernabschnitt);
	}

</script>
