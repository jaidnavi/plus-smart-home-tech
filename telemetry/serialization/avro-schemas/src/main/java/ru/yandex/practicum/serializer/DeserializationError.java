package ru.yandex.practicum.serializer;

public class DeserializationError extends RuntimeException {
    public DeserializationError(String message, Throwable cause) {
        super(message, cause);
    }
}
