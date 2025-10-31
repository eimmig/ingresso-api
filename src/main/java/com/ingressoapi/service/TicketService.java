package com.ingressoapi.service;

import com.ingressoapi.exception.BusinessException;
import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.Ticket;
import com.ingressoapi.model.Ticket.TicketStatus;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventService eventService;
    private final UserService userService;

    @Transactional
    public Ticket purchaseTicket(Long eventId, Long customerId) {
        Event event = eventService.getEventById(eventId);
        User customer = userService.getUserById(customerId);

        validateTicketPurchase(event);

        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setCustomer(customer);
        ticket.setPurchasePrice(event.getPrice());
        ticket.setStatus(TicketStatus.ACTIVE);

        // Decrement available tickets
        eventService.decrementAvailableTickets(eventId);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", id));
    }

    @Transactional(readOnly = true)
    public Ticket getTicketByCode(String ticketCode) {
        return ticketRepository.findByTicketCode(ticketCode)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "code", ticketCode));
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTicketsByCustomer(Long customerId) {
        return ticketRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTicketsByEvent(Long eventId) {
        return ticketRepository.findByEventId(eventId);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getActiveTicketsByCustomer(Long customerId) {
        return ticketRepository.findByCustomerIdAndStatus(customerId, TicketStatus.ACTIVE);
    }

    @Transactional
    public Ticket useTicket(String ticketCode) {
        Ticket ticket = getTicketByCode(ticketCode);

        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new BusinessException("Ticket is not active. Current status: " + ticket.getStatus());
        }

        ticket.setStatus(TicketStatus.USED);
        ticket.setUsedDate(java.time.LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket cancelTicket(Long id) {
        Ticket ticket = getTicketById(id);

        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new BusinessException("Only active tickets can be cancelled");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        
        // Increment available tickets back
        eventService.incrementAvailableTickets(ticket.getEvent().getId());

        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket refundTicket(Long id) {
        Ticket ticket = getTicketById(id);

        if (ticket.getStatus() == TicketStatus.USED) {
            throw new BusinessException("Cannot refund a used ticket");
        }

        if (ticket.getStatus() == TicketStatus.REFUNDED) {
            throw new BusinessException("Ticket has already been refunded");
        }

        ticket.setStatus(TicketStatus.REFUNDED);
        
        // Increment available tickets back if ticket was active
        if (ticket.getStatus() == TicketStatus.ACTIVE) {
            eventService.incrementAvailableTickets(ticket.getEvent().getId());
        }

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void deleteTicket(Long id) {
        Ticket ticket = getTicketById(id);
        ticketRepository.delete(ticket);
    }

    @Transactional(readOnly = true)
    public Long countSoldTickets(Long eventId) {
        return ticketRepository.countSoldTicketsByEventId(eventId);
    }

    private void validateTicketPurchase(Event event) {
        // Check availability first to return the more specific sold-out message
        if (event.getAvailableTickets() <= 0) {
            throw new BusinessException("No tickets available");
        }

        if (event.getStatus() != Event.EventStatus.ACTIVE) {
            throw new BusinessException("Event is not active. Current status: " + event.getStatus());
        }

        if (event.getEventDate().isBefore(java.time.LocalDateTime.now())) {
            throw new BusinessException("Cannot purchase tickets for past events");
        }
    }
}
