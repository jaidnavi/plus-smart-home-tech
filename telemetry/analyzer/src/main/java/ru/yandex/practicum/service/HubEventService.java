package ru.yandex.practicum.service;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.grpc.telemetry.hubrouter.HubRouterControllerGrpc;
import ru.yandex.practicum.handler.hub.HubEventHandler;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.mapper.DeviceActionRequestMap;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.model.ScenarioAction;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HubEventService {

    @GrpcClient("hub-router")
    private HubRouterControllerGrpc.HubRouterControllerBlockingStub hubRouterClient;

    private final Map<String, HubEventHandler> hubEventHandlers;

    public HubEventService(Set<HubEventHandler> hubEventHandlers) {
        this.hubEventHandlers = hubEventHandlers.stream()
                .collect(Collectors.toMap(
                        HubEventHandler::getEventType,
                        Function.identity()
                ));
    }

    public void process(HubEventAvro hubEvent) {
        if (hubEvent == null || hubEvent.getPayload() == null) {
            log.warn("Получено пустое событие хаба");
            return;
        }

        String eventType = hubEvent.getPayload().getClass().getName();
        HubEventHandler handler = hubEventHandlers.get(eventType);
        if (handler == null) {
            throw new IllegalArgumentException("Не удалось найти обработчик для события типа: " + eventType);
        }

        log.debug("Обработка события {} с помощью обработчика {}", eventType, handler.getClass().getSimpleName());
        handler.handle(hubEvent);
    }

    public void sendActionsByScenario(Scenario scenario) {
        if (scenario == null || scenario.getActions() == null || scenario.getActions().isEmpty()) {
            return;
        }

        String hubId = scenario.getHubId();
        String scenarioName = scenario.getName();
        log.info("Отправка сценария '{}' (хаб {}) с {} действиями", scenarioName, hubId, scenario.getActions().size());

        for (ScenarioAction scenarioAction : scenario.getActions()) {
            DeviceActionRequest request = DeviceActionRequestMap.fromScenarioAction(
                    hubId,
                    scenarioName,
                    scenarioAction
            );

            try {
                hubRouterClient.handleDeviceAction(request);
                log.debug("Действие отправлено: {}", request);
            } catch (StatusRuntimeException e) {
                log.error("Ошибка gRPC при отправке действия {} для сценария '{}': {}",
                        scenarioAction.getAction().getId(), scenarioName, e.getStatus(), e);
            }
        }
    }
}