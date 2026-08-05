<script setup lang="ts">
import { usePilotApi } from '~/features/pilots/usePilotApi';
import { useModal } from '~/composables/useModal';
import type { CreatePilotRequest } from '~/features/pilots/pilot';
import { useErrorHandler } from '~/composables/useErrorHandler';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import CreateModal from '~/components/ui/CreateModal.vue';

const emit = defineEmits<{
    refresh: []
}>();

const pilotApi = usePilotApi();
const errorHandler = useErrorHandler();
const modal = useModal();

const loading = ref<boolean>(false);
const error = ref<string>('');

const getEmptyForm = (): CreatePilotRequest => ({
    nickname: '',
    first_name: '',
    last_name: '',
    tg_username: ''
});

const form = reactive<CreatePilotRequest>(getEmptyForm());

const tgDisplay = computed({
    get: () => form.tg_username || '',
    set: (val) => {
        const cleaned = val.replace(/^@+/, '');
        form.tg_username = cleaned ? '@' + cleaned : '';
    }
});

const handleCreatePilot = async () => {
    form.tg_username = form.tg_username.replace(/^@+/, '');
    loading.value = true;

    try {
        await pilotApi.post({ ...form });
        emit('refresh');
        modal.close();
        Object.assign(form, getEmptyForm());
    } catch (e: any) {
        error.value = errorHandler.handle(e);
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <CreateModal title="Создать пилота" :error="error">
        <form @submit.prevent="handleCreatePilot" class="flex flex-col gap-3">
            <FormInput v-model="form.nickname" label="Ник в игре" icon="material-symbols:person" type="text" placeholder="nickname" />
            <FormInput v-model="form.last_name" label="Фамилия" icon="material-symbols:person" id="lname" name="lname" type="text" placeholder="Иванов" />
            <FormInput v-model="form.first_name" label="Имя" icon="material-symbols:person" id="fname" name="fname" type="text" placeholder="Иван" />
            <FormInput v-model="tgDisplay" label="ТГ" icon="line-md:telegram" type="text" placeholder="@username" />

            <SubmitButton :loading="loading" />
        </form>
    </CreateModal>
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