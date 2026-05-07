package org.example.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "buses")
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Biển số xe không được để trống")
    @Column(name = "license_plate", nullable = false)
    private String licensePlate;

    @NotBlank(message = "Loại xe không được để trống")
    @Column(name = "bus_type", nullable = false)
    private String busType;

    @NotNull
    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    private String brand;
    private String driverName;

    public Bus(String licensePlate, String busType, Integer totalSeats, String brand, String driverName) {
        this.licensePlate = licensePlate;
        this.busType = busType;
        this.totalSeats = totalSeats;
        this.brand = brand;
        this.driverName = driverName;
    }

    public Bus() {

    }
}