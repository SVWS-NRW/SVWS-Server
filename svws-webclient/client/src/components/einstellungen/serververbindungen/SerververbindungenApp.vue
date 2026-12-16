<template>
	<div class="flex flex-col w-full h-full overflow-hidden">
		<header class="svws-ui-header">
			<div class="svws-ui-header--title">
				<div class="svws-headline-wrapper">
					<h2 class="svws-headline">
						<span>Serververbindungen</span>
					</h2>
				</div>
			</div>
		</header>
		<div class="page page-grid-cards">
			<svws-ui-input-wrapper :grid="1">
				<template v-for="(connection, index) in visibleConnections" :key="connection.domain.name()">
					<svws-ui-spacing v-if="index > 0" :size="2" />
					<card-serververbindung :title="connection.title"
						:credentials="state.getCredentials(connection.domain)"
						@create="(clientId, clientSecret) => addCredentials(connection, clientId, clientSecret)"
						@delete="deleteCredentials(connection)" />
				</template>
				<svws-ui-content-card v-if="visibleConnections.length === 0" title="Keine administrierbaren Serververbindungen vorhanden" />
			</svws-ui-input-wrapper>
		</div>
	</div>
</template>

<script setup lang="ts">

	import { computed } from "vue";

	import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
	import { OAuthServiceDomain } from "@core/core/types/oauth2/OAuthServiceDomain";
	import { ServerMode } from "@core/core/types/ServerMode";
	import { useBenutzerState } from "@ui/states/BenutzerState";
	import { useNotificationsState } from "@ui/states/NotificationsState";
	import { useServerState } from "@ui/states/ServerState";
	import { useSerververbindungenState } from "@ui/states/SerververbindungenState";

	import CardSerververbindung from "~/components/einstellungen/serververbindungen/CardSerververbindung.vue";

	interface Connection {
		title: string;
		domain: OAuthServiceDomain;
		mode: ServerMode;
		kompetenz: BenutzerKompetenz;
	}

	const state = useSerververbindungenState();
	const serverState = useServerState();
	const notificationsState = useNotificationsState();
	const benutzerState = useBenutzerState();

	const connections: Connection[] = [
		{ title: "IT.NRW", domain: OAuthServiceDomain.IT_NRW, kompetenz: BenutzerKompetenz.IT_NRW_ADMINISTRIEREN, mode: ServerMode.DEV },
		{ title: "schulbewerbung.de", domain: OAuthServiceDomain.SCHULBEWERBUNG, kompetenz: BenutzerKompetenz.ADMIN, mode: ServerMode.DEV },
	];

	const visibleConnections = computed(() =>
		connections.filter(
			connection => benutzerState.benutzerHatKompetenz(connection.kompetenz)
				&& connection.mode.checkServerMode(serverState.mode)
		));

	async function addCredentials(connection: Connection, clientId: string, clientSecret: string) {
		await state.addCredentials(connection.domain, clientId, clientSecret);
		notificationsState.success("Gespeichert", `Die Verbindung zu ${connection.title} wurde angelegt.`);
	}

	async function deleteCredentials(connection: Connection) {
		await state.deleteCredentials(connection.domain);
		notificationsState.success("Gelöscht", `Die Verbindung zu ${connection.title} wurde gelöscht.`);
	}

</script>
