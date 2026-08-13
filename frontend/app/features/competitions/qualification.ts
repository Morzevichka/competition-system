import type { CompetitionJudge, CompetitionParticipant } from "./competition"

export interface Qualification {
    id: string
    participant: QualificationParticipant
    runs: QualificationRun[]
}

export interface QualificationParticipant {
    position: number
    group_number: number
    first_name: string
    last_name: string
}

export interface QualificationRun {
    run_number: number
    scores: QualificationScore[]
}

export interface QualificationScore {
    id: string
    name: string
    max_score: number
    score: number
}

export interface JudgeQualification {
    id: string
    judge_id: string
    participant: CompetitionParticipant
    runs: JudgeQualificationRun[]
}

export interface JudgeQualificationParticipant {
    position: number
    group_number: number
    first_name: string
    last_name: string
    car: string
}

export interface JudgeQualificationRun {
    run_number: number
    scores: JudgeQualificationScore[]
}

export interface JudgeQualificationScore {
    id: string
    name: string
    max_score: number
    score: number
    judge: CompetitionJudge
}

export interface QualificationState {
    competition_id: string
    qualification_id: string
    run_number: number
}