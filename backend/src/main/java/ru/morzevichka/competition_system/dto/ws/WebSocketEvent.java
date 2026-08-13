package ru.morzevichka.competition_system.dto.ws;

public record WebSocketEvent<T>(
        String type,
        T data
){
}
