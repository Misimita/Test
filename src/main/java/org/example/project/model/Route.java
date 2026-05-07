package org.example.project.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "routes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "from_id", nullable = false)
    private Location fromLocation;

    @ManyToOne
    @JoinColumn(name = "to_id", nullable = false)
    private Location toLocation;

    private Integer distanceKm;

    public Route(Location fromLocation, Location toLocation, Integer distanceKm) {
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.distanceKm = distanceKm;
    }
}