package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "chart")
public class ChartEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "chartEntity")
    private Set<RecordEntity> recordEntitySet;

    @ManyToOne
    @JoinColumn(name = "scope_id")
    private ScopeEntity scopeEntity;

    @Override
    public String toString() {
        return "ChartEntity{" +
                "number=" + id +
                ", scopeEntity=" + Objects.requireNonNullElse(scopeEntity.getId(), " ") +
                '}';
    }
}
