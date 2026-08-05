<script setup lang="ts">
import TableLayout from '~/components/layout/TableLayout.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';

import type { CompetitionCriteria } from '../competition';
import { useCompetitionApi } from '../useCompetitionApi';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';
import type { Qualification, QualificationRun } from '../qualification';

const columns = ref<string[]>([
    'Группа',
    'Pilot'
]);

const useDisplay = useDisplayUtils();
const errorHandler = useErrorHandler();

const route = useRoute();
const competitionApi = useCompetitionApi();

const qualifications = ref<Qualification[] | null>(null);

const criteria = ref<CompetitionCriteria[] | null>(null);

const fetchQualification = async () => {
    try {
        qualifications.value = (await competitionApi.getQualifications(route.params.id as string)).items;
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const fetchCompetitionCriteria = async () => {
    try {
        criteria.value = (await competitionApi.getCriteria(route.params.id as string)).items;
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const formatColumns = () => {
    criteria.value?.forEach(c => columns.value.push(`${c.name} ${c.max_score}`));
    columns.value.push("RUN 1");
    criteria.value?.forEach(c => columns.value.push(`${c.name} ${c.max_score}`));
    columns.value.push("RUN 2");
}

const getRunTotal = (run: QualificationRun) => {
    return run.scores.reduce((sum, score) => sum + score.score, 0);
};

onBeforeMount(async () => {
    await fetchCompetitionCriteria();
    formatColumns();
});

onMounted(async () => {
    await fetchQualification();
})
</script>

<template>
    <TableLayout>
        <Table
            title="Квалификация"
            :columns="columns"
            :pagination="false"
        >
            <template #toolbar>
                <RefreshButton @refresh="" />
            </template>
            <template #rows>
                <TableRow v-for="qualification in qualifications" :key="qualification.id">
                    <StartColumn>
                        {{ qualification.participant.group_number }}
                    </StartColumn>
                    <Column>
                        {{ useDisplay.formatNames(
                                qualification.participant.first_name,
                                qualification.participant.last_name
                            )
                        }}
                    </Column>
                    <template v-for="run in qualification.runs">
                        <Column v-for="score in run.scores">
                            {{  score.score}}
                        </Column>
                        <Column v-if="run.run_number === 1">
                            {{ getRunTotal(run) }}
                        </Column>
                        <EndColumn v-else>
                            {{ getRunTotal(run) }}
                        </EndColumn>
                    </template>
                </TableRow>
            </template>
        </Table>
    </TableLayout>
</template>