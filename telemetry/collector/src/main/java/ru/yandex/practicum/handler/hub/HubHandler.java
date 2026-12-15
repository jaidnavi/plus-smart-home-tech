package ru.yandex.practicum.handler.hub;


import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.hub.HubEvent;

public interface HubHandler {
    HubEventProto.PayloadCase getMessageType();

    HubEvent handle(HubEventProto event);
}