CREATE TABLE competitions (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    slug VARCHAR(255) NOT NULL UNIQUE,
    date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL
);

CREATE TABLE competition_schedules (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP,
    competition_id UUID NOT NULL,
    CONSTRAINT fk_competition_schedules_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE
);

CREATE TABLE competition_participants (
    id UUID PRIMARY KEY,
    group_number INTEGER,
    position INTEGER NOT NULL,
    game_number INTEGER NOT NULL,
    competition_id UUID NOT NULL,
    pilot_id UUID NOT NULL,
    car_id UUID,
    CONSTRAINT fk_competition_participants_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_competition_participants_pilots FOREIGN KEY (pilot_id) REFERENCES pilots(id),
    CONSTRAINT fk_competition_participants_cars FOREIGN KEY (car_id) REFERENCES cars(id)
);

CREATE TABLE competition_judges (
    id UUID PRIMARY KEY,
    competition_id UUID NOT NULL,
    judge_id UUID NOT NULL,
    CONSTRAINT fk_competition_judges_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_competition_judges_users FOREIGN KEY (judge_id) REFERENCES users(id)
);

CREATE TABLE competition_criteria (
    id UUID PRIMARY KEY,
    max_score INTEGER NOT NULL,
    position INTEGER NOT NULL,
    competition_id UUID NOT NULL,
    criteria_id UUID NOT NULL,
    competition_judge_id UUID NOT NULL,
    CONSTRAINT fk_competition_criteria_competitions FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_competition_criteria_criteria FOREIGN KEY (criteria_id) REFERENCES criteria(id),
    CONSTRAINT fk_competition_criteria_competition_judges FOREIGN KEY (competition_judge_id) REFERENCES competition_judges(id)
);
