package ru.yandex.practicum.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.sensor.SensorEvent;
import ru.yandex.practicum.model.sensor.SwitchSensorEvent;

import java.time.Instant;

@Component
public class SwitchSensorHandler implements SensorHandler {

    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.SWITCH_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        SwitchSensorEvent switchSensorEvent = new SwitchSensorEvent();
        switchSensorEvent.setId(event.getId());
        switchSensorEvent.setHubId(event.getHubId());
        switchSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        switchSensorEvent.setState(event.getSwitchSensor().getState());
        return switchSensorEvent;
    }
}