package org.example.project.controller;

import org.example.project.model.Bus;
import org.example.project.service.BusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping("/buses")
    public String listBuses(Model model) {
        model.addAttribute("buses", busService.getAllBuses());
        model.addAttribute("bus", new Bus());
        return "admin/bus-list";
    }

    @PostMapping("/buses")
    public String createBus(@ModelAttribute Bus bus) {
        busService.saveBus(bus);
        return "redirect:/admin/buses";
    }

    @GetMapping("/buses/edit/{id}")
    public String editBus(@PathVariable Integer id, Model model) {
        Bus bus = busService.getBusById(id);
        model.addAttribute("bus", bus != null ? bus : new Bus());
        model.addAttribute("buses", busService.getAllBuses());
        return "admin/bus-list";
    }

    @GetMapping("/buses/delete/{id}")
    public String deleteBus(@PathVariable Integer id) {
        busService.deleteBus(id);
        return "redirect:/admin/buses";
    }
}