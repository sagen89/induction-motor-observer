package org.observer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "diagnosable_electrical_machine")
public class DiagnosableElectricalMachineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('INDUCTION', 'SYNCHRONOUS', 'BRUSHED', 'BRUSHLESS') not null")
    private ElectricMachineType type;

    @Size(min = 1, message = "serial number cannot be null")
    @Column(columnDefinition = "VARCHAR(255)")
    private String serialNumber;

//    @NotNull(message = "power value cannot be null")
    private Double power;

//    @Size(min = 1, message = "current values cannot be zero")
    @Column(columnDefinition = "VARCHAR(255)")
    private String currents;

//    @Size(min = 1, message = "RPM values cannot be zero")
    @Column(columnDefinition = "VARCHAR(255)")
    private String RPM;

}
