package ru.yandex.practicum.mapper;

import ru.yandex.practicum.kafka.telemetry.event.ScenarioConditionAvro;
import ru.yandex.practicum.model.Condition;
import ru.yandex.practicum.model.ConditionOperation;
import ru.yandex.practicum.model.ConditionType;
import ru.yandex.practicum.model.Sensor;

public class ScenarioConditionAvroMap {

    public static Sensor toSensor(ScenarioConditionAvro scenarioConditionAvro, String hubId) {
        return Sensor.builder()
                .id(scenarioConditionAvro.getSensorId())
                .hubId(hubId)
                .build();
    }

    public static Condition toCondition(ScenarioConditionAvro scenarioConditionAvro) {
        return Condition.builder()
                .type(ConditionType.valueOf(scenarioConditionAvro.getType().name()))
                .operation(ConditionOperation.valueOf(scenarioConditionAvro.getOperation().name()))
                .value(getIntegerFromAvroValue(scenarioConditionAvro.getValue()))
                .build();
    }

    private static Integer getIntegerFromAvroValue(Object value) {
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof Boolean) {
            return (Boolean) value ? 1 : 0;
        }
        return null;
    }
}
