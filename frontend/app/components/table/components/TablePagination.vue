<script setup lang="ts">
import type { PageInfo } from '~/types/page';

const props = withDefaults(defineProps<{
    pageInfo?: PageInfo
    itemPlural?: string
}>(), {
    pageInfo: () => ({
        page: 1,
        size: 20,
        total: 0,
        total_pages: 1,
    }),
    itemPlural: '',
});

const emit = defineEmits<{
    pageChange: [page: number]
}>();

const visiblePages = computed(() => {
    const total = props.pageInfo.total_pages;
    const current = props.pageInfo.page;
    const maxVisible = 5;

    let start = Math.max(1, current - Math.floor(maxVisible / 2));
    let end = start + maxVisible - 1;

    if (end > total) {
        end = total;
        start = Math.max(1, end - maxVisible + 1);
    }

    return Array.from({ length: end - start + 1 }, (_, i) => start + i);
});

const from = computed(() => {
    if (props.pageInfo.total === 0) return 0;

    return (props.pageInfo.page - 1) * props.pageInfo.size + 1;
});

const to = computed(() => {
    return Math.min(
        props.pageInfo.page * props.pageInfo.size,
        props.pageInfo.total
    );
});
</script>

<template>
    <div
        class="bg-surface-container border border-outline-variant/20 rounded-lg shadow-1 p-4 flex items-center justify-between">
        <span class="text-sm text-on-surface-variant">
            Показано {{ from }}-{{ to }} из {{ pageInfo.total }} {{ itemPlural }}
        </span>

        <div class="flex items-center gap-2">
            <button :disabled="pageInfo.page === 1" class="w-8 h-8 flex items-center justify-center rounded text-on-tertiary"
                @click="emit('pageChange', pageInfo.page - 1)">
                <Icon name="ant-design:left-outlined" />
            </button>

            <button v-for="p in visiblePages" :key="p" class="w-8 h-8 flex items-center justify-center rounded" :class="p === pageInfo.page
                ? 'border border-on-tertiary text-on-tertiary'
                : 'hover:bg-surface-container-high'" @click="emit('pageChange', p)">
                {{ p }}
            </button>

            <button :disabled="pageInfo.page >= pageInfo.total_pages"
                class="w-8 h-8 flex items-center justify-center rounded text-on-tertiary"
                @click="emit('pageChange', pageInfo.page + 1)">
                <Icon name="ant-design:right-outlined" />
            </button>
        </div>
    </div>
</template>