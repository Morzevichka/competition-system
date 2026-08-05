<script setup lang="ts">
import { useCompetitionApi } from '~/features/competitions/useCompetitionApi';

const route = useRoute();
const api = useCompetitionApi();

const competition = await api.getById(route.params.id as string);

await navigateTo(
    `/competitions/${competition.id}/${competition.slug}`, { replace: true }
)
</script>

<template>
</template>