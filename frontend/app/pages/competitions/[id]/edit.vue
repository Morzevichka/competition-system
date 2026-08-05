<script setup lang="ts">
import CriteriaStep from '~/features/competitions/components/editor/CriteriaStep.vue';
import JudgesStep from '~/features/competitions/components/editor/JudgesStep.vue';
import MainStep from '~/features/competitions/components/editor/MainStep.vue';
import ParticipantsStep from '~/features/competitions/components/editor/ParticipantsStep.vue';
import { useCompetitionDraft } from '~/features/competitions/composables/useCompetitionDraft';
import { useCompetitionApi } from '~/features/competitions/useCompetitionApi';

const steps = [
  {
    label: 'Основное'
  },
  {
    label: 'Участники'
  },
  {
    label: 'Судьи'
  },
  {
    label: 'Критерии'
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

const draft = useCompetitionDraft();
const competitionApi = useCompetitionApi();
const route = useRoute();

const competitionId = computed(() => route.params.id as string);

const fetchCompetitionDraft = async () => {
    try {
        const res = await competitionApi.getDraft(competitionId.value);
        draft.model.value = res;
    } catch (e: any) {

    }
}

const save = async () => {
  try {
    await competitionApi.put(competitionId.value, draft.model.value);
    navigateTo("/competitions");
  } catch (e: any) {}
};

onMounted(async () => {
    await fetchCompetitionDraft();
})
</script>

<template>
  <main class="w-full px-4 md:px-8">
    <UiTabs v-model="selectedTab" :items="steps.map(s => s.label)" class="mt-2 mb-6" />

    <div v-if="step === 0" class="flex justify-center">
      <div class="w-full max-w-[800px]">
        <MainStep v-model="draft.model.value.info" />
      </div>
    </div>
  
    <ParticipantsStep v-else-if="step === 1" v-model="draft.model.value.participants" />

    <JudgesStep v-else-if="step === 2" v-model="draft.model.value.judges" />

    <CriteriaStep v-else v-model="draft.model.value.criteria" :judges="draft.model.value.judges"/>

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
        <button v-else @click="save"
          class="w-24 py-2 flex items-center justify-center rounded-lg border border-outline-variant/40 bg-primary-container text-on-primary font-medium hover:bg-primary-hover-container hover:text-on-primary">
          Сохранить
        </button>
      </div>
    </div>
  </main>
</template>