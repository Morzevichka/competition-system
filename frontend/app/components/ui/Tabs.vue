<script setup lang="ts">
const model = defineModel<string>({
    required: true
})

defineProps<{
    items: readonly string[]
}>()
</script>

<template>
    <nav class="flex justify-center gap-4 md:gap-8">
        <button v-for="item in items" :key="item" @click="model = item"
            class="relative py-4 text-sm font-medium whitespace-nowrap transition-colors" :class="model === item
                    ? 'text-primary-container'
                    : 'text-on-surface-variant hover:text-on-surface'
                ">
            {{ item }}
            <span v-if="model === item"
                class="absolute left-0 right-0 -bottom-px h-0.5 rounded-full bg-primary-container" />
        </button>
    </nav>
</template>