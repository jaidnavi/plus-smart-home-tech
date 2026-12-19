package ru.yandex.practicum.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class KafkaConsumerSettings {
    private String groupId;
    private String clientId;
    private String keyDeserializer;
    private String valueDeserializer;
    private boolean autoCommit;
    private String autoOffsetReset = "earliest";
    private long attemptTimeout;
}