package com.ingressoapi.service;

import com.ingressoapi.exception.BusinessException;
import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.Event.EventStatus;
import com.ingressoapi.model.User;
import com.ingressoapi.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserService userService;

    @Transactional
    public Event createEvent(Event event, Long organizerId) {
        User organizer = userService.getUserById(organizerId);
        
        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Event date must be in the future");
        }

        event.setOrganizer(organizer);
        event.setAvailableTickets(event.getTotalTickets());
        event.setStatus(EventStatus.ACTIVE);

        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
    }

    @Transactional(readOnly = true)
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Event> getAvailableEvents() {
        return eventRepository.findAvailableEvents(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsByOrganizer(Long organizerId) {
        return eventRepository.findByOrganizerId(organizerId);
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return eventRepository.findEventsByDateRange(startDate, endDate);
    }

    @Transactional
    public Event updateEvent(Long id, Event eventDetails) {
        Event event = getEventById(id);

        event.setName(eventDetails.getName());
        event.setDescription(eventDetails.getDescription());
        event.setEventDate(eventDetails.getEventDate());
        event.setLocation(eventDetails.getLocation());
        event.setPrice(eventDetails.getPrice());

        // Only allow updating totalTickets if no tickets have been sold yet
        if (event.getTotalTickets().equals(event.getAvailableTickets())) {
            event.setTotalTickets(eventDetails.getTotalTickets());
            event.setAvailableTickets(eventDetails.getTotalTickets());
        }

        return eventRepository.save(event);
    }

    @Transactional
    public void cancelEvent(Long id) {
        Event event = getEventById(id);
        
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed event");
        }

        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    @Transactional
    public void decrementAvailableTickets(Long eventId) {
        Event event = getEventById(eventId);

        if (event.getAvailableTickets() <= 0) {
            event.setStatus(EventStatus.SOLD_OUT);
            eventRepository.save(event);
            throw new BusinessException("No tickets available for this event");
        }

        event.setAvailableTickets(event.getAvailableTickets() - 1);
        
        if (event.getAvailableTickets() == 0) {
            event.setStatus(EventStatus.SOLD_OUT);
        }

        eventRepository.save(event);
    }

    @Transactional
    public void incrementAvailableTickets(Long eventId) {
        Event event = getEventById(eventId);
        
        if (event.getAvailableTickets() >= event.getTotalTickets()) {
            throw new BusinessException("Cannot increment tickets beyond total capacity");
        }

        event.setAvailableTickets(event.getAvailableTickets() + 1);
        
        if (event.getStatus() == EventStatus.SOLD_OUT) {
            event.setStatus(EventStatus.ACTIVE);
        }

        eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = getEventById(id);
        eventRepository.delete(event);
    }
}
