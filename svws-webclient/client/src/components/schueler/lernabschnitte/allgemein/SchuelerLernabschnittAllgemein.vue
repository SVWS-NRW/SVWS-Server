<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card>
			<div class="flex flex-row gap-4 mb-4">
				<ui-select label="Klasse"
					v-model="model.klasse.value"
					:manager="klasseManager"
					:validation="() => model.getFehler('klassenID')"
					:readonly="!hatUpdateKompetenz" statistics required :removable="false" />
				<ui-select label="Jahrgang"
					v-model="model.jahrgang.value"
					:manager="jahrgangManager"
					:validation="() => model.getFehler('jahrgangID')"
					:readonly="!hatUpdateKompetenz" statistics required :removable="false" />
				<ui-select v-if="istPrimarSchulform" label="EP-Jahre"
					v-model="model.epJahre.value"
					:manager="epJahrManager"
					:validation="() => model.getFehler('idEpJahre')"
					:readonly="epJahreReadonly" statistics required :removable="false" />
			</div>
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-text-input placeholder="Datum von" type="date"
					v-model="model.proxy.datumAnfang"
					:validation="() => model.getFehler('datumAnfang')"
					:readonly="!hatUpdateKompetenz" />
				<svws-ui-text-input placeholder="Datum bis" type="date"
					v-model="model.proxy.datumEnde"
					:validation="() => model.getFehler('datumEnde')"
					:readonly="!hatUpdateKompetenz" />
				<svws-ui-spacing />
				<div>
					<span class="font-bold" :class="{'opacity-50': !klassenlehrer.length}"> Klassenlehrer </span>
					<span v-if="!klassenlehrer.length"> — Keine Daten vorhanden.</span>
					<div v-else class="flex flex-col leading-tight text-base">
						<span v-for="kl in klassenlehrer" :key="kl.id"> {{ getLehrerText(kl) }} </span>
					</div>
				</div>
				<div class="flex flex-col gap-3">
					<ui-select label="Tutor"
						v-model="model.tutor.value"
						:manager="tutorManager"
						:readonly="!hatUpdateKompetenz" />
					<ui-select label="Sonderpädagoge"
						v-model="model.sonderpaedagoge.value"
						:manager="sonderpaedagogeManager"
						:readonly="!hatUpdateKompetenz" />
				</div>
				<svws-ui-spacing :size="2" />
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Schulgliederung"
						v-model="model.gliederung.value"
						:manager="gliederungManager"
						:validation="() => model.getFehler('idSchulgliederung')"
						:readonly="!hatUpdateKompetenz" statistics required :removable="false" />
					<ui-select label="Prüfungsordnung"
						v-model="model.proxy.pruefungsOrdnung"
						:manager="pruefungsordnungManager"
						:validation="() => model.getFehler('pruefungsOrdnung')"
						:readonly="!hatUpdateKompetenz" />
				</svws-ui-input-wrapper>
				<svws-ui-input-wrapper v-if="lernabschnitte.mitFachklassen" :grid="1">
					<ui-select label="Fachklasse"
						v-model="model.fachklasse.value"
						:manager="fachklasseManager"
						:validation="() => model.getFehler('fachklasseID')"
						:readonly="!hatUpdateKompetenz" statistics />
					<svws-ui-spacing />
				</svws-ui-input-wrapper>
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Organisationsform"
						v-model="model.organisationsform.value"
						:manager="organisationsformManager"
						:validation="() => model.getFehler('idOrganisationsform')"
						:readonly="!hatUpdateKompetenz" statistics required :removable="false" />
					<ui-select v-if="![Schulform.BK, Schulform.SB, Schulform.WB].includes(schuleState.schulform)"
						label="Betreuungsart" statistics
						v-model="model.betreuungsart.value"
						:manager="betreuungsartManager"
						:readonly="!hatUpdateKompetenz" />
					<ui-select label="Bilingualer Zweig"
						v-model="model.bilingualerZweig.value"
						:manager="bilingualerZweigManager"
						:readonly="!hatUpdateKompetenz" />
				</svws-ui-input-wrapper>
				<svws-ui-spacing />
				<svws-ui-input-wrapper :grid="2">
					<ui-select v-if="![Schulform.BK, Schulform.SB].includes(schuleState.schulform)"
						label="Klassenart"
						v-model="model.klassenart.value"
						:manager="klassenartManager"
						:validation="() => model.getFehler('idKlassenart')"
						:readonly="!hatUpdateKompetenz" statistics required :removable="false" />
				</svws-ui-input-wrapper>
				<svws-ui-spacing />
				<svws-ui-input-wrapper :grid="2">
					<ui-select label="Förderschwerpunkt"
						v-model="model.foerderschwerpunkt.value"
						:manager="foerderschwerpunktManager"
						:readonly="!hatUpdateKompetenz" statistics />
					<ui-select label="Weiterer Förderschwerpunkt"
						v-model="model.foerderschwerpunkt2.value"
						:manager="foerderschwerpunktManager"
						:readonly="!hatUpdateKompetenz" statistics />
					<svws-ui-checkbox :readonly="!hatUpdateKompetenz" v-model="model.proxy.hatSchwerbehinderungsNachweis" statistics span="full">Schwerstbehinderung</svws-ui-checkbox>
					<svws-ui-checkbox :readonly="!hatUpdateKompetenz" v-model="model.proxy.hatAutismus" span="full"> Autismus </svws-ui-checkbox>
					<svws-ui-checkbox :readonly="!hatUpdateKompetenz" v-model="model.proxy.hatAOSF" span="full"> AOSF </svws-ui-checkbox>
					<svws-ui-checkbox :readonly="!hatUpdateKompetenz" v-model="model.proxy.hatZieldifferentenUnterricht" span="full"> Zieldifferentes Lernen </svws-ui-checkbox>
				</svws-ui-input-wrapper>
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from 'vue';

	import type { KlassenDaten } from '@core/asd/data/klassen/KlassenDaten';
	import type { BetreuungsartKatalogEintrag } from '@core/asd/data/schueler/BetreuungsartKatalogEintrag';
	import type { SchuelerLernabschnittsdaten } from '@core/asd/data/schueler/SchuelerLernabschnittsdaten';
	import type { OrganisationsformKatalogEintrag } from '@core/asd/data/schule/OrganisationsformKatalogEintrag';
	import { BilingualeSprache } from '@core/asd/types/fach/BilingualeSprache';
	import { Jahrgaenge } from '@core/asd/types/jahrgang/Jahrgaenge';
	import { PrimarstufeSchuleingangsphaseBesuchsjahre } from '@core/asd/types/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahre';
	import { Klassenart } from '@core/asd/types/klassen/Klassenart';
	import { Schulform } from '@core/asd/types/schule/Schulform';
	import { Schulgliederung } from '@core/asd/types/schule/Schulgliederung';
	import type { JahrgangsDaten } from '@core/core/data/jahrgang/JahrgangsDaten';
	import type { LehrerListeEintrag } from '@core/core/data/lehrer/LehrerListeEintrag';
	import type { FachklasseEintrag } from '@core/core/data/schule/FachklasseEintrag';
	import type { FoerderschwerpunktEintrag } from '@core/core/data/schule/FoerderschwerpunktEintrag';
	import { BenutzerKompetenz } from '@core/core/types/benutzer/BenutzerKompetenz';
	import { useBenutzerState } from '@ui/states/BenutzerState';
	import { useSchuleState } from '@ui/states/SchuleState';
	import { CoreTypeSelectManager } from '@ui/ui/controls/select/manager/CoreTypeSelectManager';
	import { SelectManager } from '@ui/ui/controls/select/manager/SelectManager';

	import { useSchuelerAuswahlState } from '~/states/schueler/SchuelerAuswahlState';

	import { SchuelerLernabschnittAllgemeinModelProxy } from "./modelproxy/SchuelerLernabschnittAllgemeinModelProxy";

	const lernabschnitte = useSchuelerAuswahlState().lernabschnitte;
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();

	const hatUpdateKompetenz = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
		|| ((benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN))
			&& benutzerState.kompetenzenKlasse.has(lernabschnitte.schueler.idKlasse))
	);
	const schulform = computed<Schulform>(() => schuleState.schulform);
	const istPrimarSchulform = computed<boolean>(() => schulform.value.hatPrimarbereich());

	/** Die EP-Jahre sind nur in den Jahrgängen 1 und 2 änderbar, ab Jahrgang 3 werden sie vom Server fortgeschrieben. */
	const epJahreSchreibgeschuetzt = computed<boolean>(() => {
		const jahrgang = lernabschnitte.statistikJahrgang;
		return (jahrgang !== Jahrgaenge.JAHRGANG_01) && (jahrgang !== Jahrgaenge.JAHRGANG_02);
	});
	const epJahreReadonly = computed(() => !hatUpdateKompetenz.value || epJahreSchreibgeschuetzt.value);
	const schuljahr = computed<number>(() => lernabschnitte.schuljahr);
	const klassen = computed<Iterable<KlassenDaten>>(() => lernabschnitte.klassen);
	const jahrgaenge = computed<Iterable<JahrgangsDaten>>(() => lernabschnitte.jahrgaenge);
	const lehrer = computed<Iterable<LehrerListeEintrag>>(() => lernabschnitte.lehrer);
	const foerderschwerpunkte = computed<Iterable<FoerderschwerpunktEintrag>>(() => lernabschnitte.foerderschwerpunkte);

	const klassenlehrer = computed<LehrerListeEintrag[]>(() => {
		if (model.klasse.value === null) {
			return [];
		}
		const klassenleitungen: LehrerListeEintrag[] = [];
		for (const idLehrer of model.klasse.value.klassenLeitungen) {
			klassenleitungen.push(lernabschnitte.getLehrerOrException(idLehrer));
		}
		return klassenleitungen;
	});

	const model = new SchuelerLernabschnittAllgemeinModelProxy(
		() => lernabschnitte.lernabschnitt,
		() => [...lernabschnitte.lehrer],
		() => [...lernabschnitte.klassen],
		() => [...lernabschnitte.jahrgaenge],
		() => [...lernabschnitte.foerderschwerpunkte],
		() => [...lernabschnitte.fachklassen],
		async (data: Partial<SchuelerLernabschnittsdaten>) => {
			await lernabschnitte.patchLernabschnitt(data);
			return true;
		}
	);

	const klasseManager = new SelectManager<KlassenDaten>({
		options: klassen,
		optionDisplayText: i => i.kuerzel ?? '—',
		selectionDisplayText: i => i.kuerzel ?? '—',
	});

	function getSelectTextFachklasse(fk: FachklasseEintrag): string {
		return (fk.kuerzel ?? '') + ' - ' + (fk.bezeichnung ?? '');
	}

	const fachklasseManager = new SelectManager<FachklasseEintrag>({
		options: model.selectableFachklassen,
		optionDisplayText: getSelectTextFachklasse,
		selectionDisplayText: getSelectTextFachklasse,
	});

	const jahrgangManager = new SelectManager<JahrgangsDaten>({
		options: jahrgaenge,
		optionDisplayText: i => i.kuerzel ?? '—',
		selectionDisplayText: i => i.kuerzel ?? '—',
	});

	const epJahrManager = new CoreTypeSelectManager({
		clazz: PrimarstufeSchuleingangsphaseBesuchsjahre.class,
		schuljahr,
		schulformen: schulform,
		optionDisplayText: "kuerzel",
		selectionDisplayText: "kuerzel",
	});

	const tutorManager = new SelectManager<LehrerListeEintrag>({
		options: lehrer,
		optionDisplayText: getLehrerText,
		selectionDisplayText: getLehrerText,
	});

	const sonderpaedagogeManager = new SelectManager<LehrerListeEintrag>({
		options: lehrer,
		optionDisplayText: getLehrerText,
		selectionDisplayText: getLehrerText,
	});

	const organisationsformManager = new SelectManager<OrganisationsformKatalogEintrag>({
		options: model.organisationsformen,
		optionDisplayText: i => i.text,
		selectionDisplayText: i => i.text,
	});

	const betreuungsartManager = new SelectManager<BetreuungsartKatalogEintrag>({
		options: model.betreuungsarten,
		optionDisplayText: i => i.text,
		selectionDisplayText: i => i.text,
	});

	const foerderschwerpunktManager = new SelectManager<FoerderschwerpunktEintrag>({
		options: foerderschwerpunkte,
		optionDisplayText: f => f.bezeichnung,
		selectionDisplayText: f => f.bezeichnung,
	});

	const gliederungManager = new CoreTypeSelectManager({
		clazz: Schulgliederung.class,
		schuljahr,
		schulformen: schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const pruefungsordnungManager = new SelectManager<string>({
		options: model.pruefungsordnungen,
		optionDisplayText: kuerzel => model.getPruefungsordnungText(kuerzel),
		selectionDisplayText: kuerzel => model.getPruefungsordnungText(kuerzel),
	});

	const klassenartManager = new CoreTypeSelectManager({
		clazz: Klassenart.class,
		schuljahr,
		schulformen: schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const bilingualerZweigManager = new CoreTypeSelectManager({
		clazz: BilingualeSprache.class,
		schuljahr,
		schulformen: schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	function getLehrerText(lehrer: LehrerListeEintrag): string {
		return `${lehrer.nachname}, ${lehrer.vorname} (${lehrer.kuerzel})`;
	}

</script>
