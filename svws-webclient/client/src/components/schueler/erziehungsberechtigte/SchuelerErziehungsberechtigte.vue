<template>
	<Teleport to=".svws-ui-header--actions" defer>
		<svws-ui-modal-hilfe> <hilfe-schueler-erziehungsberechtigte /> </svws-ui-modal-hilfe>
	</Teleport>
	<!-- Ohne geladene Erziehungsberechtigte, z.B. beim Verlassen der Ansicht nach dem Verwerfen der Daten, wird nichts angezeigt -->
	<div v-if="erziehungsberechtigte.hasDaten" class="page page-grid-cards">
		<schueler-erziehungsberechtigte-wrapper :data :patch-erzieher :patch-erzieher-an-position :add-erzieher :delete-erzieher />
	</div>
</template>

<script setup lang="ts">

	import type { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
	import type { List } from "@core/java/util/List";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const erziehungsberechtigte = useSchuelerAuswahlState().erziehungsberechtigte;

	const data = () => erziehungsberechtigte.liste.entries;
	const patchErzieher = (daten: Partial<ErzieherStammdaten>, id: number) => erziehungsberechtigte.liste.patchErzieher(daten, id);
	const patchErzieherAnPosition = (daten: Partial<ErzieherStammdaten>, id: number, pos: number) => erziehungsberechtigte.liste.patchErzieherAnPosition(daten, id, pos);
	const addErzieher = (daten: Partial<ErzieherStammdaten>, pos: number) => erziehungsberechtigte.liste.addErzieher(daten, pos);
	const deleteErzieher = (ids: List<number>) => erziehungsberechtigte.liste.deleteErzieher(ids);

</script>
