package ru.yandex.practicum.handler.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.sensor.MotionSensorEvent;
import ru.yandex.practicum.model.sensor.SensorEvent;

import java.time.Instant;

@Component
public class MotionSensorHandler implements SensorHandler {
    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.MOTION_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        MotionSensorEvent motionSensorEvent = new MotionSensorEvent();
        motionSensorEvent.setId(event.getId());
        motionSensorEvent.setHubId(event.getHubId());
        motionSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        motionSensorEvent.setMotion(event.getMotionSensor().getMotion());
        motionSensorEvent.setLinkQuality(event.getMotionSensor().getLinkQuality());
        motionSensorEvent.setVoltage(event.getMotionSensor().getVoltage());
        return motionSensorEvent;
    }
}
