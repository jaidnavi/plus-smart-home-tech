package ru.yandex.practicum.controller;

import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.yandex.practicum.handler.hub.HubHandler;
import ru.yandex.practicum.handler.sensor.SensorHandler;
import ru.yandex.practicum.grpc.telemetry.collector.CollectorControllerGrpc;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.hub.HubEvent;
import ru.yandex.practicum.model.sensor.SensorEvent;
import ru.yandex.practicum.service.SensorService;
import ru.yandex.practicum.service.HubService;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
public class EventGRPCController extends CollectorControllerGrpc.CollectorControllerImplBase {

    private final Map<SensorEventProto.PayloadCase, SensorHandler> sensorEventHandlerMap;
    private final Map<HubEventProto.PayloadCase, HubHandler> hubEventHandlerMap;
    private final SensorService sensorService;
    private final HubService hubService;

    public EventGRPCController(Set<SensorHandler> sensorHandlers, Set<HubHandler> hubHandlers, SensorService sensorService, HubService hubService) {
        this.sensorEventHandlerMap = sensorHandlers.stream().collect(Collectors.toMap(SensorHandler::getMessageType, Function.identity()));
        this.hubEventHandlerMap = hubHandlers.stream().collect(Collectors.toMap(HubHandler::getMessageType, Function.identity()));
        this.sensorService = sensorService;
        this.hubService = hubService;
    }

    @Override
    public void collectSensorEvent(SensorEventProto request, StreamObserver<Empty> responseObserver) {
        try {
            if (sensorEventHandlerMap.containsKey(request.getPayloadCase())) {
                SensorEvent sensorEvent = sensorEventHandlerMap.get(request.getPayloadCase()).handle(request);
                sensorService.addSensorEvent(sensorEvent);
            } else {
                throw new IllegalArgumentException("Не могу найти обработчик для события " + request.getPayloadCase());
            }
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(new StatusRuntimeException(Status.fromThrowable(e)));
        }
    }

    @Override
    public void collectHubEvent(HubEventProto request, StreamObserver<Empty> responseObserver) {
        try {
            if (hubEventHandlerMap.containsKey(request.getPayloadCase())) {
                HubEvent hubEvent = hubEventHandlerMap.get(request.getPayloadCase()).handle(request);
                hubService.addHubEvent(hubEvent);
            } else {
                throw new IllegalArgumentException("Не могу найти обработчик для события " + request.getPayloadCase());
            }
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(new StatusRuntimeException(Status.fromThrowable(e)));
        }
    }

}
