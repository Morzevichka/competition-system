<script setup lang="ts">
import type {
    JudgeQualification,
    JudgeQualificationRun,
    JudgeQualificationScore,
    QualificationState
} from '~/features/competitions/qualification';

import { useCompetitionApi } from '~/features/competitions/useCompetitionApi';
import { useWebSocket } from '~/composables/ws/useWebSocket';
import type { StompSubscription } from '@stomp/stompjs';
import { useAuthStore } from '~/store/auth';
import PrimaryButton from '~/components/ui/button/PrimaryButton.vue';
import type { WebSocketEvent } from '~/types/ws';
import JudgeVoteHeader from './JudgeVoteHeader.vue';
import JudgeVoteScore from './JudgeVoteScore.vue';
import TableLayout from '~/components/layout/TableLayout.vue';

const route = useRoute();

const competitionApi = useCompetitionApi();
const ws = useWebSocket();
const authStore = useAuthStore();
const errorHandler = useErrorHandler();

const competitionId = route.params.id as string;

/*
|--------------------------------------------------------------------------
| State
|--------------------------------------------------------------------------
*/

const qualificationState = ref<QualificationState>();
const synchronized = ref<boolean>(true);

const qualifications = ref<JudgeQualification[]>([]);

const scoresMap = reactive(new Map<string, JudgeQualificationScore>());
const qualificationMap = reactive(new Map<string, JudgeQualification>());

const currentQualificationIndex = ref(0);
const currentRunNumber = ref(1);

const subscription = ref<StompSubscription>();

const editingScoreValue = ref<number | null>(null);

/*
|--------------------------------------------------------------------------
| Current data
|--------------------------------------------------------------------------
*/

const currentJudgeId = computed<string | undefined>(() => {
    return authStore.user?.id;
});

const currentQualification = computed<JudgeQualification | undefined>(() => {
    return qualifications.value[currentQualificationIndex.value];
});

const currentRun = computed<JudgeQualificationRun | undefined>(() => {
    return currentQualification.value?.runs.find(
        run => run.run_number === currentRunNumber.value
    );
});

const allScores = computed<JudgeQualificationScore[]>(() => {
    return currentRun.value?.scores ?? [];
});

const myScore = computed<JudgeQualificationScore | undefined>(() => {
    if (!currentJudgeId.value) {
        return undefined;
    }

    return allScores.value.find(
        score => score.judge.judge_id === currentJudgeId.value
    );
});

const otherScores = computed<JudgeQualificationScore[]>(() => {
    if (!myScore.value) {
        return allScores.value;
    }

    return allScores.value.filter(
        score => score.judge.judge_id !== myScore.value?.judge.judge_id
    );
});

const initScoreMap = () => {
    qualifications.value.forEach(q => {
        q.runs.forEach(r => r.scores.forEach(s => scoresMap.set(s.id, s)));
    });
};

const initQualificationMap = () => {
    qualifications.value.forEach(q => qualificationMap.set(q.id, q));
};

/*
|--------------------------------------------------------------------------
| Editing
|--------------------------------------------------------------------------
*/

const cancelEditScore = () => {
    editingScoreValue.value = null;
};

const saveScore = async (score: JudgeQualificationScore) => {
    if (score.judge?.judge_id !== currentJudgeId.value) {
        return;
    }

    if (
        editingScoreValue.value === null ||
        editingScoreValue.value === score.score
    ) {
        cancelEditScore();
        return;
    }

    if (!score) {
        return;
    }

    if (
        editingScoreValue.value < 0 ||
        editingScoreValue.value > score.max_score
    ) {
        return;
    }

    try {
        ws.send(
            '/app/judge/changeScore',
            {
                "competition_id": competitionId,
                "score_id": score.id,
                "score": editingScoreValue.value
            }
        );

        cancelEditScore();
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    } 
};

const updateState = (
    qualificationId: string, 
    runNumber: number
) => {
    if (!qualificationState.value) {
        return ;
    }

    qualificationState.value.qualification_id = qualificationId;
    qualificationState.value.run_number = runNumber;
};

/*
|--------------------------------------------------------------------------
| Navigation
|--------------------------------------------------------------------------
*/
const syncWithQualificationState = () => {
    if (qualificationState.value === undefined) {
        return ;
    }

    synchronized.value = true;

    const index = qualifications.value.findIndex(
        q => q.id === qualificationState.value?.qualification_id
    );

    if (index === -1) {
        return ;
    }

    currentQualificationIndex.value = index;
    currentRunNumber.value = qualificationState.value.run_number;

    cancelEditScore();
};

const previousParticipant = () => {
    if (currentQualificationIndex.value <= 0) {
        return;
    }

    currentQualificationIndex.value--;
    currentRunNumber.value = 1;

    synchronized.value = false;
    cancelEditScore();
};

const nextParticipant = () => {
    if (
        currentQualificationIndex.value >=
        qualifications.value.length - 1
    ) {
        return;
    }

    currentQualificationIndex.value++;
    currentRunNumber.value = 1;

    synchronized.value = false;
    cancelEditScore();
};

const selectParticipant = (index: number) => {
    currentQualificationIndex.value = index;

    synchronized.value = false;
    cancelEditScore();
};

const selectRun = (runNumber: number) => {
    currentRunNumber.value = runNumber;

    synchronized.value = false;
    cancelEditScore();
};

/*
|--------------------------------------------------------------------------
| API
|--------------------------------------------------------------------------
*/

const fetchQualification = async () => {
    try {
        qualifications.value = (
            await competitionApi.getQualificationsJudge(competitionId)
        ).items;
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    } 
};

const fetchQualificationState = async () => {
    try {
        qualificationState.value = await competitionApi.getQualificationState(competitionId);
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

/*
|--------------------------------------------------------------------------
| WebSocket
|--------------------------------------------------------------------------
*/

const handleWebSocketEvent = (event: WebSocketEvent<any>) => {
    switch (event.type) {
        case 'QUALIFICATION_SCORE_CHANGED': {
            const qualificationScore = scoresMap.get(event.data.score_id);

            if (!qualificationScore) {
                return ;
            }

            qualificationScore.score = event.data.score;
            break;
        }

        case 'QUALIFICATION_STATE_CHANGED': {
            updateState(event.data.qualification_id, event.data.run_number);

            if (synchronized.value) {
                syncWithQualificationState();
            }
        }
    }
};

const connectWebSocket = async () => {
    subscription.value = ws.subcribe(
        `/topic/competition/${competitionId}/public`,
        handleWebSocketEvent,
      async () => {
        await fetchQualification();
        scoresMap.clear();
        qualificationMap.clear();
        initScoreMap();
        initQualificationMap();
        await fetchQualificationState();
      },
    );
};

/*
|--------------------------------------------------------------------------
| Lifecycle
|--------------------------------------------------------------------------
*/

onMounted(async () => {
    await fetchQualification();
    initScoreMap();
    initQualificationMap();

    await fetchQualificationState();

    await connectWebSocket();
});

onUnmounted(() => {
    subscription.value?.unsubscribe();
});
</script>

<template>
    <TableLayout>
    <p v-if="!ws.connected.value" role="status" class="mb-3 text-amber-700">Нет соединения с сервером. Данные могут быть устаревшими.</p>
    <p v-if="ws.error.value" role="alert" class="mb-3 text-red-600">{{ ws.error.value }}</p>

    <div class="w-full flex flex-col gap-6 mb-6">

        <JudgeVoteHeader 
            :current-qualification="currentQualification" 
            :current-run-number="currentRunNumber"
        />

        <JudgeVoteScore 
            :all-scores="allScores"
            :other-scores="otherScores"
            :my-score="myScore"
            :current-qualification="currentQualification"
            :current-run-number="currentRunNumber"
            :editing-score-value="editingScoreValue"
            :synchronized="synchronized"
            @select-editing-value="(value) => editingScoreValue = value"
            @select="selectRun"
            @cancel="cancelEditScore"
            @save="saveScore"
        />

        <!-- Navigation -->
        <div class="flex justify-between">
            <PrimaryButton :disabled="currentQualificationIndex === 0" 
                @click="previousParticipant">
                <Icon name="material-symbols:arrow-back-rounded" class="text-xl" />
                <span class="hidden md:block">Предыдущий</span>
            </PrimaryButton>
            <PrimaryButton @click="syncWithQualificationState">
                <span class="hidden md:block">
                    Текущий
                </span>
                <Icon name="material-symbols:person-rounded" class="text-xl block md:hidden" />
            </PrimaryButton>
            <PrimaryButton :disabled="currentQualificationIndex >= qualifications.length - 1" 
                @click="nextParticipant">
                <span class="hidden md:block">Следующий</span>
                <Icon name="material-symbols:arrow-forward-rounded" class="text-xl" />
            </PrimaryButton>
        </div>

        <!-- Participants -->
        <div class="flex items-center gap-4 rounded-lg
                   bg-surface-container
                   border border-outline-variant/20
                   p-4 overflow-x-auto">

            <span>
                Участники:
            </span>

            <div class="flex gap-2">
                <button v-for="(qualification, index) in qualifications" :key="qualification.id"
                    class="p-4 w-8 h-8 flex items-center justify-center rounded-lg border"
                    :class="index === currentQualificationIndex ? 'border-on-tertiary text-on-tertiary' : ''"
                    @click="selectParticipant(index)">
                    {{ qualification.participant.game_number}}
                </button>
            </div>
        </div>
    </div>
    </TableLayout>
</template>