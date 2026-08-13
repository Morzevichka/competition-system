<script lang="ts" setup>
import type { CompetitionInfoDraft } from '../../competition';
import FormInput from '~/components/ui/form/FormInput.vue';

const model = defineModel<CompetitionInfoDraft>({
    required: true
});

const dateInput = ref<HTMLInputElement | null>(null);

const openCalendar = () => {
    dateInput.value?.showPicker?.();
    dateInput.value?.focus();
};
</script>

<template>
    <div class="flex flex-col gap-4">

        <FormInput v-model="model.name" label="Название" placeholder="test" />

        <div class="flex flex-col gap-2">
            <label class="text-on-surface-variant">
                Дата
            </label>

            <div class="relative w-full cursor-pointer group" @click="openCalendar">
                <input ref="dateInput" v-model="model.date" type="date" class="w-full rounded-lg bg-surface-container border border-outline-variant/40
                    text-on-surface
                    py-3 pl-4 pr-10
                    focus:outline-none focus:ring-1 focus:ring-primary-container focus:border-primary-container
                    transition-all cursor-pointer appearance-none" />

                <Icon name="mdi:calendar" class="absolute right-3 top-1/2 -translate-y-1/2
                    text-on-surface-variant group-hover:text-primary-container
                    transition-colors pointer-events-none" />
            </div>
        </div>

        <div class="flex flex-col gap-2">
            <label class="text-on-surface-variant">
                Время
            </label>

            <div class="relative w-full cursor-pointer group">
                <input v-model="model.time" type="time" name="time" class="w-full rounded-lg bg-surface-container border border-outline-variant/40
                    text-on-surface
                    py-3 pl-4 pr-10
                    focus:outline-none focus:ring-1 focus:ring-primary-container focus:border-primary-container
                    transition-all cursor-pointer
                    appearance-none"
                />

                <Icon name="mdi:clock-outline" class="absolute right-3 top-1/2 -translate-y-1/2
                    text-on-surface-variant group-hover:text-primary-container
                    transition-colors pointer-events-none" 
                />
            </div>
        </div>
    </div>
</template>

<style scoped>
input::-webkit-calendar-picker-indicator {
    opacity: 0;
    display: none;
}

input[type="date"] {
    -webkit-appearance: none;
    appearance: none;
}

input[type="time"] {
  -webkit-appearance: none;
  appearance: none;
}
</style>