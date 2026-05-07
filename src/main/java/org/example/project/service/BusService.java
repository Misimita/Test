package org.example.project.service;

import org.example.project.model.Bus;
import org.example.project.repository.BusRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusService {

    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public void saveBus(Bus bus) {
        busRepository.save(bus);
    }

    public Bus getBusById(Integer id) {
        Optional<Bus> bus = busRepository.findById(id);
        return bus.orElse(null);
    }

    public void deleteBus(Integer id) {
        busRepository.deleteById(id);
    }
}