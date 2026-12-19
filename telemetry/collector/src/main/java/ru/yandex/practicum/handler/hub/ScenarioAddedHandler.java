package ru.yandex.practicum.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.grpc.telemetry.event.ScenarioConditionProto;
import ru.yandex.practicum.model.hub.*;

import java.time.Instant;
import java.util.List;

@Component
public class ScenarioAddedHandler implements HubHandler {
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.SCENARIO_ADDED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        ScenarioAddedEvent scenarioAddedEvent = new ScenarioAddedEvent();
        scenarioAddedEvent.setHubId(event.getHubId());
        scenarioAddedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        scenarioAddedEvent.setName(event.getScenarioAdded().getName());

        List<DeviceAction> actions = event.getScenarioAdded().getActionList().stream()
                .map(deviceActionProto -> DeviceAction.builder()
                        .sensorId(deviceActionProto.getSensorId())
                        .type(DeviceActionType.valueOf(deviceActionProto.getType().name()))
                        .value(deviceActionProto.getValue())
                        .build())
                .toList();
        scenarioAddedEvent.setActions(actions);

        List<ScenarioCondition> conditions = event.getScenarioAdded().getConditionList().stream()
                .map(scenarioConditionProto -> ScenarioCondition.builder()
                        .sensorId(scenarioConditionProto.getSensorId())
                        .type(ScenarioConditionType.valueOf(scenarioConditionProto.getType().name()))
                        .operation(ScenarioConditionOperation.valueOf(scenarioConditionProto.getOperation().name()))
                        .value(scenarioConditionProto.getValueCase().equals(ScenarioConditionProto.ValueCase.BOOL_VALUE)
                                ? booleanToInteger(scenarioConditionProto.getBoolValue())
                                : scenarioConditionProto.getIntValue())
                        .build())
                .toList();
        scenarioAddedEvent.setConditions(conditions);

        return scenarioAddedEvent;
    }

    private Integer booleanToInteger(Boolean bool) {
        if (bool == null) return null;
        else return bool.compareTo(Boolean.FALSE);
    }
}
