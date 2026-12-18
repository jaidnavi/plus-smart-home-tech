package ru.yandex.practicum.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.handler.sensor.SensorEventHandler;
import ru.yandex.practicum.kafka.telemetry.event.SensorStateAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;
import ru.yandex.practicum.model.Condition;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.model.ScenarioCondition;
import ru.yandex.practicum.repository.ScenarioRepository;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AnalyzerService {
    private final ScenarioRepository scenarioRepository;
    private final Map<String, SensorEventHandler> sensorEventHandlers;

    public AnalyzerService(ScenarioRepository scenarioRepository,
                           Set<SensorEventHandler> sensorEventHandlers) {
        this.scenarioRepository = scenarioRepository;
        this.sensorEventHandlers = sensorEventHandlers.stream()
                .collect(Collectors.toMap(
                        SensorEventHandler::getSensorType,
                        Function.identity()
                ));
    }

    @Transactional(readOnly = true)
    public List<Scenario> getScenariosBySnapshot(SensorsSnapshotAvro sensorsSnapshotAvro) {
        if (sensorsSnapshotAvro == null) {
            log.warn("SensorsSnapshotAvro is null");
            return List.of();
        }

        List<Scenario> scenarios = scenarioRepository.findByHubId(sensorsSnapshotAvro.getHubId());
        Map<String, SensorStateAvro> sensorStates = sensorsSnapshotAvro.getSensorsState();
        log.debug("Found {} scenarios for hub {}", scenarios.size(), sensorsSnapshotAvro.getHubId());

        return scenarios.stream()
                .filter(scenario -> checkConditions(scenario.getConditions(), sensorStates))
                .toList();
    }

    private boolean checkConditions(List<ScenarioCondition> scenarioConditions, Map<String, SensorStateAvro> sensorStates) {
        if (scenarioConditions == null || scenarioConditions.isEmpty()) {
            return true;
        }

        if (sensorStates == null || sensorStates.isEmpty()) {
            log.warn("Sensor states are null or empty");
            return false;
        }

        return scenarioConditions.stream()
                .allMatch(sc -> checkCondition(
                        sc.getCondition(),
                        sensorStates.get(sc.getSensor().getId())
                ));
    }

    private boolean checkCondition(Condition condition, SensorStateAvro sensorStateAvro) {
        if (condition == null || sensorStateAvro == null || sensorStateAvro.getData() == null) {
            log.debug("Condition or sensor state data is null: condition={}, state={}", condition, sensorStateAvro);
            return false;
        }

        String type = sensorStateAvro.getData().getClass().getName();
        SensorEventHandler handler = sensorEventHandlers.get(type);
        if (handler == null) {
            log.error("No handler found for sensor type: {}", type);
            throw new IllegalArgumentException("Не могу найти обработчик для сенсора " + type);
        }

        Integer value = handler.getSensorValue(condition.getType(), sensorStateAvro);
        if (value == null || condition.getValue() == null) {
            log.debug("Sensor value or condition target value is null for condition: {}", condition);
            return false;
        }

        log.debug("Checking condition {}: target={}, actual={}", condition.getType(), condition.getValue(), value);
        return switch (condition.getOperation()) {
            case LOWER_THAN -> value < condition.getValue();
            case EQUALS -> value.equals(condition.getValue());
            case GREATER_THAN -> value > condition.getValue();
        };
    }
}