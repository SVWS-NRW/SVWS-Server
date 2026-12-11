<template>
	<div class="flex flex-col w-full h-full overflow-hidden">
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Eintrag aus der Schuldatei">
				<div class="font-bold">Grunddaten</div>
				<svws-ui-text-input v-for="eintrag, i of getAmtlicheBezeichnungen()" :key="i" readonly :placeholder="`Amtsbezeichnung ${i+1}`" :model-value="eintrag" />
				<div class="flex gap-2">
					<div class="flex-1/8">
						<svws-ui-text-input readonly placeholder="Rechtsstatus" :model-value="getRechtsstatus()" />
					</div>
					<div class="flex-7/8">
						<svws-ui-text-input readonly placeholder="Art der Trägerschaft" :model-value="getArtDerTraegerschaft()" />
					</div>
				</div>
				<svws-ui-text-input readonly placeholder="Schulform" :model-value="getSchulform()" />
				<svws-ui-text-input readonly placeholder="Schulbetrieb" :model-value="getSchulbetriebsschluessel()" />
				<div class="flex gap-2">
					<svws-ui-text-input readonly placeholder="Internatsbetrieb" :model-value="getInternatsbetrieb()" />
					<svws-ui-text-input v-if="oeManager.getGrunddaten().internatsbetrieb !== '0'" readonly placeholder="Internatsplätze" :model-value="oeManager.getGrunddaten().internatsplaetze.toString()" />
				</div>
				<div class="font-bold mt-2">Adressdaten</div>
				<div v-if="adressen.isEmpty()" class="text-ui-warning flex gap-1 items-center">
					<span class="icon i-ri-question-fill icon-ui-warning shrink-0" />
					Für das Schuljahr ist in der Schuldatei keine Adresse eingetragen.
				</div>
				<template v-for="eintrag in adressen" :key="eintrag.getID()">
					<div class="border rounded-md p-2 mt-2">
						<div class="font-bold">{{ `${eintrag.getAdresskennzeichen()} ${eintrag.istHauptstandort() ? 'Hauptstandort' : 'weitere Adresse'} ` }}</div>
						<div class="flex gap-2">
							<svws-ui-text-input readonly placeholder="Art der Adresse" :model-value="getAdressTyp(eintrag)" />
							<svws-ui-text-input readonly placeholder="Regionalschlüssel" :model-value="getRegionalschluessel(eintrag)" />
						</div>
						<svws-ui-text-input readonly placeholder="Adresse" :model-value="getAdresse(eintrag)" />
						<div :class="{'flex gap-2': eintrag.getEmailadressen().size() + eintrag.getWebadressen().size() <= 3}">
							<svws-ui-text-input v-for="v in eintrag.getEmailadressen()" :key="v" readonly placeholder="E-Mail" :model-value="v" />
							<svws-ui-text-input v-for="v in eintrag.getWebadressen()" :key="v" readonly placeholder="Webadresse" :model-value="v" />
						</div>
						<div :class="{'flex gap-2': eintrag.getFestnetznummern().size() + eintrag.getFaxnummern().size() + eintrag.getMobilnummern().size() <= 3}">
							<svws-ui-text-input v-for="v in eintrag.getFestnetznummern()" :key="v" readonly placeholder="Festnetznummer" :model-value="v" />
							<svws-ui-text-input v-for="v in eintrag.getMobilnummern()" :key="v" readonly placeholder="Mobilnummer" :model-value="v" />
							<svws-ui-text-input v-for="v in eintrag.getFaxnummern()" :key="v" readonly placeholder="Faxnummer" :model-value="v" />
						</div>
						<div class="flex gap-2">
							<svws-ui-text-input readonly placeholder="Qualität der Verortung" :model-value="getQualitaetDerVerortung(eintrag)" />
							<svws-ui-text-input readonly placeholder="Koordinatenrechtswert" :model-value="eintrag.getKoordinatenrechtswert().toString()" />
							<svws-ui-text-input readonly placeholder="Koordinatenhochwert" :model-value="eintrag.getKoordinatenhochwert().toString()" />
						</div>
					</div>
				</template>
				<div class="font-bold mt-2" v-if="!oeManager.getGliederungen(schuleState.schuljahr).isEmpty()">Gliederungen und Förderschwerpunkte</div>
				<div class="border rounded-md p-2 mt-2 flex gap-2" v-for="eintrag of oeManager.getGliederungen(schuleState.schuljahr)" :key="eintrag.id ?? -1">
					<svws-ui-text-input readonly placeholder="Gliederung" :model-value="getGliederung(eintrag)" />
					<svws-ui-text-input readonly placeholder="Förderschwerpunkt" :model-value="getFoerderschwerpunkt(eintrag)" />
				</div>
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { SchuldateiOrganisationseinheitGliederung } from "@core/schulen/v1/data/SchuldateiOrganisationseinheitGliederung";
	import type { SchuldateiOrganisationseinheitAdressManager } from "@core/schulen/v1/utils/SchuldateiOrganisationseinheitAdressManager";
	import { useSchuleState } from "@ui/states/SchuleState";

	import { useSchuldateiState } from "~/states/SchuldateiState";

	const schuleState = useSchuleState();
	const schuldateiState = useSchuldateiState();

	const schuldateiManager = computed(() => schuldateiState.schuldateiManager);
	const oeManager = computed(() => schuldateiState.organisationseinheitManager);
	const adressen = computed(() => schuldateiState.getAdressen(schuleState.schuljahr));

	function getAmtlicheBezeichnungen() {
		return [
			oeManager.value.getAmtlicheBezeichnung1(),
			oeManager.value.getAmtlicheBezeichnung2(),
			oeManager.value.getAmtlicheBezeichnung3(),
		];
	}
	function getRechtsstatus() {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogRechtsstatus, schuleState.schuljahr, oeManager.value.getGrunddaten().rechtsstatus);
	}
	function getArtDerTraegerschaft() {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogArtDerTraegerschaft, schuleState.schuljahr, oeManager.value.getGrunddaten().artdertraegerschaft);
	}
	function getInternatsbetrieb() {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogHeimInternat, schuleState.schuljahr, oeManager.value.getGrunddaten().internatsbetrieb);
	}
	function getSchulform() {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogSchulformen, schuleState.schuljahr, oeManager.value.getSchulformASD(schuleState.schuljahr));
	}
	function getSchulbetriebsschluessel() {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogSchulbetriebsschluessel, schuleState.schuljahr, oeManager.value.getGrunddaten().schulbetriebsschluessel);
	}
	function getRegionalschluessel(eintrag: SchuldateiOrganisationseinheitAdressManager) {
		return eintrag.getRegionalschluessel();
	}
	function getQualitaetDerVerortung(eintrag: SchuldateiOrganisationseinheitAdressManager) {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogQualitaetenVerortung, schuleState.schuljahr, `${eintrag.getQualitaetVerortung()}`);
	}
	function getAdresse(eintrag: SchuldateiOrganisationseinheitAdressManager) {
		return `${eintrag.getStrasse()}, ${eintrag.getPostleitzahl()} ${eintrag.getOrt()}`;
	}
	function getAdressTyp(eintrag: SchuldateiOrganisationseinheitAdressManager) {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogAddressarten, schuleState.schuljahr, eintrag.getArtDerAdresse());
	}
	function getGliederung(eintrag: SchuldateiOrganisationseinheitGliederung) {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogGliederungen, schuleState.schuljahr, eintrag.gliederung, true);
	}
	function getFoerderschwerpunkt(eintrag: SchuldateiOrganisationseinheitGliederung) {
		return schuldateiState.getKatalogBezeichnung(schuldateiManager.value.katalogFoerderschwerpunkte, schuleState.schuljahr, eintrag.foerderschwerpunkt, true);
	}

</script>
