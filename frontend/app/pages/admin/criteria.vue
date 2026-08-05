<script setup lang="ts">
import { useErrorHandler } from '~/composables/useErrorHandler';
import TableLayout from '~/components/layout/TableLayout.vue';
import CreateCriteriaModal from '~/features/criteria/components/CreateCriteriaModal.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';

import { useCriteriaApi } from '~/features/criteria/useCriteriaApi';
import type { Criteria } from '~/features/criteria/criteria';
import type { PageInfo } from '~/types/page';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

definePageMeta({
    middleware: ['admin-only']
});

const criteriaApi = useCriteriaApi();
const errorHandler = useErrorHandler();
const useDisplay = useDisplayUtils();
const modal = useModal();

const pageInfo = reactive<PageInfo>({
    total: 0,
    page: 1,
    size: 20,
    total_pages: 0,
});

const search = ref<string>('');
const error = ref<string>('');
const criteria = ref<Criteria[]>([]);

const editingCriteriaId = ref<string | null>(null);
const editedTitle = ref('');

const startEdit = (criteria: Criteria) => {
  editingCriteriaId.value = criteria.id
  editedTitle.value = criteria.name
}

const cancel = () => {
  editingCriteriaId.value = null;
  editedTitle.value = '';
}

const fetchCriteria = async () => {
    error.value = '';

    try {
        const res = await criteriaApi.get(pageInfo.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        criteria.value = res.items;
        pageInfo.size = pageInfoData.size;
        pageInfo.total = pageInfoData.total;
        pageInfo.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const saveCriteria = async (criteria: Criteria) => {
  try {
    await criteriaApi.put(criteria.id, { name: editedTitle.value });
    editingCriteriaId.value = null;
    editedTitle.value = '';
    await fetchCriteria();
  } catch (e: any) {
    confirm(errorHandler.handle(e));
  }
};

const delCriteria = async (criteria: Criteria) => {
  try {
    await criteriaApi.delete(criteria.id);
    await fetchCriteria();
  } catch (e: any) {
    confirm(errorHandler.handle(e));
  }
};

const changePage = async (newPage: number) => {
    pageInfo.page = newPage;
    await fetchCriteria();
};

onMounted(async () => {
    await fetchCriteria();
});
</script>

<template>
    <TableLayout class="p-4 md:p-8">
        <Table 
            title="Критерии" 
            item-plural="критерий" 
            :columns="['ID', 'Название', 'Действие']"
            :page-info="pageInfo"
            @page-change="changePage"
        >
            <template #toolbar>
                <AddButton title="Создать Критерий" @click="modal.open()" />
                <SearchField v-model="search" @search="fetchCriteria" />
                <RefreshButton @refresh="fetchCriteria" />
            </template>
            <template #rows>
                <TableRow v-for="c in criteria" :key="c.id">
                    <StartColumn>
                        {{ useDisplay.formatId(c.id) }}
                    </StartColumn>
                    <Column>
                        <span v-if="editingCriteriaId !== c.id">
                            {{ c.name }}
                        </span>

                        <input v-else v-model="editedTitle" class="px-1 rounded-lg bg-surface" />
                    </Column>
                    <EndColumn>
                        <div class="flex justify-end items-center gap-2">
                            <template v-if="editingCriteriaId !== c.id">
                                <button @click="startEdit(c)"
                                    class="w-9 h-9 border text-on-tertiary border-on-tertiary rounded-lg hover:bg-tertiary-hover-container flex items-center justify-center">
                                    <Icon name="material-symbols:edit" />
                                </button>

                                <button @click="delCriteria(c)"
                                    class="w-9 h-9 bg-error-container text-on-error-container border border-outline-variant/40 rounded-lg hover:bg-error/90 flex items-center justify-center">
                                    <Icon name="material-symbols:delete" />
                                </button>
                            </template>

                            <template v-else>
                                <button @click="saveCriteria(c)"
                                    class="w-9 h-9 border text-on-tertiary border-on-tertiary rounded-lg hover:bg-tertiary-hover-container flex items-center justify-center">
                                    <Icon name="material-symbols:check" />
                                </button>
                                <button @click="cancel"
                                    class="w-9 h-9 bg-error-container text-on-error-container border border-outline-variant/40 rounded-lg hover:bg-error/90 flex items-center justify-center">
                                    <Icon name="material-symbols:cancel" />
                                </button>
                            </template>
                        </div>
                    </EndColumn>
                </TableRow>
            </template>
        </Table>
    </TableLayout>
    <CreateCriteriaModal v-if="modal.isOpen" @refresh="fetchCriteria" />
</template>