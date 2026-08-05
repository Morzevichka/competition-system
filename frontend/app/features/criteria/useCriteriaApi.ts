import { usePrivateApi } from "~/composables/api/client/usePrivateApi";
import type { Page } from "~/types/page";
import type { Criteria, CreateCriteriaRequest, UpdateCriteriaRequest} from "~/features/criteria/criteria";

export const useCriteriaApi = () => {
    const usePrivate = usePrivateApi();

    return {
        get: (page: number, q?: string) => {
            const params = new URLSearchParams({
                page: page.toString(),
            })

            if (q) {
                params.set("q", q);
            }

            return usePrivate.get<Page<Criteria>>(`/api/criteria?${params}`)
        },
        post: (body: CreateCriteriaRequest) => usePrivate.post<Criteria>("/api/criteria", body),
        put: (id: string, body: UpdateCriteriaRequest) => usePrivate.put<Criteria>(`/api/criteria/${id}`, body),
        delete: (id: string) => usePrivate.delete<void>(`/api/criteria/${id}`)
    }
}