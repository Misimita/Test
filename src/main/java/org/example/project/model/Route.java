package org.example.project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "routes")
@Getter
@Setter
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "from_id")
    private Location fromLocation;

    @ManyToOne
    @JoinColumn(name = "to_id")
    private Location toLocation;

    private Integer distanceKm;
}