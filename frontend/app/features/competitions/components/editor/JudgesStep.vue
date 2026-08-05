<script lang="ts" setup>
import TableEditLayout from '~/components/layout/TableEditLayout.vue';
import type { CompetitionJudgeDraft } from '../../competition';
import Table from '~/components/table/Table.vue';
import type { PageInfo } from '~/types/page';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import { useUserApi } from '~/features/users/useUserApi';
import type { User } from '~/features/users/user';
import CreateUserModal from '~/features/users/components/CreateUserModal.vue';
import TableRow from '~/components/table/components/TableRow.vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';

const model = defineModel<CompetitionJudgeDraft[]>({
    required: true
});

const useDisplay = useDisplayUtils();
const modal = useModal();
const userApi = useUserApi();
const errorHandler = useErrorHandler();

const error = ref<string>('');
const judges = ref<User[]>([]);

const selectedJudgeIds = computed(
    () => new Set(model.value.map(j => j.judge_id))
);

const availableJudges = computed(() =>
    judges.value.filter(judge => !selectedJudgeIds.value.has(judge.id))
);

const pageInfoAvailableJudges = computed<PageInfo>(() => {
    return {
        total: availableJudges.value.length,
        page: 1,
        size: 20,
        total_pages: Math.ceil(availableJudges.value.length / 20)
    };
})

const fetchJudges = async () => {
    error.value = '';

    try {
        const res = await userApi.getJudges(pageInfoAvailableJudges.value.page - 1);

        const { items, ...pageInfoData } = res;

        judges.value = items;
        pageInfoAvailableJudges.value.size = pageInfoData.size;
        pageInfoAvailableJudges.value.total_pages = pageInfoData.total_pages;
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};

const addJudgesToCompetition = (judge: User) => {
    model.value.push({
        email: judge.email,
        judge_id: judge.id,
        first_name: judge.first_name,
        last_name: judge.last_name
    });
};

const removeJudgeFromCompetition = (judge_id: string) => {
    model.value = model.value.filter(j => j.judge_id !== judge_id);
};

const changePage = async (newPage: number) => {
    pageInfoAvailableJudges.value.page = newPage;
    await fetchJudges();
};

onMounted(async () => {
    await Promise.all([
        fetchJudges()
    ]);
})
</script>

<template>
    <TableEditLayout>
        <template #edit>
            <Table title="Выбранные Судьи" :columns="['ID', 'Почта', 'Фамилия Имя']" :pagination="false">
                <template #rows>
                    <TableRow v-for="judge in model" :key="judge.id"
                        @click="removeJudgeFromCompetition(judge.judge_id)">
                        <StartColumn>
                            {{ useDisplay.formatId(judge.judge_id) }}
                        </StartColumn>
                        <Column>
                            {{ judge.email }}
                        </Column>
                        <EndColumn>
                            {{ useDisplay.formatNames(judge.first_name, judge.last_name) }}
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
        <template #table>
            <Table title="Судьи" item-plural="судей" :columns="['ID', 'Почта', 'Фамилия Имя']"
                :page-info="pageInfoAvailableJudges" @page-change="changePage">
                <template #toolbar>
                    <AddButton title="Создать Судью" @click="modal.open()" />
                    <RefreshButton @refresh="fetchJudges" />
                </template>
                <template #rows>
                    <TableRow v-for="judge in availableJudges" :key="judge.id" @click="addJudgesToCompetition(judge)">
                        <StartColumn>
                            {{ useDisplay.formatId(judge.id) }}
                        </StartColumn>
                        <Column>
                            {{ judge.email }}
                        </Column>
                        <EndColumn>
                            {{ useDisplay.formatNames(judge.first_name, judge.last_name) }}
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
    </TableEditLayout>
    <CreateUserModal v-if="modal.isOpen" @refresh="fetchJudges" default-role="JUDGE" />
</template>