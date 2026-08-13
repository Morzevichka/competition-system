<script lang="ts" setup>
import TableEditLayout from '~/components/layout/TableEditLayout.vue';
import type { CompetitionCriteriaDraft, CompetitionJudgeDraft } from '../../competition';
import Table from '~/components/table/Table.vue';
import type { PageInfo } from '~/types/page';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import SearchDropoutMenu from '~/components/ui/menu/SearchDropoutMenu.vue';
import { useCriteriaApi } from '~/features/criteria/useCriteriaApi';
import type { Criteria } from '~/features/criteria/criteria';
import CreateCriteriaModal from '~/features/criteria/components/CreateCriteriaModal.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import FormInput from '~/components/ui/form/FormInput.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

const model = defineModel<CompetitionCriteriaDraft[]>({
    required: true
});

const props = defineProps<{
    judges: CompetitionJudgeDraft[]
}>();

const useDisplay = useDisplayUtils();
const modal = useModal();
const criteriaApi = useCriteriaApi();
const errorHandler = useErrorHandler();

const error = ref<string>('');
const criteria = ref<Criteria[]>([]);

const judges = computed(() =>
    props.judges.map(j => ({
        id: j.judge_id,
        name: `${j.last_name} ${j.first_name}`
    }))
)

const getAvailableJudges = (criteriaId: string) => computed(() => {
    const selectedJudgeIds = new Set(
        model.value
            .filter(c => c.criteria_id !== criteriaId)
            .map(c => c.judge_id)
            .filter(Boolean)
    );

    return judges.value.filter(
        judge => !selectedJudgeIds.has(judge.id)
    );
});

const availableCriteria = computed(() =>
    criteria.value.filter(c => !selectedCriteriaIds.value.has(c.id))
);

const selectedCriteriaMap = computed(
    () => new Map(model.value.map(c => [c.criteria_id, c]))
);

const selectedCriteriaIds = computed(
    () => new Set(model.value.map(c => c.criteria_id))
);

const pageInfoAvailableCriteria = computed<PageInfo>(() => {
    return {
        total: availableCriteria.value.length,
        page: 1,
        size: 20,
        total_pages: Math.ceil(availableCriteria.value.length / 20)
    };
})

const fetchCriteria = async () => {
    error.value = '';

    try {
        const res = await criteriaApi.get(pageInfoAvailableCriteria.value.page - 1);

        const { items, ...pageInfoData } = res;

        criteria.value = items;
        pageInfoAvailableCriteria.value.size = pageInfoData.size;
        pageInfoAvailableCriteria.value.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const getCriteriasJudge = (criteriaId: string) =>
    computed({
        get: () => selectedCriteriaMap.value.get(criteriaId)?.judge_id ?? '',

        set: (judgeId: string) => {
            const criteria = selectedCriteriaMap.value.get(criteriaId);

            if (criteria) {
                criteria.judge_id = judgeId;
            }
        },
    });

const addCriteriaToCompetition = (criteria: Criteria) => {
    model.value.push({
        name: criteria.name,
        max_score: 0,
        position: 0,
        criteria_id: criteria.id,
        judge_id: null
    });
     
    updatePositionCriteria();
};

const removeCriteriaFromCompetition = (criteria_id: string) => {
    model.value = model.value.filter(c => c.criteria_id !== criteria_id);

    updatePositionCriteria();
};

const updateMaxPoints = (
    criteriaId: string,
    value: number
) => {
    const criteria = model.value.find(
        c => c.criteria_id === criteriaId
    );

    if (criteria) {
        criteria.max_score= value;
    }
};

const changePage = async (newPage: number) => {
    pageInfoAvailableCriteria.value.page = newPage;
    await fetchCriteria();
};

const updatePositionCriteria = () => {
    model.value.forEach((c, i) => c.position = i + 1);
}

watch(model, () => {
    updatePositionCriteria();
}, {
    deep: false
});

onMounted(async () => {
    await Promise.all([
        fetchCriteria()
    ]);
})
</script>

<template>
    <TableEditLayout>
        <template #edit>
            <Table title="Выбранные Критерии" :columns="['ID', 'Название', 'Макс. Балл', 'Судья']"
                :width-columns="['200px']" :pagination="false">
                <template #rows>
                    <TableRow v-for="criteria in model" :key="criteria.criteria_id"
                        @click="removeCriteriaFromCompetition(criteria.criteria_id)">
                        <StartColumn>
                            {{ useDisplay.formatId(criteria.criteria_id) }}
                        </StartColumn>
                        <Column>
                            {{ criteria.name }}
                        </Column>
                        <Column>
                            <FormInput id="maxPoints" 
                                type="number" 
                                min="0" 
                                max="100" 
                                step="1" 
                                v-model="criteria.max_score" 
                                @update:model-value="updateMaxPoints(criteria.criteria_id, Number($event))" 
                                :compact="true" 
                                @click.stop
                            />
                        </Column>
                        <EndColumn @click.stop>
                            <SearchDropoutMenu v-model="getCriteriasJudge(criteria.criteria_id).value" :items="judges"
                                :available-items="getAvailableJudges(criteria.criteria_id).value"
                                placeholder="Выберите Судью" />
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
        <template #table>
            <Table title="Критерии" item-plural="критериев" :columns="['ID', 'Название']"
                :page-info="pageInfoAvailableCriteria" @page-change="changePage">
                <template #toolbar>
                    <AddButton title="Создать критерий" @click="modal.open()" />
                    <RefreshButton @refresh="fetchCriteria" />
                </template>
                <template #rows>
                    <TableRow v-for="criteria in availableCriteria" :key="criteria.id"
                        @click="addCriteriaToCompetition(criteria)">
                        <td class="p-4 text-start">
                            {{ useDisplay.formatId(criteria.id) }}
                        </td>

                        <td class="p-4 text-end">
                            {{ criteria.name }}
                        </td>
                    </TableRow>
                </template>
            </Table>
        </template>
    </TableEditLayout>
    <CreateCriteriaModal v-if="modal.isOpen" @refresh="fetchCriteria" />
</template>

<style scoped>
input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
    -webkit-appearance: none;
    margin: 0;
}
</style>