<template>
	<div v-if="!hatKompetenzUpdate" class="pt-8 px-6 lg:px-9 3xl:px-12 4xl:px-20">
		Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
	</div>
	<div v-else class="flex flex-col w-full h-full overflow-hidden">
		<gruppenprozesse-aktionen :gruppenprozesse="kurseAuswahlState.gruppenprozesse" />
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Allgemein">
				<template #actions>
					<ui-gruppenprozesse-wrapper :model attribute-name="istSichtbar" :nullable="false">
						<svws-ui-checkbox v-model="istSichtbar" :indeterminate="!model.isPending('istSichtbar')" focus-class-content>Ist sichtbar</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</template>
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="idFach" :nullable="false">
						<ui-select label="Fach" v-model="fach" :manager="fachManager" :validation="() => model.getFehler('idFach')" :removable="false" searchable statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="kursartAllg" :nullable="false">
						<ui-select label="Kursart" v-model="kursartAllg" :manager="kursartManager" :validation="() => model.getFehler('kursartAllg')" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="wochenstunden" :nullable="false">
						<svws-ui-input-number placeholder="Wochenstunden des Kurses" v-model="wochenstunden" :validation="() => model.getFehler('wochenstunden')"
							:min="0" :max="40" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idKursFortschreibungsart" :nullable="false">
						<ui-select label="Fortschreibungsart" v-model="fortschreibungsart" :manager="fortschreibungsartManager"
							:validation="() => model.getFehler('idKursFortschreibungsart')" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="bezeichnungZeugnis">
						<svws-ui-text-input placeholder="Zeugnisbezeichnung" v-model="bezeichnungZeugnis" :validation="() => model.getFehler('bezeichnungZeugnis')" :max-len="130" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="sortierung" :nullable="false">
						<svws-ui-input-number placeholder="Sortierung" v-model="sortierung" :validation="() => model.getFehler('sortierung')" :min="0" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="schulnummer">
						<ui-select label="Schulnummer (Kooperation)" v-model="schule" :manager="schuleManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="istEpochalunterricht" :nullable="false">
						<svws-ui-checkbox v-model="istEpochalunterricht" :indeterminate="!model.isPending('istEpochalunterricht')">Epochalunterricht</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Lehrkraft">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="idLehrer">
						<ui-select label="Lehrkraft" v-model="lehrer" :manager="lehrerManager" :removable="false" searchable statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="wochenstundenLehrer" :nullable="false">
						<svws-ui-input-number placeholder="Wochenstunden der Lehrkraft" v-model="wochenstundenLehrer" :validation="() => model.getFehler('wochenstundenLehrer')"
							:min="0" :disabled="model.countMitLehrkraft === 0" statistics />
					</ui-gruppenprozesse-wrapper>
					<div v-if="model.isPending('wochenstundenLehrer') && (model.countMitLehrkraft < model.count)" class="col-span-full">
						Die Wochenstunden werden nur bei den Kursen mit Lehrkraft geändert ({{ model.countMitLehrkraft }} von {{ model.count }}).
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Jahrgänge">
				<gruppenprozesse-liste :liste="jahrgaenge" name="Jahrgänge" column-name="Jahrgang" :katalog="katalogJahrgaenge" />
			</svws-ui-content-card>
			<svws-ui-content-card title="Schienen">
				<gruppenprozesse-liste :liste="schienen" name="Schienen" column-name="Schiene" :katalog="SCHIENEN" />
			</svws-ui-content-card>
			<svws-ui-content-card title="Zusätzliche Lehrkräfte">
				<gruppenprozesse-liste :liste="weitereLehrer" name="Zusätzliche Lehrkräfte" column-name="Lehrkraft" :katalog="katalogLehrer" :values="['Stunden']">
					<template #values="{ row, disabled }">
						<td>
							<svws-ui-input-number headless :placeholder="`Wochenstunden ${row.text}`" :model-value="weitereLehrer.getValue(row.idKatalog, 'wochenstundenLehrer')"
								@update:model-value="value => weitereLehrer.setValue(row.idKatalog, 'wochenstundenLehrer', value)" :disabled :min="0" :decimal-places="2" :steps="false" />
						</td>
					</template>
				</gruppenprozesse-liste>
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { FachDaten } from "@core/core/data/fach/FachDaten";
	import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
	import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
	import GruppenprozesseListe from "~/components/gruppenprozesse/GruppenprozesseListe.vue";
	import { useKurseAuswahlState } from "~/states/kurse/KurseAuswahlState";
	import { KurseDatenBereich } from "~/states/kurse/KurseDatenBereich";
	import { getKursartenSchulform } from "~/utils/helfer";

	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();
	const kurseAuswahlState = useKurseAuswahlState();

	/** Die Schienen, die ergänzt werden können (wie in der Einzelansicht) */
	const SCHIENEN = Array.from({ length: 40 }, (_, i) => i + 1);

	/** Der Bereich wird von der Route beim Betreten des Tabs angemeldet, bevor die Komponente aufgebaut wird */
	const { model, jahrgaenge, schienen, weitereLehrer } = kurseAuswahlState.gruppenprozesse.bereichOrException(KurseDatenBereich.SCHLUESSEL);

	// Die Bindungen werden auf oberster Ebene benötigt, damit sie im Template automatisch entpackt werden
	const { istSichtbar, istEpochalunterricht, fach, kursartAllg, wochenstunden, fortschreibungsart, bezeichnungZeugnis, sortierung, schule, lehrer, wochenstundenLehrer } = model;

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN));

	const fachManager = new SelectManager<FachDaten>({
		options: computed(() => [...kurseAuswahlState.faecher.list()].filter(f => f.istSichtbar)),
		optionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
		selectionDisplayText: f => `${f.kuerzel} (${f.bezeichnung})`,
	});

	const kursartManager = new SelectManager<string>({
		// Der Server prüft die Kursart mit dem Schuljahr der Kurse, also des ausgewählten Abschnitts
		options: computed(() => [...getKursartenSchulform(abschnittState.auswahl.schuljahr, schuleState.schulform).keys()]),
		optionDisplayText: k => model.displayText("kursartAllg", k),
		selectionDisplayText: k => model.displayText("kursartAllg", k),
	});

	const fortschreibungsartManager = new SelectManager<KursFortschreibungsart>({
		options: KursFortschreibungsart.values(),
		optionDisplayText: v => v.beschreibung,
		selectionDisplayText: v => v.beschreibung,
	});

	const schuleManager = new SelectManager<SchulEintrag>({
		options: computed(() => kurseAuswahlState.schulen.list()),
		optionDisplayText: s => kurseAuswahlState.getSchuleText(s),
		selectionDisplayText: s => kurseAuswahlState.getSchuleText(s),
	});

	/** Die Lehrkräfte, die gewählt werden können */
	const lehrkraefte = computed<LehrerListeEintrag[]>(() => [...kurseAuswahlState.lehrer.list()].filter(l => l.istAktiv && l.istSichtbar));

	const lehrerManager = new SelectManager<LehrerListeEintrag>({
		options: lehrkraefte,
		optionDisplayText: l => `${l.kuerzel} - ${l.vorname} ${l.nachname}`,
		selectionDisplayText: l => `${l.kuerzel} - ${l.vorname} ${l.nachname}`,
	});

	/** Die zusätzlichen Lehrkräfte und die Jahrgänge, die ergänzt werden können */
	const katalogLehrer = computed<number[]>(() => lehrkraefte.value.map(l => l.id));
	const katalogJahrgaenge = computed<number[]>(() => [...kurseAuswahlState.jahrgaenge.list()].map(j => j.id));

</script>
