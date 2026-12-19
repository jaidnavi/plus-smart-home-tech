package ru.yandex.practicum.handler.hub;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.repository.ActionRepository;
import ru.yandex.practicum.repository.ConditionRepository;
import ru.yandex.practicum.repository.ScenarioRepository;
import ru.yandex.practicum.repository.SensorRepository;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceRemovedEventHandler implements HubEventHandler {
    private final SensorRepository sensorRepository;
    private final ScenarioRepository scenarioRepository;
    private final ConditionRepository conditionRepository;
    private final ActionRepository actionRepository;

    @Override
    public String getEventType() {
        return DeviceRemovedEventAvro.class.getName();
    }

    @Transactional
    @Override
    public void handle(HubEventAvro hubEvent) {
        String sensorId = ((DeviceRemovedEventAvro) hubEvent.getPayload()).getId();
        String hubId = hubEvent.getHubId();

        List<Scenario> scenarios = scenarioRepository.findByHubId(hubId);
        List<Long> conditionIdsToDelete = new ArrayList<>();
        List<Long> actionIdsToDelete = new ArrayList<>();

        for (Scenario scenario : scenarios) {
            scenario.getConditions().removeIf(sc -> {
                if (sc.getSensor().getId().equals(sensorId)) {
                    conditionIdsToDelete.add(sc.getCondition().getId());
                    return true;
                }
                return false;
            });

            scenario.getActions().removeIf(sa -> {
                if (sa.getSensor().getId().equals(sensorId)) {
                    actionIdsToDelete.add(sa.getAction().getId());
                    return true;
                }
                return false;
            });
        }

        // Принудительно удаляем связки из scenario_conditions и scenario_actions до удаления датчика и условий/действий
        scenarioRepository.flush();

        if (!conditionIdsToDelete.isEmpty()) {
            conditionRepository.deleteAllById(conditionIdsToDelete);
        }
        if (!actionIdsToDelete.isEmpty()) {
            actionRepository.deleteAllById(actionIdsToDelete);
        }

        sensorRepository.deleteByIdAndHubId(sensorId, hubId);
        log.info("Removed sensor {} and its scenario bindings from hub {}", sensorId, hubId);
    }
}