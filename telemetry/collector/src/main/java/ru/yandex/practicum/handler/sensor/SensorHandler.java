package ru.yandex.practicum.handler.sensor;


import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.sensor.SensorEvent;

public interface SensorHandler {
    SensorEventProto.PayloadCase getMessageType();

    SensorEvent handle(SensorEventProto event);
}