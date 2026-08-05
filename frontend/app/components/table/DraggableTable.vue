<script setup lang="ts">
import type { PageInfo } from '~/types/page';
import DraggableTableBody from './components/DraggableTableBody.vue';
import TablePagination from './components/TablePagination.vue';
import TableToolbar from './components/TableToolbar.vue';

const model = defineModel<any>();

const props = defineProps<{
    title: string
    columns: string[]
    pagination: boolean
    widthColumns?: (string | null)[]
    pageInfo?: PageInfo
    itemPlural?: string
    width?: string
}>()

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

        <DraggableTableBody v-model="model" :columns="columns" :width-columns="widthColumns" :width="width">
            <template #rows>
                <slot name="rows" />
            </template>
        </DraggableTableBody>

        <TablePagination v-if="pagination"
            :page-info="pageInfo"
            :item-plural="itemPlural"
            @page-change="emit('pageChange', $event)"
        />
    </div>
</template>