<script setup lang="ts">
import { ref } from 'vue';
import SubmitButton from '~/components/ui/button/SubmitButton.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import { useAuth } from '~/composables/useAuth';
import { useErrorHandler } from "~/composables/useErrorHandler";

definePageMeta({
    middleware: ['not-auth']
})

const auth = useAuth();
const errorHandler = useErrorHandler();

const form = reactive({
  email: '',
  login: '',
  firstName: '',
  lastName: '',
  password: '',
  repeatPassword: ''
});

const showPassword = ref<boolean>(false);

const loading = ref<boolean>(false);
const error = ref<string>('');

const handleRegister = async () => {
    loading.value = true;
    error.value = '';

    try {
        if (form.password !== form.repeatPassword) {
            throw Error("Пароли не совпадают");
        }

        const payload = {
            email: form.email,
            login: form.login,
            first_name: form.firstName,
            last_name: form.lastName,
            password: form.password
        };

        await auth.register(payload);
        await navigateTo("/");
    } catch (e: any) {
        error.value = errorHandler.handle(e);
    } finally {
        loading.value = false;
    }
}
</script>

<template>
    <div class="pt-6 w-full flex items-center justify-center px-4">
        <div class="w-full max-w-[440px]">

            <div class="relative overflow-hidden rounded-xl border border-outline-variant/40 shadow-xl">
                <div class="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-light-cyan-200 to-light-cyan-400" />

                <div class="p-6 md:p-8 space-y-4">

                    <div class="space-y-2">
                        <h2 class="text-lg font-medium text-primary">
                            Добро пожаловать!
                        </h2>
                        <p class="text-sm text-on-surface-variant">
                            Создайте аккаунт для входа в систему
                        </p>
                    </div>

                    <div v-if="error" class="text-sm text-error">
                        {{ error }}
                    </div>

                    <form class="flex flex-col gap-4" @submit.prevent="handleRegister">

                        <FormInput 
                            v-model="form.email" 
                            label="Почта"
                            icon="material-symbols:mail"
                            id="email"
                            name="email"
                            type="email"
                            placeholder="test@test.com"
                        />

                        <FormInput
                            v-model="form.login"
                            label="Логин"
                            icon="material-symbols:person"
                            id="login"
                            name="login"
                            placeholder="nickname"
                        />

                        <FormInput
                            v-model="form.firstName"
                            label="Имя"
                            icon="material-symbols:badge"
                            id="fname"
                            name="fname"
                            placeholder="Иван"
                        />

                        <FormInput
                            v-model="form.lastName"
                            label="Фамилия"
                            icon="material-symbols:badge-outline"
                            id="lname"
                            name="lname"
                            placeholder="Иванов"
                        />

                        <FormInput v-model="form.password" label="Пароль" :type="showPassword ? 'text' : 'password'"
                            placeholder="••••••••" icon="material-symbols:lock">
                            <template #extra>
                                <button type="button" @click="showPassword = !showPassword"
                                    class="absolute right-3 top-1/2 -translate-y-1/2 flex items-center text-on-surface-variant hover:text-primary-container transition-colors">
                                    <Icon
                                        :name="showPassword ? 'material-symbols:visibility-off' : 'material-symbols:visibility'" />
                                </button>
                            </template>
                        </FormInput>
                        
                        <FormInput v-model="form.repeatPassword" label="Повтор Пароля" type="password"
                            placeholder="••••••••" icon="material-symbols:lock"
                        />
                        <SubmitButton label="Регистрация" :loading="loading" />
                    </form>
                </div>
            </div>

            <p class="my-6 text-center text-sm text-on-surface-variant">
                Уже есть аккаунт?
                <NuxtLink to="/login" class="text-primary hover:text-primary-container transition-colors">
                    Войти
                </NuxtLink>
            </p>

        </div>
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