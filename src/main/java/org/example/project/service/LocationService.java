package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.model.Location;
import org.example.project.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor

public class LocationService {

    private final LocationRepository locationRepository;

    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }
}