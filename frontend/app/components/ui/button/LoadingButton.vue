<script setup lang="ts">
defineProps<{
    label?: string
}>();
</script>

<template>
    <span class="flex items-center gap-2">
        <svg class="w-5 h-5 animate-spin" viewBox="0 0 24 24">
            <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="4" opacity="0.25" />
            <path d="M4 12a8 8 0 018-8" fill="none" stroke="currentColor" stroke-width="4" />
        </svg>
        {{ label || 'Загрузка'}}
    </span>
</template>
