<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card class="col-span-full">
			<template #title>
				<div class="content-card--headline flex gap-2">
					<span v-if="schuelerAuswahlState.lernabschnitte.hasDaten" class="cursor-pointer icon i-ri-link"
						@click="schuelerAuswahlState.gotoLernabschnitt(schuelerAuswahlState.selected.id, schuelerAuswahlState.lernabschnitte.eintrag.schuljahresabschnitt, schuelerAuswahlState.lernabschnitte.eintrag.wechselNr)" />
					Aktueller Lernabschnitt
				</div>
			</template>
			<schueler-lernabschnitt-allgemein v-if="schuelerAuswahlState.lernabschnitte.hasDaten" />
		</svws-ui-content-card>
		<svws-ui-content-card class="col-span-full">
			<template #title>
				<div class="content-card--headline flex gap-2">
					<span v-if="statistikState.schuelerLernabschnittVorher !== null" class="cursor-pointer icon i-ri-link"
						@click="schuelerAuswahlState.gotoLernabschnitt(schuelerAuswahlState.selected.id, statistikState.schuelerLernabschnittVorher.schuljahresabschnitt, statistikState.schuelerLernabschnittVorher.wechselNr)" />
					Letzter Lernabschnitt mit Versetzung
				</div>
			</template>
			{{ versetzungsvermerk }}
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
	import { useStatistikState } from "@ui/states/statistik/StatistikState";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const statistikState = useStatistikState();
	const schuelerAuswahlState = useSchuelerAuswahlState();

	/** Der Versetzungsvermerk des vorigen Lernabschnitts als Kürzel und Text */
	const versetzungsvermerk = computed<string>(() => {
		const lernabschnitt = statistikState.schuelerLernabschnittVorher;
		if (lernabschnitt === null) {
			return "— Kein vorheriger Lernabschnitt vorhanden";
		}
		const eintrag = (lernabschnitt.idVersetzungsvermerk === null) ? null : Versetzungsvermerk.data().getEintragByID(lernabschnitt.idVersetzungsvermerk);
		if (eintrag === null) {
			return "Versetzungsvermerk: (ohne Eintrag)";
		}
		return `Versetzungsvermerk: ${eintrag.text}`;
	});

</script>
