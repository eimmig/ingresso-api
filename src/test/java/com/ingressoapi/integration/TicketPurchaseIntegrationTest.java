package com.ingressoapi.integration;

import com.ingressoapi.model.Event;
import com.ingressoapi.model.Ticket;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.EventRepository;
import com.ingressoapi.repository.TicketRepository;
import com.ingressoapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketPurchaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private TicketRepository ticketRepository;

    private User customer;
    private User organizer;
    private Event event;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();

        // Criar usuÃƒÂ¡rio cliente
        customer = new User();
        customer.setName("JoÃƒÂ£o Cliente");
        customer.setEmail("joao@customer.com");
        customer.setPassword("senha123");
        customer.setRole(User.UserRole.CUSTOMER);
        customer = userRepository.save(customer);

        // Criar usuÃƒÂ¡rio organizador
        organizer = new User();
        organizer.setName("Maria Organizadora");
        organizer.setEmail("maria@organizer.com");
        organizer.setPassword("senha123");
        organizer.setRole(User.UserRole.ORGANIZER);
        organizer = userRepository.save(organizer);
        event = new Event();
        event.setName("Rock in Rio 2025");
        event.setDescription("Festival de mÃƒÂºsica");
        event.setEventDate(LocalDateTime.now().plusDays(30));
        event.setLocation("Rio de Janeiro - RJ");
        event.setTotalTickets(1000);
        event.setAvailableTickets(1000);
        event.setPrice(BigDecimal.valueOf(150.00));
        event.setStatus(Event.EventStatus.ACTIVE);
        event.setOrganizer(organizer);
        event = eventRepository.save(event);
    }
    @Test
    void shouldPurchaseTicketCompleteFlow() throws Exception {
        int initialAvailableTickets = event.getAvailableTickets();
        mockMvc.perform(post("/api/tickets/purchase")
                        .param("eventId", event.getId().toString())
                        .param("customerId", customer.getId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.ticketCode").exists())
                .andExpect(jsonPath("$.ticketCode").value(startsWith("TKT-")))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.purchasePrice").value(150.00))
                .andExpect(jsonPath("$.purchaseDate").exists());
        long ticketCount = ticketRepository.count();
        assertEquals(1, ticketCount, "Deve haver 1 ingresso no banco");
        Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
        assertEquals(initialAvailableTickets - 1, updatedEvent.getAvailableTickets(),
                "Tickets disponÃƒÂ­veis devem ser decrementados");
    }

    @Test
    void shouldPreventPurchaseWhenSoldOut() throws Exception {
        event.setAvailableTickets(0);
        event.setStatus(Event.EventStatus.SOLD_OUT);
        eventRepository.save(event);
        mockMvc.perform(post("/api/tickets/purchase")
                        .param("eventId", event.getId().toString())
                        .param("customerId", customer.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("No tickets available")));
        long ticketCount = ticketRepository.count();
        assertEquals(0, ticketCount, "Nenhum ingresso deve ser criado");
    }

    @Test
    void shouldHandleMultipleTicketPurchases() throws Exception {
        int initialTickets = event.getAvailableTickets();
        int purchaseCount = 5;
        for (int i = 0; i < purchaseCount; i++) {
            mockMvc.perform(post("/api/tickets/purchase")
                            .param("eventId", event.getId().toString())
                            .param("customerId", customer.getId().toString()))
                    .andExpect(status().isCreated());
        }
        long ticketCount = ticketRepository.count();
        assertEquals(purchaseCount, ticketCount, "Devem haver " + purchaseCount + " ingressos");

        Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
        assertEquals(initialTickets - purchaseCount, updatedEvent.getAvailableTickets(),
                "Tickets disponÃƒÂ­veis devem ser decrementados corretamente");
    }
    @Test
    void shouldUseTicketCompleteFlow() throws Exception {
        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setCustomer(customer);
        ticket.setPurchasePrice(event.getPrice());
        ticket.setStatus(Ticket.TicketStatus.ACTIVE);
        ticket = ticketRepository.save(ticket);

        String ticketCode = ticket.getTicketCode();
        mockMvc.perform(patch("/api/tickets/use")
                        .param("ticketCode", ticketCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("USED"))
                .andExpect(jsonPath("$.usedDate").exists());

        // Verificar no banco que o status foi atualizado
        Ticket usedTicket = ticketRepository.findByTicketCode(ticketCode).orElseThrow();
        assertEquals(Ticket.TicketStatus.USED, usedTicket.getStatus());
        assertNotNull(usedTicket.getUsedDate());
    }

    @Test
    void shouldPreventUsingAlreadyUsedTicket() throws Exception {
        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setCustomer(customer);
        ticket.setPurchasePrice(event.getPrice());
        ticket.setStatus(Ticket.TicketStatus.USED);
        ticket.setUsedDate(LocalDateTime.now());
        ticket = ticketRepository.save(ticket);
        mockMvc.perform(patch("/api/tickets/use")
                        .param("ticketCode", ticket.getTicketCode()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Ticket is not active")));
    }
    @Test
    void shouldCancelTicketAndRestoreAvailability() throws Exception {
        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setCustomer(customer);
        ticket.setPurchasePrice(event.getPrice());
        ticket.setStatus(Ticket.TicketStatus.ACTIVE);
        ticket = ticketRepository.save(ticket);

        // Decrementar manualmente para simular compra
        event.setAvailableTickets(event.getAvailableTickets() - 1);
        eventRepository.save(event);

        int ticketsBeforeCancel = event.getAvailableTickets();
        mockMvc.perform(patch("/api/tickets/" + ticket.getId() + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
        assertEquals(ticketsBeforeCancel + 1, updatedEvent.getAvailableTickets(),
                "Tickets disponÃƒÂ­veis devem ser incrementados apÃƒÂ³s cancelamento");
    }
    @Test
    void shouldGetCustomerTickets() throws Exception {
        for (int i = 0; i < 3; i++) {
            Ticket ticket = new Ticket();
            ticket.setEvent(event);
            ticket.setCustomer(customer);
            ticket.setPurchasePrice(event.getPrice());
            ticket.setStatus(Ticket.TicketStatus.ACTIVE);
            ticketRepository.save(ticket);
        }
        mockMvc.perform(get("/api/tickets/customer/" + customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].customer.id").value(customer.getId()))
                .andExpect(jsonPath("$[1].customer.id").value(customer.getId()))
                .andExpect(jsonPath("$[2].customer.id").value(customer.getId()));
    }

    @Test
    void shouldGetEventTickets() throws Exception {
        for (int i = 0; i < 2; i++) {
            Ticket ticket = new Ticket();
            ticket.setEvent(event);
            ticket.setCustomer(customer);
            ticket.setPurchasePrice(event.getPrice());
            ticket.setStatus(Ticket.TicketStatus.ACTIVE);
            ticketRepository.save(ticket);
        }
        mockMvc.perform(get("/api/tickets/event/" + event.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].event.id").value(event.getId()))
                .andExpect(jsonPath("$[1].event.id").value(event.getId()));
    }

    @Test
    void shouldCountSoldTickets() throws Exception {
        Ticket activeTicket = new Ticket();
        activeTicket.setEvent(event);
        activeTicket.setCustomer(customer);
        activeTicket.setPurchasePrice(event.getPrice());
        activeTicket.setStatus(Ticket.TicketStatus.ACTIVE);
        ticketRepository.save(activeTicket);

        Ticket usedTicket = new Ticket();
        usedTicket.setEvent(event);
        usedTicket.setCustomer(customer);
        usedTicket.setPurchasePrice(event.getPrice());
        usedTicket.setStatus(Ticket.TicketStatus.USED);
        ticketRepository.save(usedTicket);

        Ticket cancelledTicket = new Ticket();
        cancelledTicket.setEvent(event);
        cancelledTicket.setCustomer(customer);
        cancelledTicket.setPurchasePrice(event.getPrice());
        cancelledTicket.setStatus(Ticket.TicketStatus.CANCELLED);
        ticketRepository.save(cancelledTicket);
        mockMvc.perform(get("/api/tickets/event/" + event.getId() + "/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soldTickets").value(2));
    }
    @Test
    void shouldPreventPurchaseForCancelledEvent() throws Exception {
        event.setStatus(Event.EventStatus.CANCELLED);
        eventRepository.save(event);
        mockMvc.perform(post("/api/tickets/purchase")
                        .param("eventId", event.getId().toString())
                        .param("customerId", customer.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Event is not active")));
    }

    @Test
    void shouldPreventPurchaseForPastEvent() throws Exception {
        event.setEventDate(LocalDateTime.now().minusDays(1));
        eventRepository.save(event);
        mockMvc.perform(post("/api/tickets/purchase")
                        .param("eventId", event.getId().toString())
                        .param("customerId", customer.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Cannot purchase tickets for past events")));
    }
}
