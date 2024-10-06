package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.Objects;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "monitoring_system")
public class ScopeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(columnDefinition = "VARCHAR(255)")
    private String description;

    private Date date;
    @ManyToOne
    @JoinColumn(name = "monitoring_system_id")
    private MonitoringSystemEntity monitoringSystemEntity;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "scopeEntity")
    private Set<ChartEntity> chartEntitySet;

    @Override
    public String toString() {
        return "ScopeEntity{" +
                "number=" + id +
                ", description='" + description + '\'' +
                ", date=" + date +
                ", monitoringSystemEntity=" + Objects.requireNonNullElse(monitoringSystemEntity.getId(), " ") +
                '}';
    }
}
