<script setup lang="ts">
import { useErrorHandler } from '~/composables/useErrorHandler';
import { useCompetitionApi } from '~/features/competitions/useCompetitionApi';
import type { Competition } from '~/features/competitions/competition';
import TableLayout from '~/components/layout/TableLayout.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import Table from '~/components/table/Table.vue';
import type { PageInfo } from '~/types/page';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import OptionFilter from '~/components/table/toolbar/OptionFilter.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

const statusOptionsMap = {
    "Созданные": "CREATED",
    "Активные": "ACTIVE",
    "Законченные": "FINISHED",
    "Отмененные": "CANCELLED"
};

const competitionApi = useCompetitionApi();
const errorHandler = useErrorHandler();
const useDisplay = useDisplayUtils();

const pageInfo = reactive<PageInfo>({
    total: 0,
    page: 1,
    size: 20,
    total_pages: 0,
});

const search = ref<string>('');
const status = ref<string>('');
const error = ref<string>('');
const competitions = ref<Competition[]>([]);

const fetchCompetitions = async () => {
    error.value = '';

    try {
        const res = await competitionApi.get(pageInfo.page - 1, search.value, status.value);

        const { items, ...pageInfoData } = res;

        competitions.value = items;
        pageInfo.size = pageInfoData.size;
        pageInfo.total = pageInfoData.total;
        pageInfo.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const changePage = async (newPage: number) => {
    pageInfo.page = newPage;
    await fetchCompetitions();
};

watch(status, fetchCompetitions);

onMounted(async () => {
    await fetchCompetitions();
});
</script>

<template>
    <TableLayout class="p-4 md:p-8">
        <Table 
            title="Соревнования" 
            item-plural="соревнований" 
            :columns="['Название', 'Дата начала', 'Статус']"
            :page-info="pageInfo"
            @page-change="changePage"
        >
            <template #toolbar>
                <OptionFilter v-model="status" :options="statusOptionsMap"/>
                <SearchField v-model="search" @search="fetchCompetitions"/>
                <RefreshButton @refresh="fetchCompetitions" />
            </template>
            <template #rows>
                    <TableRow v-for="competition in competitions" :key="competition.id" @click="navigateTo(`/competitions/${competition.id}`)">
                        <StartColumn>
                            {{ competition.name }}
                        </StartColumn>
                        <Column>
                            {{ useDisplay.formatDate(competition.date, true) }}
                        </Column>
                        <EndColumn>
                            {{ competition.status }}
                        </EndColumn>
                    </TableRow>
            </template>
        </Table>
    </TableLayout>
</template>