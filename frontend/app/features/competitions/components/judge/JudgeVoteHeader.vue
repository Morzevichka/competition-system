<script setup lang="ts">
import type { JudgeQualification } from '../../qualification';

const useDisplay = useDisplayUtils();

const props = defineProps<{
    currentQualification: JudgeQualification | undefined
    currentRunNumber: number
}>();

const currentParticipant = computed(() => {
    return props.currentQualification?.participant;
})
</script>

<template>
    <div class="rounded-lg overflow-hidden border border-outline-variant/20">

        <div class="flex items-center justify-between
                       px-4 md:px-6 py-4
                       bg-surface-container-low
                       border-b border-outline-variant/20">
            <div>
                <h1 class="text-lg font-semibold text-on-surface">
                    Квалификация
                </h1>

                <div class="text-sm text-on-surface-variant mt-1">
                    Заезд {{ currentRunNumber }} /
                    {{ currentQualification?.runs?.length ?? 0 }}
                </div>
            </div>

        </div>

        <div class="px-4 md:px-6 py-4 bg-surface-container">

            <div class="text-xs uppercase tracking-wide
                            text-on-surface-variant mb-3">
                Группа
            </div>

            <div class="text-2xl font-semibold text-on-surface">
                {{ currentParticipant?.group_number }}
            </div>

            <div class="rounded-lg mt-4
                           bg-surface-container-high
                           border border-outline-variant/20
                           p-2">
                <div class="text-center
                               text-xl md:text-2xl
                               font-semibold
                               text-on-surface">
                    {{
                        useDisplay.formatNames(
                            currentParticipant?.first_name,
                            currentParticipant?.last_name
                        )
                    }}
                </div>

                <div class="text-center
                               mt-2
                               text-sm
                               text-on-surface-variant">
                    {{ currentParticipant?.car }}
                </div>
            </div>
        </div>
    </div>
</template>