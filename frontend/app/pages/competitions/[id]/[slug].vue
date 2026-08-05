<script setup lang="ts">
import Participant from "~/features/competitions/components/Participant.vue";
import Qualification from "~/features/competitions/components/Qualification.vue";
import PairedRun from "~/features/competitions/components/PairedRun.vue";
import Result from "~/features/competitions/components/Result.vue";

const steps = [
  {
    label: 'Участники'
  },
  {
    label: 'Квалификация'
  },
  {
    label: 'Парные'
  },
  {
    label: 'Результаты'
  }
] as const;

const step = ref<number>(0);

const selectedTab = computed({
  get: () => steps[step.value]!.label,
  set: (val: string) => {
    const index = steps.findIndex(s => s.label === val);
    if (index !== -1) step.value = index;
  }
});

const next = () => {
  if (step.value < steps.length - 1) step.value++;
};

const prev = () => {
  if (step.value > 0) step.value--;
};


</script>

<template>
  <main class="w-full px-4 md:px-8">
    <UiTabs v-model="selectedTab" :items="steps.map(s => s.label)" class="mt-2 mb-6" />

    <Participant v-if="step === 0" />

    <Qualification v-else-if="step === 1" />

    <PairedRun v-else-if="step === 2"/>

    <Result v-else/>

    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div class="flex justify-end gap-2 mt-4 pb-12">
        <button v-if="step !== 0" @click="prev"
          class="w-20 py-2 flex items-center justify-center rounded-lg border border-outline-variant/40 bg-primary-container text-on-primary font-medium hover:bg-primary-hover-container hover:text-on-primary">
          Назад
        </button>
        <button v-if="step < steps.length - 1" @click="next"
          class="w-20 py-2 flex items-center justify-center rounded-lg border border-outline-variant/40 bg-primary-container text-on-primary font-medium hover:bg-primary-hover-container hover:text-on-primary">
          Вперед
        </button>
      </div>
    </div>
  </main>
</template>