CREATE TABLE paired_runs (
    id UUID PRIMARY KEY,
    first_participant_id UUID NOT NULL,
    second_participant_id UUID,
    win_participant_id UUID,
    CONSTRAINT fk_paired_runs_competition_participants_first FOREIGN KEY (first_participant_id) REFERENCES competition_participants(id),
    CONSTRAINT fk_paired_runs_competition_participants_second FOREIGN KEY (second_participant_id) REFERENCES competition_participants(id),
    CONSTRAINT fk_paired_runs_competition_participants_win FOREIGN KEY (win_participant_id) REFERENCES competition_participants(id)
);

CREATE TABLE paired_votes (
    id UUID PRIMARY KEY,
    paired_run_id UUID NOT NULL,
    competition_judge_id UUID NOT NULL,
    winner_participant_id UUID NOT NULL,
    CONSTRAINT fk_paired_votes_paired_runs FOREIGN KEY (paired_run_id) REFERENCES paired_runs(id),
    CONSTRAINT fk_paired_votes_competition_judges FOREIGN KEY (competition_judge_id) REFERENCES competition_judges(id),
    CONSTRAINT fk_paired_votes_competition_participants FOREIGN KEY (winner_participant_id) REFERENCES competition_participants(id)
);
