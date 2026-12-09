<template>
	<div v-if="!hatKompetenzUpdate" class="pt-8 px-6 lg:px-9 3xl:px-12 4xl:px-20">
		Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
	</div>
	<div v-else class="flex flex-col w-full h-full overflow-hidden">
		<gruppenprozesse-aktionen :gruppenprozesse="lehrerAuswahlState.gruppenprozesse" />
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Allgemein">
				<template #actions>
					<ui-gruppenprozesse-wrapper :model attribute-name="istSichtbar" :nullable="false">
						<svws-ui-checkbox v-model="istSichtbar" :indeterminate="!model.isPending('istSichtbar')" focus-class-content>
							Ist sichtbar
						</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="istRelevantFuerStatistik" :nullable="false">
						<svws-ui-checkbox v-model="istRelevantFuerStatistik" :indeterminate="!model.isPending('istRelevantFuerStatistik')" statistics>
							Ist relevant für Statistik
						</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</template>
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="personalTyp" :nullable="false">
						<ui-select label="Personal-Typ" v-model="personalTyp" :manager="personaltypManager"
							:validation="() => model.getFehler('personalTyp')" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idStaatsangehoerigkeit" :nullable="false">
						<ui-select label="Staatsangehörigkeit" v-model="staatsangehoerigkeit" :manager="staatsangehoerigkeitManager"
							:validation="() => model.getFehler('idStaatsangehoerigkeit')" searchable statistics :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="amtsbezeichnung">
						<svws-ui-text-input placeholder="Amtsbezeichnung" v-model="amtsbezeichnung"
							:validation="() => model.getFehler('amtsbezeichnung')" :max-len="15" />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { NationalitaetenKatalogEintrag } from "@core/asd/data/schule/NationalitaetenKatalogEintrag";
	import { Nationalitaeten } from "@core/asd/types/schule/Nationalitaeten";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { PersonalTyp } from "@core/core/types/PersonalTyp";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import { LehrerStammdatenBereich } from "~/states/lehrer/LehrerStammdatenBereich";

	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const lehrerAuswahlState = useLehrerAuswahlState();

	/** Der Bereich der Stammdaten wird von der Route beim Betreten des Tabs angemeldet, bevor die Komponente aufgebaut wird */
	const model = lehrerAuswahlState.gruppenprozesse.bereichOrException(LehrerStammdatenBereich.SCHLUESSEL).model;

	// Die Bindungen werden auf oberster Ebene benötigt, damit sie im Template automatisch entpackt werden
	const { istSichtbar, istRelevantFuerStatistik, personalTyp, staatsangehoerigkeit, amtsbezeichnung } = model;

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRERDATEN_AENDERN));

	const personaltypManager = new SelectManager({
		options: PersonalTyp.values(),
		optionDisplayText: typ => typ.bezeichnung,
		selectionDisplayText: typ => typ.bezeichnung,
	});

	const staatsangehoerigkeitManager = new CoreTypeSelectManager<NationalitaetenKatalogEintrag, Nationalitaeten>({
		clazz: Nationalitaeten.class,
		schuljahr: computed(() => schuleState.schuljahr),
		schulformen: computed(() => schuleState.schulform),
		optionDisplayText: nationalitaet => nationalitaet.staatsangehoerigkeit,
		selectionDisplayText: nationalitaet => nationalitaet.staatsangehoerigkeit,
		sort: (a, b) => a.staatsangehoerigkeit.localeCompare(b.staatsangehoerigkeit, "de"),
	});

</script>
