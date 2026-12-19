package ru.yandex.practicum.handler.hub;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.kafka.telemetry.event.DeviceActionAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioConditionAvro;
import ru.yandex.practicum.mapper.DeviceActionAvroMap;
import ru.yandex.practicum.mapper.ScenarioConditionAvroMap;
import ru.yandex.practicum.model.*;
import ru.yandex.practicum.repository.ActionRepository;
import ru.yandex.practicum.repository.ConditionRepository;
import ru.yandex.practicum.repository.ScenarioRepository;
import ru.yandex.practicum.repository.SensorRepository;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScenarioAddedEventHandler implements HubEventHandler {
    private final ScenarioRepository scenarioRepository;
    private final SensorRepository sensorRepository;
    private final ActionRepository actionRepository;
    private final ConditionRepository conditionRepository;

    @Override
    public String getEventType() {
        return ScenarioAddedEventAvro.class.getName();
    }

    @Transactional
    @Override
    public void handle(HubEventAvro hubEvent) {
        ScenarioAddedEventAvro scenarioEvent = (ScenarioAddedEventAvro) hubEvent.getPayload();
        String hubId = hubEvent.getHubId();
        validateSensors(scenarioEvent.getConditions(), scenarioEvent.getActions(), hubId);

        Scenario scenario = scenarioRepository.findByHubIdAndName(hubId, scenarioEvent.getName())
                .orElseGet(() -> {
                    Scenario newScenario = new Scenario();
                    newScenario.setHubId(hubId);
                    newScenario.setName(scenarioEvent.getName());
                    return scenarioRepository.save(newScenario);
                });

        // Запоминаем ID старых условий и действий для последующей очистки таблиц
        List<Long> oldConditionIds = scenario.getConditions().stream()
                .map(sc -> sc.getCondition().getId())
                .toList();
        List<Long> oldActionIds = scenario.getActions().stream()
                .map(sa -> sa.getAction().getId())
                .toList();

        // Очищаем коллекции и принудительно сбрасываем DELETE в БД до вставки новых связей
        if (!scenario.getConditions().isEmpty() || !scenario.getActions().isEmpty()) {
            scenario.getConditions().clear();
            scenario.getActions().clear();
            scenarioRepository.flush();
        }

        List<ScenarioCondition> conditions = scenarioEvent.getConditions().stream()
                .map(condAvro -> {
                    Condition savedCondition = conditionRepository.save(ScenarioConditionAvroMap.toCondition(condAvro));
                    ScenarioConditionId id = new ScenarioConditionId();
                    id.setScenarioId(scenario.getId());
                    id.setSensorId(condAvro.getSensorId());
                    id.setConditionId(savedCondition.getId());

                    return ScenarioCondition.builder()
                            .id(id)
                            .scenario(scenario)
                            .sensor(sensorRepository.getReferenceById(condAvro.getSensorId()))
                            .condition(savedCondition)
                            .build();
                })
                .toList();

        List<ScenarioAction> actions = scenarioEvent.getActions().stream()
                .map(actAvro -> {
                    Action savedAction = actionRepository.save(DeviceActionAvroMap.toAction(actAvro));
                    ScenarioActionId id = new ScenarioActionId();
                    id.setScenarioId(scenario.getId());
                    id.setSensorId(actAvro.getSensorId());
                    id.setActionId(savedAction.getId());

                    return ScenarioAction.builder()
                            .id(id)
                            .scenario(scenario)
                            .sensor(sensorRepository.getReferenceById(actAvro.getSensorId()))
                            .action(savedAction)
                            .build();
                })
                .toList();

        scenario.getConditions().addAll(conditions);
        scenario.getActions().addAll(actions);

        scenarioRepository.save(scenario);

        // Удаляем старые неиспользуемые записи из таблиц conditions и actions
        if (!oldConditionIds.isEmpty()) {
            conditionRepository.deleteAllById(oldConditionIds);
        }
        if (!oldActionIds.isEmpty()) {
            actionRepository.deleteAllById(oldActionIds);
        }

        log.info("Scenario saved: {}", scenario.getName());
    }

    private void validateSensors(Collection<ScenarioConditionAvro> conditions, Collection<DeviceActionAvro> actions, String hubId) {
        List<String> conditionSensorIds = getConditionSensorIds(conditions);
        List<String> actionSensorIds = getActionSensorIds(actions);

        if (!sensorRepository.existsByIdInAndHubId(conditionSensorIds, hubId)) {
            throw new NotFoundException("Sensors for scenario conditions not found");
        }
        if (!sensorRepository.existsByIdInAndHubId(actionSensorIds, hubId)) {
            throw new NotFoundException("Sensors for scenario actions not found");
        }
    }

    private List<String> getConditionSensorIds(Collection<ScenarioConditionAvro> conditions) {
        return conditions.stream().map(ScenarioConditionAvro::getSensorId).collect(Collectors.toList());
    }

    private List<String> getActionSensorIds(Collection<DeviceActionAvro> actions) {
        return actions.stream().map(DeviceActionAvro::getSensorId).collect(Collectors.toList());
    }
}