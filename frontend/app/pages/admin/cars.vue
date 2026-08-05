<script setup lang="ts">
import { useErrorHandler } from '~/composables/useErrorHandler';
import TableLayout from '~/components/layout/TableLayout.vue';
import CreateCarModal from '~/features/cars/components/CreateCarModal.vue';
import Table from '~/components/table/Table.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';

import { useCarApi } from '~/features/cars/useCarApi';
import type { Car } from '~/features/cars/car';
import type { PageInfo } from '~/types/page';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';


definePageMeta({
    middleware: ['admin-only']
});

const carApi = useCarApi();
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
const cars = ref<Car[]>([]);

const editingCarId = ref<string | null>(null);
const editedTitle = ref('');

const startEdit = (car: Car) => {
    editingCarId.value = car.id
    editedTitle.value = car.name
}

const cancel = () => {
    editingCarId.value = null
    editedTitle.value = ''
}

const fetchCars = async () => {
    error.value = '';

    try {
        const res = await carApi.get(pageInfo.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        cars.value = items;
        pageInfo.size = pageInfoData.size;
        pageInfo.total = pageInfoData.total;
        pageInfo.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const saveCar = async (car: Car) => {
    try {
        await carApi.put(car.id, { name: editedTitle.value });
        editingCarId.value = null;
        editedTitle.value = '';
        await fetchCars();
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
}

const delCar = async (car: Car) => {
    try {
        await carApi.delete(car.id);
        await fetchCars();
    } catch (e: any) {
        confirm(errorHandler.handle(e));
    }
};

const changePage = async (newPage: number) => {
    pageInfo.page = newPage;
    await fetchCars();
};

onMounted(async () => {
    await fetchCars();
});
</script>

<template>
    <TableLayout class="p-4 md:p-8">
        <Table title="Машины" item-plural="машин" :columns="['ID', 'Название', 'Действие']" :page-info="pageInfo"
            @page-change="changePage">
            <template #toolbar>
                <AddButton title="Создать Машину" @click="modal.open()" />
                <SearchField v-model="search" @search="fetchCars" />
                <RefreshButton @refresh="fetchCars" />
            </template>
            <template #rows>
                <TableRow v-for="car in cars" :key="car.id" :item="car">
                    <StartColumn>
                        {{ useDisplay.formatId(car.id) }}
                    </StartColumn>

                    <Column>
                        <span v-if="editingCarId !== car.id">
                            {{ car.name }}
                        </span>

                        <input v-else v-model="editedTitle" class="px-1 rounded-lg bg-surface" />
                    </Column>

                    <EndColumn>
                        <div class="flex justify-end items-center gap-2">
                            <template v-if="editingCarId !== car.id">
                                <button @click="startEdit(car)"
                                    class="w-9 h-9 border text-on-tertiary border-on-tertiary rounded-lg hover:bg-tertiary-hover-container flex items-center justify-center">
                                    <Icon name="material-symbols:edit" />
                                </button>

                                <button @click="delCar(car)"
                                    class="w-9 h-9 bg-error-container text-on-error-container border border-outline-variant/40 rounded-lg hover:bg-error/90 flex items-center justify-center">
                                    <Icon name="material-symbols:delete" />
                                </button>
                            </template>

                            <template v-else>
                                <button @click="saveCar(car)"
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
    <CreateCarModal @refresh="fetchCars" />
</template>