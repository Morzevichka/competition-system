<script setup lang="ts">
import type { Pilot, UpdatePilotRequest } from '~/features/pilots/pilot';
import { reactive, watch } from 'vue';
import { usePilotApi } from '~/features/pilots/usePilotApi';
import { useErrorHandler } from '~/composables/useErrorHandler';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';

const { pilot } = defineProps<{
  pilot: Pilot
}>();

const emit = defineEmits<{
  refresh: [],
  close: []
}>();

const pilotApi = usePilotApi();
const errorHandler = useErrorHandler();

const isEditing = ref<boolean>(false);
const error = ref<string>('');
const loading = ref<boolean>(false);

const formPilotMapper = (p: Pilot): UpdatePilotRequest => ({
  id: p.id,
  nickname: p.nickname,
  first_name: p.first_name,
  last_name: p.last_name,
  tg_username: p.tg_username ? '@' + p.tg_username : ''
});

const editForm = reactive<UpdatePilotRequest>(formPilotMapper(pilot));

watch(() => pilot, (newPilot) => {
  if (newPilot) {
    Object.assign(editForm, formPilotMapper(newPilot));
    isEditing.value = false;
  }
});

const tgDisplay = computed({
  get: () => editForm.tg_username || '',
  set: (val: string) => {
    const cleaned = val.replace(/^@+/, '');
    editForm.tg_username = cleaned ? '@' + cleaned : '';
  }
});

const firstNameDisplay = computed({
  get: () => editForm.first_name || '',
  set: (val: string) => {
    if (!val) {
      editForm.first_name = '';
      return;
    }
    const capitalized = val.charAt(0).toUpperCase() + val.slice(1).toLowerCase();
    editForm.first_name = capitalized;
  }
});

const lastNameDisplay = computed({
  get: () => editForm.last_name || '',
  set: (val: string) => {
    if (!val) {
      editForm.last_name = '';
      return;
    }
    const capitalized = val.charAt(0).toUpperCase() + val.slice(1).toLowerCase();
    editForm.last_name = capitalized;
  }
});

const handleUpdatePilot = async () => {
  loading.value = true;

  try {
    await pilotApi.put(editForm.id, {
      ...editForm,
      tg_username: editForm.tg_username?.replace(/^@/, '') || ''
    });
    isEditing.value = false;
    emit('refresh');
  } catch (e: any) {
    error.value = errorHandler.handle(e);
  } finally {
    loading.value = false;
  }
};

const cancelEditing = () => {
  Object.assign(editForm, formPilotMapper(pilot));
  isEditing.value = false;
};

const handleDeletePilot = async () => {
  try {
    await pilotApi.delete(pilot.id);
    isEditing.value = false;
    emit('refresh');
  } catch (e: any) {
    error.value = errorHandler.handle(e);
  }
};
</script>

<template>
  <div class="bg-surface-container border border-outline-variant/20 rounded-lg relative p-6 flex flex-col gap-4">

    <div class="absolute top-2 right-2">
      <button
        class="flex items-center justify-center w-8 h-8 text-on-surface-variant hover:text-primary transition-colors"
        @click="emit('close')">
        <Icon name="basil:cross-outline" class="w-7 h-7" />
      </button>
    </div>

    <template v-if="!isEditing">
      <div>
        <div class="flex items-center justify-between">
          <h2 class="text-6 font-bold text-primary">
            {{ pilot.nickname || '—' }}
          </h2>
        </div>

        <p class="text-on-surface-variant text-3">
          {{ pilot?.last_name + ' ' + pilot?.first_name }}
        </p>
      </div>

      <div class="flex flex-col gap-4">

        <div class="p-3 rounded-lg bg-surface-container-high border border-outline-variant/20">
          <div class="text-3 text-on-surface-variant">ID</div>
          <div class="text-4 font-bold">{{ pilot?.id }}</div>
        </div>

        <div class="p-3 rounded-lg bg-surface-container-high border border-outline-variant/20 col-span-2">
          <div class="text-3 text-on-surface-variant">Telegram</div>
          <a v-if="pilot?.tg_username" :href="`https://t.me/${pilot.tg_username.replace('@', '')}`" target="_blank"
            class="text-primary font-semibold hover:text-primary-container">
            @{{ pilot.tg_username }}
          </a>
          <span v-else class="text-on-surface-variant">—</span>
        </div>

      </div>

      <div class="flex w-full gap-2">

        <button @click="isEditing = true"
          class="bg-primary-container text-on-primary p-3 flex-1 rounded-lg hover:bg-primary-hover-container">
          Редактировать
        </button>

        <button @click="handleDeletePilot"
          class="bg-error-container text-on-error-container p-3 rounded-lg hover:bg-error/90">
          <Icon name="material-symbols:delete" />
        </button>

      </div>
    </template>

    <template v-else>
      <div class="flex flex-col gap-2">
        <h3 class="text-lg font-semibold text-primary">Редактирование пилота</h3>

        <div v-if="error" class="text-sm text-error">
          {{ error }}
        </div>

        <form @submit.prevent="handleUpdatePilot" class="flex flex-col gap-3">

          <FormInput v-model="editForm.nickname" label="Ник в игре" type="text" placeholder="Nickname" />
          <FormInput v-model="lastNameDisplay" label="Фамилия" id="fname" type="text" placeholder="Иванов" />
          <FormInput v-model="firstNameDisplay" label="Имя" id="lname" type="text" placeholder="Иван" />
          <FormInput v-model="tgDisplay" label="Telegram" type="text" placeholder="username" />

          <div class="flex w-full gap-2">
            <SubmitButton :loading="loading" />

            <button @click="cancelEditing"
              class="text-on-tertiary border border-on-tertiary hover:bg-tertiary-hover-container p-2 rounded-lg">
              Отмена
            </button>
          </div>
        </form>

      </div>
    </template>
  </div>
</template>

<style scoped>
input:-webkit-autofill,
input:-webkit-autofill:hover,
input:-webkit-autofill:focus,
input:-webkit-autofill:active {
  -webkit-text-fill-color: #b9cacb;
  -webkit-box-shadow: 0 0 0 1000px #1f1e2b inset;
  box-shadow: 0 0 0 1000px #1f1e2b inset;
  transition: background-color 9999s ease-in-out 0s;
}
</style>