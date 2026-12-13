package ru.yandex.practicum.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.model.sensor.SensorEvent;

@Service
@AllArgsConstructor
@Slf4j
public class SensorService {
    private final KafkaProducerService kafkaProducerService;

    public void addSensorEvent(SensorEvent sensorEvent) {
        log.info("Получено новое событие от датчика: {}", sensorEvent.toString());
        kafkaProducerService.sendSensorEvent(sensorEvent);
    }
}
