<script lang="ts" setup>
import TableEditLayout from '~/components/layout/TableEditLayout.vue';
import type { CompetitionParticipantDraft } from '../../competition';
import Table from '~/components/table/Table.vue';
import type { Pilot } from '~/features/pilots/pilot';
import { usePilotApi } from '~/features/pilots/usePilotApi';
import type { PageInfo } from '~/types/page';
import type { Car } from '~/features/cars/car';
import { useCarApi } from '~/features/cars/useCarApi';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import CreatePilotModal from '~/features/pilots/components/CreatePilotModal.vue';
import SearchDropoutMenu from '~/components/ui/menu/SearchDropoutMenu.vue';
import TgField from '~/components/ui/field/TgField.vue';
import DraggableTable from '~/components/table/DraggableTable.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

const model = defineModel<CompetitionParticipantDraft[]>({
    required: true
});

const useDisplay = useDisplayUtils();
const modal = useModal();
const pilotApi = usePilotApi();
const carApi = useCarApi();
const errorHandler = useErrorHandler();

const search = ref<string>('');
const error = ref<string>('');
const pilots = ref<Pilot[]>([]);
const cars = ref<Car[]>([]);

const participantsMap = computed(
    () => new Map(model.value.map(p => [p.pilot_id, p]))
);

const participantsIds = computed(
    () => new Set(model.value.map(p => p.pilot_id))
);

const availablePilots = computed(() =>
    pilots.value.filter(pilot => !participantsIds.value.has(pilot.id))
);


const pageInfoAvailablePilots = computed<PageInfo>(() => {
    return {
        total: availablePilots.value.length,
        page: 1,
        size: 20,
        total_pages: Math.ceil(availablePilots.value.length / 20)
    };
})

const fetchPilots = async () => {
    error.value = '';

    try {
        const res = await pilotApi.get(pageInfoAvailablePilots.value.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        pilots.value = items;
        pageInfoAvailablePilots.value.size = pageInfoData.size;
        pageInfoAvailablePilots.value.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const fetchCars = async () => {
    error.value = '';

    try {
        const res = await carApi.get();

        const { items } = res;

        cars.value = items;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const carItems = computed(() =>
    cars.value.map(car => ({
        id: car.id,
        name: car.name,
    }))
);

const getParticipantCarModel = (pilotId: string) =>
    computed({
        get: () => participantsMap.value.get(pilotId)?.car_id ?? '',

        set: (carId: string) => {
            const participant = participantsMap.value.get(pilotId);

            if (participant) {
                participant.car_id = carId;
            }
        },
    });

const addPilotToParticipant = (pilot: Pilot) => {
    model.value.push({
        group_number: 0,
        game_number: 0,
        position: 0,
        nickname: pilot.nickname,
        first_name: pilot.first_name,
        last_name: pilot.last_name,
        tg_username: pilot.tg_username,
        pilot_id: pilot.id,
        car_id: null,
    });

    updatePositionParticipants();
};

const removePilotFromParticipant = (pilotId: string) => {
    model.value = model.value.filter(p => p.pilot_id !== pilotId);
    updatePositionParticipants();
};

const updateGroupNumber = (participantId: string, value: number) => {
    const participant = model.value.find(
        p => p.pilot_id === participantId
    );

    if (participant) {
        participant.group_number = value;
    }
};

const updateGameNumber = (participantId: string, value: number) => {
    const participant = model.value.find(
        p => p.pilot_id === participantId
    );

    if (participant) {
        participant.game_number = value;
    }
};

const changePage = async (newPage: number) => {
    pageInfoAvailablePilots.value.page = newPage;
    await fetchPilots();
};

const updatePositionParticipants = () => {
    model.value.forEach((p, i) => p.position = i + 1);
    console.log(model.value);
}

watch(model, () => {
    updatePositionParticipants();
}, {
    deep: false
});

onMounted(async () => {
    await Promise.all([
        fetchPilots(),
        fetchCars()
    ]);
})
</script>

<template>
    <TableEditLayout>
        <template #edit>
            <DraggableTable v-model="model" 
                title="Выбранные пилоты"
                :columns="['ID', 'Группа', 'Номер В Игре', 'Ник', 'Фамилия Имя', 'Telegram', 'Машина']"
                :width-columns="['100px']" :pagination="false"
            >
                <template #rows>
                    <TableRow v-for="participant in model" :key="participant.pilot_id"
                        @click="removePilotFromParticipant(participant.pilot_id)">
                        <StartColumn>
                            {{ useDisplay.formatId(participant.pilot_id) }}
                        </StartColumn>
                        <Column>
                            <FormInput 
                                id="groupNumber"
                                type="number" 
                                min="0"
                                max="100"
                                step="1"
                                v-model="participant.group_number"
                                @click.stop
                                @update:model-value="updateGroupNumber(participant.pilot_id, Number($event))"
                                :compact="true"
                            />
                        </Column>
                        <Column>
                            <FormInput
                                id="gameNumber"
                                type="number"
                                min="0"
                                max="100"
                                step="1"
                                v-model="participant.game_number"
                                @click.stop
                                @update:model-value="updateGameNumber(participant.pilot_id, Number($event))"
                                :compact="true"
                            />
                        </Column>
                        <Column>
                            {{ participant.nickname }}
                        </Column>
                        <Column>
                            {{ useDisplay.formatNames(participant.first_name, participant.last_name) }}
                        </Column>
                        <Column>
                            <TgField :value="participant.tg_username" @click.stop />
                        </Column>
                        <EndColumn @click.stop>
                            <SearchDropoutMenu v-model="getParticipantCarModel(participant.pilot_id).value"
                                :items="carItems" placeholder="Выберите машину" />
                        </EndColumn>
                    </TableRow>
                </template>
            </DraggableTable>
        </template>
        <template #table>
            <Table title="Пилоты" 
                item-plural="пилотов" 
                :pagination="true"
                :columns="['ID', 'Ник', 'Фамилия Имя', 'Telegram']"
                :page-info="pageInfoAvailablePilots" 
                @page-change="changePage"
            >
                <template #toolbar>
                    <AddButton title="Создать пилота" @click="modal.open()" />
                    <SearchField v-model="search" @search="fetchPilots" />
                    <RefreshButton @refresh="fetchPilots" />
                </template>
                <template #rows>
                    <TableRow v-for="pilot in availablePilots" :key="pilot.id" @click="addPilotToParticipant(pilot)">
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
                            <TgField :value="pilot.tg_username" @click.stop/>
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
    </TableEditLayout>
    <CreatePilotModal v-if="modal.isOpen" @refresh="fetchPilots" />
</template>

<style scoped>
input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
    -webkit-appearance: none;
    margin: 0;
}
</style>