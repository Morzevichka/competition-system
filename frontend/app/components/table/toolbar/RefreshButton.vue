<script setup lang="ts">
const emit = defineEmits<{
    refresh: []
}>();
</script>

<template>
    <button
        class="flex items-center p-3 rounded-md text-on-tertiary border border-on-tertiary hover:bg-tertiary-hover-container"
        @click="emit('refresh')">
        <Icon name="mdi:reload" />
    </button>
</template>