package ru.morzevichka.competition_system.dto.competition.create;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateCompetitionScheduleRequest(
        @NotBlank(message = "Название расписания не может быть пустым")
        String name,

        @JsonProperty("start_date")
        @NotNull(message = "Дата начала должна быть не пустой")
        LocalDateTime startDate,

        @JsonProperty("end_date")
        LocalDateTime endDate
) {}
