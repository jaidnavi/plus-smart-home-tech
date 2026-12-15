package ru.yandex.practicum.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.sensor.ClimateSensorEvent;
import ru.yandex.practicum.model.sensor.SensorEvent;

import java.time.Instant;

@Component
public class ClimateSensorHandler implements SensorHandler {
    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.CLIMATE_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        ClimateSensorEvent climateSensorEvent = new ClimateSensorEvent();
        climateSensorEvent.setId(event.getId());
        climateSensorEvent.setHubId(event.getHubId());
        climateSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        climateSensorEvent.setTemperatureC(event.getClimateSensor().getTemperatureC());
        climateSensorEvent.setHumidity(event.getClimateSensor().getHumidity());
        climateSensorEvent.setCo2Level(event.getClimateSensor().getCo2Level());
        return climateSensorEvent;
    }
}
