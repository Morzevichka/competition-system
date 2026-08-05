<script setup lang="ts">
import TableDetailLayout from '~/components/layout/TableDetailLayout.vue';
import CreateUserModal from '~/features/users/components/CreateUserModal.vue';
import ActiveUser from '~/features/users/components/ActiveUser.vue';
import Table from '~/components/table/Table.vue';
import SearchField from '~/components/table/toolbar/SearchField.vue';
import RefreshButton from '~/components/table/toolbar/RefreshButton.vue';
import AddButton from '~/components/table/toolbar/AddButton.vue';
import TableRow from '~/components/table/components/TableRow.vue';

import { useErrorHandler } from '~/composables/useErrorHandler';
import { useUserApi } from '~/features/users/useUserApi';
import type { User } from '~/features/users/user';
import type { PageInfo } from '~/types/page';
import { Static } from 'vue';
import StartColumn from '~/components/table/components/StartColumn.vue';
import Column from '~/components/table/components/Column.vue';
import EndColumn from '~/components/table/components/EndColumn.vue';


definePageMeta({
    middleware: ['admin-only']
});

const userApi = useUserApi();
const errorHandler = useErrorHandler();
const useDisplay = useDisplayUtils();
const modal = useModal();

const pageInfo = reactive<PageInfo>({
    total: 0,
    page: 1,
    size: 20,
    total_pages: 0,
});

const selectedUser = ref<User | null>(null);

const clearSelectedUser = () => {
    selectedUser.value = null;
}

const search = ref<string>('');
const error = ref<string>('');
const users = ref<User[]>([]);

const fetchUsers = async () => {
    error.value = '';

    try {
        const res = await userApi.get(pageInfo.page - 1, search.value);

        const { items, ...pageInfoData } = res;

        users.value = res.items;
        pageInfo.size = pageInfoData.size;
        pageInfo.total = pageInfoData.total;
        pageInfo.total_pages = pageInfoData.total_pages;

        clearSelectedUser();
    } catch (e: any) {
        error.value = errorHandler.handle(e);
        throw e;
    }
};
const changePage = async (newPage: number) => {
    pageInfo.page = newPage;
    await fetchUsers();
};

onMounted(async () => {
    await fetchUsers();
});
</script>

<template>
    <TableDetailLayout v-model="selectedUser" class="p-4 md:p-8">
        <template #table>
            <Table 
                title="Пользователи"
                item-plural="пользователей"
                :columns="['ID', 'Email', 'Логин', 'Фамилия Имя', 'Роль']"
                :page-info="pageInfo" 
                @page-change="changePage"    
            >
                <template #toolbar>
                    <AddButton title="Создать пользователя" @click="modal.open()" />
                    <SearchField v-model="search" @search="fetchUsers" />
                    <RefreshButton @refresh="fetchUsers" />
                </template>
                <template #rows>
                    <TableRow
                        v-for="user in users"
                        :key="user.id"
                        @click="selectedUser = user"
                    >
                        <StartColumn>
                            {{ useDisplay.formatId(user.id) }}
                        </StartColumn>
                        <Column>
                            {{ user.email }}
                        </Column>
                        <Column>
                            {{ user.login }}
                        </Column>
                        <Column>
                            {{ useDisplay.formatNames(user.first_name, user.last_name) }}
                        </Column>
                        <EndColumn>
                            {{ user.role }}
                        </EndColumn>
                    </TableRow>
                </template>
            </Table>
        </template>
        <template #active>
            <ActiveUser v-if="selectedUser" :user="selectedUser" @close="selectedUser = null" @refresh="fetchUsers" />
        </template>
    </TableDetailLayout>
    <CreateUserModal v-if="modal.isOpen" @refresh="fetchUsers" />
</template>