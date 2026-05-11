package org.example.project.controller;

import org.example.project.model.Ticket;
import org.example.project.service.TicketService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final TicketService ticketService;

    public StaffController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/pending-tickets")
    public String pendingTickets(Model model) {
        List<Ticket> tickets = ticketService.getPendingTickets();
        model.addAttribute("tickets", tickets);
        return "staff/pending-tickets";
    }

    @PostMapping("/confirm-ticket")
    public String confirmTicket(@RequestParam Long ticketId, RedirectAttributes redirectAttributes) {
        boolean success = ticketService.confirmTicket(ticketId);

        if (success) {
            redirectAttributes.addFlashAttribute("success", "Xác nhận vé thành công!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Không thể xác nhận vé này!");
        }
        return "redirect:/staff/pending-tickets";
    }
}