package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Setter
@Getter
@ToString
@Entity
@Table(name = "measurement")
public class MeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private float mean;

    private float trueRMS;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "measurementEntity")
    private Set<RecordEntity> recordEntitySet;

    @ManyToOne
    @JoinColumn(name = "scope_id")
    private ScopeEntity scopeEntity;

}
