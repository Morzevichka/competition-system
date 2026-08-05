import type { CreatePilotRequest, Pilot, UpdatePilotRequest } from "~/features/pilots/pilot";
import { usePublicApi } from "~/composables/api/client/usePublicApi"
import { usePrivateApi } from "~/composables/api/client/usePrivateApi";
import type { Page } from "~/types/page";

export const usePilotApi = () => {
    const usePublic = usePublicApi();
    const usePrivate = usePrivateApi();

    return {
        get: (page: number, q?: string) => {
            const params = new URLSearchParams({
                page: page.toString()
            })

            if (q) {
                params.set("q", q);
            }

            return usePublic.get<Page<Pilot>>(`/api/pilots?${params}`);
        },
        getById: (id: string) => usePublic.get<Pilot>(`/api/pilots/${id}`),

        post: (body: CreatePilotRequest) => usePrivate.post<Pilot>("/api/pilots", body),
        put: (id: string, body: UpdatePilotRequest) => usePrivate.put<Pilot>(`/api/pilots/${id}`, body),
        delete: (id: string) => usePrivate.delete<void>(`/api/pilots/${id}`)
    }
}