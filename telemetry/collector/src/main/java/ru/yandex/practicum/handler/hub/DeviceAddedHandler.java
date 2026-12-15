package ru.yandex.practicum.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.hub.DeviceAddedEvent;
import ru.yandex.practicum.model.hub.DeviceType;
import ru.yandex.practicum.model.hub.HubEvent;

import java.time.Instant;

@Component
public class DeviceAddedHandler implements HubHandler {
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.DEVICE_ADDED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        DeviceAddedEvent deviceAddedEvent = new DeviceAddedEvent();
        deviceAddedEvent.setHubId(event.getHubId());
        deviceAddedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        deviceAddedEvent.setId(event.getDeviceAdded().getId());
        deviceAddedEvent.setDeviceType(DeviceType.valueOf(event.getDeviceAdded().getType().name()));
        return deviceAddedEvent;
    }
}
