<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from '~/store/auth';
import { onClickOutside } from '@vueuse/core'

const authStore = useAuthStore();

const props = defineProps<{
    open: Boolean
}>();

const emit = defineEmits<{
    close: []
}>();

const route = useRoute();
const isHovered = ref<boolean>(false);

const competitionId = computed(() => route.params.id);

const isExpanded = computed(() => {
    return props.open || isHovered.value;
})

const isCompetition = computed(() => !!competitionId.value);

const contentRef = ref<HTMLElement | null>(null)

onClickOutside(contentRef, () => {
    emit('close');
});
</script>

<template>
    <aside ref="contentRef" @click="emit('close')" class="fixed left-0 top-12 h-[calc(100vh-3rem)]
         bg-background border-r border-t border-outline-variant/40
         transition-all duration-300 ease-in-out z-40 overflow-hidden flex flex-col" :class="[
            isExpanded ? 'sm:w-52' : 'sm:w-12',
            open
                ? 'w-[50vw] translate-x-0'
                : 'w-[50vw] -translate-x-full sm:translate-x-0'
        ]" @mouseenter="isHovered = true" @mouseleave="isHovered = false">
        <div class="flex flex-col flex-1 mb-6 items-center">
            <div class="flex flex-col py-6 gap-6 items-center">
                <NuxtLink to="/competitions" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                    <Icon name="icons8:finish-flag" class="text-on-surface-variant group-hover:text-primary-container" />
                    <span v-if="isExpanded" class="text-on-surface-variant group-hover:text-primary-container">
                        Соревнования
                    </span>
                </NuxtLink>

                <NuxtLink to="/pilots" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                    <Icon name="boxicons:helmet-filled"
                        class="text-on-surface-variant group-hover:text-primary-container" />
                    <span v-if="isExpanded"
                        class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                        Пилоты
                    </span>
                </NuxtLink>
            </div>

            <div v-if="isCompetition" class="flex-col flex gap-6 items-center" :class="open ? 'items-start' : 'items-center'"">
                <div class=" h-px bg-outline-variant/50 mx-2" :class="isExpanded ? 'w-24' : 'w-8'" />

                <div v-if="authStore.hasSystemRole" class="flex-col flex gap-6"
                    :class="open ? 'items-start' : 'items-center'"">

                    <NuxtLink v-if="authStore.hasAnyRole(['ADMIN', 'JUDGE'])" @click="emit('close')"
                        :to="`/competitions/${competitionId}/judge`" class="group flex items-center gap-3 h-[16px]">
                        <Icon name="mingcute:whistle-fill" class="text-on-surface-variant group-hover:text-primary-container" />
                        <span v-if="isExpanded"
                            class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                            Судейство
                        </span>
                    </NuxtLink>

                    <NuxtLink v-if="authStore.isAdmin" @click="emit('close')" :to="`/competitions/${competitionId}/admin`"
                        class="group flex items-center gap-3 h-[16px]">
                        <Icon name="eos-icons:admin" class="text-on-surface-variant group-hover:text-primary-container" />
                        <span v-if="isExpanded"
                            class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                            Админ Панель
                        </span>
                    </NuxtLink>

                    <NuxtLink v-if="authStore.hasAnyRole(['ADMIN', 'STREAMER'])" @click="emit('close')"
                        :to="`/competitions/${competitionId}/stream`" class="group flex items-center gap-3 h-[16px]">
                        <Icon name="mdi:twitch" class="text-on-surface-variant group-hover:text-primary-container" />
                        <span v-if="isExpanded"
                            class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                            Трансляция
                        </span>
                    </NuxtLink>
                </div>
            </div>

            <div v-if="authStore.isAdmin" class="flex-col flex gap-6 items-center" :class="open ? 'items-start' : 'items-center'"">
                    <div class=" h-px bg-outline-variant/50 mx-2" :class="isExpanded ? 'w-24' : 'w-8'" />

            <NuxtLink to="/admin/pilots" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                <Icon name="mdi:users" class="text-on-surface-variant group-hover:text-primary-container" />
                <span v-if="isExpanded"
                    class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                    Пилоты
                </span>
            </NuxtLink>

            <NuxtLink to="/admin/cars" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                <Icon name="mdi:car-outline" class="text-on-surface-variant group-hover:text-primary-container" />
                <span v-if="isExpanded"
                    class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                    Машины
                </span>
            </NuxtLink>

            <NuxtLink to="/admin/users" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                <Icon name="mdi:users" class="text-on-surface-variant group-hover:text-primary-container" />
                <span v-if="isExpanded"
                    class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                    Пользователи
                </span>
            </NuxtLink>

            <NuxtLink to="/admin/criteria" @click="emit('close')" class="group flex items-center gap-3 h-[16px]">
                <Icon name="mdi:notebook" class="text-on-surface-variant group-hover:text-primary-container" />
                <span v-if="isExpanded"
                    class="text-on-surface-variant whitespace-nowrap group-hover:text-primary-container">
                    Критерии
                </span>
            </NuxtLink>
            </div>

            <div v-if="authStore.isAdmin" class="mt-auto gap-4 flex flex-col">
                <NuxtLink v-if="competitionId" @click="emit('close')" :to="`/competitions/${competitionId}/edit`"
                    class="flex items-center justify-center gap-1 p-2 rounded-lg border border-outline-variant/40 bg-primary-container text-on-primary text-sm font-medium hover:bg-primary-hover-container">
                    <Icon name="mdi:edit" class="shrink-0" />

                    <span v-if="isExpanded" class="whitespace-nowrap text-on-primary group-hover:text-on-primar">
                        Изменить соревнование
                    </span>
                </NuxtLink>
                <NuxtLink @click="emit('close')" to="/competitions/new"
                    class="flex items-center justify-center gap-1 p-2 rounded-lg border border-outline-variant/40 bg-primary-container text-on-primary text-sm font-medium hover:bg-primary-hover-container">
                    <Icon name="mdi:plus" class="shrink-0" />

                    <span v-if="isExpanded" class="whitespace-nowrap text-on-primary group-hover:text-on-primar">
                        Создать соревнование
                    </span>
                </NuxtLink>
            </div>
        </div>  
    </aside>
</template>
