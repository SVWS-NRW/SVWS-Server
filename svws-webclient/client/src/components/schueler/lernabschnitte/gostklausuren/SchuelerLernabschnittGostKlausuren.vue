<template>
	<div class="w-full">
		<svws-ui-modal v-if="showModalTerminGrund" :show="showModalTerminGrund" size="small">
			<template #modalTitle>
				Grund für Fehlen angeben
			</template>
			<template #modalContent>
				<svws-ui-text-input focus placeholder="z.B. Krankheit" @update:model-value="bemerkung => terminSelected.bemerkung = bemerkung" @keyup.enter="createTermin(true)" />
			</template>
			<template #modalActions>
				<svws-ui-button type="secondary" @click="createTermin(false)"> Abbrechen </svws-ui-button>
				<svws-ui-button type="primary" @click="createTermin(true)"> Nachschreibtermin erstellen </svws-ui-button>
			</template>
		</svws-ui-modal>
		<svws-ui-content-card v-if="klausuren.hatManager">
			<svws-ui-table :items="klausuren.manager.schuelerklausurGetMengeAsListSortedByDatumHT()" :columns="colsKlausuren">
				<!-- Quartal -->
				<template #cell(quartal)="{ rowData }">
					<div class="flex items-center min-h-12 font-medium">
						{{ klausuren.manager.vorgabeBySchuelerklausur(rowData).quartal }}
					</div>
				</template>
				<!-- Aktiv-Toggle -->
				<template #cell(aktiv)="{ rowData }">
					<div class="flex items-center min-h-12 justify-center">
						<svws-ui-button type="transparent" @click="toggleAktiv(rowData)">
							<svws-ui-tooltip>
								<template #content>
									{{ rowData.aktiv ? 'Klausurteilnahme deaktivieren' : 'Klausurteilnahme aktivieren' }}
								</template>
								<span class="icon" :class="rowData.aktiv ? 'i-ri-checkbox-circle-line text-green-600' : 'i-ri-close-line icon-ui-danger'" />
							</svws-ui-tooltip>
						</svws-ui-button>
					</div>
				</template>
				<!-- Termin(e) -->
				<template #cell(termin)="{ rowData }">
					<div v-if="klausuren.manager.terminKursklausurBySchuelerklausur(rowData) !== null && klausuren.manager.terminKursklausurBySchuelerklausur(rowData)!.datum !== null" class="pl-4 border-l border-slate-300 space-y-2">
						<svws-ui-table :items="klausuren.manager.schuelerklausurterminGetMengeBySchuelerklausur(rowData)"
							:columns="colsTermine"
							disable-header
							class="bg-transparent [&_.svws-ui-td]:items-center! [&_.svws-ui-td]:py-1!">
							<!-- Datum -->
							<template #cell(datum)="{ rowData: termin }">
								<span class="text-sm font-mono text-slate-600">
									{{ klausuren.manager.terminOrNullBySchuelerklausurtermin(termin) !== null
										? (
											klausuren.manager.terminOrExceptionBySchuelerklausurtermin(termin).datum !== null
												? DateUtils.gibDatumGermanFormat(
													klausuren.manager.terminOrExceptionBySchuelerklausurtermin(termin).datum!
												)
												: 'N.N.'
										)
										: 'N.N.' }}
								</span>
							</template>
							<!-- Aktionen / Bemerkung -->
							<template #cell(button)="{ rowData: termin }">
								<div v-if="klausuren.manager.istSchuelerklausurterminAktuell(termin)" class="flex gap-1">
									<svws-ui-button v-if="klausuren.manager.terminOrNullBySchuelerklausurtermin(termin) !== null && klausuren.manager.terminOrExceptionBySchuelerklausurtermin(termin).datum !== null" :disabled="!rowData.aktiv" @click="terminSelected = termin; showModalTerminGrund = true">
										<svws-ui-tooltip>
											<template #content>
												Klausur nicht mitgeschrieben
											</template>
											<span class="icon i-ri-user-forbid-line" />
										</svws-ui-tooltip>
									</svws-ui-button>

									<svws-ui-button type="danger" v-if="klausuren.manager.schuelerklausurterminGetMengeBySchuelerklausur(rowData).size() > 1" @click="klausuren.deleteSchuelerklausurtermin(termin)">
										<svws-ui-tooltip>
											<template #content>
												Nachschreibtermin löschen
											</template>
											<span class="icon i-ri-delete-bin-line" />
										</svws-ui-tooltip>
									</svws-ui-button>
								</div>
								<div v-else class="max-w-sm">
									<svws-ui-textarea-input class="-mt-1 -mb-1" size="small" :disabled="!klausuren.patchSchuelerklausurtermin" :rows="1" resizeable="none" autoresize :placeholder=" (termin.bemerkung === null || termin.bemerkung!.trim().length === 0) ? 'Kein Grund angegeben' : ''" :model-value="termin.bemerkung" @change="bemerkung => klausuren.patchSchuelerklausurtermin(termin.id, { bemerkung })" />
								</div>
							</template>
						</svws-ui-table>
					</div>
					<div v-else class="flex items-center min-h-12 text-slate-400 italic">
						Noch kein Termin gesetzt
					</div>
				</template>
				<!-- Kurs -->
				<template #cell(kurs)="{ rowData }">
					<div class="flex items-center min-h-12">
						{{ klausuren.manager.kursKurzbezeichnungByKursklausur(klausuren.manager.kursklausurBySchuelerklausur(rowData)) }}
					</div>
				</template>
				<!-- Lehrer -->
				<template #cell(lehrer)="{ rowData }">
					<div class="flex items-center min-h-12 text-slate-600">
						{{ klausuren.manager.kursLehrerKuerzelByKursklausur(klausuren.manager.kursklausurBySchuelerklausur(rowData)) }}
					</div>
				</template>
			</svws-ui-table>
			<div v-if="GostHalbjahr.fromAbiturjahrSchuljahrUndHalbjahr(lernabschnitte.schueler.abiturjahrgang!, lernabschnitte.schuljahresabschnitt.schuljahr, lernabschnitte.schuljahresabschnitt.abschnitt) !== null" class="mt-3 flex">
				<svws-ui-button type="transparent" size="small" @click="klausuren.gotoPlanung">
					<span class="icon i-ri-link" />
					Planung öffnen
				</svws-ui-button>
			</div>
		</svws-ui-content-card>
		<div v-else>
			Es ist kein Lernabschnitt der gymnasialen Oberstufe ausgewählt.
		</div>
	</div>
</template>

<script setup lang="ts">

	import { ref } from "vue";

	import type { GostSchuelerklausur } from "@core/core/data/gost/klausuren/GostSchuelerklausur";
	import { GostSchuelerklausurtermin } from "@core/core/data/gost/klausuren/GostSchuelerklausurtermin";
	import { GostHalbjahr } from "@core/core/types/gost/GostHalbjahr";
	import { DateUtils } from "@core/core/utils/DateUtils";
	import type { DataTableColumn } from "@ui/types";

	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const klausuren = lernabschnitte.klausuren;

	const showModalTerminGrund = ref<boolean>(false);

	const terminSelected = ref<GostSchuelerklausurtermin>(new GostSchuelerklausurtermin());

	const createTermin = async (create: boolean) => {
		if (create) {
			await klausuren.patchSchuelerklausurtermin(terminSelected.value.id, { bemerkung: terminSelected.value.bemerkung });
			const sktNeu = new GostSchuelerklausurtermin();
			sktNeu.idSchuelerklausur = terminSelected.value.idSchuelerklausur;
			await klausuren.createSchuelerklausurtermin(sktNeu);
		}
		showModalTerminGrund.value = false;
		terminSelected.value = new GostSchuelerklausurtermin();
	};

	const toggleAktiv = async (sk: GostSchuelerklausur) => {
		await klausuren.patchSchuelerklausur(sk.id, { aktiv: !sk.aktiv });
	};

	const colsKlausuren: Array<DataTableColumn> = [
		{ key: "quartal", label: "Quartal", tooltip: "Ursprüngliches Datum der Klausur", fixedWidth: 5 },
		{ key: "aktiv", label: " ", tooltip: "Klausurteilnahme", fixedWidth: 2.5 },
		{ key: "kurs", label: "Kurs", tooltip: "Kurs", fixedWidth: 7 },
		{ key: "lehrer", label: "Fachlehrer", tooltip: "Fachlehrer", fixedWidth: 7 },
		{ key: "termin", label: "Datum", tooltip: "Ursprüngliches Datum der Klausur", minWidth: 6 },
	];

	const colsTermine: Array<DataTableColumn> = [
		{ key: "datum", label: "Datum", tooltip: "Ursprüngliches Datum der Klausur", fixedWidth: 8 },
		{ key: "button", label: " ", tooltip: "" },
	];

</script>
