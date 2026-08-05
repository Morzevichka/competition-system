<script setup lang="ts">
import LoadingButton from './LoadingButton.vue';

withDefaults(defineProps<{
    loading?: boolean
    label?: string
}>(), {
    label: "Создать"
});
</script>

<template>
    <button type="submit" :disabled="loading" class="w-full py-3 rounded-lg
        bg-primary-container text-on-primary font-medium
        hover:bg-primary-hover-container hover:text-on-primary transition-colors
        disabled:opacity-60 disabled:cursor-not-allowed
        flex items-center justify-center gap-2"
    >
        <span v-if="!loading">
            {{ label }}
        </span>

        <LoadingButton v-else :label="label" />
    </button>
</template>