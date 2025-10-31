package com.ingressoapi.repository;

import com.ingressoapi.model.Event;
import com.ingressoapi.model.Event.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    List<Event> findByStatus(EventStatus status);
    
    List<Event> findByEventDateAfter(LocalDateTime date);
    
    List<Event> findByOrganizerId(Long organizerId);
    
    @Query("SELECT e FROM Event e WHERE e.status = 'ACTIVE' AND e.eventDate > :currentDate AND e.availableTickets > 0")
    List<Event> findAvailableEvents(LocalDateTime currentDate);
    
    @Query("SELECT e FROM Event e WHERE e.eventDate BETWEEN :startDate AND :endDate")
    List<Event> findEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
}
