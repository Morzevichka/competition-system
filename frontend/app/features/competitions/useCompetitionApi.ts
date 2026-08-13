import type { Page, ListResponse } from "~/types/page";
import { usePrivateApi } from "~/composables/api/client/usePrivateApi";
import { usePublicApi } from "~/composables/api/client/usePublicApi"
import type { Competition, CompetitionRequest, CompetitionDraft, CompetitionParticipant, CompetitionCriteria } from "~/features/competitions/competition";
import { type QualificationState, type JudgeQualification, type Qualification } from "./qualification";

export const useCompetitionApi = () => {
    const usePublic = usePublicApi();
    const usePrivate = usePrivateApi();

    return {
        get: (page: number, q?: string, status?: string) => {
            const params = new URLSearchParams({
                page: page.toString(),
            })

            if (q) {
                params.set("q", q);
            }

            if (status) {
                params.set("status", status)
            }

            return usePublic.get<Page<Competition>>(`/api/competitions?${params}`)
        },
        getDraft: (id: string) => usePrivate.get<CompetitionDraft>(`/api/competitions/${id}/draft`),
        getById: (id: string) => usePublic.get<Competition>(`/api/competitions/${id}`),

        getParticipants: (id: string) => usePublic.get<ListResponse<CompetitionParticipant>>(`/api/competitions/${id}/participants`),
        getCriteria: (id: string) => usePublic.get<ListResponse<CompetitionCriteria>>(`/api/competitions/${id}/criteria`),
        getQualifications: (id: string) => usePublic.get<ListResponse<Qualification>>(`/api/competitions/${id}/qualifications`),
        getQualificationsJudge: (id: string) => usePublic.get<ListResponse<JudgeQualification>>(`/api/competitions/${id}/qualifications/judge`),
        getQualificationState: (id: string) => usePublic.get<QualificationState>(`/api/competitions/${id}/qualifications/state`),

        post: (body: CompetitionRequest) => usePrivate.post<Competition>("/api/competitions", body),
        put: (id: string, body: CompetitionDraft) => usePrivate.put<Competition>(`/api/competitions/${id}`, body),
        delete: (id: string) => usePrivate.delete<void>(`/api/competitions/${id}`)
    }
}