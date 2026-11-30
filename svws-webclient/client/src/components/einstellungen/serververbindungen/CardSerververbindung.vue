<template>
	<svws-ui-content-card :title>
		<svws-ui-input-wrapper v-if="credentials !== null" :grid="2">
			<svws-ui-text-input :model-value="credentials.clientId" placeholder="Client-ID" readonly />
			<div class="col-span-full pt-2">
				<svws-ui-button type="danger" @click="emit('delete')">
					Verbindung löschen
				</svws-ui-button>
			</div>
		</svws-ui-input-wrapper>
		<svws-ui-input-wrapper v-else :grid="2">
			<svws-ui-text-input v-model.trim="modelProxy.proxy.clientId" placeholder="Client-ID"
				:validation="() => modelProxy.getFehler('clientId')" />
			<svws-ui-text-input v-model.trim="modelProxy.proxy.clientSecret" type="password" reveal placeholder="Client-Secret"
				:validation="() => modelProxy.getFehler('clientSecret')" />
			<div class="col-span-full pt-2">
				<svws-ui-button :disabled="!isInputComplete" @click="emit('create', modelProxy.proxy.clientId ?? '', modelProxy.proxy.clientSecret ?? '')">
					Verbindung anlegen
				</svws-ui-button>
			</div>
		</svws-ui-input-wrapper>
	</svws-ui-content-card>
</template>

<script setup lang="ts">

	import { computed, watch } from "vue";

	import { OAuthCredentials } from "@core/core/data/oauth2/OAuthCredentials";

	import { SerververbindungenModelProxy } from "~/components/einstellungen/serververbindungen/modelproxy/SerververbindungenModelProxy";

	const props = defineProps<{
		title: string;
		credentials: OAuthCredentials | null;
	}>();

	const emit = defineEmits<{
		create: [clientId: string, clientSecret: string];
		delete: [];
	}>();

	const newCredentials = new OAuthCredentials();
	const modelProxy = new SerververbindungenModelProxy(() => newCredentials);

	const isInputComplete = computed<boolean>(() => isFilled(modelProxy.proxy.clientId) && isFilled(modelProxy.proxy.clientSecret) && !modelProxy.hatFehler());

	// Nach dem Anlegen werden die Eingaben verworfen, damit sie nach einem späteren Löschen nicht wieder erscheinen.
	watch(() => props.credentials, (credentials) => {
		if (credentials !== null) {
			modelProxy.reset();
		}
	});

	function isFilled(value: string | null): boolean {
		return (value !== null) && (value.length > 0);
	}

</script>
