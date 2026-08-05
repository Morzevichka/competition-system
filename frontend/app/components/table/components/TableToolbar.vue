<script setup lang="ts">
defineProps<{
    title: string
}>();
</script>

<template>
    <div
        class="bg-surface-container border border-outline-variant/20 rounded-lg p-4
               flex flex-wrap items-center justify-between gap-4"
    >
        <span class="text-primary font-bold text-4 uppercase">
            {{ title }}
        </span>

        <div class="flex flex-wrap gap-2">
            <slot name="toolbar" />
        </div>
    </div>
</template>