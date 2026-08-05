<script setup>
import { useAuthStore } from '~/store/auth';
import { useModal } from "~/composables/useModal";

const authStore = useAuthStore();
const modal = useModal();
</script>

<template>
  <div class="m-4 sm:m-8">
    <pre>{{ authStore.user }}</pre>
  </div>
</template>