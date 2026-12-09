<template>
	<div v-if="!hatKompetenzUpdate" class="pt-8 px-6 lg:px-9 3xl:px-12 4xl:px-20">
		Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.
	</div>
	<div v-else class="flex flex-col w-full h-full overflow-hidden">
		<gruppenprozesse-aktionen :gruppenprozesse="schuelerAuswahlState.gruppenprozesse" />
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Im Schuljahr vor der Aufnahme">
				<div class="pb-4 flex flex-row gap-6 items-center">
					<svws-ui-radio-option v-for="[art, label] of herkunftsarten" :key="art" :label :value="art" :model-value="herkunftsart ?? ''" @update:model-value="herkunftsart = art" />
				</div>
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper v-if="showVorherigeSchule" :model attribute-name="idVorherigeSchule" class="col-span-full">
						<ui-select label="Schule" v-model="vorherigeSchule" :manager="vorherigeSchuleManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="showHerkunftSonstige" :model attribute-name="idHerkunftSonstigeVorherigeSchule" :nullable="false" class="col-span-full">
						<ui-select label="vorherige Tätigkeit / Herkunft" v-model="herkunftSonstige" :manager="herkunftSonstigeManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<div v-if="herkunftsart === null" class="col-span-full">
						Die Schüler haben eine verschiedene Herkunft. Um sie für alle zu ändern, muss zuerst deren Art gewählt werden.
					</div>
					<div v-if="model.hasLockedHerkunftAttribut" class="col-span-full">
						Gesperrte Angaben gibt es nicht bei der Herkunft aller Schüler. Schulgliederung, Fachklasse und Entlassjahrgang können erst gewählt werden,
						wenn alle Schüler dieselbe Art der Herkunft und Schulform haben.
					</div>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('idHerkunftSchulformVorherigeSchule')" :model attribute-name="idHerkunftSchulformVorherigeSchule" :nullable="false">
						<ui-select label="Schulform" v-model="herkunftSchulform" :manager="herkunftSchulformManager" :validation="() => model.getFehler('idHerkunftSchulformVorherigeSchule')" :removable="false" :disabled="!model.isHerkunftAttributAllowed('idHerkunftSchulformVorherigeSchule')" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('idSchulgliederungVorherigeSchule')" :model attribute-name="idSchulgliederungVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('idSchulgliederungVorherigeSchule')">
						<ui-select label="Schulgliederung" v-model="schulgliederungVorherigeSchule" :manager="schulgliederungManager" :validation="() => model.getFehler('idSchulgliederungVorherigeSchule')" :removable="false" :disabled="!model.isHerkunftAttributAllowed('idSchulgliederungVorherigeSchule')" searchable statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('schluesselCoreTypeFachklasseVorherigeSchule')" :model attribute-name="schluesselCoreTypeFachklasseVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('schluesselCoreTypeFachklasseVorherigeSchule')">
						<ui-select label="Fachklasse" v-model="fachklasseVorherigeSchule" :manager="fachklasseManager" :removable="false" :disabled="!model.isHerkunftAttributAllowed('schluesselCoreTypeFachklasseVorherigeSchule')" searchable statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('entlassdatumVorherigeSchule')" :model attribute-name="entlassdatumVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('entlassdatumVorherigeSchule')">
						<svws-ui-text-input placeholder="Entlassen am" type="date" v-model="entlassdatumVorherigeSchule" :disabled="!model.isHerkunftAttributAllowed('entlassdatumVorherigeSchule')" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('kuerzelEntlassjahrgangVorherigeSchule')" :model attribute-name="kuerzelEntlassjahrgangVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('kuerzelEntlassjahrgangVorherigeSchule')">
						<ui-select label="Entlassjahrgang" v-model="entlassjahrgangVorherigeSchule" :manager="entlassjahrgangVorherigeSchuleManager" :validation="() => model.getFehler('kuerzelEntlassjahrgangVorherigeSchule')" :removable="false" :disabled="!model.isHerkunftAttributAllowed('kuerzelEntlassjahrgangVorherigeSchule')" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('idEntlassgrundVorherigeSchule')" :model attribute-name="idEntlassgrundVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('idEntlassgrundVorherigeSchule')">
						<ui-select label="Entlassgrund" v-model="entlassgrundVorherigeSchule" :manager="entlassgrundManager" :removable="false" :disabled="!model.isHerkunftAttributAllowed('idEntlassgrundVorherigeSchule')" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('idHochschulabschluss')" :model attribute-name="idHochschulabschluss" :nullable="model.isHerkunftAttributAllowed('idHochschulabschluss')">
						<ui-select label="Hochschulabschluss" v-model="hochschulabschluss" :manager="hochschulabschlussManager" :removable="false" :disabled="!model.isHerkunftAttributAllowed('idHochschulabschluss')" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('schluesselAbschlussartAllgemeinbildendVorherigeSchule')" :model attribute-name="schluesselAbschlussartAllgemeinbildendVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('schluesselAbschlussartAllgemeinbildendVorherigeSchule')">
						<ui-select label="Höchster allgemeinbildender Abschluss" v-model="abschlussAllgemeinbildendVorherigeSchule" :manager="abschlussAllgemeinbildendVorherigeSchuleManager" :removable="false" :disabled="!model.isHerkunftAttributAllowed('schluesselAbschlussartAllgemeinbildendVorherigeSchule')" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('berufsabschlussVorhandenVorherigeSchule')" :model attribute-name="berufsabschlussVorhandenVorherigeSchule" :nullable="false">
						<svws-ui-checkbox v-model="berufsabschlussVorhanden" :indeterminate="!model.isPending('berufsabschlussVorhandenVorherigeSchule')" :disabled="!model.isHerkunftAttributAllowed('berufsabschlussVorhandenVorherigeSchule')">Berufsabschluss vorhanden</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="model.isHerkunftAttributVisible('idHerkunftsartVersetzungVorherigeSchule')" :model attribute-name="idHerkunftsartVersetzungVorherigeSchule" :nullable="model.isHerkunftAttributAllowed('idHerkunftsartVersetzungVorherigeSchule')" class="col-span-full">
						<ui-select label="Versetzung" v-model="herkunftsartVersetzung" :manager="herkunftsartenManager" :removable="false" :disabled="!model.isHerkunftAttributAllowed('idHerkunftsartVersetzungVorherigeSchule')" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="bemerkungVorherigeSchule" class="col-span-full">
						<svws-ui-text-input placeholder="Bemerkung" v-model="bemerkungVorherigeSchule" :validation="() => model.getFehler('bemerkungVorherigeSchule')" :max-len="255" />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Entlassung von eigener Schule">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="entlassdatumDieseSchule">
						<svws-ui-text-input placeholder="Entlassen am" type="date" v-model="entlassdatumDieseSchule" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idEntlassjahrgangDieseSchule">
						<ui-select label="Entlassjahrgang" v-model="entlassjahrgangDieseSchule" :manager="jahrgaengeManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idEntlassgrundDieseSchule">
						<ui-select label="Entlassgrund" v-model="entlassgrundDieseSchule" :manager="entlassgrundManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="!istGrundschule" :model attribute-name="schluesselAbschlussartAllgemeinbildendDieseSchule" class="col-span-full">
						<ui-select label="Höchster allgemeinbildender Abschluss" v-model="abschlussAllgemeinbildendDieseSchule" :manager="abschlussAllgemeinbildendDieseSchuleManager" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="hatBerufsbildendenAbschluss" :model attribute-name="schluesselAbschlussartBerufsbildendDieseSchule" class="col-span-full">
						<ui-select label="Höchster berufsbildender Abschluss" v-model="abschlussBerufsbildendDieseSchule" :manager="abschlussBerufsbildendDieseSchuleManager" :validation="() => model.getFehler('schluesselAbschlussartBerufsbildendDieseSchule')" :removable="false" :disabled="!model.hasAbschlussAllgemeinbildendDieseSchule" statistics />
					</ui-gruppenprozesse-wrapper>
					<div v-if="hatBerufsbildendenAbschluss && !model.hasAbschlussAllgemeinbildendDieseSchule" class="col-span-full">
						Ein berufsbildender Abschluss kann erst gewählt werden, wenn alle Schüler einen allgemeinbildenden Abschluss haben.
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Wechsel zu aufnehmender Schule">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="idAufnehmendeSchule" class="col-span-full">
						<ui-select label="Schule" v-model="aufnehmendeSchule" :manager="schulenManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="wechseldatumAufnehmendeSchule">
						<svws-ui-text-input placeholder="Wechseldatum" type="date" v-model="wechseldatum" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="wechselBestaetigtAufnehmendeSchule" :nullable="false">
						<svws-ui-checkbox v-model="wechselBestaetigt" :indeterminate="!model.isPending('wechselBestaetigtAufnehmendeSchule')">Aufnahme bestätigt</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Kindergartenbesuch" v-if="hatPrimarstufe">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="idKindergarten">
						<ui-select label="Name des Kindergartens" v-model="kindergarten" :manager="kindergartenManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idDauerKindergartenbesuch">
						<ui-select label="Dauer des Kindergartenbesuchs" v-model="dauerKindergartenbesuch" :manager="dauerKindergartenbesuchManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="verpflichtungSprachfoerderkurs" :nullable="false">
						<svws-ui-checkbox v-model="verpflichtungSprachfoerderkurs" :indeterminate="!model.isPending('verpflichtungSprachfoerderkurs')">Verpflichtung für Sprachförderkurs</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="teilnahmeSprachfoerderkurs" :nullable="false">
						<svws-ui-checkbox v-model="teilnahmeSprachfoerderkurs" :indeterminate="!model.isPending('teilnahmeSprachfoerderkurs')">Teilnahme an Sprachförderkurs</svws-ui-checkbox>
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Grundschulbesuch">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="einschulungsjahrGrundschule">
						<svws-ui-input-number placeholder="Einschulung" v-model="einschulungsjahr" :validation="() => model.getFehler('einschulungsjahrGrundschule')" :min="1900" :max="2100" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idEinschulungsartGrundschule">
						<ui-select label="Einschulungsart" v-model="einschulungsart" :manager="einschulungsartManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper v-if="!istGrundschule" :model attribute-name="idEingangsphaseGrundschule">
						<ui-select label="EP-Jahre" v-model="eingangsphase" :manager="eingangsphaseManager" :removable="false" />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="idUebergangsempfehlungGrundschule">
						<ui-select label="Übergangsempfehlung Jg. 5" v-model="uebergangsempfehlung" :manager="uebergangsempfehlungManager" :removable="false" statistics />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Sekundarstufe I" v-if="!istGrundschule">
				<svws-ui-input-wrapper :grid="2">
					<ui-gruppenprozesse-wrapper :model attribute-name="wechseljahrSekI">
						<svws-ui-input-number placeholder="Jahr Wechsel Sek I" v-model="wechseljahrSekI" :validation="() => model.getFehler('wechseljahrSekI')" :min="1900" :max="2100" statistics />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="kuerzelErsteSchulformSek1">
						<ui-select label="Erste Schulform Sek I" v-model="ersteSchulformSekI" :manager="ersteSchulformSekIManager" :removable="false" searchable />
					</ui-gruppenprozesse-wrapper>
					<ui-gruppenprozesse-wrapper :model attribute-name="wechseljahrSekII">
						<svws-ui-input-number placeholder="Jahr Wechsel Sek II" v-model="wechseljahrSekII" :validation="() => model.getFehler('wechseljahrSekII')" :min="1900" :max="2100" statistics />
					</ui-gruppenprozesse-wrapper>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Alle bisher besuchten Schulen" class="col-span-full">
				<schueler-schulbesuch-gruppenprozesse-schulen :liste="bisherigeSchulen" />
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
	import { PrimarstufeSchuleingangsphaseBesuchsjahre } from "@core/asd/types/jahrgang/PrimarstufeSchuleingangsphaseBesuchsjahre";
	import { Einschulungsart } from "@core/asd/types/schueler/Einschulungsart";
	import { HerkunftBildungsgang } from "@core/asd/types/schueler/HerkunftBildungsgang";
	import { Herkunftsarten } from "@core/asd/types/schueler/Herkunftsarten";
	import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
	import { HerkunftSonstige } from "@core/asd/types/schueler/HerkunftSonstige";
	import { Hochschulabschluss } from "@core/asd/types/schueler/Hochschulabschluss";
	import { Uebergangsempfehlung } from "@core/asd/types/schueler/Uebergangsempfehlung";
	import { Fachklasse } from "@core/asd/types/schule/Fachklasse";
	import { Kindergartenbesuch } from "@core/asd/types/schule/Kindergartenbesuch";
	import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
	import { SchulabschlussBerufsbildend } from "@core/asd/types/schule/SchulabschlussBerufsbildend";
	import { Schulform } from "@core/asd/types/schule/Schulform";
	import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
	import type { KatalogEntlassgrund } from "@core/core/data/kataloge/KatalogEntlassgrund";
	import type { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
	import type { Kindergarten } from "@core/core/data/schule/Kindergarten";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useEntlassgruendeState } from "@ui/states/kataloge/EntlassgruendeState";
	import { useHerkunftschulenState } from "@ui/states/kataloge/HerkunftschulenState";
	import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
	import { useKindergaertenState } from "@ui/states/kataloge/KindergaertenState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import GruppenprozesseAktionen from "~/components/gruppenprozesse/GruppenprozesseAktionen.vue";
	import { useSchuelerAuswahlState } from "~/states/schueler/SchuelerAuswahlState";
	import { SchuelerSchulbesuchBereich } from "~/states/schueler/SchuelerSchulbesuchBereich";
	import type { SchulbesuchHerkunftsart } from "~/states/schueler/SchuelerSchulbesuchMultiModelProxy";

	import SchuelerSchulbesuchGruppenprozesseSchulen from "./SchuelerSchulbesuchGruppenprozesseSchulen.vue";

	const schuelerAuswahlState = useSchuelerAuswahlState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();
	const entlassgruendeState = useEntlassgruendeState();
	const herkunftschulenState = useHerkunftschulenState();
	const jahrgaengeState = useJahrgaengeState();
	const kindergaertenState = useKindergaertenState();

	/** Der Bereich wird von der Route beim Betreten des Tabs angemeldet, bevor die Komponente aufgebaut wird */
	const { model, bisherigeSchulen } = schuelerAuswahlState.gruppenprozesse.bereichOrException(SchuelerSchulbesuchBereich.SCHLUESSEL);

	// Die Bindungen werden auf oberster Ebene benötigt, damit sie im Template automatisch entpackt werden
	const { herkunftsart, vorherigeSchule, herkunftSonstige, herkunftSchulform, schulgliederungVorherigeSchule, fachklasseVorherigeSchule, entlassdatumVorherigeSchule,
		entlassjahrgangVorherigeSchule, entlassgrundVorherigeSchule, hochschulabschluss, abschlussAllgemeinbildendVorherigeSchule, berufsabschlussVorhanden,
		herkunftsartVersetzung, bemerkungVorherigeSchule, entlassdatumDieseSchule, entlassjahrgangDieseSchule, entlassgrundDieseSchule,
		abschlussAllgemeinbildendDieseSchule, abschlussBerufsbildendDieseSchule, aufnehmendeSchule, wechseldatum, wechselBestaetigt, kindergarten,
		dauerKindergartenbesuch, verpflichtungSprachfoerderkurs, teilnahmeSprachfoerderkurs, einschulungsjahr, einschulungsart, eingangsphase,
		uebergangsempfehlung, wechseljahrSekI, ersteSchulformSekI, wechseljahrSekII } = model;

	const hatKompetenzUpdate = computed<boolean>(() => benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN));

	const schulform = computed<Schulform>(() => schuleState.schulform);
	const istGrundschule = computed<boolean>(() => schulform.value === Schulform.G);

	/** Die Schulformen mit Primarstufe (wie in der Einzelansicht) */
	const hatPrimarstufe = computed<boolean>(() => [Schulform.G, Schulform.FW, Schulform.WF, Schulform.GM, Schulform.KS, Schulform.S, Schulform.GE, Schulform.V].includes(schulform.value));

	const hatBerufsbildendenAbschluss = computed<boolean>(() => [Schulform.BK, Schulform.SB, Schulform.HI].includes(schulform.value));

	const herkunftsarten: [SchulbesuchHerkunftsart, string][] = [
		["SCHULE_IN_NRW", "Öffentliche oder Ersatzschule in NRW"],
		["SONSTIGE_SCHULE", "Sonstige Schule"],
		["KEIN_SCHULBESUCH", "Kein Schulbesuch"],
	];

	// Eine ausstehende Änderung wird immer angezeigt, damit sie zurückgenommen werden kann
	const showVorherigeSchule = computed<boolean>(() => model.isPending("idVorherigeSchule") || ["SCHULE_IN_NRW", "SONSTIGE_SCHULE"].includes(herkunftsart.value ?? ""));
	const showHerkunftSonstige = computed<boolean>(() => model.isPending("idHerkunftSonstigeVorherigeSchule") || (herkunftsart.value === "KEIN_SCHULBESUCH"));

	const vorherigeSchuleManager = new SelectManager<SchulEintrag>({
		options: model.schulen,
		optionDisplayText: s => model.displayText("idVorherigeSchule", s.id),
		selectionDisplayText: s => model.displayText("idVorherigeSchule", s.id),
	});

	const schulenManager = new SelectManager<SchulEintrag>({
		options: computed(() => herkunftschulenState.herkunftschulen.list),
		optionDisplayText: s => model.displayText("idAufnehmendeSchule", s.id),
		selectionDisplayText: s => model.displayText("idAufnehmendeSchule", s.id),
	});

	const entlassgrundManager = new SelectManager<KatalogEntlassgrund>({
		options: computed(() => entlassgruendeState.entlassgruende.list),
		optionDisplayText: e => e.bezeichnung,
		selectionDisplayText: e => e.bezeichnung,
	});

	const jahrgaengeManager = new SelectManager<JahrgangsDaten>({
		options: computed(() => jahrgaengeState.jahrgaenge.list),
		optionDisplayText: j => j.bezeichnung ?? "-",
		selectionDisplayText: j => j.bezeichnung ?? "-",
	});

	const kindergartenManager = new SelectManager<Kindergarten>({
		options: computed(() => kindergaertenState.kindergaerten.list),
		optionDisplayText: k => k.bezeichnung,
		selectionDisplayText: k => k.bezeichnung,
	});

	const schuljahr = computed<number>(() => abschnittState.auswahl.schuljahr);

	/** Die Optionen der Auswahlfelder zu Katalogen der Statistik mit Kürzel und Text bzw. nur mit Text (wie in der Einzelansicht) */
	const kuerzelText = { optionDisplayText: "kuerzelText", selectionDisplayText: "kuerzelText" } as const;
	const text = { schuljahr, optionDisplayText: "text", selectionDisplayText: "text" } as const;

	const herkunftSonstigeManager = new CoreTypeSelectManager({ clazz: HerkunftSonstige.class, schuljahr, schulformen: schulform, ...kuerzelText });
	const herkunftSchulformManager = new CoreTypeSelectManager({ clazz: HerkunftSchulform.class, schuljahr: model.schuljahrEntlassung, schulformen: schulform, ...kuerzelText });
	const schulgliederungManager = new CoreTypeSelectManager({ clazz: HerkunftBildungsgang.class, schuljahr: model.schuljahrEntlassung, schulformen: model.schulformVorherigeSchule, ...kuerzelText });
	const fachklasseManager = new CoreTypeSelectManager({ clazz: Fachklasse.class, schuljahr, ...kuerzelText });
	const entlassjahrgangVorherigeSchuleManager = new CoreTypeSelectManager({ clazz: Jahrgaenge.class, schuljahr: model.schuljahrEntlassung, schulformen: model.schulformVorherigeSchule, ...kuerzelText });
	const hochschulabschlussManager = new CoreTypeSelectManager({ clazz: Hochschulabschluss.class, schuljahr, ...kuerzelText });
	const abschlussAllgemeinbildendVorherigeSchuleManager = new CoreTypeSelectManager({ clazz: SchulabschlussAllgemeinbildend.class, ...kuerzelText });
	const herkunftsartenManager = new CoreTypeSelectManager({ clazz: Herkunftsarten.class, schuljahr, schulformen: schulform, ...kuerzelText });
	const abschlussAllgemeinbildendDieseSchuleManager = new CoreTypeSelectManager({ clazz: SchulabschlussAllgemeinbildend.class, schuljahr, ...kuerzelText });
	const abschlussBerufsbildendDieseSchuleManager = new CoreTypeSelectManager({ clazz: SchulabschlussBerufsbildend.class, schuljahr, ...kuerzelText });
	const dauerKindergartenbesuchManager = new CoreTypeSelectManager({ clazz: Kindergartenbesuch.class, ...text });
	const einschulungsartManager = new CoreTypeSelectManager({ clazz: Einschulungsart.class, ...text });
	const eingangsphaseManager = new CoreTypeSelectManager({ clazz: PrimarstufeSchuleingangsphaseBesuchsjahre.class, ...text });
	const uebergangsempfehlungManager = new CoreTypeSelectManager({ clazz: Uebergangsempfehlung.class, ...text });
	const ersteSchulformSekIManager = new CoreTypeSelectManager({ clazz: Schulform.class, ...text });

</script>
