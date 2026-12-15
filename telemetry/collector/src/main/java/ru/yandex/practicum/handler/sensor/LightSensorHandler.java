package ru.yandex.practicum.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.sensor.LightSensorEvent;
import ru.yandex.practicum.model.sensor.SensorEvent;

import java.time.Instant;

@Component
public class LightSensorHandler implements SensorHandler {
    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.LIGHT_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        LightSensorEvent lightSensorEvent = new LightSensorEvent();
        lightSensorEvent.setId(event.getId());
        lightSensorEvent.setHubId(event.getHubId());
        lightSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        lightSensorEvent.setLuminosity(event.getLightSensor().getLuminosity());
        lightSensorEvent.setLinkQuality(event.getLightSensor().getLinkQuality());
        return lightSensorEvent;
    }
}
