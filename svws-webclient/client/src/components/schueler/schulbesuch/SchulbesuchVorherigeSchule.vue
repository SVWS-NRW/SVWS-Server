<template>
	<!-- Im Schuljahr vor der Aufname !-->
	<svws-ui-content-card title="Im Schuljahr vor der Aufname" class="[&_.content-card--content]:min-h-105">
		<!-- Toggle !-->
		<div class="pb-4 flex flex-row gap-6 items-center">
			<svws-ui-radio-option label="Öffentliche oder Ersatzschule in NRW"
				:model-value="model.herkunftsart.value"
				@update:model-value="setMode('SCHULE_IN_NRW')"
				value="SCHULE_IN_NRW"
				:disabled />
			<svws-ui-radio-option label="Sonstige Schule"
				:model-value="model.herkunftsart.value"
				@update:model-value="setMode('SONSTIGE_SCHULE')"
				value="SONSTIGE_SCHULE"
				:disabled />
			<svws-ui-radio-option label="Kein Schulbesuch"
				:model-value="model.herkunftsart.value"
				@update:model-value="setMode('KEIN_SCHULBESUCH')"
				value="KEIN_SCHULBESUCH"
				:disabled />
		</div>
		<!-- Schule !-->
		<div class="flex" v-if="!keinSchulbesuchSelected">
			<ui-select :label="labelVorherigeSchuleAuswahl"
				:manager="vorherigeSchuleManager"
				v-model="model.vorherigeSchule.value"
				:readonly />
			<svws-ui-button type="transparent" class="min-w-fit"
				@click="schuelerAuswahlState.schulbesuchsdaten.goToSchule(schuelerAuswahlState.schulbesuchsdaten.datenOrException().idVorherigeSchule ?? -1)"
				:disabled="schuelerAuswahlState.schulbesuchsdaten.datenOrException().idVorherigeSchule === null">
				<span class="icon i-ri-link" />Zur Schule
			</svws-ui-button>
		</div>
		<svws-ui-input-wrapper :grid="2">
			<svws-ui-text-input placeholder="Schulform" v-if="schuleInNRWSelected"
				:model-value="model.bezeichnungSchulformVorherigeSchule.value"
				statistics readonly />
			<ui-select label="Schulform" v-if="sonstigeSchuleSelected"
				:manager="herkunftSchulformManager"
				v-model="model.herkunftSchulformVorherigeSchule.value"
				:validation="() => model.getFehler('idHerkunftSchulformVorherigeSchule')"
				:readonly :disabled="keineSchuleAusgewaehlt" required :removable="false" />
			<ui-select label="vorherige Tätigkeit / Herkunft" v-if="model.herkunftsart.value === 'KEIN_SCHULBESUCH'"
				:manager="schulformVorherigKeinAbschlussManager"
				v-model="model.herkunftSonstigeKeinSchulbesuch.value"
				:validation="() => model.getFehler('idHerkunftSonstigeVorherigeSchule')"
				:readonly required :removable="false" />
			<svws-ui-text-input placeholder="Statistik-Schulnummer" v-if="!keinSchulbesuchSelected"
				:model-value="model.schulnummerStatistik.value"
				statistics readonly />
			<ui-select label="Schulgliederung" v-if="vorherigeSchuleIstBKOderWBK"
				:manager="schulgliederungManager"
				v-model="model.schulgliederungVorherigeSchule.value"
				:readonly statistics />
			<ui-select label="Fachklasse" v-if="vorherigeSchuleIstBK"
				:manager="fachklasseManager"
				v-model="model.fachklasseVorherigeSchule.value"
				:readonly statistics />
			<svws-ui-text-input placeholder="Entlassen am" type="date" v-if="model.herkunftsart.value !== 'KEIN_SCHULBESUCH'"
				v-model="model.entlassdatumVorherigeSchule.value"
				statistics :readonly />
			<div v-else />
			<ui-select label="Entlassjahrgang" v-if="model.herkunftsart.value !== 'KEIN_SCHULBESUCH'"
				:manager="vorherigeEntlassjahrgaengeManager"
				v-model="model.kuerzelEntlassjahrgangVorherigeSchule.value"
				statistics
				:disabled="model.vorherigeSchule.value === undefined" :readonly />
			<ui-select label="Entlassgrund" v-if="model.herkunftsart.value !== 'KEIN_SCHULBESUCH'"
				:manager="vorherigerEntlassgrundManager"
				v-model="model.idEntlassgrundVorherigeSchule.value"
				:readonly />
			<div v-if="model.herkunftsart.value === 'SCHULE_IN_NRW'" />
			<ui-select label="Hochschulabschluss" v-if="sonstigeSchuleSelected && eigeneSchuleIstBKorSBorWB"
				:manager="hochschulabschlussManager"
				v-model="model.idHochschulabschluss.value"
				:readonly statistics />
			<ui-select label="Höchster allgemeinbildender Abschluss" v-if="abschlussartAllgemeinbildendSelectable"
				:manager="abschlussartAllgemeinbildendVorherigeSchuleManager"
				v-model="model.abschlussartAllgemeinbildendVorherigeSchule.value"
				:readonly statistics />
			<svws-ui-checkbox v-if="abschlussartBerufsbildendSelectable"
				v-model="model.proxy.berufsabschlussVorhandenVorherigeSchule"
				:readonly>
				Berufsabschluss vorhanden
			</svws-ui-checkbox>
			<ui-select label="Versetzung" class="col-span-full" v-if="model.herkunftsart.value !== 'KEIN_SCHULBESUCH'"
				:manager="herkunftsartenManager"
				v-model="model.idHerkunftsartVersetzungVorherigeSchule.value"
				statistics :readonly />
			<svws-ui-text-input placeholder="Bemerkung" span="full"
				v-model="model.proxy.bemerkungVorherigeSchule"
				:validation="() => model.getFehler('bemerkungVorherigeSchule')"
				@change="model.patch"
				:max-len="255" :readonly />
		</svws-ui-input-wrapper>
	</svws-ui-content-card>
</template>

<script setup lang="ts">
	import { computed } from "vue";

	import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
	import { HerkunftBildungsgang } from "@core/asd/types/schueler/HerkunftBildungsgang";
	import { Herkunftsarten } from "@core/asd/types/schueler/Herkunftsarten";
	import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
	import { HerkunftSonstige } from "@core/asd/types/schueler/HerkunftSonstige";
	import { Hochschulabschluss } from "@core/asd/types/schueler/Hochschulabschluss";
	import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
	import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import type { KatalogEntlassgrund } from "@core/core/data/kataloge/KatalogEntlassgrund";
	import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useEntlassgruendeState } from "@ui/states/kataloge/EntlassgruendeState";
	import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import type { SchuelerSchulbesuchModelProxy } from "~/components/schueler/schulbesuch/modelProxy/SchuelerSchulbesuchModelProxy";
	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";
	import type { SchulbesuchHerkunftsart } from "~/states/schueler/SchuelerSchulbesuchMultiModelProxy";
	import { SchuelerSchulbesuchMultiModelProxy } from "~/states/schueler/SchuelerSchulbesuchMultiModelProxy";

	const props = defineProps<{
		model: SchuelerSchulbesuchModelProxy;
		readonly: boolean;
	}>();
	const schuelerAuswahlState = useSchuelerAuswahlState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const entlassgruendeState = useEntlassgruendeState();
	const herkunftschulenState = useHerkunftschulenState();

	const updateKompetenz = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN));
	const disabled = computed(() => !updateKompetenz.value);
	const schuljahr = computed(() => schuelerAuswahlState.schulbesuchsdaten.schuljahr);

	// Toggle
	function setMode(newMode: SchulbesuchHerkunftsart) {
		props.model.herkunftsart.value = newMode;
		vorherigeSchuleManager.updateFilteredOptions();
	}

	const schuleInNRWSelected = computed(() => props.model.herkunftsart.value === "SCHULE_IN_NRW");
	const sonstigeSchuleSelected = computed(() => props.model.herkunftsart.value === "SONSTIGE_SCHULE");
	const keinSchulbesuchSelected = computed(() => props.model.herkunftsart.value === "KEIN_SCHULBESUCH");
	const eigeneSchuleIstGrundschule = computed(() => schuleState.schulform === Schulform.G);
	const eigeneSchuleIstBKorSBorWB = computed(() => (schuleState.schulform === Schulform.BK)
		|| (schuleState.schulform === Schulform.SB)
		|| (schuleState.schulform === Schulform.WB)
	);
	const keineSchuleAusgewaehlt = computed(() => props.model.proxy.idVorherigeSchule === null);

	const abschlussartBerufsbildendSelectable = computed(() => {
		if (eigeneSchuleIstGrundschule.value) {
			return false;
		}
		if (props.model.herkunftsart.value === "KEIN_SCHULBESUCH") {
			return true;
		}
		return props.model.schulformVorherigeSchule.value !== null &&
			[Schulform.SB, Schulform.BK, Schulform.WB].includes(props.model.schulformVorherigeSchule.value);
	});

	const vorherigeSchuleIstGrundschule = computed(() => ((props.model.schulformVorherigeSchule.value !== null)
		&& (props.model.schulformVorherigeSchule.value === Schulform.G)));

	const abschlussartAllgemeinbildendSelectable = computed(
		() => !vorherigeSchuleIstGrundschule.value
			&& !eigeneSchuleIstGrundschule.value
	);

	const vorherigeSchuleIstBK = computed(() => {
		return props.model.schulformVorherigeSchule.value !== null &&
			[Schulform.BK, Schulform.SB].includes(props.model.schulformVorherigeSchule.value);
	});
	const vorherigeSchuleIstBKOderWBK = computed(() => {
		return props.model.schulformVorherigeSchule.value !== null &&
			[Schulform.BK, Schulform.SB, Schulform.WB].includes(props.model.schulformVorherigeSchule.value);
	});

	const vorherigeSchuleFilter = {
		key: "schulauswahlModus",
		apply: (options: List<SchulEintrag>) => {
			const filtered = new ArrayList<SchulEintrag>();
			if (props.model.herkunftsart.value === "KEIN_SCHULBESUCH") {
				return filtered;
			}
			for (const option of options) {
				if (SchuelerSchulbesuchMultiModelProxy.getHerkunftsart(option) === props.model.herkunftsart.value) {
					filtered.add(option);
				}
			}
			return filtered;
		},
	};

	const labelVorherigeSchuleAuswahl = computed(() => {
		if (props.model.herkunftsart.value === "SCHULE_IN_NRW") {
			return 'Öffentliche oder Ersatz-Schule in NRW';
		}
		if (props.model.herkunftsart.value === "SONSTIGE_SCHULE") {
			return 'Schule außerhalb von NRW oder sonstige Schule in NRW';
		}
		return '';
	});

	const vorherigeSchuleManager = new SelectManager<SchulEintrag>({
		filters: [vorherigeSchuleFilter],
		options: computed(() => herkunftschulenState.herkunftschulen.list),
		optionDisplayText: bezeichnungSchule,
		selectionDisplayText: bezeichnungSchule,
	});

	function bezeichnungSchule(s: SchulEintrag) {
		return `${s.schulnummerStatistik}: ${s.name}`;
	}

	const herkunftSchulformManager = new CoreTypeSelectManager({
		clazz: HerkunftSchulform.class,
		schuljahr: props.model.schuljahrEntlassung,
		schulformen: schuleState.schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const vorherigeEntlassjahrgaengeManager = new CoreTypeSelectManager({
		clazz: Jahrgaenge.class,
		schuljahr: props.model.schuljahrEntlassung,
		schulformen: props.model.schulformVorherigeSchule,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const schulformVorherigKeinAbschlussManager = new CoreTypeSelectManager({
		clazz: HerkunftSonstige.class,
		schuljahr: schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const hochschulabschlussManager = new CoreTypeSelectManager({
		clazz: Hochschulabschluss.class,
		schuljahr: schuljahr,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const vorherigerEntlassgrundManager = new SelectManager<KatalogEntlassgrund>({
		options: computed(() => entlassgruendeState.entlassgruende.list),
		optionDisplayText: s => s.bezeichnung,
		selectionDisplayText: s => s.bezeichnung,
	});

	const abschlussartAllgemeinbildendVorherigeSchuleManager = new CoreTypeSelectManager({
		clazz: SchulabschlussAllgemeinbildend.class,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const schulgliederungManager = new CoreTypeSelectManager({
		clazz: HerkunftBildungsgang.class,
		schuljahr: props.model.schuljahrEntlassung,
		schulformen: props.model.schulformVorherigeSchule,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const fachklasseManager = new CoreTypeSelectManager({
		clazz: Fachklasse.class,
		schuljahr: schuljahr,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});

	const herkunftsartenManager = new CoreTypeSelectManager({
		clazz: Herkunftsarten.class,
		schuljahr: schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "kuerzelText",
		selectionDisplayText: "kuerzelText",
	});


</script>

