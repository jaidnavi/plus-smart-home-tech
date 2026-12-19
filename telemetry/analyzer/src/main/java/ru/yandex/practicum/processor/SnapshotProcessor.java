package ru.yandex.practicum.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.config.KafkaConsumerProperties;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.service.AnalyzerService;
import ru.yandex.practicum.service.HubEventService;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SnapshotProcessor implements Runnable {
    private final Consumer<String, SensorsSnapshotAvro> consumer;
    private final KafkaConsumerProperties kafkaConsumerProperties;
    private final Map<TopicPartition, OffsetAndMetadata> currentOffsets = new HashMap<>();
    private final AnalyzerService analyzerService;
    private final HubEventService hubEventService;

    @Override
    public void run() {
        Runtime.getRuntime().addShutdownHook(new Thread(consumer::wakeup));
        try {
            consumer.subscribe(List.of(kafkaConsumerProperties.getSensorSnapshotsTopic()));
            while (true) {
                ConsumerRecords<String, SensorsSnapshotAvro> records = consumer
                        .poll(Duration.ofMillis(kafkaConsumerProperties
                                .getSnapshotConsumer().getAttemptTimeout()));
                int count = 0;
                for (ConsumerRecord<String, SensorsSnapshotAvro> record : records) {
                    try {
                        handleRecord(record);
                        manageOffsets(record, count, consumer);
                        count++;
                    } catch (Exception e) {
                        log.error("Ошибка во время обработки снимка состояния ", e);
                    }
                }
                if (!currentOffsets.isEmpty()) {
                    consumer.commitAsync(currentOffsets, (offsets, exception) -> {
                        if (exception != null) {
                            log.warn("Ошибка во время фиксации оффсетов: {}", offsets, exception);
                        }
                    });
                }
            }

        } catch (WakeupException ignores) {
            // игнорируем - закрываем консьюмер в блоке finally
        } catch (Exception e) {
            log.error("Ошибка во время обработки снимка состояния ", e);
        } finally {
            try {
                if (!currentOffsets.isEmpty()) {
                    consumer.commitSync(currentOffsets);
                }
            } finally {
                log.info("Закрываем консьюмер");
                consumer.close();
            }
        }
    }

    private void handleRecord(ConsumerRecord<String, SensorsSnapshotAvro> consumerRecord) {
        log.debug("analyzer handleRecord {}", consumerRecord.value());
        List<Scenario> scenarios = analyzerService.getScenariosBySnapshot(consumerRecord.value());
        log.debug("==> found scenarios for execute {}", scenarios.size());
        for (Scenario scenario : scenarios) {
            hubEventService.sendActionsByScenario(scenario);
        }
    }

    private void manageOffsets(ConsumerRecord<String, SensorsSnapshotAvro> consumerRecord,
                               int count,
                               Consumer<String, SensorsSnapshotAvro> consumer) {
        currentOffsets.put(
                new TopicPartition(consumerRecord.topic(), consumerRecord.partition()),
                new OffsetAndMetadata(consumerRecord.offset() + 1)
        );

        if (count % 10 == 0) {
            consumer.commitAsync(currentOffsets, (offsets, exception) -> {
                if (exception != null) {
                    log.warn("Ошибка во время фиксации оффсетов: {}", offsets, exception);
                }
            });
        }
    }
}