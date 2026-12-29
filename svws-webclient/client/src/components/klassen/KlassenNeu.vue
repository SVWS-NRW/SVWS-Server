<template>
	<div class="page page-grid-cards">
		<div class="flex flex-col gap-y-16 lg:gap-y-20">
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<svws-ui-text-input placeholder="Kürzel"
						v-model="modelProxy.proxy.kuerzel"
						:validation="() => modelProxy.getFehler('kuerzel')"
						required :max-len="15" />
					<svws-ui-text-input placeholder="Beschreibung"
						v-model="modelProxy.proxy.beschreibung"
						:validation="() => modelProxy.getFehler('beschreibung')"
						:max-len="150" />
					<svws-ui-spacing />

					<ui-select label="Klassen-Jahrgang"
						v-model="modelProxy.jahrgang.value"
						:validation="() => modelProxy.getFehler('idJahrgang')"
						:manager="jahrgangManager"
						:removable="false" />
					<ui-select v-if="klassenState.mitParallelitaet" label="Parallelität"
						v-model="modelProxy.parallelitaet.value"
						:validation="() => modelProxy.getFehler('parallelitaet')"
						:manager="parallelitaetManager"
						:removable="false" />
					<div v-else />
					<svws-ui-spacing />

					<ui-select v-if="!modelProxy.listeVorgaengerklassen.value.isEmpty()" label="Vorgängerklasse"
						v-model="modelProxy.vorgaengerklasse.value"
						:manager="vorgaengerklasseManager" />
					<svws-ui-text-input v-else placeholder="Vorgängerklasse"
						v-model="modelProxy.kuerzelVorgaengerklasse.value"
						disabled />
					<ui-select v-if="!modelProxy.listeFolgeklassen.value.isEmpty()" label="Folgeklasse"
						v-model="modelProxy.folgeklasse.value"
						:manager="folgeklasseManager" />
					<svws-ui-text-input v-else placeholder="Folgeklasse"
						v-model="modelProxy.kuerzelFolgeklasse.value"
						disabled />
					<svws-ui-spacing />

					<ui-select label="Schulgliederung"
						v-model="modelProxy.schulgliederung.value"
						:validation="() => modelProxy.getFehler('idSchulgliederung')"
						:manager="schulgliederungManager"
						:removable="false" />
					<ui-select label="Prüfungsordnung"
						v-model="modelProxy.proxy.pruefungsordnung"
						:validation="() => modelProxy.getFehler('pruefungsordnung')"
						:manager="pruefungsordnungManager" />
					<ui-select v-if="klassenState.mitFachklassen" label="Fachklasse" class="col-span-full"
						v-model="modelProxy.fachklasse.value"
						:manager="fachklasseManager" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend() || schuleState.schulform.istWeiterbildung()" label="Klassenart"
						v-model="modelProxy.klassenart.value"
						:validation="() => modelProxy.getFehler('idKlassenart')"
						:manager="klassenartManager"
						:removable="false" />
					<ui-select v-if="schuleState.schulform.istAllgemeinbildend()" label="Organisationsform"
						v-model="modelProxy.organisationsformAllgemeinbildend.value"
						:validation="() => modelProxy.getFehler('idAllgemeinbildendOrganisationsform')"
						:manager="organisationsformAllgemeinbildendManager"
						:removable="false" />
					<ui-select v-if="schuleState.schulform.istBerufsbildend()" label="Organisationsform" class="col-span-full"
						v-model="modelProxy.organisationsformBerufsbildend.value"
						:validation="() => modelProxy.getFehler('idBerufsbildendOrganisationsform')"
						:manager="organisationsformBerufsbildendManager"
						:removable="false" />
					<ui-select v-if="schuleState.schulform.istWeiterbildung()" label="Organisationsform"
						v-model="modelProxy.organisationsformWeiterbildend.value"
						:validation="() => modelProxy.getFehler('idWeiterbildungOrganisationsform')"
						:manager="organisationsformWeiterbildendManager"
						:removable="false" />
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<klassen-klassenleitungen :model-proxy hat-kompetenz-update>
				<div class="mt-12 flex flex-row gap-4 justify-end">
					<svws-ui-button type="secondary" @click="cancel" :disabled="isLoading">Abbrechen</svws-ui-button>
					<svws-ui-button @click="addKlasse()" :disabled="!isValid || isLoading">
						Speichern <svws-ui-spinner :spinning="isLoading" />
					</svws-ui-button>
				</div>
			</klassen-klassenleitungen>
		</div>
		<svws-ui-navigation-guard-modal :query="guard.query" :speichern="false" />
	</div>
</template>

<script setup lang="ts">

	import { computed, onMounted, ref, shallowRef, watch } from "vue";

	import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
	import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
	import { Klassenart } from "@core/asd/types/klassen/Klassenart";
	import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
	import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSchulformSelectFilter } from "@ui/ui/controls/select/filter/CoreTypeSchulformSelectFilter";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { KlassenDatenModelProxy } from "~/components/klassen/modelproxy/KlassenDatenModelProxy";
	import { useNavigationGuard } from "~/composables/useNavigationGuard";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";

	const guard = useNavigationGuard();

	const klassenState = useKlassenAuswahlState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	const dataNotPatched = shallowRef(new KlassenDaten());

	const modelProxy = new KlassenDatenModelProxy(
		() => dataNotPatched.value,
		() => klassenState.liste.list()
	);

	onMounted(() => {
		const proxy = modelProxy.proxy;
		initWithDefaults(proxy);
		modelProxy.validate();

		watch(() => modelProxy.pending, () => guard.isDirty.value = true);
	});

	function getSelectTextFachklasse(fk: FachklasseEintrag): string {
		return (fk.kuerzel ?? '') + ' - ' + (fk.bezeichnung ?? '');
	}

	function getSelectTextJahrgang(jg: JahrgangsDaten): string {
		switch (jg.kuerzel) {
			case null:
				return 'JU - Jahrgangsübergreifend';
			case 'E1':
				return '1E' + ' - ' + jg.bezeichnung;
			case 'E2':
				return '2E' + ' - ' + jg.bezeichnung;
			default:
				return jg.kuerzel + ' - ' + jg.bezeichnung;
		}
	}
	const jahrgangManager = new SelectManager<JahrgangsDaten>({
		options: modelProxy.jahrgaenge,
		optionDisplayText: getSelectTextJahrgang,
		selectionDisplayText: getSelectTextJahrgang,
	});

	const parallelitaetManager = new SelectManager<string>({
		options: ["---", ...Array.from({ length: 26 }, (_, i) => String.fromCodePoint(65 + i))],
		optionDisplayText: p => p,
		selectionDisplayText: p => p,
		sort: "unsorted",
	});

	const vorgaengerklasseManager = new SelectManager<KlassenDatenMinimal>({
		options: modelProxy.listeVorgaengerklassen,
		optionDisplayText: k => k.kuerzel ?? "---",
		selectionDisplayText: k => k.kuerzel ?? "---",
	});

	const folgeklasseManager = new SelectManager<KlassenDatenMinimal>({
		options: modelProxy.listeFolgeklassen,
		optionDisplayText: k => k.kuerzel ?? "---",
		selectionDisplayText: k => k.kuerzel ?? "---",
	});

	const fachklasseManager = new SelectManager<FachklasseEintrag>({
		options: modelProxy.fachklassen,
		optionDisplayText: getSelectTextFachklasse,
		selectionDisplayText: getSelectTextFachklasse,
	});

	/** Die Optionen, die für alle Auswahlfelder zu Katalogen der Statistik gelten. Maßgeblich ist das Schuljahr, in dem die Klassen definiert sind */
	const katalogOptionen = {
		schuljahr: computed(() => abschnittState.auswahl.schuljahr),
		schulformen: computed(() => schuleState.schulform),
		filters: [new CoreTypeSchulformSelectFilter("schulform", () => schuleState.schulform)],
	};

	const pruefungsordnungManager = new SelectManager<string>({
		options: modelProxy.pruefungsordnungen,
		optionDisplayText: kuerzel => modelProxy.getPruefungsordnungText(kuerzel),
		selectionDisplayText: kuerzel => modelProxy.getPruefungsordnungText(kuerzel),
	});

	const schulgliederungManager = new CoreTypeSelectManager({ clazz: Schulgliederung.class, ...katalogOptionen });
	const klassenartManager = new CoreTypeSelectManager({ clazz: Klassenart.class, ...katalogOptionen });
	const organisationsformAllgemeinbildendManager = new CoreTypeSelectManager({ clazz: AllgemeinbildendOrganisationsformen.class, ...katalogOptionen });
	const organisationsformBerufsbildendManager = new CoreTypeSelectManager({ clazz: BerufskollegOrganisationsformen.class, ...katalogOptionen });
	const organisationsformWeiterbildendManager = new CoreTypeSelectManager({ clazz: WeiterbildungskollegOrganisationsformen.class, ...katalogOptionen });


	const isValid = computed<boolean>(() => !modelProxy.hatBlockierendeFehler());

	/**
	 * Initialisiere den Default-State
	 *
	 * @param daten   die zu initialisierenden Daten
	 */
	function initWithDefaults(daten: KlassenDaten) {
		const schulgliederungDefault = Schulgliederung.getDefault(schuleState.schulform);
		const schulgliederung = schulgliederungDefault ?? Schulgliederung.getBySchuljahrAndSchulform(abschnittState.auswahl.schuljahr, schuleState.schulform).getFirst();
		const idSchulgliederung = schulgliederung.daten(abschnittState.auswahl.schuljahr)?.id ?? -1;
		daten.kuerzel = "";
		daten.beschreibung = "";
		daten.idJahrgang = null;
		daten.parallelitaet = null;
		daten.idSchulgliederung = idSchulgliederung;
		if (schuleState.schulform.istAllgemeinbildend()) {
			daten.idKlassenart = Klassenart.getDefault(schuleState.schulform)?.daten(abschnittState.auswahl.schuljahr)?.id ?? null;
			daten.idAllgemeinbildendOrganisationsform = AllgemeinbildendOrganisationsformen.GANZTAG.daten(abschnittState.auswahl.schuljahr)?.id ?? null;
		} else if (schuleState.schulform.istBerufsbildend()) {
			daten.idBerufsbildendOrganisationsform = BerufskollegOrganisationsformen.VOLLZEIT.daten(abschnittState.auswahl.schuljahr)?.id ?? null;
		} else if (schuleState.schulform.istWeiterbildung()) {
			daten.idKlassenart = Klassenart.getDefault(schuleState.schulform)?.daten(abschnittState.auswahl.schuljahr)?.id ?? null;
			daten.idWeiterbildungOrganisationsform = WeiterbildungskollegOrganisationsformen.VOLLZEIT.daten(abschnittState.auswahl.schuljahr)?.id ?? null;
		}
	}

	// --- Klassenleitungen ---
	const isLoading = ref<boolean>(false);

	async function cancel() {
		await guard.withoutGuard(async () => await klassenState.navigator.select(null));
	}

	async function addKlasse() {
		if (isLoading.value) {
			return;
		}

		isLoading.value = true;
		try {
			// Erstelle einen create-patch, der die erforderten Attribute zusätzlich zum Pending-State beinhaltet
			const result: Partial<KlassenDaten> = {
				idSchuljahresabschnitt: modelProxy.proxy.idSchuljahresabschnitt,
				kuerzel: modelProxy.proxy.kuerzel,
				idJahrgang: modelProxy.proxy.idJahrgang,
				...modelProxy.pending,
			};
			await guard.withoutGuard(async () => await klassenState.add(result));
		} finally {
			isLoading.value = false;
		}
	}

</script>
