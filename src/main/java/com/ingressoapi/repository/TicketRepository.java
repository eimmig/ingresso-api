package com.ingressoapi.repository;

import com.ingressoapi.model.Ticket;
import com.ingressoapi.model.Ticket.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    Optional<Ticket> findByTicketCode(String ticketCode);
    
    List<Ticket> findByCustomerId(Long customerId);
    
    List<Ticket> findByEventId(Long eventId);
    
    List<Ticket> findByStatus(TicketStatus status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.event.id = :eventId AND t.status IN ('ACTIVE', 'USED')")
    Long countSoldTicketsByEventId(Long eventId);
    
    @Query("SELECT t FROM Ticket t WHERE t.event.id = :eventId AND t.purchaseDate BETWEEN :startDate AND :endDate")
    List<Ticket> findTicketsByEventAndDateRange(Long eventId, LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT t FROM Ticket t WHERE t.customer.id = :customerId AND t.status = :status")
    List<Ticket> findByCustomerIdAndStatus(Long customerId, TicketStatus status);
}
