<template>
	<div v-if="!hatKompetenzUpdate" class="pt-8 px-6 lg:px-9 3xl:px-12 4xl:px-20">
		Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
	</div>
	<div v-else class="flex flex-col w-full h-full overflow-hidden">
		<gruppenprozesse-aktionen :gruppenprozesse="klassenState.gruppenprozesse" />
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="beschreibung">
						<svws-ui-text-input placeholder="Beschreibung" v-model="beschreibung" :validation="() => model.getFehler('beschreibung')" :max-len="150" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="sortierung" :nullable="false">
						<svws-ui-input-number placeholder="Sortierung" v-model="sortierung" :validation="() => model.getFehler('sortierung')" :min="0" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idJahrgang">
						<ui-select label="Klassen-Jahrgang" v-model="jahrgang" :manager="jahrgangManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="parallelitaet">
						<ui-select label="Parallelität" v-model="parallelitaet" :manager="parallelitaetManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<div v-if="model.pending.idJahrgang === null" class="col-span-full">
						Die Klassen werden jahrgangsübergreifend (JU), die Schüler behalten ihren Jahrgang.
					</div>
					<ui-gruppenprozesse-wrapper :model attribute-name="teilstandort" :nullable="false">
						<ui-select label="Teilstandort" v-model="teilstandort" :manager="teilstandortManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idSchulgliederung" :nullable="false">
						<ui-select label="Schulgliederung" v-model="schulgliederung" :manager="schulgliederungManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="istBerufskolleg" :model attribute-name="idFachklasse">
						<ui-select label="Fachklasse" v-model="fachklasse" :manager="fachklasseManager" :removable="false" :disabled="!model.hasCommonSchulgliederung" searchable />
					</ui-gruppenprozesse-wrapper>
					<div v-if="istBerufskolleg && !model.hasCommonSchulgliederung" class="col-span-full">
						Eine Fachklasse kann erst gewählt werden, wenn alle Klassen dieselbe Schulgliederung haben.
					</div>
					<ui-gruppenprozesse-wrapper :model attribute-name="pruefungsordnung">
						<ui-select label="Prüfungsordnung" v-model="pruefungsordnung" :manager="pruefungsordnungManager" :validation="() => model.getFehler('pruefungsordnung')"
							:removable="false" :disabled="model.pruefungsordnungen.value.length === 0" searchable />
					</ui-gruppenprozesse-wrapper>
					<div v-if="model.pruefungsordnungen.value.length === 0" class="col-span-full">
						Für die Schulgliederungen und Jahrgänge der Klassen gibt es keine gemeinsame Prüfungsordnung.
					</div>
					<ui-gruppenprozesse-wrapper v-if="schulform.istAllgemeinbildend() || schulform.istWeiterbildung()" :model attribute-name="idKlassenart" :nullable="false">
						<ui-select label="Klassenart" v-model="klassenart" :manager="klassenartManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="schulform.istAllgemeinbildend()" :model attribute-name="idAllgemeinbildendOrganisationsform" :nullable="false">
						<ui-select label="Organisationsform" v-model="organisationsformAllgemeinbildend" :manager="organisationsformAllgemeinbildendManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="schulform.istBerufsbildend()" :model attribute-name="idBerufsbildendOrganisationsform" :nullable="false">
						<ui-select label="Organisationsform" v-model="organisationsformBerufsbildend" :manager="organisationsformBerufsbildendManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="schulform.istWeiterbildung()" :model attribute-name="idWeiterbildungOrganisationsform" :nullable="false">
						<ui-select label="Organisationsform" v-model="organisationsformWeiterbildend" :manager="organisationsformWeiterbildendManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="istBerufskolleg" :model attribute-name="istJva" :nullable="false">
						<svws-ui-checkbox v-model="istJva" :indeterminate="!model.isPending('istJva')" statistics>JVA-Klasse</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="showReformpaedagogik" :model attribute-name="istReformpaedagogik" :nullable="false">
						<svws-ui-checkbox v-model="istReformpaedagogik" :indeterminate="!model.isPending('istReformpaedagogik')" statistics>Reformpädagogik</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="noteneingabeGesperrt" :nullable="false">
						<svws-ui-checkbox v-model="noteneingabeGesperrt" :indeterminate="!model.isPending('noteneingabeGesperrt')">Noteneingabe gesperrt</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="schulform === Schulform.G" :model attribute-name="verwendungAnkreuzkompetenzen" :nullable="false">
						<svws-ui-checkbox v-model="verwendungAnkreuzkompetenzen" :indeterminate="!model.isPending('verwendungAnkreuzkompetenzen')">Ankreuzkompetenzen werden verwendet</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="schulform === Schulform.WB" :model attribute-name="beginnSommersemester" :nullable="false">
						<svws-ui-checkbox v-model="beginnSommersemester" :indeterminate="!model.isPending('beginnSommersemester')">Beginn im Sommersemester</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Klassenleitung">
				<gruppenprozesse-liste :liste="klassenleitungen" name="Klassenleitung" column-name="Lehrkraft" :katalog="katalogLehrer" />
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { Klassenart } from "@core/asd/types/klassen/Klassenart";
	import { AllgemeinbildendOrganisationsformen } from "@core/asd/types/schule/AllgemeinbildendOrganisationsformen";
	import { BerufskollegOrganisationsformen } from "@core/asd/types/schule/BerufskollegOrganisationsformen";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
	import { WeiterbildungskollegOrganisationsformen } from "@core/asd/types/schule/WeiterbildungskollegOrganisationsformen";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSchulformSelectFilter } from "@ui/ui/controls/select/filter/CoreTypeSchulformSelectFilter";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
	import GruppenprozesseListe from "~/components/gruppenprozesse/GruppenprozesseListe.vue";
	import { useKlassenAuswahlState } from "~/states/klassen/KlassenAuswahlState";
	import { KlassenDatenBereich } from "~/states/klassen/KlassenDatenBereich";

	const benutzerState = useBenutzerState();
	const klassenState = useKlassenAuswahlState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	/** Der Bereich wird von der Route beim Betreten des Tabs angemeldet, bevor die Komponente aufgebaut wird */
	const { model, klassenleitungen } = klassenState.gruppenprozesse.bereichOrException(KlassenDatenBereich.SCHLUESSEL);

	// Die Bindungen werden auf oberster Ebene benötigt, damit sie im Template automatisch entpackt werden
	const { beschreibung, sortierung, jahrgang, parallelitaet, teilstandort, schulgliederung, fachklasse, klassenart, organisationsformAllgemeinbildend,
		organisationsformBerufsbildend, organisationsformWeiterbildend, istJva, istReformpaedagogik, noteneingabeGesperrt, verwendungAnkreuzkompetenzen,
		beginnSommersemester, pruefungsordnung } = model;

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN));

	const schulform = computed<Schulform>(() => schuleState.schulform);

	const istBerufskolleg = computed<boolean>(() => [Schulform.BK, Schulform.SB].includes(schulform.value));

	/** Die Schulformen mit Reformpädagogik (wie in der Einzelansicht) */
	const showReformpaedagogik = computed<boolean>(() => [Schulform.G, Schulform.H, Schulform.V, Schulform.S, Schulform.R, Schulform.PS, Schulform.SK, Schulform.GE, Schulform.GY, Schulform.SR, Schulform.SG]
		.includes(schulform.value));

	// Das dritte Jahr der Schuleingangsphase (E3) ist Schüler-spezifisch und wird wie in der Einzelansicht nicht angeboten
	const jahrgangManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => [...klassenState.jahrgaenge.list()].filter(j => j.kuerzel !== "E3")),
		optionDisplayText: j => model.displayText("idJahrgang", j.id),
		selectionDisplayText: j => model.displayText("idJahrgang", j.id),
	});

	const parallelitaetManager = new SelectManager<string>({
		options: Array.from({ length: 26 }, (_, i) => String.fromCodePoint(65 + i)),
		optionDisplayText: p => p,
		selectionDisplayText: p => p,
	});

	const teilstandortManager = new SelectManager<string>({
		options: computed(() => [...klassenState.teilstandorte.list()].map(t => t.adrMerkmal ?? "")),
		optionDisplayText: t => klassenState.getTeilstandortText(t),
		selectionDisplayText: t => klassenState.getTeilstandortText(t),
	});

	const fachklasseManager = new SelectManager<FachklasseEintrag>({
		options: model.fachklassen,
		optionDisplayText: f => model.displayText("idFachklasse", f.id),
		selectionDisplayText: f => model.displayText("idFachklasse", f.id),
	});

	const pruefungsordnungManager = new SelectManager<string>({
		options: model.pruefungsordnungen,
		optionDisplayText: kuerzel => model.displayText("pruefungsordnung", kuerzel),
		selectionDisplayText: kuerzel => model.displayText("pruefungsordnung", kuerzel),
	});

	/** Die Optionen, die für alle Auswahlfelder zu Katalogen der Statistik gelten. Maßgeblich ist das Schuljahr, in dem die Klassen definiert sind */
	const katalogOptionen = {
		schuljahr: computed(() => abschnittState.auswahl.schuljahr),
		schulformen: schulform,
		filters: [new CoreTypeSchulformSelectFilter("schulform", () => schuleState.schulform)],
	};

	const schulgliederungManager = new CoreTypeSelectManager({ clazz: Schulgliederung.class, ...katalogOptionen });
	const klassenartManager = new CoreTypeSelectManager({ clazz: Klassenart.class, ...katalogOptionen });
	const organisationsformAllgemeinbildendManager = new CoreTypeSelectManager({ clazz: AllgemeinbildendOrganisationsformen.class, ...katalogOptionen });
	const organisationsformBerufsbildendManager = new CoreTypeSelectManager({ clazz: BerufskollegOrganisationsformen.class, ...katalogOptionen });
	const organisationsformWeiterbildendManager = new CoreTypeSelectManager({ clazz: WeiterbildungskollegOrganisationsformen.class, ...katalogOptionen });

	/** Die Lehrkräfte, die als Klassenleitung ergänzt werden können (wie in der Einzelansicht) */
	const katalogLehrer = computed<number[]>(() => [...klassenState.lehrer.list()].filter(l => l.istAktiv).map(l => l.id));

</script>
