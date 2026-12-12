<template>
	<div class="page page-flex-row">
		<div class="flex flex-col gap-y-16 lg:gap-y-20 h-full overflow-y-auto overflow-x-hidden pr-4 scrollbar-thin shrink-0 w-fit">
			<svws-ui-content-card title="Leitungsaufgaben">
				<lehrer-unterrichtsdaten-leitungsaufgaben />
			</svws-ui-content-card>
			<svws-ui-content-card title="Stundenübersicht">
				<lehrer-unterrichtsdaten-bilanz />
			</svws-ui-content-card>
		</div>
		<!-- Die Cards stehen untereinander und weichen erst bei einem Überlauf nach unten in eine weitere Spalte nach rechts aus -->
		<div class="grow flex flex-col flex-wrap content-start gap-x-8 lg:gap-x-16 gap-y-16 lg:gap-y-20 h-full overflow-auto pr-4 scrollbar-thin">
			<svws-ui-content-card title="Klassenunterricht" class="w-160 shrink-0">
				<lehrer-unterrichtsdaten-klassen />
			</svws-ui-content-card>
			<svws-ui-content-card title="Kursunterricht" class="w-160 shrink-0">
				<lehrer-unterrichtsdaten-kurse />
			</svws-ui-content-card>
			<svws-ui-content-card title="Mehr- und Minderleistungen, Anrechnungsstunden" class="w-160 shrink-0">
				<svws-ui-input-wrapper>
					<lehrer-personaldaten-anrechnungen :personalabschnittsdaten-model-proxy="() => personalabschnittsdatenModelProxy"
						:hat-update-kompetenz="!readonly" />
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import type { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { ArrayList } from "@core/java/util/ArrayList";
	import type { List } from "@core/java/util/List";
	import { useAbschnittState } from "@ui/states/AbschnittState";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useSchuleState } from "@ui/states/SchuleState";

	import { LehrerPersonalabschnittsdatenModelProxy } from "~/components/lehrer/personaldaten/modelproxy/LehrerPersonalabschnittsdatenModelProxy";
	import { useLehrerAuswahlState } from "~/states/lehrer/LehrerAuswahlState";

	const lehrerAuswahlState = useLehrerAuswahlState();
	const benutzerState = useBenutzerState();
	const schuleState = useSchuleState();
	const abschnittState = useAbschnittState();

	const readonly = computed<boolean>(() => !benutzerState.benutzerHatKompetenz(BenutzerKompetenz.LEHRER_PERSONALDATEN_AENDERN));

	/**
	 * Gibt die Personalabschnittsdaten zum ausgewählten Schuljahresabschnitt zurück. Sie werden direkt aus dem State gelesen und nicht
	 * in einem Computed zwischengespeichert, da dieses bei Änderungen an den Listen der Anrechnungsstunden dasselbe Objekt liefert und
	 * die Ansicht dann nicht aktualisiert wird.
	 *
	 * @returns die Personalabschnittsdaten oder null
	 */
	function getPersonalabschnittsdaten(): LehrerPersonalabschnittsdaten | null {
		return lehrerAuswahlState.personaldaten.abschnittBySchuljahresabschnitt(abschnittState.auswahl.id);
	}

	async function patchMethodLehrerPersonalabschnittsdaten(data: Partial<LehrerPersonalabschnittsdaten>): Promise<boolean> {
		const id = getPersonalabschnittsdaten()?.id ?? null;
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
		getPersonalabschnittsdaten,
		() => schuleState.validatorKontext,
		() => lehrerAuswahlState.stammdaten.datenOrException(),
		patchMethodLehrerPersonalabschnittsdaten,
		getIdsLehraemter
	);

</script>
