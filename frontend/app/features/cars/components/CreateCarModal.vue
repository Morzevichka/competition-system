<script setup lang="ts">
import { useModal } from '~/composables/useModal';
import { useErrorHandler } from '~/composables/useErrorHandler';
import { useCarApi } from '../useCarApi';
import type { CreateCarRequest } from '../car';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import CreateModal from '~/components/ui/CreateModal.vue';

const emit = defineEmits<{
    refresh: []
}>();

const carApi = useCarApi();
const errorHandler = useErrorHandler();
const modal = useModal();

const loading = ref<boolean>(false);
const error = ref<string>('');

const getEmptyForm = (): CreateCarRequest => ({
    name: ''
});

const form = reactive<CreateCarRequest>(getEmptyForm());

const handleCreateCar = async () => {
    loading.value = true;

    try {
        await carApi.post({ ...form });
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
    <CreateModal title="Создать машину" :error="error">
        <form @submit.prevent="handleCreateCar" class="flex flex-col gap-4">
            <FormInput v-model="form.name" label="Название машины" icon="mdi:car" placeholder="жигааа" />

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