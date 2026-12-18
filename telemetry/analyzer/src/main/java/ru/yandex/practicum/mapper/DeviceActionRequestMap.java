package ru.yandex.practicum.mapper;

import com.google.protobuf.Timestamp;
import ru.yandex.practicum.grpc.telemetry.event.ActionTypeProto;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionProto;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.model.Action;
import ru.yandex.practicum.model.ScenarioAction;
import ru.yandex.practicum.model.Sensor;

import java.time.Instant;

public class DeviceActionRequestMap {

    public static DeviceActionRequest fromScenarioAction(String hubId, String scenarioName, ScenarioAction scenarioAction) {
        Action action = scenarioAction.getAction();
        Sensor sensor = scenarioAction.getSensor();
        DeviceActionProto deviceActionProto = DeviceActionProto.newBuilder()
                                                                    .setSensorId(sensor.getId())
                                                                    .setType(ActionTypeProto.valueOf(action.getType().name()))
                                                                    .setValue(action.getValue() != null ? action.getValue() : 0)
                                                                    .build();

        return DeviceActionRequest.newBuilder()
                                    .setHubId(hubId)
                                    .setScenarioName(scenarioName)
                                    .setAction(deviceActionProto)
                                    .setTimestamp(Timestamp.newBuilder()
                                            .setSeconds(Instant.now().getEpochSecond())
                                            .build())
                                    .build();
    }
}
