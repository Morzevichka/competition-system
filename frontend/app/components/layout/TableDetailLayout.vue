<script setup lang="ts">
import { onClickOutside } from '@vueuse/core'

const modelValue = defineModel<any | null>()

const contentRef = ref<HTMLElement | null>(null)

onClickOutside(contentRef, () => {
    modelValue.value = null
})
</script>

<template>
    <section class="w-full">
        <div
            ref="contentRef"
            class="mx-auto flex w-full max-w-[1920px] flex-col justify-center gap-4 px-4 sm:px-6 lg:px-8 lg:flex-row lg:items-start"
        >
            <div class="min-w-0 max-w-7xl">
                <slot name="table" />
            </div>

            <div 
                class="transition-all duration-300 ease-out shrink-0"
                :class="
                    modelValue
                        ? 'opacity-100 lg:w-[clamp(360px,40vw,600px)]'
                        : 'opacity-0 w-0'
                "
            >
                <slot name="active" />
            </div>
        </div>
    </section>
</template>