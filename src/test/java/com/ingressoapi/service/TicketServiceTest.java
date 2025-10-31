package com.ingressoapi.service;

import com.ingressoapi.exception.BusinessException;
import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.Ticket;
import com.ingressoapi.model.Ticket.TicketStatus;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private EventService eventService;

    @Mock
    private UserService userService;

    @InjectMocks
    private TicketService ticketService;

    private Event testEvent;
    private User testCustomer;
    private Ticket testTicket;

    @BeforeEach
    void setUp() {
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Rock in Rio");
        testEvent.setEventDate(LocalDateTime.now().plusDays(30));
        testEvent.setPrice(BigDecimal.valueOf(150.00));
        testEvent.setTotalTickets(1000);
        testEvent.setAvailableTickets(500);
        testEvent.setStatus(Event.EventStatus.ACTIVE);
        testCustomer = new User();
        testCustomer.setId(1L);
        testCustomer.setName("JoÃƒÂ£o Silva");
        testCustomer.setEmail("joao@email.com");
        testCustomer.setRole(User.UserRole.CUSTOMER);
        testTicket = new Ticket();
        testTicket.setId(1L);
        testTicket.setTicketCode("TKT-ABC12345");
        testTicket.setEvent(testEvent);
        testTicket.setCustomer(testCustomer);
        testTicket.setPurchasePrice(BigDecimal.valueOf(150.00));
        testTicket.setStatus(TicketStatus.ACTIVE);
        testTicket.setPurchaseDate(LocalDateTime.now());
    }
    @Test
    void shouldPurchaseTicketSuccessfully() {
        when(eventService.getEventById(anyLong())).thenReturn(testEvent);
        when(userService.getUserById(anyLong())).thenReturn(testCustomer);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);
        doNothing().when(eventService).decrementAvailableTickets(anyLong());
        Ticket purchasedTicket = ticketService.purchaseTicket(1L, 1L);
        assertNotNull(purchasedTicket);
        assertEquals(TicketStatus.ACTIVE, purchasedTicket.getStatus());
        assertEquals(testEvent.getPrice(), purchasedTicket.getPurchasePrice());
        verify(eventService, times(1)).getEventById(1L);
        verify(userService, times(1)).getUserById(1L);
        verify(eventService, times(1)).decrementAvailableTickets(1L);
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
    void shouldThrowExceptionWhenEventNotActive() {
        testEvent.setStatus(Event.EventStatus.CANCELLED);
        when(eventService.getEventById(anyLong())).thenReturn(testEvent);
        when(userService.getUserById(anyLong())).thenReturn(testCustomer);
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.purchaseTicket(1L, 1L)
        );

        assertTrue(exception.getMessage().contains("Event is not active"));
        verify(eventService, never()).decrementAvailableTickets(anyLong());
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void shouldThrowExceptionWhenNoTicketsAvailable() {
        testEvent.setAvailableTickets(0);
        when(eventService.getEventById(anyLong())).thenReturn(testEvent);
        when(userService.getUserById(anyLong())).thenReturn(testCustomer);
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.purchaseTicket(1L, 1L)
        );

        assertTrue(exception.getMessage().contains("No tickets available"));
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void shouldThrowExceptionWhenEventDateInPast() {
        testEvent.setEventDate(LocalDateTime.now().minusDays(1));
        when(eventService.getEventById(anyLong())).thenReturn(testEvent);
        when(userService.getUserById(anyLong())).thenReturn(testCustomer);
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.purchaseTicket(1L, 1L)
        );

        assertTrue(exception.getMessage().contains("Cannot purchase tickets for past events"));
        verify(ticketRepository, never()).save(any(Ticket.class));
    }
    @Test
    void shouldGetTicketByIdSuccessfully() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        Ticket foundTicket = ticketService.getTicketById(1L);
        assertNotNull(foundTicket);
        assertEquals(testTicket.getId(), foundTicket.getId());
        assertEquals(testTicket.getTicketCode(), foundTicket.getTicketCode());
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenTicketNotFoundById() {
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ticketService.getTicketById(999L));
        verify(ticketRepository, times(1)).findById(999L);
    }

    @Test
    void shouldGetTicketByCodeSuccessfully() {
        when(ticketRepository.findByTicketCode("TKT-ABC12345")).thenReturn(Optional.of(testTicket));
        Ticket foundTicket = ticketService.getTicketByCode("TKT-ABC12345");
        assertNotNull(foundTicket);
        assertEquals("TKT-ABC12345", foundTicket.getTicketCode());
        verify(ticketRepository, times(1)).findByTicketCode("TKT-ABC12345");
    }

    @Test
    void shouldGetTicketsByCustomer() {
        Ticket ticket2 = new Ticket();
        ticket2.setId(2L);
        ticket2.setCustomer(testCustomer);
        
        when(ticketRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testTicket, ticket2));
        List<Ticket> tickets = ticketService.getTicketsByCustomer(1L);
        assertNotNull(tickets);
        assertEquals(2, tickets.size());
        verify(ticketRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    void shouldGetTicketsByEvent() {
        when(ticketRepository.findByEventId(1L)).thenReturn(Arrays.asList(testTicket));
        List<Ticket> tickets = ticketService.getTicketsByEvent(1L);
        assertNotNull(tickets);
        assertEquals(1, tickets.size());
        verify(ticketRepository, times(1)).findByEventId(1L);
    }
    @Test
    void shouldUseTicketSuccessfully() {
        when(ticketRepository.findByTicketCode("TKT-ABC12345")).thenReturn(Optional.of(testTicket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);
        Ticket usedTicket = ticketService.useTicket("TKT-ABC12345");
        assertNotNull(usedTicket);
        assertEquals(TicketStatus.USED, usedTicket.getStatus());
        assertNotNull(usedTicket.getUsedDate());
        verify(ticketRepository, times(1)).findByTicketCode("TKT-ABC12345");
        verify(ticketRepository, times(1)).save(testTicket);
    }

    @Test
    void shouldThrowExceptionWhenUsingNonActiveTicket() {
        testTicket.setStatus(TicketStatus.USED);
        when(ticketRepository.findByTicketCode("TKT-ABC12345")).thenReturn(Optional.of(testTicket));
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.useTicket("TKT-ABC12345")
        );

        assertTrue(exception.getMessage().contains("Ticket is not active"));
        verify(ticketRepository, never()).save(any(Ticket.class));
    }
    @Test
    void shouldCancelTicketSuccessfully() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);
        doNothing().when(eventService).incrementAvailableTickets(anyLong());
        Ticket cancelledTicket = ticketService.cancelTicket(1L);
        assertNotNull(cancelledTicket);
        assertEquals(TicketStatus.CANCELLED, cancelledTicket.getStatus());
        verify(ticketRepository, times(1)).findById(1L);
        verify(eventService, times(1)).incrementAvailableTickets(testEvent.getId());
        verify(ticketRepository, times(1)).save(testTicket);
    }

    @Test
    void shouldThrowExceptionWhenCancellingNonActiveTicket() {
        testTicket.setStatus(TicketStatus.USED);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.cancelTicket(1L)
        );

        assertTrue(exception.getMessage().contains("Only active tickets can be cancelled"));
        verify(eventService, never()).incrementAvailableTickets(anyLong());
    }
    @Test
    void shouldRefundTicketSuccessfully() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);
        Ticket refundedTicket = ticketService.refundTicket(1L);
        assertNotNull(refundedTicket);
        assertEquals(TicketStatus.REFUNDED, refundedTicket.getStatus());
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).save(testTicket);
    }

    @Test
    void shouldThrowExceptionWhenRefundingUsedTicket() {
        testTicket.setStatus(TicketStatus.USED);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.refundTicket(1L)
        );

        assertTrue(exception.getMessage().contains("Cannot refund a used ticket"));
    }

    @Test
    void shouldThrowExceptionWhenRefundingAlreadyRefundedTicket() {
        testTicket.setStatus(TicketStatus.REFUNDED);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.refundTicket(1L)
        );

        assertTrue(exception.getMessage().contains("Ticket has already been refunded"));
    }
    @Test
    void shouldCountSoldTicketsByEvent() {
        when(ticketRepository.countSoldTicketsByEventId(1L)).thenReturn(150L);
        Long count = ticketService.countSoldTickets(1L);
        assertNotNull(count);
        assertEquals(150L, count);
        verify(ticketRepository, times(1)).countSoldTicketsByEventId(1L);
    }
    @Test
    void shouldDeleteTicketSuccessfully() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        doNothing().when(ticketRepository).delete(any(Ticket.class));
        ticketService.deleteTicket(1L);
        verify(ticketRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).delete(testTicket);
    }
}
