<script setup lang="ts">
import TableLayout from '~/components/layout/TableLayout.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';

import type { CompetitionParticipant } from '../competition';
import { useCompetitionApi } from '../useCompetitionApi';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

const columns: string[] = [
    'Группа',
    'Номер',
    'Фамилия Имя',
    'Машина'
];

const width: (string | null)[] = ['50px', 'auto', 'auto', 'auto'];

const useDisplay = useDisplayUtils();
const errorHandler = useErrorHandler();

const route = useRoute();
const api = useCompetitionApi();

const participants = ref<CompetitionParticipant[] | null>(null);

const fetchCompetitionParticipants = async () => {
    try {
        participants.value = (await api.getParticipants(route.params.id as string)).items;
        orderParticipants();
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const orderParticipants = () => {
    participants.value?.sort((a, b) => a.position - b.position);
};

onMounted(async () => (
    await fetchCompetitionParticipants()
))
</script>

<template>
    <TableLayout>
        <Table 
            title="Участники"
            :columns="columns"
            :width-columns="width"
            :pagination="false"
            width="600px"
        >
            <template #toolbar>
                <RefreshButton @refresh="fetchCompetitionParticipants" />
            </template>
            <template #rows>
                <TableRow v-for="participant in participants" :key="participant.id">
                    <StartColumn>
                        {{ participant.group_number }}
                    </StartColumn>
                    <Column>
                        {{  participant.game_number }}
                    </Column>
                    <Column>
                        {{ useDisplay.formatNames(participant.first_name, participant.last_name) }}
                    </Column>
                    <EndColumn>
                        {{ participant.car }}
                    </EndColumn>
                </TableRow>
            </template>
        </Table>
    </TableLayout>
</template>