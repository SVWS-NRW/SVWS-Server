<template>
	<div class="flex flex-col w-full h-full overflow-hidden">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<div class="svws-headline-wrapper">
					<h2 class="svws-headline">
						<span>Schuldatei</span>
					</h2>
				</div>
			</div>
			<div class="svws-ui-header--actions">
				<svws-ui-modal-hilfe> <hilfe-einstellungen-schuldatei /> </svws-ui-modal-hilfe>
			</div>
		</header>
		<div class="page page-grid-cards">
			<svws-ui-content-card title="Aktueller Stand">
				<svws-ui-input-wrapper :grid="1">
					<p>
						<template v-if="info.istSchulspezifisch">
							Es gilt der von Ihrer Schule abgerufene oder hochgeladene Stand der Schuldatei.
						</template>
						<template v-else>
							Es gilt die mit dem Server ausgelieferte Schuldatei.
						</template>
					</p>
					<div class="grid grid-cols-[auto_1fr] gap-x-4 gap-y-1">
						<span class="opacity-75">Abrufzeitpunkt</span><span>{{ formatLocal(info.timestamp) }}</span>
						<span class="opacity-75">Hashwert (SHA-256) der Schuldatei</span><span class="font-mono break-all">{{ info.hashSchuldatei }}</span>
						<span class="opacity-75">Hashwert (SHA-256) der Kataloge</span><span class="font-mono break-all">{{ info.hashSchuldateiKataloge }}</span>
						<template v-if="info.istSchulspezifisch">
							<span class="opacity-75">Mit dem Server ausgeliefert</span><span>{{ formatLocal(info.timestampResources) }}</span>
						</template>
						<span class="opacity-75">Abruf ohne Erzwingen möglich</span><span>{{ info.istAbrufMoeglich ? "Ja" : "Nein, erst nach 24 Stunden seit dem Abrufzeitpunkt" }}</span>
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Schuldatei prüfen">
				<svws-ui-input-wrapper :grid="1">
					<p>
						Prüft die Schuldatei, welche für Ihre Schule gilt, auf Unstimmigkeiten. Ein Befund bedeutet nicht notwendigerweise einen Fehler in der Schuldatei,
						sondern kann auch auf eine zu strenge Prüfung hinweisen. Das Laden und Prüfen kann einige Sekunden dauern.
					</p>
					<div class="flex items-center gap-4">
						<svws-ui-button :disabled="gesperrt" @click="schuldateiState.checkIssues()">Schuldatei prüfen</svws-ui-button>
						<svws-ui-spinner :spinning="schuldateiState.isChecking" />
					</div>
					<p v-if="issues === null" class="opacity-75">Der aktuelle Stand wurde noch nicht geprüft.</p>
					<p v-else-if="issues.isEmpty()">Es liegen keine Befunde vor.</p>
					<template v-else>
						<p>{{ issues.size() }} {{ issues.size() === 1 ? 'Befund' : 'Befunde' }} bei der Prüfung des aktuellen Standes:</p>
						<svws-ui-table :items="issueRows" :columns scroll>
							<template #header>
								<tr class="svws-ui-tr grid-cols-6">
									<th id="col_schulnummer" class="svws-ui-td svws-align-left col-span-1" aria-label="Schulnummer"> Schulnummer </th>
									<th id="col_bereich" class="svws-ui-td svws-align-left col-span-1" aria-label="Bereich"> Bereich </th>
									<th id="col_meldung" class="svws-ui-td svws-align-left col-span-4" aria-label="Meldung"> Meldung </th>
								</tr>
							</template>
							<template #rowCustom="{ row: issue }">
								<tr class="svws-ui-tr grid-cols-6">
									<td class="svws-ui-td svws-align-left col-span-1">{{ issue.schulnummer }}</td>
									<td class="svws-ui-td svws-align-left col-span-1">{{ issue.bereich }}</td>
									<td class="svws-ui-td svws-align-left col-span-4">{{ issue.message }}</td>
								</tr>
							</template>
						</svws-ui-table>
					</template>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Schuldatei abrufen">
				<svws-ui-input-wrapper :grid="1">
					<p>
						Die Schuldatei wird beim Webservice des Landes NRW abgerufen, auf ihr Format geprüft und als Stand Ihrer Schule gespeichert.
						Zwischen zwei Abrufen liegen mindestens 24 Stunden.
					</p>
					<p v-if="waiting" class="text-ui-caution">
						<span class="icon icon-ui-caution i-ri-alert-line" /> Der letzte Abruf liegt weniger als 24 Stunden zurück.
					</p>
					<div class="flex items-center gap-4">
						<svws-ui-button v-if="!waiting" :disabled="gesperrt" @click="schuldateiState.fetch(false)">Schuldatei abrufen</svws-ui-button>
						<svws-ui-button v-else type="secondary" :disabled="gesperrt" @click="modalErzwingen = true">Abruf trotzdem erzwingen</svws-ui-button>
						<svws-ui-spinner :spinning="schuldateiState.isBusy" />
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card title="Schuldatei hochladen">
				<svws-ui-input-wrapper :grid="1">
					<p>
						Alternativ können die beiden JSON-Dateien der Schuldatei (Export „konten“ und Export „katalog“ des Webservices) hochgeladen werden,
						z.B. wenn der Server den Webservice nicht erreicht. Der Abrufzeitpunkt der Dateien ist anzugeben und muss jünger sein als der Stand der Schuldatei, die
						für Ihre Schule gilt (siehe Datenstand oben).
					</p>
					<label>Konten (JSON)<br><input :key="dateiFelder" type="file" accept=".json" :disabled="gesperrt" @change="event => konten = readFile(event)"></label>
					<label>Kataloge (JSON)<br><input :key="dateiFelder" type="file" accept=".json" :disabled="gesperrt" @change="event => katalog = readFile(event)"></label>
					<label>Abrufzeitpunkt der Dateien<br><input type="datetime-local" step="1" v-model="abrufzeitpunkt" :disabled="gesperrt"></label>
					<div class="flex items-center gap-4">
						<svws-ui-button :disabled="!uploadMoeglich || gesperrt" @click="upload">Schuldatei hochladen</svws-ui-button>
						<svws-ui-spinner :spinning="schuldateiState.isBusy" />
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
			<svws-ui-content-card v-if="info.istSchulspezifisch" title="Zurücksetzen">
				<svws-ui-input-wrapper :grid="1">
					<p>
						Entfernt den Stand Ihrer Schule. Danach gilt wieder die mit dem Server ausgelieferte Schuldatei.
					</p>
					<div>
						<svws-ui-button type="danger" :disabled="gesperrt" @click="modalZuruecksetzen = true">Auf die ausgelieferte Schuldatei zurücksetzen</svws-ui-button>
					</div>
				</svws-ui-input-wrapper>
			</svws-ui-content-card>
		</div>
		<svws-ui-modal :show="modalErzwingen" size="medium" @update:show="modalErzwingen = $event">
			<template #modalTitle>
				Abruf erzwingen
			</template>
			<template #modalDescription>
				Der letzte Abruf liegt weniger als 24 Stunden zurück. Soll die Schuldatei trotzdem jetzt beim Webservice des Landes NRW abgerufen werden?
			</template>
			<template #modalActions>
				<svws-ui-button type="secondary" @click="modalErzwingen = false">Abbrechen</svws-ui-button>
				<svws-ui-button @click="abrufErzwingen">Trotzdem abrufen</svws-ui-button>
			</template>
		</svws-ui-modal>
		<svws-ui-modal :show="modalZuruecksetzen" type="danger" size="medium" @update:show="modalZuruecksetzen = $event">
			<template #modalTitle>
				Stand der Schule zurücksetzen
			</template>
			<template #modalDescription>
				Soll der von Ihrer Schule abgerufene oder hochgeladene Stand der Schuldatei entfernt werden? Danach gilt wieder die mit dem Server ausgelieferte
				Schuldatei. Dies kann nicht rückgängig gemacht werden, der Stand kann aber erneut abgerufen oder hochgeladen werden.
			</template>
			<template #modalActions>
				<svws-ui-button type="secondary" @click="modalZuruecksetzen = false">Abbrechen</svws-ui-button>
				<svws-ui-button type="danger" @click="zuruecksetzen">Zurücksetzen</svws-ui-button>
			</template>
		</svws-ui-modal>
	</div>
</template>

<script setup lang="ts">

	import { computed, ref } from "vue";

	import type { SchuldateiIssue } from "@core/schulen/v1/data/SchuldateiIssue";

	import { useSchuldateiState } from "~/states/SchuldateiState";

	import { formatLocal, toUtcTimestamp } from "./SchuldateiTimestamp";

	const schuldateiState = useSchuldateiState();

	const konten = ref<File | null>(null);
	const katalog = ref<File | null>(null);
	/** Der Abrufzeitpunkt in der lokalen Zeit (Format des Eingabefeldes datetime-local) */
	const abrufzeitpunkt = ref<string>("");
	/** Der Schlüssel der Dateifelder. Er wird nach einem Upload erhöht, damit die Felder neu erzeugt werden: Sonst löst dieselbe Datei beim erneuten Wählen kein change-Ereignis aus. */
	const dateiFelder = ref<number>(0);
	/** Gibt an, ob die Rückfrage vor dem erzwungenen Abruf angezeigt wird */
	const modalErzwingen = ref<boolean>(false);
	/** Gibt an, ob die Rückfrage vor dem Zurücksetzen angezeigt wird */
	const modalZuruecksetzen = ref<boolean>(false);

	const info = computed(() => schuldateiState.info);

	const issues = computed(() => schuldateiState.issues);

	const issueRows = computed<SchuldateiIssue[]>(() => (issues.value === null) ? [] : Array.from(issues.value));

	const columns = [
		{ key: "schulnummer", label: "Schulnummer" },
		{ key: "bereich", label: "Bereich" },
		{ key: "message", label: "Meldung" },
	];

	/** Gibt an, ob die Mindestwartezeit seit dem aktuellen Stand noch nicht abgelaufen ist. Der Server ermittelt dies mit seiner Uhr. */
	const waiting = computed<boolean>(() => !info.value.istAbrufMoeglich);

	/** Gibt an, ob gerade eine Operation oder die Prüfung läuft. Dann sind alle Aktionen gesperrt, da die Befunde sonst zu einem anderen Stand gehören würden. */
	const gesperrt = computed<boolean>(() => schuldateiState.isBusy || schuldateiState.isChecking);

	const uploadMoeglich = computed<boolean>(() => (konten.value !== null) && (katalog.value !== null) && (abrufzeitpunkt.value.length > 0));

	function readFile(event: Event): File | null {
		const files = (event.target as HTMLInputElement).files;
		return ((files === null) || (files.length === 0)) ? null : files[0];
	}

	async function upload() {
		if ((konten.value === null) || (katalog.value === null)) {
			return;
		}
		const date = new Date(abrufzeitpunkt.value);
		if (Number.isNaN(date.getTime())) {
			return;
		}
		if (await schuldateiState.upload(toUtcTimestamp(date), konten.value, katalog.value)) {
			konten.value = null;
			katalog.value = null;
			abrufzeitpunkt.value = "";
			dateiFelder.value++;
		}
	}

	async function abrufErzwingen() {
		modalErzwingen.value = false;
		await schuldateiState.fetch(true);
	}

	async function zuruecksetzen() {
		modalZuruecksetzen.value = false;
		await schuldateiState.resetToResources();
	}

</script>
