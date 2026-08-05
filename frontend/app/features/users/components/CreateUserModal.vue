<script setup lang="ts">
import { useModal } from '~/composables/useModal';
import { useErrorHandler } from '~/composables/useErrorHandler';
import { useUserApi } from '~/features/users/useUserApi';
import type { CreateUserRequest } from '~/features/users/user';
import { useMetaApi } from '~/composables/api/useMetaApi';
import DropoutMenu from '~/components/ui/menu/DropoutMenu.vue';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import CreateModal from '~/components/ui/CreateModal.vue';

const props = defineProps<{
    defaultRole?: string
}>();

const emit = defineEmits<{
    refresh: []
}>();

const userApi = useUserApi();
const metaApi = useMetaApi();
const errorHandler = useErrorHandler();
const modal = useModal();

const loading = ref<boolean>(false);
const error = ref<string>('');
const showPassword = ref<boolean>(false);

const roles = ref<string[]>([]);

const getEmptyForm = (): CreateUserRequest => ({
    email: '',
    login: '',
    first_name: '',
    last_name: '',
    role: props.defaultRole || '',
    password: ''
});

const form = reactive<CreateUserRequest>(getEmptyForm());

const fetchRoles = async () => {
    try {
        roles.value = (await metaApi.roles()).items;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
    }
}

const handleCreateUser = async () => {
    loading.value = true;

    try {
        await userApi.post({ ...form });
        emit('refresh');
        modal.close();
        Object.assign(form, getEmptyForm());
    } catch (e: any) {
        error.value = errorHandler.handle(e);
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    fetchRoles();
})
</script>

<template>
    <CreateModal title="Создать пользователя" :error="error">
        <form @submit.prevent="handleCreateUser" class="flex flex-col gap-3">
            <FormInput v-model="form.email" label="Почта" name="email" type="text" placeholder="example@example.com" />
            <FormInput v-model="form.login" label="Логин" name="login" type="text" placeholder="Login" />
            <FormInput v-model="form.last_name" label="Фамилия" name="lname" type="text" placeholder="Иванов" />
            <FormInput v-model="form.first_name" label="Имя" name="fname" type="text" placeholder="Иван" />

            <div class="flex flex-col gap-3">
                <label class="text-sm text-on-surface-variant">
                    Роль
                </label>

                <div class="relative group">
                    <DropoutMenu v-model="form.role" :items="roles" placeholder="Выберите роль" :disabled="defaultRole !== undefined"/>
                </div>
            </div>

            <FormInput v-model="form.password" label="Пароль" id="password" name="password" :type="showPassword ? 'text' : 'password'" placeholder="••••••••">
                <template #extra>
                    <button type="button" @click="showPassword = !showPassword"
                        class="absolute right-3 top-1/2 -translate-y-1/2 flex items-center text-on-surface-variant hover:text-primary-container transition-colors">
                        <Icon :name="showPassword ? 'material-symbols:visibility-off' : 'material-symbols:visibility'" />
                    </button>
                </template>
            </FormInput>

            <SubmitButton @click="error = ''" :loading="loading" label="Создать"/>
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