<script setup lang="ts">
defineProps<{
    value: string
}>();
</script>

<template>
    <a :href="`https://t.me/${value}`" target="_blank" rel="noopener" class="hover:text-primary">
        {{ `@${value}` }}
    </a>
</template>