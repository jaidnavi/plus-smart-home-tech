package ru.yandex.practicum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

/**
 * Модель данных сенсора
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "sensors")
public class Sensor {
    /**
     * Идентификатор сенсора
     */
    @Id
    private String id;

    /**
     * Идентификатор хаба к которому подключен сенсор
     */
    @Column(name = "hub_id", nullable = false)
    private String hubId;
}
