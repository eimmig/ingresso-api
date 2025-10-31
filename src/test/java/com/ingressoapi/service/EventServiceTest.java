package com.ingressoapi.service;

import com.ingressoapi.exception.BusinessException;
import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.Event.EventStatus;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.EventRepository;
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
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private EventService eventService;

    private Event testEvent;
    private User testOrganizer;

    @BeforeEach
    void setUp() {
        testOrganizer = new User();
        testOrganizer.setId(1L);
        testOrganizer.setName("Organizador Teste");
        testOrganizer.setEmail("org@email.com");
        testOrganizer.setRole(User.UserRole.ORGANIZER);

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Rock Festival");
        testEvent.setDescription("Grande festival de rock");
        testEvent.setEventDate(LocalDateTime.now().plusDays(30));
        testEvent.setLocation("São Paulo - SP");
        testEvent.setTotalTickets(1000);
        testEvent.setAvailableTickets(1000);
        testEvent.setPrice(BigDecimal.valueOf(150.00));
        testEvent.setStatus(EventStatus.ACTIVE);
        testEvent.setOrganizer(testOrganizer);
    }

    @Test
    void shouldCreateEventSuccessfully() {
        when(userService.getUserById(1L)).thenReturn(testOrganizer);
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event createdEvent = eventService.createEvent(testEvent, 1L);

        assertNotNull(createdEvent);
        assertEquals(testEvent.getName(), createdEvent.getName());
        assertEquals(EventStatus.ACTIVE, createdEvent.getStatus());
        assertEquals(testEvent.getTotalTickets(), createdEvent.getAvailableTickets());
        verify(userService, times(1)).getUserById(1L);
        verify(eventRepository, times(1)).save(any(Event.class));
    }

    @Test
    void shouldThrowExceptionWhenEventDateInPast() {
        testEvent.setEventDate(LocalDateTime.now().minusDays(1));
        when(userService.getUserById(1L)).thenReturn(testOrganizer);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> eventService.createEvent(testEvent, 1L)
        );

        assertTrue(exception.getMessage().contains("Event date must be in the future"));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldGetEventByIdSuccessfully() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));

        Event foundEvent = eventService.getEventById(1L);

        assertNotNull(foundEvent);
        assertEquals(testEvent.getId(), foundEvent.getId());
        assertEquals(testEvent.getName(), foundEvent.getName());
        verify(eventRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> eventService.getEventById(999L));
        verify(eventRepository, times(1)).findById(999L);
    }

    @Test
    void shouldGetAllEvents() {
        Event event2 = new Event();
        event2.setId(2L);
        event2.setName("Jazz Festival");
        
        when(eventRepository.findAll()).thenReturn(Arrays.asList(testEvent, event2));

        List<Event> events = eventService.getAllEvents();

        assertNotNull(events);
        assertEquals(2, events.size());
        verify(eventRepository, times(1)).findAll();
    }

    @Test
    void shouldGetAvailableEvents() {
        when(eventRepository.findAvailableEvents(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testEvent));

        List<Event> availableEvents = eventService.getAvailableEvents();

        assertNotNull(availableEvents);
        assertEquals(1, availableEvents.size());
        assertEquals(EventStatus.ACTIVE, availableEvents.get(0).getStatus());
        verify(eventRepository, times(1)).findAvailableEvents(any(LocalDateTime.class));
    }

    @Test
    void shouldGetEventsByOrganizer() {
        when(eventRepository.findByOrganizerId(1L)).thenReturn(Arrays.asList(testEvent));

        List<Event> events = eventService.getEventsByOrganizer(1L);

        assertNotNull(events);
        assertEquals(1, events.size());
        verify(eventRepository, times(1)).findByOrganizerId(1L);
    }

    @Test
    void shouldUpdateEventSuccessfully() {
        Event updatedDetails = new Event();
        updatedDetails.setName("Updated Festival");
        updatedDetails.setDescription("New description");
        updatedDetails.setEventDate(LocalDateTime.now().plusDays(60));
        updatedDetails.setLocation("Rio de Janeiro - RJ");
        updatedDetails.setPrice(BigDecimal.valueOf(200.00));
        updatedDetails.setTotalTickets(1000);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event updated = eventService.updateEvent(1L, updatedDetails);

        assertNotNull(updated);
        verify(eventRepository, times(1)).findById(1L);
        verify(eventRepository, times(1)).save(testEvent);
    }

    @Test
    void shouldUpdateTotalTicketsOnlyWhenNoTicketsSold() {
        testEvent.setAvailableTickets(testEvent.getTotalTickets());
        Event updatedDetails = new Event();
        updatedDetails.setName("Test");
        updatedDetails.setEventDate(LocalDateTime.now().plusDays(30));
        updatedDetails.setLocation("Test");
        updatedDetails.setPrice(BigDecimal.TEN);
        updatedDetails.setTotalTickets(2000);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        Event updated = eventService.updateEvent(1L, updatedDetails);

        assertNotNull(updated);
        verify(eventRepository, times(1)).save(testEvent);
    }

    @Test
    void shouldCancelEventSuccessfully() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        eventService.cancelEvent(1L);

        verify(eventRepository, times(1)).findById(1L);
        verify(eventRepository, times(1)).save(testEvent);
        assertEquals(EventStatus.CANCELLED, testEvent.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCancellingCompletedEvent() {
        testEvent.setStatus(EventStatus.COMPLETED);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> eventService.cancelEvent(1L)
        );

        assertTrue(exception.getMessage().contains("Cannot cancel a completed event"));
    }

    @Test
    void shouldDecrementAvailableTicketsSuccessfully() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        int initialTickets = testEvent.getAvailableTickets();

        eventService.decrementAvailableTickets(1L);

        assertEquals(initialTickets - 1, testEvent.getAvailableTickets());
        verify(eventRepository, times(1)).findById(1L);
        verify(eventRepository, times(1)).save(testEvent);
    }

    @Test
    void shouldSetStatusToSoldOutWhenNoTicketsAvailable() {
        testEvent.setAvailableTickets(1);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        eventService.decrementAvailableTickets(1L);

        assertEquals(0, testEvent.getAvailableTickets());
        assertEquals(EventStatus.SOLD_OUT, testEvent.getStatus());
        verify(eventRepository, times(1)).save(testEvent);
    }

    @Test
    void shouldThrowExceptionWhenNoTicketsAvailable() {
        testEvent.setAvailableTickets(0);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> eventService.decrementAvailableTickets(1L)
        );

        assertTrue(exception.getMessage().contains("No tickets available"));
    }

    @Test
    void shouldIncrementAvailableTicketsSuccessfully() {
        testEvent.setAvailableTickets(500);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        eventService.incrementAvailableTickets(1L);

        assertEquals(501, testEvent.getAvailableTickets());
        verify(eventRepository, times(1)).save(testEvent);
    }

    @Test
    void shouldChangeStatusToActiveWhenIncrementingTickets() {
        testEvent.setStatus(EventStatus.SOLD_OUT);
        testEvent.setAvailableTickets(0);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(testEvent);

        eventService.incrementAvailableTickets(1L);

        assertEquals(1, testEvent.getAvailableTickets());
        assertEquals(EventStatus.ACTIVE, testEvent.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenIncrementingBeyondCapacity() {
        testEvent.setAvailableTickets(testEvent.getTotalTickets());
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> eventService.incrementAvailableTickets(1L)
        );

        assertTrue(exception.getMessage().contains("Cannot increment tickets beyond total capacity"));
    }

    @Test
    void shouldDeleteEventSuccessfully() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        doNothing().when(eventRepository).delete(any(Event.class));

        eventService.deleteEvent(1L);

        verify(eventRepository, times(1)).findById(1L);
        verify(eventRepository, times(1)).delete(testEvent);
    }
}
