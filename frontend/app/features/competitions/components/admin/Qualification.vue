<script setup lang="ts">
import TableLayout from '~/components/layout/TableLayout.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';

import type { CompetitionCriteria } from '../../competition';
import { useCompetitionApi } from '../../useCompetitionApi';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';
import type { Qualification, QualificationRun, QualificationScore, QualificationState } from '../../qualification';
import { useWebSocket } from '~/composables/ws/useWebSocket';
import type { StompSubscription } from '@stomp/stompjs';
import FormInput from '~/components/ui/form/FormInput.vue';
import PrimaryButton from '~/components/ui/button/PrimaryButton.vue';
import SecondButton from '~/components/ui/button/SecondButton.vue';
import type { WebSocketEvent } from '~/types/ws';

const columns = ref<string[]>([
    'Группа',
    'Pilot'
]);

const useDisplay = useDisplayUtils();
const errorHandler = useErrorHandler();

const route = useRoute();

const competitionId = route.params.id as string;

const competitionApi = useCompetitionApi();

const ws = useWebSocket();
const subscription= ref<StompSubscription | undefined>();

const qualifications = ref<Qualification[]>([]);
const criteria = ref<CompetitionCriteria[]>([]);

const currentQualification = ref<QualificationState | null>(null);
const currentQualificationIndex = ref<number>(0);
const currentRunNumber = ref<number>(1);

const scoresMap = reactive(new Map<string, QualificationScore>());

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
}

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
}

const initScoreMap = () => {
    qualifications.value?.forEach(q => {
        q.runs.forEach(r => {
            r.scores.forEach(s => scoresMap.set(s.id, s));
        });
    });
};

const initCurrentQualification = () => {
    const index = qualifications.value?.findIndex(q => q.id === currentQualification.value?.qualification_id);

    if (index !== -1) {
        currentQualificationIndex.value = index;
    }
}

const getRunTotal = (run: QualificationRun) => {
    return run.scores.reduce((sum, score) => sum + score.score, 0);
};

const editingScoreId = ref<string | null>(null);
const editingScoreValue = ref<number | null>(null);

const startEditScore = (score: QualificationScore) => {
    editingScoreId.value = score.id;
    editingScoreValue.value = score.score;
};

const cancelEditScore = () => {
    editingScoreId.value = null;
    editingScoreValue.value = null;
};

const saveScore = (score: QualificationScore) => {
    if (editingScoreValue.value === null) {
        cancelEditScore();
        return;
    }
    console.log(score.id);

    try {
        ws.send("/app/admin/changeScore", { 
            "competition_id": competitionId,
            "score_id": score.id, 
            "score": editingScoreValue.value 
        });

        cancelEditScore();
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const updateParticipant = (qualification: Qualification | undefined, runNumber: number) => {
    if (!qualification) {
        return ;
    }

    try {
        ws.send("/app/admin/changeParticipant", {
            "competition_id": competitionId,
            "qualification_id": qualification.id,
            "run_number": runNumber
        });
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
}

const nextRun = () => {
    if (currentRunNumber.value > 1) {
        return ;
    }
    currentRunNumber.value = currentRunNumber.value + 1;

    updateParticipant(qualifications.value[currentQualificationIndex.value], currentRunNumber.value);
}

const nextParticipnat = () => {
    if (currentQualificationIndex.value > qualifications.value.length) {
        return ;
    }

    currentQualificationIndex.value = currentQualificationIndex.value + 1;
    currentRunNumber.value = 1;

    updateParticipant(qualifications.value[currentQualificationIndex.value], currentRunNumber.value);
};

const prevParticipant = () => {
    if (currentQualificationIndex.value < 1) {
        return ;
    }

    currentQualificationIndex.value = currentQualificationIndex.value - 1;
    currentRunNumber.value = 1;

    updateParticipant(qualifications.value[currentQualificationIndex.value], currentRunNumber.value);
};

const updateScore = (id: string, score: number) => {
    const qualificationScore = scoresMap.get(id);

    if (!qualificationScore) {
        return ;
    }

    qualificationScore.score = score;
};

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
    ]);

    initScoreMap();
    initCurrentQualification();

    subscription.value = ws.subcribe(
        `/topic/competition/${route.params.id}/public`,
        handleWebSocketEvent
    );
})

onUnmounted(() => {
    subscription.value?.unsubscribe();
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
                <RefreshButton @refresh="fetchQualification" />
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
                            <template v-if="editingScoreId === score.id">
                                <FormInput 
                                    v-model="editingScoreValue"
                                    type="number" min="0" :max="score.max_score"
                                    autofocus
                                    :compact="true"
                                    @keyup.enter="saveScore(score)"
                                    @keyup.esc="cancelEditScore()"
                                    @blur="saveScore(score)"
                                />
                            </template>
                            <template v-else>
                                <span @click="startEditScore(score)">
                                    {{ score.score }}
                                </span>
                            </template>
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
        <div class="flex gap-2 mt-4">
        <PrimaryButton @click="prevParticipant">
            <span>Предыдущий</span>
        </PrimaryButton>
        <SecondButton @click="nextRun" :disabled="currentRunNumber > 1">
            <span>Следующий заезд</span>
            {{ currentRunNumber }}
        </SecondButton>
        <PrimaryButton @click="nextParticipnat" :disabled="currentQualificationIndex >= qualifications.length - 1">
            <span>Следующий</span>
        </PrimaryButton>
        </div>
    </TableLayout>
</template>