package ru.yandex.practicum.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "scenario_actions")
public class ScenarioAction {


    @Builder.Default
    @EmbeddedId
    private ScenarioActionId id = new ScenarioActionId();


    @MapsId("scenarioId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;


    @MapsId("sensorId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    @MapsId("actionId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "action_id")
    private Action action;
}
