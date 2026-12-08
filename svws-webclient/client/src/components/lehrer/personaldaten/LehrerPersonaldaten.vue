<template>
	<div class="page page-grid-cards">
		<svws-ui-content-card title="Allgemein">
			<svws-ui-input-wrapper :grid="2">
				<svws-ui-text-input placeholder="Identnummer"
					span="full" class="contentFocusField"
					v-model="personaldatenModelProxy.proxy.identNrTeil1"
					:validation="() => personaldatenModelProxy.getFehler('identNrTeil1')"
					@change="personaldatenModelProxy.patch"
					:readonly focus statistics :max-len="10" />
				<svws-ui-text-input placeholder="Seriennummer"
					v-model="personaldatenModelProxy.proxy.identNrTeil2SerNr"
					:validation="() => personaldatenModelProxy.getFehler('identNrTeil2SerNr')"
					@change="personaldatenModelProxy.patch"
					:readonly statistics :max-len="5" />
				<svws-ui-text-input placeholder="Vergütungsschlüssel"
					v-model="personaldatenModelProxy.proxy.lbvVerguetungsschluessel"
					:validation="() => personaldatenModelProxy.getFehler('lbvVerguetungsschluessel')"
					@change="personaldatenModelProxy.patch"
					:readonly :max-len="1" />
				<svws-ui-text-input placeholder="PA-Nummer"
					v-model="personaldatenModelProxy.proxy.personalaktennummer"
					:validation="() => personaldatenModelProxy.getFehler('personalaktennummer')"
					@change="personaldatenModelProxy.patch"
					:readonly :max-len="20" />
				<svws-ui-text-input placeholder="LBV-Personalnummer"
					v-model="personaldatenModelProxy.proxy.lbvPersonalnummer"
					:validation="() => personaldatenModelProxy.getFehler('lbvPersonalnummer')"
					@change="personaldatenModelProxy.patch"
					:readonly :max-len="15" />
				<svws-ui-spacing />
				<svws-ui-text-input placeholder="Zugangsdatum"
					type="date"
					v-model="personaldatenModelProxy.zugangsdatum.value"
					@change="personaldatenModelProxy.patch"
					:readonly />
				<svws-ui-text-input placeholder="Abgangsdatum"
					type="date"
					v-model="personaldatenModelProxy.abgangsdatum.value"
					@change="personaldatenModelProxy.patch"
					:readonly />
				<ui-select label="Zugangsgrund"
					v-model="personaldatenModelProxy.zugangsgrund.value"
					:manager="zugangsgrundManager"
					:readonly />
				<ui-select label="Abgangsgrund"
					v-model="personaldatenModelProxy.abgangsgrund.value"
					:manager="abgangsgrundManager"
					:readonly />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card title="Beschäftigungsdaten">
			<svws-ui-input-wrapper :grid="2">
				<ui-select label="Rechtsverhältnis"
					class="contentFocusField"
					v-model="personalabschnittsdatenModelProxy.rechtsverhaeltnis.value"
					:validation="() => personalabschnittsdatenModelProxy.getFehler('idRechtsverhaeltnis')"
					:manager="rechtsverhaeltnisSelectManager"
					:removable="false" :readonly required statistics />
				<ui-select label="Beschäftigungsart"
					v-model="personalabschnittsdatenModelProxy.beschaeftigungsart.value"
					:validation="() => personalabschnittsdatenModelProxy.getFehler('idBeschaeftigungsart')"
					:manager="beschaeftigungsartSelectManager"
					:removable="false" required :readonly statistics />
				<svws-ui-input-number placeholder="Pflichtstundensoll"
					v-model="personalabschnittsdatenModelProxy.proxy.pflichtstundensoll"
					@change="personalabschnittsdatenModelProxy.patch"
					:validation="() => personalabschnittsdatenModelProxy.getFehler('pflichtstundensoll')"
					:decimal-places="1" :steps="0.5" :readonly statistics />
				<ui-select label="Einsatzstatus"
					v-model="personalabschnittsdatenModelProxy.einsatzstatus.value"
					:validation="() => personalabschnittsdatenModelProxy.getFehler('idEinsatzstatus')"
					:manager="einsatzstatusSelectManager"
					:readonly statistics :removable="false" required />
				<ui-select label="Stammschule"
					v-model="personalabschnittsdatenModelProxy.proxy.stammschulnummer"
					:validation="() => personalabschnittsdatenModelProxy.getFehler('stammschulnummer')"
					:manager="stammschuleSelectManager"
					:removable="false" :readonly required statistics />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card title="Lehrämter">
			<svws-ui-input-wrapper>
				<lehrer-personaldaten-lehraemter :personaldaten-model-proxy="() => personaldatenModelProxy" :hat-update-kompetenz="!readonly" />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card v-if="serverState.hasDev" title="Unterrichtsfächer">
			<svws-ui-input-wrapper>
				<lehrer-personaldaten-unterrichtsfaecher :hat-update-kompetenz="!readonly" />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card title="Mehr- und Minderleistungen, Anrechnungsstunden">
			<svws-ui-input-wrapper>
				<lehrer-personaldaten-anrechnungen :personalabschnittsdaten-model-proxy="() => personalabschnittsdatenModelProxy"
					:hat-update-kompetenz="!readonly" />
			</svws-ui-input-wrapper>
		</svws-ui-content-card>
		<svws-ui-content-card title="Schulinterne Funktionen">
			<lehrer-personaldaten-funktionen />
		</svws-ui-content-card>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
	import { LehrerPersonaldaten } from "@core/asd/data/lehrer/LehrerPersonaldaten";
	import { LehrerAbgangsgrund } from "@core/asd/types/lehrer/LehrerAbgangsgrund";
	import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
	import { LehrerEinsatzstatus } from "@core/asd/types/lehrer/LehrerEinsatzstatus";
	import { LehrerRechtsverhaeltnis } from "@core/asd/types/lehrer/LehrerRechtsverhaeltnis";
	import { LehrerZugangsgrund } from "@core/asd/types/lehrer/LehrerZugangsgrund";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import { HashSet } from "@core/java/util/HashSet";
	import type { JavaSet } from "@core/java/util/JavaSet";
	import type { List } from "@core/java/util/List";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";
	import { useServerState } from "@ui/states/ServerState";
	import { CoreTypeSelectManager } from "@ui/ui/controls/select/manager/CoreTypeSelectManager";
	import { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";

	import { LehrerPersonalabschnittsdatenModelProxy } from "~/components/lehrer/personaldaten/modelproxy/LehrerPersonalabschnittsdatenModelProxy";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	import { LehrerPersonaldatenModelProxy } from "./modelproxy/LehrerPersonaldatenModelProxy";

	const lehrerAuswahlState = useLehrerAuswahlState();
	const benutzerState = useBenutzerState();
	const serverState = useServerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	const readonly = computed<boolean>(() => !benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_AENDERN));
	const eigeneSchulnummer = computed<string>(() => `${schuleState.validatorKontext.getSchulnummer()}`);

	async function patchMethodLehrerPersonalabschnittsdaten(data: Partial<LehrerPersonalabschnittsdaten>): Promise<boolean> {
		const id = lehrerAuswahlState.personaldaten.abschnittBySchuljahresabschnitt(abschnittState.auswahl.id)?.id ?? null;
		if (id !== null) {
			await lehrerAuswahlState.personaldaten.patchAbschnitt(data, id);
		}
		return true;
	}

	/** Bestimmt die Katalog-IDs der Lehrämter, sie werden für die Prüfung des Rechtsverhältnisses benötigt */
	function getIdsLehraemter(): List<number> {
		const result = new ArrayList<number>();
		for (const lehramt of lehrerAuswahlState.personaldaten.daten?.lehraemter ?? []) {
			result.add(lehramt.idKatalogLehramt);
		}
		return result;
	}

	const personalabschnittsdatenModelProxy = new LehrerPersonalabschnittsdatenModelProxy(
		() => lehrerAuswahlState.personaldaten.abschnittBySchuljahresabschnitt(abschnittState.auswahl.id),
		() => schuleState.validatorKontext,
		() => lehrerAuswahlState.stammdaten.datenOrException(),
		patchMethodLehrerPersonalabschnittsdaten,
		getIdsLehraemter
	);
	const personaldatenModelProxy = new LehrerPersonaldatenModelProxy(
		() => lehrerAuswahlState.personaldaten.daten ?? new LehrerPersonaldaten(),
		(data) => lehrerAuswahlState.personaldaten.patch(data)
	);
	const moeglicheStammschulnummern = computed<JavaSet<string>>(() => {
		// Füge zunächst alle Schulnummern mit eingetragenen Kürzeln im Schul-Katalog hinzu
		const result = new HashSet<string>();
		for (const schule of lehrerAuswahlState.personaldaten.mapSchulen.values()) {
			if (schule.schulnummerStatistik !== null) {
				result.add(schule.schulnummerStatistik);
			}
		}
		// Ergänze die eigene Schule, sofern diese nicht bereits im Katalog enthalten ist
		result.add(eigeneSchulnummer.value);
		// Ergänze ggf. noch den Eintrag aus der Datenbank
		const daten = lehrerAuswahlState.personaldaten.abschnittBySchuljahresabschnitt(abschnittState.auswahl.id);
		if ((daten === null) || (daten.stammschulnummer === null)) {
			return result;
		}
		result.add(daten.stammschulnummer);
		return result;
	});

	const zugangsgrundManager = new CoreTypeSelectManager({
		clazz: LehrerZugangsgrund.class,
		schuljahr: abschnittState.auswahl.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const abgangsgrundManager = new CoreTypeSelectManager({
		clazz: LehrerAbgangsgrund.class,
		schuljahr: abschnittState.auswahl.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const rechtsverhaeltnisSelectManager = new CoreTypeSelectManager({
		clazz: LehrerRechtsverhaeltnis.class,
		schuljahr: abschnittState.auswahl.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const beschaeftigungsartSelectManager = new CoreTypeSelectManager({
		clazz: LehrerBeschaeftigungsart.class,
		schuljahr: abschnittState.auswahl.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const einsatzstatusSelectManager = new CoreTypeSelectManager({
		clazz: LehrerEinsatzstatus.class,
		schuljahr: abschnittState.auswahl.schuljahr,
		schulformen: schuleState.schulform,
		optionDisplayText: "text",
		selectionDisplayText: "text",
	});

	const stammschuleSelectManager = new SelectManager({
		options: moeglicheStammschulnummern,
		selectionDisplayText: getSchulnummerText,
		optionDisplayText: getSchulnummerText,
	});
	// --- util ---

	function getSchulnummerText(schulnummer: string): string {
		const eintrag = lehrerAuswahlState.personaldaten.mapSchulen.get(schulnummer);

		const schulePrefix = (eigeneSchulnummer.value === schulnummer) ? 'Eigene Schule - ' : '';
		const kuerzel = eintrag ? eintrag.kuerzel + ' - ' : '';

		return `${schulePrefix}${kuerzel}${schulnummer}`;
	}

</script>
