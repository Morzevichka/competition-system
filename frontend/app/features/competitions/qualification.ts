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
    name: string
    max_score: number
    score: number
}