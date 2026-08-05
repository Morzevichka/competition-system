<script setup lang="ts">
import { ref } from "vue";
import { useAuth } from "@/composables/useAuth";
import { useErrorHandler } from "~/composables/useErrorHandler";
import FormInput from "~/components/ui/form/FormInput.vue";
import SubmitButton from "~/components/ui/button/SubmitButton.vue";

definePageMeta({
    middleware: ['not-auth']
})

const auth = useAuth();
const errorHandler = useErrorHandler();

const form = reactive({
    email: '',
    password: ''
});

const loading = ref<boolean>(false);
const error = ref<string>('');

const showPassword = ref<boolean>(false);

const handleLogin = async () => {
    loading.value = true;
    error.value = '';

    try {
        const payload = {
            email: form.email,
            password: form.password
        };

        await auth.login(payload);

        await navigateTo("/");
    } catch (e: any) {
        error.value = errorHandler.handle(e);
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <div class="w-full flex justify-center items-center">
        <div class="w-full max-w-[440px]">
            <div class="relative overflow-hidden rounded-xl border border-outline-variant/40 shadow-xl">
                <div class="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-light-cyan-200 to-light-cyan-400" />

                <div class="p-6 md:p-8 space-y-4">

                    <div class="space-y-2">
                        <h2 class="text-lg font-medium text-primary">
                            С возвращением!
                        </h2>

                        <p class="text-sm text-on-surface-variant">
                            Введите данные для входа в систему.
                        </p>
                    </div>

                    <div v-if="error" class="text-sm text-error">
                        {{ error }}
                    </div>

                    <form class="flex flex-col gap-4" @submit.prevent="handleLogin">
                        <FormInput v-model="form.email" label="Почта" id="email" name="email" type="email"
                            icon="material-symbols:mail" placeholder="test@test.com" />

                        <FormInput v-model="form.password" label="Пароль" :type="showPassword ? 'text' : 'password'"
                            placeholder="••••••••" icon="material-symbols:lock">
                            <template #label-extra>
                                <NuxtLink to="#"
                                    class="text-sm text-primary hover:text-primary-container transition-colors">
                                    Забыли пароль?
                                </NuxtLink>
                            </template>
                            <template #extra>
                                <button type="button" @click="showPassword = !showPassword"
                                    class="absolute right-3 top-1/2 -translate-y-1/2 flex items-center text-on-surface-variant hover:text-primary-container transition-colors">
                                    <Icon
                                        :name="showPassword ? 'material-symbols:visibility-off' : 'material-symbols:visibility'" />
                                </button>
                            </template>
                        </FormInput>
                        <SubmitButton label="Войти" :loading="loading"/>
                    </form>
                </div>
            </div>
            <p class="mt-6 text-center text-sm text-on-surface-variant">
                Нет аккаунта?
                <NuxtLink to="/register" class="text-primary hover:text-primary-container transition-colors">
                    Регистрация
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