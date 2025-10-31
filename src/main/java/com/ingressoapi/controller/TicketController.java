package com.ingressoapi.controller;

import com.ingressoapi.model.Ticket;
import com.ingressoapi.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/purchase")
    public ResponseEntity<Ticket> purchaseTicket(
            @RequestParam Long eventId,
            @RequestParam Long customerId) {
        Ticket ticket = ticketService.purchaseTicket(eventId, customerId);
        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        Ticket ticket = ticketService.getTicketById(id);
        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/code/{ticketCode}")
    public ResponseEntity<Ticket> getTicketByCode(@PathVariable String ticketCode) {
        Ticket ticket = ticketService.getTicketByCode(ticketCode);
        return ResponseEntity.ok(ticket);
    }

    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        List<Ticket> tickets = ticketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Ticket>> getTicketsByCustomer(@PathVariable Long customerId) {
        List<Ticket> tickets = ticketService.getTicketsByCustomer(customerId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/customer/{customerId}/active")
    public ResponseEntity<List<Ticket>> getActiveTicketsByCustomer(@PathVariable Long customerId) {
        List<Ticket> tickets = ticketService.getActiveTicketsByCustomer(customerId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Ticket>> getTicketsByEvent(@PathVariable Long eventId) {
        List<Ticket> tickets = ticketService.getTicketsByEvent(eventId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/event/{eventId}/count")
    public ResponseEntity<Map<String, Long>> countSoldTickets(@PathVariable Long eventId) {
        Long count = ticketService.countSoldTickets(eventId);
        return ResponseEntity.ok(Map.of("soldTickets", count));
    }

    @PatchMapping("/use")
    public ResponseEntity<Ticket> useTicket(@RequestParam String ticketCode) {
        Ticket ticket = ticketService.useTicket(ticketCode);
        return ResponseEntity.ok(ticket);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Ticket> cancelTicket(@PathVariable Long id) {
        Ticket ticket = ticketService.cancelTicket(id);
        return ResponseEntity.ok(ticket);
    }

    @PatchMapping("/{id}/refund")
    public ResponseEntity<Ticket> refundTicket(@PathVariable Long id) {
        Ticket ticket = ticketService.refundTicket(id);
        return ResponseEntity.ok(ticket);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }
}
