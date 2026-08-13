CREATE TABLE qualifications (
    id UUID PRIMARY KEY,
    competition_id UUID NOT NULL,
    competition_participant_id UUID NOT NULL,
    CONSTRAINT fk_qualifications_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_qualifications_competition_participants FOREIGN KEY (competition_participant_id) REFERENCES competition_participants(id) ON DELETE CASCADE
);

CREATE TABLE qualification_runs (
    id UUID PRIMARY KEY,
    run_number INTEGER NOT NULL,
    qualification_id UUID NOT NULL,
    CONSTRAINT fk_qualification_runs_qualifications FOREIGN KEY (qualification_id) REFERENCES qualifications(id) ON DELETE CASCADE
);

CREATE TABLE qualification_scores (
    id UUID PRIMARY KEY,
    qualification_run_id UUID NOT NULL,
    competition_criteria_id UUID NOT NULL,
    score INTEGER NOT NULL,
    CONSTRAINT fk_qualification_scores_qualification_runs FOREIGN KEY (qualification_run_id) REFERENCES qualification_runs(id) ON DELETE CASCADE,
    CONSTRAINT fk_qualification_scores_competition_criteria FOREIGN KEY (competition_criteria_id) REFERENCES competition_criteria(id) ON DELETE CASCADE
);

CREATE TABLE qualification_states (
    id UUID PRIMARY KEY,
    competition_id UUID NOT NULL UNIQUE,
    current_qualification_id UUID NOT NULL UNIQUE,
    current_run_number INTEGER NOT NULL,
    CONSTRAINT fk_qualification_states_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_qualification_states_qualifications FOREIGN KEY (current_qualification_id) REFERENCES qualifications(id) ON DELETE CASCADE
);