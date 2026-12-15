package ru.yandex.practicum.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.model.hub.HubEvent;
import ru.yandex.practicum.model.sensor.SensorEvent;
import ru.yandex.practicum.service.HubService;
import ru.yandex.practicum.service.SensorService;


@Slf4j
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventsController {
    private final HubService hubService;
    private final SensorService sensorService;

    @PostMapping("/sensors")
    @ResponseStatus(HttpStatus.OK)
    public void AddSensorEvent(@Valid @RequestBody SensorEvent sensorEvent) {
        sensorService.addSensorEvent(sensorEvent);
    }

    @PostMapping("/hubs")
    @ResponseStatus(HttpStatus.OK)
    public void AddHubEvent(@Valid @RequestBody HubEvent hubEvent) {
        hubService.addHubEvent(hubEvent);
    }
}
