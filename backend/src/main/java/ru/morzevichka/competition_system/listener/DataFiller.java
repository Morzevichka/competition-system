package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.model.Car;
import ru.morzevichka.competition_system.model.Pilot;
import ru.morzevichka.competition_system.model.User;
import ru.morzevichka.competition_system.model.UserRole;
import ru.morzevichka.competition_system.repository.CarRepository;
import ru.morzevichka.competition_system.repository.PilotRepository;
import ru.morzevichka.competition_system.service.UserService;

@Component
@RequiredArgsConstructor
public class DataFiller {

    private final PilotRepository pilotRepository;
    private final CarRepository carRepository;
    private final UserService userService;

//    @EventListener(ApplicationReadyEvent.class)
//    public void fillDB() {
//        fillPilots();
//        fillCars();
//        fillJudges();
//    }

    private void fillPilots() {
        for (int i = 0; i <= 20; i++) {
            String value = String.format("test%d", i);
            Pilot pilot = Pilot.builder()
                    .nickname(value)
                    .firstName(value)
                    .lastName(value)
                    .tgUsername(value)
                    .build();
            pilotRepository.save(pilot);
        }
    }

    private void fillCars() {
        for (int i = 0; i <= 20; i++) {
            String value = String.format("test%d", i);
            Car car = Car.builder()
                    .name(value)
                    .build();

            carRepository.save(car);
        }
    }

    private void fillJudges() {
        for (int i = 0; i <= 5; i++) {
            String value = String.format("test%d", i);
            User user = userService.create(
                    value + "@" + value + ".com",
                    value,
                    value,
                    value,
                    "123123123",
                    UserRole.JUDGE
            );
        }
    }
}
