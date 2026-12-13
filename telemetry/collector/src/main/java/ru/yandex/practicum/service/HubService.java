package ru.yandex.practicum.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.model.hub.HubEvent;

@Service
@AllArgsConstructor
@Slf4j
public class HubService {
    private final KafkaProducerService kafkaProducerService;

    public void addHubEvent(HubEvent hubEvent) {
        log.info("Получено новое событие от хаба: {}", hubEvent.toString());
        kafkaProducerService.sendHubEvent(hubEvent);
    }
}
