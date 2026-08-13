<script setup lang="ts">
import type { JudgeQualification, JudgeQualificationScore } from '../../qualification';
import TableBody from '~/components/table/components/TableBody.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';
import SecondButton from '~/components/ui/button/SecondButton.vue';
import PrimaryButton from '~/components/ui/button/PrimaryButton.vue';

const props = defineProps<{
    allScores: JudgeQualificationScore[]
    otherScores: JudgeQualificationScore[]
    myScore: JudgeQualificationScore | undefined
    currentQualification: JudgeQualification | undefined
    currentRunNumber: number
    editingScoreValue: number | null
    synchronized: boolean
}>();

const emit = defineEmits<{
    select: [runNumber: number]
    selectEditingValue: [value: number]
    cancel: []
    save: [score: JudgeQualificationScore]
}>();

const totalScore = computed(() => {
    return props.allScores.reduce(
        (sum, score) => sum + score.score,
        0
    );
});

const maxTotalScore = computed(() => {
    return props.allScores.reduce(
        (sum, score) => sum + score.max_score,
        0
    );
});
</script>

<template>
    <div class="rounded-lg
                   overflow-hidden
                   border border-outline-variant/20">

        <div class="flex items-center px-4 md:px-6 py-4 justify-between
                       bg-surface-container-low
                       border-b border-outline-variant/20">
            <div class="text-sm font-semibold
                           text-on-surface">
                Оценки судей
            </div>

<div
    v-if="synchronized"
    class="flex shrink-0 items-center justify-center gap-2 rounded-lg border border-green-500/30 bg-green-500/10 px-3 py-2 text-green-500"
>
    <span class="relative flex h-3 w-3 shrink-0">
        <span
            class="absolute inset-0 animate-ping rounded-full bg-green-500 opacity-75"
        ></span>

        <span
            class="relative block h-3 w-3 rounded-full bg-green-500"
        ></span>
    </span>

    <span class="whitespace-nowrap text-sm font-semibold">
       Автообновление 
    </span>
</div>
        </div>


        <div class="bg-surface-container px-4 md:px-6 py-4">
            <div class="flex flex-col gap-4">

                <!-- scores -->
                <div class="flex flex-col gap-4">

                    <!-- Header -->
                    <div class="flex items-center justify-between shrink-0">
                        <div>
                            <div class="font-semibold text-on-surface">
                                Оценки
                            </div>

                            <div class="text-xs text-on-surface-variant mt-1">
                                Результаты текущего заезда
                            </div>
                        </div>

                        <div class="text-right">
                            <div class="text-lg font-semibold text-on-surface">
                                {{ totalScore }}
                                <span class="text-on-surface-variant">
                                    / {{ maxTotalScore }}
                                </span>
                            </div>
                        </div>
                    </div>

                    <TableBody :columns="['Критерий', 'Результат']" :width="'100px'">
                        <TableRow v-for="score in otherScores" :key="score.id">
                            <StartColumn>
                                {{ score.name }}
                            </StartColumn>
                            <EndColumn>
                                <span class="font-semibold text-on-surface">
                                    {{ score.score }}
                                </span>
                                <span class="ml-1 text-sm text-on-surface-variant">
                                    / {{ score.max_score }}
                                </span>
                            </EndColumn>
                        </TableRow>
                    </TableBody>

                    <div v-if="otherScores.length === 0" class="px-5 py-8
                            text-center
                            text-sm
                            text-on-surface-variant">
                        Оценок пока нет
                    </div>

                </div>


                <!-- my score -->
                <div class="rounded-lg overflow-hidden border border-outline-variant/20">

                    <div
                        class="flex items-center justify-between p-4 md:px-6 bg-surface-container-low border-b border-outline-variant/20">
                        <div class="font-bold text-on-surface">
                            <div class="text-xs uppercase text-on-surface-variant">
                                Моя оценка
                            </div>
                            <div v-if="myScore" class="text-xl mt-1">
                                {{ myScore.name }}
                            </div>
                        </div>

                        <div class="flex gap-4 items-center">
                            <div class="font-medium text-on-surface">
                                Заезд
                            </div>
                            <div class="flex gap-2">
                                <SecondButton v-for="run in currentQualification?.runs" :size="10"
                                    :selected="run.run_number === currentRunNumber" :compact="true"
                                    @click="emit('select', run.run_number)">
                                    {{ run.run_number }}
                                </SecondButton>
                            </div>
                        </div>
                    </div>

                    <div v-if="myScore" class="flex flex-col gap-4 md:px-6 p-4">

                        <div class="text-sm text-on-surface-variant">
                            Выберите значение от
                            <span class="text-on-surface font-medium">
                                0
                            </span>
                            до
                            <span class="text-on-surface font-medium">
                                {{ myScore.max_score }}
                            </span>
                        </div>


                        <div class="overflow-x-auto py-2">
                            <div class="flex w-max mx-auto gap-2">
                                <SecondButton v-for="value in myScore.max_score + 1" :key="value"
                                    @click="emit('selectEditingValue', value - 1)"
                                    :selected="editingScoreValue === value - 1">
                                    {{ value - 1 }}
                                </SecondButton>
                            </div>
                        </div>

                        <div class="flex items-center justify-between
                                p-4
                                rounded-lg
                                bg-surface-container-high">
                            <span class="text-sm text-on-surface-variant">
                                Текущая оценка
                            </span>

                            <span class="font-semibold text-on-surface">
                                {{ myScore.score }}
                                <span class="text-sm text-on-surface-variant">
                                    / {{ myScore.max_score }}
                                </span>
                            </span>
                        </div>


                        <!-- Actions -->
                        <div class="flex justify-center gap-4 mb-6">
                            <SecondButton @click="emit('cancel')">
                                Отмена
                            </SecondButton>

                            <PrimaryButton @click="emit('save', myScore)"
                                :disabled="editingScoreValue === null || editingScoreValue < 0 || editingScoreValue > myScore.max_score">
                                Сохранить
                            </PrimaryButton>
                        </div>
                    </div>


                    <div v-else class="p-4 text-center text-on-surface-variant">
                        Критерий для текущего судьи не найден
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>