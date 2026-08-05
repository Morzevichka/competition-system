<script setup lang="ts">
const model = defineModel<string>({
    default: ''
})

const emit = defineEmits<{
    search: []
}>()

const expanded = ref(false)
const inputRef = ref<HTMLInputElement>()

const open = async () => {
    expanded.value = true

    await nextTick()
    inputRef.value?.focus()
}

const close = () => {
    expanded.value = false,
    model.value = '';
}
</script>

<template>
    <div class="flex items-center">
        <button
            v-if="!expanded"
            class="flex items-center p-3 rounded-md text-on-tertiary border border-on-tertiary hover:bg-tertiary-hover-container"
            @click="open"
        >
            <Icon name="mdi:magnify" />
        </button>

        <div v-else class="flex items-center gap-2">
            <div class="relative">
                <button class="absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant flex items-center" @click="emit('search')" >
                    <Icon
                        name="mdi:magnify"
                        class=""
                    />
                </button>
                <input
                    ref="inputRef"
                    v-model="model"
                    type="text"
                    placeholder="Поиск..."
                    class="w-64 max-w-[60vw] rounded-lg
                           bg-surface-container
                           border border-primary-container/20
                           pl-10 pr-4 py-2
                           focus:outline-none
                           focus:ring-1
                           focus:ring-primary-container"
                    @keyup.enter="emit('search')"
                    @keyup.esc="close"
                />
            </div>
            <button class="flex items-center p-3 rounded-md text-on-tertiary border border-on-tertiary hover:bg-tertiary-hover-container" @click="close" >
                <Icon name="mdi:close" />
            </button>
        </div>
    </div>
</template>