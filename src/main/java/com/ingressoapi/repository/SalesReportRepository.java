package com.ingressoapi.repository;

import com.ingressoapi.model.SalesReport;
import com.ingressoapi.model.SalesReport.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SalesReportRepository extends JpaRepository<SalesReport, Long> {
    
    List<SalesReport> findByEventId(Long eventId);
    
    List<SalesReport> findByReportType(ReportType reportType);
    
    List<SalesReport> findByReportDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT sr FROM SalesReport sr WHERE sr.event.id = :eventId ORDER BY sr.reportDate DESC")
    List<SalesReport> findByEventIdOrderByReportDateDesc(Long eventId);
}
