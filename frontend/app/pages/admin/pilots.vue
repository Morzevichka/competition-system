<script setup lang="ts">
import ActivePilot from '~/features/pilots/components/ActivePilot.vue';
import TableDetailLayout from '~/components/layout/TableDetailLayout.vue';
import CreatePilotModal from '~/features/pilots/components/CreatePilotModal.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import AddButton from '~/components/table/toolbar/AddButton.vue';

import { usePilotApi } from '~/features/pilots/usePilotApi';
import type { Pilot } from '~/features/pilots/pilot';
import { useErrorHandler } from '~/composables/useErrorHandler';
import type { Page, PageInfo } from '~/types/page';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';
import TgField from '~/components/ui/field/TgField.vue';

definePageMeta({
    middleware: ['admin-only']
});

const useDisplay = useDisplayUtils();
const modal = useModal();
const pilotApi = usePilotApi();
const errorHandler = useErrorHandler();

const pageInfo = reactive<PageInfo>({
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
        const res = await pilotApi.get(pageInfo.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        pilots.value = items;
        pageInfo.size = pageInfoData.size;
        pageInfo.total = pageInfoData.total;
        pageInfo.total_pages = pageInfoData.total_pages;

        clearSelectedPilot();
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const changePage = async (newPage: number) => {
    pageInfo.page = newPage;
    await fetchPilots();
};

onMounted(async () => {
    await fetchPilots();
});
</script>

<template>
    <TableDetailLayout v-model="selectedPilot" class="p-4 md:p-8">
        <template #table>
            <Table 
                title="Пилоты" 
                item-plural="пилотов" 
                :columns="['ID', 'Ник', 'Фамилия Имя', 'Telegram']"
                :page-info="pageInfo" 
                @page-change="changePage"
            >
                <template #toolbar>
                    <AddButton title="Создать пилота" @click="modal.open()" />
                    <SearchField v-model="search" @search="fetchPilots" />
                    <RefreshButton @refresh="fetchPilots" />
                </template>
                <template #rows>
                    <TableRow v-for="pilot in pilots" :key="pilot.id" @click="selectedPilot = pilot">
                        <StartColumn>
                            {{ useDisplay.formatId(pilot.id) }}
                        </StartColumn>
                        <Column>
                            {{ pilot.nickname }}
                        </Column>
                        <Column>
                            {{ useDisplay.formatNames(pilot.first_name, pilot.last_name) }}
                        </Column>
                        <EndColumn>
                            <TgField :value="pilot.tg_username" />
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
        <template #active>
            <ActivePilot 
                v-if="selectedPilot" 
                :pilot="selectedPilot" 
                @close="clearSelectedPilot"
                @refresh="fetchPilots" 
            />
        </template>
    </TableDetailLayout>
    <CreatePilotModal v-if="modal.isOpen" @refresh="fetchPilots" />
</template>