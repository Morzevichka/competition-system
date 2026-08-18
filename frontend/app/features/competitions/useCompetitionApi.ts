import type { Page, ListResponse } from "~/types/page";
import { usePrivateApi } from "~/composables/api/client/usePrivateApi";
import { usePublicApi } from "~/composables/api/client/usePublicApi";
import type {
  Competition,
  CompetitionRequest,
  CompetitionDraft,
  CompetitionParticipant,
  CompetitionCriteria,
} from "~/features/competitions/competition";
import {
  type QualificationState,
  type JudgeQualification,
  type Qualification,
} from "./qualification";

export const useCompetitionApi = () => {
  const usePublic = usePublicApi();
  const usePrivate = usePrivateApi();

  return {
    get: (page: number, q?: string, status?: string) => {
      const params = new URLSearchParams({
        page: page.toString(),
      });

      if (q) {
        params.set("q", q);
      }

      if (status) {
        params.set("status", status);
      }

      return usePublic.get<Page<Competition>>(`/competitions?${params}`);
    },
    getDraft: (id: string) =>
      usePrivate.get<CompetitionDraft>(`/competitions/${id}/draft`),
    getById: (id: string) => usePublic.get<Competition>(`/competitions/${id}`),

    getParticipants: (id: string) =>
      usePublic.get<ListResponse<CompetitionParticipant>>(
        `/competitions/${id}/participants`,
      ),
    getCriteria: (id: string) =>
      usePublic.get<ListResponse<CompetitionCriteria>>(
        `/competitions/${id}/criteria`,
      ),
    getQualifications: (id: string) =>
      usePublic.get<ListResponse<Qualification>>(
        `/competitions/${id}/qualifications`,
      ),
    getQualificationsJudge: (id: string) =>
      usePublic.get<ListResponse<JudgeQualification>>(
        `/competitions/${id}/qualifications/judge`,
      ),
    getQualificationState: (id: string) =>
      usePublic.get<QualificationState>(
        `/competitions/${id}/qualifications/state`,
      ),

    post: (body: CompetitionRequest) =>
      usePrivate.post<Competition>("/competitions", body),
    put: (id: string, body: CompetitionDraft) =>
      usePrivate.put<Competition>(`/competitions/${id}`, body),
    delete: (id: string) => usePrivate.delete<void>(`/competitions/${id}`),
  };
};

