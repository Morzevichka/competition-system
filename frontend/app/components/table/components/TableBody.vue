<script setup lang="ts">

defineProps<{
    columns: string[]
    widthColumns?: (string | null)[]
    width?: string
}>();
</script>

<template>
    <div class="bg-surface-container border border-outline-variant/20 rounded-lg overflow-hidden">

        <div class="overflow-x-auto">
            <table class="w-full table-fixed" :style="width ? { minWidth: width } : { minWidth: '800px' }">
                <colgroup>
                    <col v-for="(w, i) in widthColumns" :key="i" :style="w ? { width: w } : { width: 'auto' } "/>
                </colgroup>
                <thead>
                    <tr class="bg-surface-container-low text-[11px] uppercase text-on-surface-variant border-b border-outline-variant/20 rounded-t-lg">
                        <th
                            v-for="(column, index) in columns" 
                            :key="column" 
                            class="py-4" 
                            :class="{
                                'text-left pl-4': index === 0,
                                'text-center': index > 0 && index < columns.length - 1,
                                'text-end pr-4': index === columns.length - 1
                        }">
                            {{ column }}
                        </th>
                    </tr>
                </thead>
                <tbody>
                    <slot />
                </tbody>
            </table>
        </div>
    </div>
</template>