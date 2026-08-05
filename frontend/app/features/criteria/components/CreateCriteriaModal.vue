<script setup lang="ts">
import { useModal } from '~/composables/useModal';
import { useErrorHandler } from '~/composables/useErrorHandler';
import { useCriteriaApi } from '~/features/criteria/useCriteriaApi';
import type { CreateCriteriaRequest } from '~/features/criteria/criteria';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import CreateModal from '~/components/ui/CreateModal.vue';

const emit = defineEmits<{
    refresh: []
}>();

const criteriaApi = useCriteriaApi();
const errorHandler = useErrorHandler();
const modal = useModal();

const loading = ref<boolean>(false);
const error = ref<string>('');

const getEmptyForm = (): CreateCriteriaRequest => ({
    name: ''
});

const form = reactive<CreateCriteriaRequest>(getEmptyForm());

const handleCreateCriteria = async () => {
    loading.value = true;

    try {
        await criteriaApi.post({ ...form });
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
    <CreateModal title="Создать критерий" :error="error">
        <form @submit.prevent="handleCreateCriteria" class="flex flex-col gap-3">
            <FormInput v-model="form.name" label="Название критерия" icon="mdi:pen" placeholder="LINE" />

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