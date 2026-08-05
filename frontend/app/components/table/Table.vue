<script setup lang="ts">
import type { PageInfo } from '~/types/page';
import TableToolbar from './components/TableToolbar.vue';
import TableBody from './components/TableBody.vue';
import TablePagination from './components/TablePagination.vue';

const props = withDefaults(defineProps<{
    title: string
    columns: string[]
    widthColumns?: (string | null)[]
    pageInfo?: PageInfo
    pagination?: boolean
    itemPlural?: string
    width?: string
}>(), {
    pagination: true
});

const emit = defineEmits<{
    pageChange: [page: number]
}>()
</script>

<template>
    <div class="flex flex-col gap-4 overflow-y-auto">
        <TableToolbar :title="title">
            <template #toolbar>
                <slot name="toolbar" />
            </template>
        </TableToolbar>

        <TableBody :columns="columns" :width-columns="widthColumns" :width="width">
            <template #rows>
                <slot name="rows" />
            </template>
        </TableBody>

        <TablePagination v-if="pagination"
            :page-info="pageInfo"
            :item-plural="itemPlural"
            @page-change="emit('pageChange', $event)"
        />
    </div>
</template>