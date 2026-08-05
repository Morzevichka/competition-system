<script setup lang="ts">
import { usePilotApi } from '~/features/pilots/usePilotApi';
import type { Pilot } from '~/features/pilots/pilot';
import { useErrorHandler } from '~/composables/useErrorHandler';
import TableDetailLayout from '~/components/layout/TableDetailLayout.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import type { PageInfo } from '~/types/page';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import ActivePilotPublic from '~/features/pilots/components/ActivePilotPublic.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';
import TgField from '~/components/ui/field/TgField.vue';

const pilotApi = usePilotApi();
const errorHandler = useErrorHandler();
const useDisplay = useDisplayUtils();

const pageInfo = ref<PageInfo>({
    total: 0,
    page: 1,
    size: 20,
    total_pages: 0,
});

const selectedPilot = ref<Pilot | null>(null);

const clearSelectedPilot = () => {
    selectedPilot.value = null;
}

const search = ref<string>('');
const error = ref<string>('');
const pilots = ref<Pilot[]>([]);

const fetchPilots = async () => {
    error.value = '';

    try {
        const res = await pilotApi.get(pageInfo.value.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        pilots.value = items;
        pageInfo.value.size = pageInfoData.size;
        pageInfo.value.total = pageInfoData.total;
        pageInfo.value.total_pages = pageInfoData.total_pages;

        selectedPilot.value = null;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};
const changePage = async (newPage: number) => {
    pageInfo.value.page = newPage;
    await fetchPilots();
};

onMounted(async () => {
    await fetchPilots();
});

const isEditing = ref(false);
</script>

<template>
    <TableDetailLayout v-model="selectedPilot" class="p-4 md:p-8">
        <template #table>
            <Table 
                title="Пилоты" 
                item-plural="пилотов"
                :columns="['Ник', 'Фамилия Имя', 'Telegram']"
                width="500px"
                :page-info="pageInfo" 
                @page-change="changePage"
            >
                <template #toolbar>
                    <SearchField v-model="search" @search="fetchPilots" />
                    <RefreshButton @refresh="fetchPilots" />
                </template>
                <template #rows>
                    <TableRow v-for="pilot in pilots" :key="pilot.id" @click="selectedPilot = pilot">
                        <StartColumn>
                            {{ pilot.nickname }}
                        </StartColumn>
                        <Column>
                            {{ useDisplay.formatNames(pilot.first_name, pilot.last_name) }}
                        </Column>
                        <EndColumn>
                            <TgField :value="pilot.tg_username"/>
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
        <template #active>
            <ActivePilotPublic v-if="selectedPilot" :pilot="selectedPilot" @close="clearSelectedPilot" @refresh="fetchPilots" />
        </template>
    </TableDetailLayout>
</template>