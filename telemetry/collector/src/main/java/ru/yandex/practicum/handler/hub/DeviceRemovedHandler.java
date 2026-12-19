package ru.yandex.practicum.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.hub.DeviceRemovedEvent;
import ru.yandex.practicum.model.hub.HubEvent;

import java.time.Instant;

@Component
public class DeviceRemovedHandler implements HubHandler {
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.DEVICE_REMOVED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        DeviceRemovedEvent deviceRemovedEvent = new DeviceRemovedEvent();
        deviceRemovedEvent.setHubId(event.getHubId());
        deviceRemovedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        deviceRemovedEvent.setId(event.getDeviceAdded().getId());
        return deviceRemovedEvent;
    }
}
