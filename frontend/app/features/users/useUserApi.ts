import type { Page } from "~/types/page";
import type { User, Me, UpdateMe, CreateUserRequest, UpdateUserRequest } from "~/features/users/user";
import { usePrivateApi } from "~/composables/api/client/usePrivateApi";

export const useUserApi = () => {
    const usePrivate = usePrivateApi();

    return {
        get: (page: number, q?: string) => {
            const params = new URLSearchParams({
                page: page.toString()
            });

            if (q) {
                params.set("q", q);
            };

            return usePrivate.get<Page<User>>(`/api/users?${params}`);
        },
        getJudges: (page: number) => {
            const params = new URLSearchParams({
                page: page.toString()
            });

            return usePrivate.get<Page<User>>(`/api/users/judges?${params}`);
        },
        getById: (id: string) => usePrivate.get<User>(`/api/users/${id}`),
        post: (body: CreateUserRequest) => usePrivate.post<User>("/api/users", body),
        put: (id: string, body: UpdateUserRequest) => usePrivate.put<User>(`/api/users/${id}`, body),
        delete: (id: string) => usePrivate.delete<void>(`/api/users/${id}`),

        getMe: () => usePrivate.get<Me>(`/api/users/me`),
        putMe: (body: UpdateMe) => usePrivate.put<Me>(`/api/users/me`, body),
    }
}