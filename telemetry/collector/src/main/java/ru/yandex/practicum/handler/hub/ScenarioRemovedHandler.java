package ru.yandex.practicum.handler.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.hub.HubEvent;
import ru.yandex.practicum.model.hub.ScenarioRemovedEvent;

import java.time.Instant;

@Component
public class ScenarioRemovedHandler implements HubHandler {
    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.SCENARIO_REMOVED;
    }

    @Override
    public HubEvent handle(HubEventProto event) {
        ScenarioRemovedEvent scenarioRemovedEvent = new ScenarioRemovedEvent();
        scenarioRemovedEvent.setHubId(event.getHubId());
        scenarioRemovedEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(), event.getTimestamp().getNanos()));
        scenarioRemovedEvent.setName(event.getScenarioRemoved().getName());
        return scenarioRemovedEvent;
    }
}
