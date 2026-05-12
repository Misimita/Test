package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.model.Route;
import org.example.project.repository.RouteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

}