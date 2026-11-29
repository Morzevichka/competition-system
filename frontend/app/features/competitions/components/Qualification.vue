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
import type { Qualification, QualificationRun, QualificationScore, QualificationState } from '../qualification';
import { useWebSocket } from '~/composables/ws/useWebSocket';
import type { StompSubscription } from '@stomp/stompjs';
import type { WebSocketEvent } from '~/types/ws';

const columns = ref<string[]>([
    'Группа',
    'Pilot'
]);

const useDisplay = useDisplayUtils();
const errorHandler = useErrorHandler();

const route = useRoute();
const competitionApi = useCompetitionApi();

const ws = useWebSocket();
const subscription= ref<StompSubscription | undefined>();

const qualifications = ref<Qualification[] | null>(null);
const criteria = ref<CompetitionCriteria[] | null>(null);

const currentQualification = ref<QualificationState | null>(null);

const scoresMap = reactive(new Map<string, QualificationScore>());

const competitionId = route.params.id as string;

const fetchQualification = async () => {
    try {
        qualifications.value = (await competitionApi.getQualifications(competitionId)).items;
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const fetchQualificationState = async () => {
    try {
        currentQualification.value = await competitionApi.getQualificationState(competitionId);
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const fetchCompetitionCriteria = async () => {
    try {
        criteria.value = (await competitionApi.getCriteria(competitionId)).items;
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const formatColumns = () => {
    criteria.value?.forEach(c => columns.value.push(`${c.name} ${c.max_score}`));
    columns.value.push("RUN 1");
    criteria.value?.forEach(c => columns.value.push(`${c.name} ${c.max_score}`));
    columns.value.push("RUN 2");
};

const initScoreMap = () => {
    qualifications.value?.forEach(q => {
        q.runs.forEach(r => {
            r.scores.forEach(s => scoresMap.set(s.id, s));
        });
    });
};

const getRunTotal = (run: QualificationRun) => {
    return run.scores.reduce((sum, score) => sum + score.score, 0);
};

const updateScore = (id: string, score: number) => {
    const qualificationScore = scoresMap.get(id);

    if (!qualificationScore) {
        return ;
    }

    qualificationScore.score = score;
}

const updateState = (
    qualificationId: string, 
    runNumber: number
) => {
    if (!currentQualification.value) {
        return ;
    }

    currentQualification.value.qualification_id = qualificationId;
    currentQualification.value.run_number = runNumber;
};

const handleWebSocketEvent = (event: WebSocketEvent<any>) => {
    switch (event.type) {
        case "QUALIFICATION_SCORE_CHANGED":
            updateScore(event.data.score_id, event.data.score)
            break;

        case "QUALIFICATION_STATE_CHANGED":
            updateState(event.data.qualification_id, event.data.run_number);
            break;
    }
}

onBeforeMount(async () => {
    await fetchCompetitionCriteria();
    formatColumns();
});

onMounted(async () => {
    await Promise.all([
        fetchQualification(),
        fetchQualificationState()
    ])

    initScoreMap();

    subscription.value = ws.subcribe(
        `/topic/competition/${competitionId}/public`,
        handleWebSocketEvent,
      async () => {
        await Promise.all([fetchQualification(), fetchQualificationState()]);
        scoresMap.clear();
        initScoreMap();
      },
    );
});

onUnmounted(() => {
    subscription.value?.unsubscribe();
});
</script>

<template>
    <TableLayout>
    <p v-if="!ws.connected.value" role="status" class="mb-3 text-amber-700">Нет соединения с сервером. Данные могут быть устаревшими.</p>
    <p v-if="ws.error.value" role="alert" class="mb-3 text-red-600">{{ ws.error.value }}</p>
        <slot />
        <Table
            title="Квалификация"
            :columns="columns"
            :pagination="false"
        >
            <template #toolbar>
                <RefreshButton @refresh="" />
            </template>
            <template #rows>
                <TableRow v-for="qualification in qualifications" :key="qualification.id" 
                    :class="qualification.id === currentQualification?.qualification_id ? 'bg-surface-container-highest' : ''"
                    >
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
                        <Column v-if="run.run_number === 1" class="text-primary-container">
                            {{ getRunTotal(run) }}
                        </Column>
                        <EndColumn v-else class="text-primary-container">
                            {{ getRunTotal(run)}}
                        </EndColumn>
                    </template>
                </TableRow>
            </template>
        </Table>
    </TableLayout>
</template>