<script setup lang="ts">
import type { ClassValue } from 'vue';

defineOptions({
    inheritAttrs: false,
});

const model = defineModel<string | number | null>({
    required: true,
});

withDefaults(defineProps<{
    label?: string
    icon?: string
    id?: string
    name?: string
    type?: HTMLInputElement['type']
    placeholder?: string
    error?: string
    inputClass?: ClassValue
    compact?: boolean
}>(), {
    type: 'text',
    compact: false
});

</script>

<template>
    <div class="flex flex-col gap-2">
        <div v-if="label" class="flex justify-between items-center">
            <label :for="id" class="text-on-surface-variant">
                {{ label }}
            </label>
            <slot name="label-extra" />
        </div>

        <div class="relative group">
            <Icon v-if="icon" :name="icon"
                class="absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant group-focus-within:text-primary-container transition-colors" />

            <input v-bind="$attrs" v-model="model" :id="id" :type="type" :name="name" :placeholder="placeholder" class="rounded-lg bg-surface-container border border-outline-variant/40
                    text-on-surface placeholder:text-on-surface-variant/50
                    focus:outline-none focus:ring-1 focus:ring-primary-container focus:border-primary-container
                    transition-all" :class="[
                        compact ? 'w-24 px-3 py-2' : 'w-full px-4 py-3',
                        icon ? 'pl-10' : '',
                        error && 'border-error focus:border-error focus:ring-error'
                    ]" />

            <slot name="extra" />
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

input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
    -webkit-appearance: none;
    margin: 0;
}
</style>