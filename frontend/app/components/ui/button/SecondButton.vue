<script setup lang="ts">
withDefaults(defineProps<{
    size?: number | null
    p?: number | null
    fullWidth?: boolean
    selected?: boolean
    compact?: boolean
}>(), {
    size: null,
    p: null,
    fullWidth: false,
    selected: false
});
</script>
<template>
    <button class="rounded-lg
        font-medium
        disabled:opacity-60 disabled:cursor-not-allowed
        flex items-center justify-center gap-2 transition-colors"
        :class="[
            size ? `h-${size} w-${size}` : ``, 
            p ? `p-${p}` : '',
            compact ? 'px-3 py-2' : 'px-4 py-3',
            fullWidth ? 'w-full' : '',
            selected ? 'bg-primary-container text-on-primary' : 'bg-surface-container-high text-on-surface hover:bg-surface-container-highest'
        ]"
    >
        <slot />
    </button>
</template>