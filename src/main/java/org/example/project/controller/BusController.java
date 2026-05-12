package org.example.project.controller;

import jakarta.validation.Valid;
import org.example.project.dto.TicketStatus;
import org.example.project.model.Bus;
import org.example.project.repository.TicketRepository;
import org.example.project.service.BusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class BusController {

    private final BusService busService;
    private final TicketRepository ticketRepository;

    public BusController(BusService busService, TicketRepository ticketRepository) {
        this.busService = busService;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/buses")
    public String listBuses(Model model) {
        model.addAttribute("buses", busService.getAllBuses());
        model.addAttribute("bus", new Bus());

        addDashboardStatistics(model);                  // Thống kê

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
    public String deleteBus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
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
    public Bus getBusById(@PathVariable Long id) {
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

    //HƯỚNG 4:
    private void addDashboardStatistics(Model model) {
        LocalDateTime now = LocalDateTime.now();
        int currentMonth = now.getMonthValue();
        int currentYear = now.getYear();

        // Doanh thu tháng hiện tại
        Long revenueThisMonth = ticketRepository.getRevenueByMonth(currentMonth, currentYear);
        model.addAttribute("revenueThisMonth", revenueThisMonth != null ? revenueThisMonth : 0);

        // Thống kê số vé theo trạng thái
        List<Object[]> statusStats = ticketRepository.getTicketCountByStatus();
        long paid = 0, pending = 0, cancelled = 0;

        for (Object[] stat : statusStats) {
            TicketStatus status = (TicketStatus) stat[0];
            Long count = (Long) stat[1];
            if (status == TicketStatus.PAID) paid = count;
            else if (status == TicketStatus.PENDING) pending = count;
            else if (status == TicketStatus.CANCELLED) cancelled = count;
        }

        model.addAttribute("paidCount", paid);
        model.addAttribute("pendingCount", pending);
        model.addAttribute("cancelledCount", cancelled);

        // Top 5 chuyến xe
        List<Object[]> topTrips = ticketRepository.getTop5BookedTrips();
        model.addAttribute("topTrips", topTrips);
    }
}