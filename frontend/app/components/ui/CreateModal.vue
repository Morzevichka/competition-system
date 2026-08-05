<script setup lang="ts">
import { useModal } from '~/composables/useModal';

withDefaults(defineProps<{
    title: string
    error: string
}>(), {})

const modal = useModal();
</script>

<template>
    <HeadlessDialog :open="modal.isOpen.value" @close="modal.close()" class="relative z-50 text-on-surface-variant">
        <HeadlessDialogOverlay class="inset-0 fixed bg-black/50" />

        <div class="fixed inset-0 flex items-center justify-center">
            <HeadlessDialogPanel
                class="relative w-full max-w-[440px] rounded-xl border border-outline-variant/40 bg-surface p-4 sm:p-8 shadow-xl space-y-4">
                <button class="absolute top-2 right-2 text-on-surface-variant hover:text-primary"
                    @click="modal.close()">
                    <Icon name="basil:cross-outline" class="w-7 h-7" />
                </button>

                <HeadlessDialogTitle class="text-lg font-semibold text-primary">
                    {{ title }}
                </HeadlessDialogTitle>

                <div v-if="error" class="text-sm text-error">
                    {{ error }}
                </div>

                <slot />

            </HeadlessDialogPanel>
        </div>
    </HeadlessDialog>
</template>