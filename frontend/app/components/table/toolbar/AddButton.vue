<script setup lang="ts">
const emit = defineEmits<{
    click: []
}>();

defineProps<{
    title: string
}>();
</script>

<template>
    <button
        class="bg-primary-container text-on-primary hover:bg-primary-hover-container hover:text-on-primary p-2 rounded-md text-on-primary-container"
        @click="emit('click')">
        {{ title }}
    </button>
</template>