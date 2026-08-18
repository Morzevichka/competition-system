<script setup lang="ts">
import SideBar from '~/components/layout/SideBar.vue'
import TopBar from '~/components/layout/TopBar.vue'
import { ref } from 'vue'

const isSidebarOpen = ref<boolean>(false);

const toggleSidebar = () => {
    isSidebarOpen.value = !isSidebarOpen.value
}

const close = () => {
    isSidebarOpen.value = false;
}
</script>

<template>
    <div class="min-h-screen bg-background text-on-background font-body text-on-surface-variant z-0">
        <TopBar :open="isSidebarOpen" @toggle-sidebar="toggleSidebar"/>
        <SideBar :open="isSidebarOpen" @close="close"/>

        <main class="pt-12 sm:pl-12 min-h-screen flex">
            <NuxtPage />
        </main>
    </div>
</template>
