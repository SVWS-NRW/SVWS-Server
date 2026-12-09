<template>
	<div v-if="!hatKompetenzUpdate" class="pt-8 px-6 lg:px-9 3xl:px-12 4xl:px-20">
		Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
	</div>
	<div v-else class="flex flex-col w-full h-full overflow-hidden">
		<gruppenprozesse-aktionen :gruppenprozesse="lehrerAuswahlState.gruppenprozesse" />
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Allgemein">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="zugangsdatum">
						<svws-ui-text-input placeholder="Zugangsdatum" type="date" v-model="zugangsdatum" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="abgangsdatum">
						<svws-ui-text-input placeholder="Abgangsdatum" type="date" v-model="abgangsdatum" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="zugangsgrund">
						<ui-select label="Zugangsgrund" v-model="zugangsgrund" :manager="zugangsgrundManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="abgangsgrund">
						<ui-select label="Abgangsgrund" v-model="abgangsgrund" :manager="abgangsgrundManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Beschäftigungsdaten">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model="abschnittsdaten" attribute-name="idRechtsverhaeltnis" :nullable="false">
						<ui-select label="Rechtsverhältnis" v-model="rechtsverhaeltnis" :manager="rechtsverhaeltnisManager"
							:validation="() => abschnittsdaten.getFehler('idRechtsverhaeltnis')" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model="abschnittsdaten" attribute-name="idBeschaeftigungsart" :nullable="false">
						<ui-select label="Beschäftigungsart" v-model="beschaeftigungsart" :manager="beschaeftigungsartManager"
							:validation="() => abschnittsdaten.getFehler('idBeschaeftigungsart')" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model="abschnittsdaten" attribute-name="pflichtstundensoll">
						<svws-ui-input-number placeholder="Pflichtstundensoll" v-model="pflichtstundensoll"
							:validation="() => abschnittsdaten.getFehler('pflichtstundensoll')" :decimal-places="1" :steps="0.5" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model="abschnittsdaten" attribute-name="idEinsatzstatus" :nullable="false">
						<ui-select label="Einsatzstatus" v-model="einsatzstatus" :manager="einsatzstatusManager"
							:validation="() => abschnittsdaten.getFehler('idEinsatzstatus')" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model="abschnittsdaten" attribute-name="stammschulnummer" :nullable="false">
						<ui-select label="Stammschule" v-model="stammschulnummer" :manager="stammschuleManager"
							:validation="() => abschnittsdaten.getFehler('stammschulnummer')" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Mehr- und Minderleistungen, Anrechnungsstunden">
				<div class="flex flex-col gap-8">
					<lehrer-personaldaten-gruppenprozesse-stunden :liste="mehrleistungen" name="Mehrleistungen" column-name="Mehrleistungsgrund" :katalog="katalogMehrleistungen" />
					<lehrer-personaldaten-gruppenprozesse-stunden :liste="minderleistungen" name="Minderleistungen" column-name="Minderleistungsgrund" :katalog="katalogMinderleistungen" />
					<lehrer-personaldaten-gruppenprozesse-stunden :liste="anrechnungen" name="Anrechnungen" column-name="Anrechnungsgrund" :katalog="katalogAnrechnungen" />
				</div>
			</svws-ui-content-card>
			<svws-ui-content-card title="Schulinterne Funktionen">
				<gruppenprozesse-liste :liste="funktionen" name="Schulinterne Funktionen" column-name="Funktion" :katalog="katalogFunktionen" />
			</svws-ui-content-card>
			<svws-ui-content-card title="Unterrichtsfächer">
				<gruppenprozesse-liste :liste="faecher" name="Unterrichtsfächer" column-name="Fach" :katalog="katalogFaecher" :values="['Sek I', 'Sek II']">
					<template #values="{ row, disabled }">
						<td v-for="{ attr, text } of STUFEN" :key="attr" class="flex items-center justify-center">
							<svws-ui-checkbox :title="`${text} ${row.text}`" :model-value="faecher.getValue(row.idKatalog, attr) ?? false"
								@update:model-value="value => faecher.setValue(row.idKatalog, attr, value)"
								:indeterminate="faecher.getValue(row.idKatalog, attr) === null" :disabled />
						</td>
					</template>
				</gruppenprozesse-liste>
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { LehrerAbgangsgrund } from "@core/asd/types/lehrer/LehrerAbgangsgrund";
	import { LehrerAnrechnungsgrund } from "@core/asd/types/lehrer/LehrerAnrechnungsgrund";
	import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
	import { LehrerEinsatzstatus } from "@core/asd/types/lehrer/LehrerEinsatzstatus";
	import { LehrerMehrleistungsarten } from "@core/asd/types/lehrer/LehrerMehrleistungsarten";
	import { LehrerMinderleistungsarten } from "@core/asd/types/lehrer/LehrerMinderleistungsarten";
	import { LehrerRechtsverhaeltnis } from "@core/asd/types/lehrer/LehrerRechtsverhaeltnis";
	import { LehrerZugangsgrund } from "@core/asd/types/lehrer/LehrerZugangsgrund";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchulinterneFunktionenState } from "@ui/states/kataloge/SchulinterneFunktionenState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
	import GruppenprozesseListe from "~/components/gruppenprozesse/GruppenprozesseListe.vue";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";
	import { LehrerPersonaldatenBereich } from "~/states/lehrer/LehrerPersonaldatenBereich";
	import { LehrerUnterrichtsfaecherBereich } from "~/states/lehrer/LehrerUnterrichtsfaecherBereich";

	import LehrerPersonaldatenGruppenprozesseStunden from "./LehrerPersonaldatenGruppenprozesseStunden.vue";

	const abschnittState = useAbschnittState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const lehrerAuswahlState = useLehrerAuswahlState();
	const schulinterneFunktionenState = useSchulinterneFunktionenState();

	/** Die Stufen, in denen ein Fach unterrichtet werden kann. Haben die Lehrer verschiedene Werte, so ist die Checkbox unbestimmt */
	const STUFEN = [{ attr: "istSek1", text: "Sek I" }, { attr: "istSek2", text: "Sek II" }] as const;

	/** Die Bereiche werden von der Route beim Betreten des Tabs angemeldet, bevor die Komponente aufgebaut wird */
	const { model, abschnittsdaten, funktionen, mehrleistungen, minderleistungen, anrechnungen } = lehrerAuswahlState.gruppenprozesse.bereichOrException(LehrerPersonaldatenBereich.SCHLUESSEL);
	const { faecher } = lehrerAuswahlState.gruppenprozesse.bereichOrException(LehrerUnterrichtsfaecherBereich.SCHLUESSEL);

	// Die Bindungen werden auf oberster Ebene benötigt, damit sie im Template automatisch entpackt werden
	const { zugangsdatum, abgangsdatum, zugangsgrund, abgangsgrund } = model;
	const { rechtsverhaeltnis, beschaeftigungsart, pflichtstundensoll, einsatzstatus, stammschulnummer } = abschnittsdaten;

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_AENDERN));

	/** Die Optionen, die für alle Auswahlfelder zu Katalogen der Personaldaten gelten */
	const katalogOptionen = {
		schuljahr: computed(() => abschnittState.auswahl.schuljahr),
		schulformen: computed(() => schuleState.schulform),
		optionDisplayText: "text",
		selectionDisplayText: "text",
	} as const;

	const zugangsgrundManager = new CoreTypeSelectManager({ clazz: LehrerZugangsgrund.class, ...katalogOptionen });
	const abgangsgrundManager = new CoreTypeSelectManager({ clazz: LehrerAbgangsgrund.class, ...katalogOptionen });
	const rechtsverhaeltnisManager = new CoreTypeSelectManager({ clazz: LehrerRechtsverhaeltnis.class, ...katalogOptionen });
	const beschaeftigungsartManager = new CoreTypeSelectManager({ clazz: LehrerBeschaeftigungsart.class, ...katalogOptionen });
	const einsatzstatusManager = new CoreTypeSelectManager({ clazz: LehrerEinsatzstatus.class, ...katalogOptionen });

	/** Die Schulen mit Kürzel, die eigene Schule und die bereits bei den ausgewählten Lehrern eingetragenen Stammschulen */
	const stammschulnummern = computed<string[]>(() => {
		const result = new Set([...lehrerAuswahlState.personaldaten.mapSchulen.keys(), `${schuleState.validatorKontext.getSchulnummer()}`]);
		for (const schulnummer of abschnittsdaten.valueCounts("stammschulnummer").keys()) {
			if (schulnummer !== null) {
				result.add(schulnummer);
			}
		}
		return [...result];
	});

	const stammschuleManager = new SelectManager({
		options: stammschulnummern,
		optionDisplayText: (schulnummer: string) => abschnittsdaten.displayText("stammschulnummer", schulnummer),
		selectionDisplayText: (schulnummer: string) => abschnittsdaten.displayText("stammschulnummer", schulnummer),
	});

	/** Die Gründe für Mehr- und Minderleistungen sowie Anrechnungen, die im aktuellen Schuljahr an der Schulform ergänzt werden können */
	const katalogMehrleistungen = computed(() => getGruende(LehrerMehrleistungsarten.data().getListBySchuljahrAndSchulform(abschnittState.auswahl.schuljahr, schuleState.schulform)));
	const katalogMinderleistungen = computed(() => getGruende(LehrerMinderleistungsarten.data().getListBySchuljahrAndSchulform(abschnittState.auswahl.schuljahr, schuleState.schulform)));
	const katalogAnrechnungen = computed(() => getGruende(LehrerAnrechnungsgrund.data().getListBySchuljahrAndSchulform(abschnittState.auswahl.schuljahr, schuleState.schulform)));

	function getGruende(werte: Iterable<{ daten: (schuljahr: number) => { id: number } | null }>): number[] {
		return [...werte].map(wert => wert.daten(abschnittState.auswahl.schuljahr)).filter(eintrag => eintrag !== null).map(eintrag => eintrag.id);
	}

	/** Die schulinternen Funktionen, die ergänzt werden können */
	const katalogFunktionen = computed(() => [...schulinterneFunktionenState.schulinterneFunktionen.list].filter(funktion => funktion.istSichtbar).map(funktion => funktion.id));

	/** Die Fächer, die ergänzt werden können */
	const katalogFaecher = computed(() => [...lehrerAuswahlState.personaldaten.mapFaecher.keys()]);

</script>
