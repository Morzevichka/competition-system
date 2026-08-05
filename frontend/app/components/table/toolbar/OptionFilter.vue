<script setup lang="ts">
const model = defineModel<string>();

defineProps<{
    options: Record<string, string>;
}>();
</script>

<template>
    <div class="flex items-center gap-4 pr-4">
        <button
            v-for="(value, label) in options"
            :key="value"
            type="button"
            class="text-on-surface-variant transition-colors hover:text-on-surface"
            :class="{
                'text-on-tertiary': model === value,
            }"
            @click="model = value"
        >
            {{ label }}
        </button>
    </div>
</template>