// COMPETITON
export interface Competition {
    id: string
    name: string
    slug: string
    date: string
    status: string
}

export interface CompetitionRequest {
    info: CompetitionInfoRequest
    participants: CompetitionParticipantRequest[]
    judges: CompetitionJudgeRequest[]
    criteria: CompetitionCriteriaRequest[]
    schedule: CompetitionScheduleRequest[]
}

export interface CompetitionInfoRequest {
    name: string
    date: string
}

// COMPETITION PARTICIPANT

export interface CompetitionParticipant {
    id: string
    group_number: number
    game_number: number
    position: number
    first_name: string
    last_name: string
    tg_username: string
    car: string
}

export interface CompetitionParticipantRequest {
    group_number: number
    game_number: number
    position: number
    pilot_id: string
    car_id: string | null
}

// COMPETITION JUDGES

export interface CompetitionJudge {
    id: string
    judge_id: string
    first_name: string
    last_name: string
}

export interface CompetitionJudgeRequest {
    judge_id: string
}

// COMPETITION PARTICIPANT

export interface CompetitionCriteria {
    id: string
    name: string
    max_score: number
    position: number
}

export interface CompetitionCriteriaRequest {
    max_score: number
    position: number
    criteria_id: string
    judge_id: string | null
}

// COMPETITION SCHEDULE

export interface CompetitonSchedule {
    id: string
    name: string
    start_date: string
    end_date: string
}

export interface CompetitionScheduleRequest {
    name: string
    start_date: string
    end_date: string
}

// DRAFT DTO's

export interface CompetitionDraft {
    info: CompetitionInfoDraft
    participants: CompetitionParticipantDraft[]
    judges: CompetitionJudgeDraft[]
    criteria: CompetitionCriteriaDraft[]
    schedule: CompetitionScheduleDraft[]
}

export interface CompetitionInfoDraft {
    id?: string
    name: string
    date: string
    time: string
}

export interface CompetitionParticipantDraft {
    id?: string
    group_number: number
    game_number: number
    position: number
    nickname: string
    first_name: string
    last_name: string
    tg_username: string
    pilot_id: string
    car_id: string | null
}

export interface CompetitionJudgeDraft {
    id?: string
    email: string
    first_name: string
    last_name: string
    judge_id: string
}

export interface CompetitionCriteriaDraft {
    id?: string
    name: string
    max_score: number
    position: number
    criteria_id: string
    judge_id: string | null
}

export interface CompetitionScheduleDraft {
    id?: string
    name: string
    start_date: string
    end_date: string
}