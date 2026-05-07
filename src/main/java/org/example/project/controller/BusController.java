package org.example.project.controller;

import jakarta.validation.Valid;
import org.example.project.model.Bus;
import org.example.project.service.BusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String createBus(@Valid @ModelAttribute("bus") Bus bus,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("buses", busService.getAllBuses());
            model.addAttribute("bus", bus);
            return "admin/bus-list";
        }

        try {
            busService.saveBus(bus);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm xe thành công!");
            return "redirect:/admin/buses";
        } catch (Exception e) {
            model.addAttribute("buses", busService.getAllBuses());
            model.addAttribute("errorMessage", "Có lỗi xảy ra khi thêm xe!");
            return "admin/bus-list";
        }
    }

    @GetMapping("/buses/delete/{id}")
    public String deleteBus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            busService.deleteBus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa xe thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa xe: " + e.getMessage());
        }
        return "redirect:/admin/buses";
    }

    @GetMapping("/buses/{id}")
    @ResponseBody
    public Bus getBusById(@PathVariable Integer id) {
        Bus bus = busService.getBusById(id);
        if (bus == null) {
            throw new RuntimeException("Không tìm thấy xe");
        }
        return bus;
    }

    @PostMapping("/buses/update")
    public String updateBus(@ModelAttribute Bus bus, RedirectAttributes redirectAttributes) {
        try {
            busService.saveBus(bus);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật xe thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cập nhật thất bại: " + e.getMessage());
        }
        return "redirect:/admin/buses";
    }
}