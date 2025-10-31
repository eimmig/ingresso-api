package com.ingressoapi.service;

import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.SalesReport;
import com.ingressoapi.model.SalesReport.ReportType;
import com.ingressoapi.model.Ticket;
import com.ingressoapi.repository.SalesReportRepository;
import com.ingressoapi.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SalesReportRepository reportRepository;
    private final TicketRepository ticketRepository;
    private final EventService eventService;

    @Transactional
    public SalesReport generateEventReport(Long eventId) {
        Event event = eventService.getEventById(eventId);
        
        List<Ticket> tickets = ticketRepository.findByEventId(eventId);
        
        int totalSold = (int) tickets.stream()
                .filter(t -> t.getStatus() == Ticket.TicketStatus.ACTIVE || 
                            t.getStatus() == Ticket.TicketStatus.USED)
                .count();
        
        BigDecimal totalRevenue = tickets.stream()
                .filter(t -> t.getStatus() == Ticket.TicketStatus.ACTIVE || 
                            t.getStatus() == Ticket.TicketStatus.USED)
                .map(Ticket::getPurchasePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SalesReport report = new SalesReport();
        report.setEvent(event);
        report.setTotalTicketsSold(totalSold);
        report.setTotalRevenue(totalRevenue);
        report.setReportType(ReportType.EVENT_SPECIFIC);
        report.setReportDate(LocalDateTime.now());

        return reportRepository.save(report);
    }

    @Transactional
    public SalesReport generatePeriodReport(LocalDateTime startDate, LocalDateTime endDate, ReportType reportType) {
        List<Ticket> tickets = ticketRepository.findAll().stream()
                .filter(t -> t.getPurchaseDate().isAfter(startDate) && 
                            t.getPurchaseDate().isBefore(endDate))
                .filter(t -> t.getStatus() == Ticket.TicketStatus.ACTIVE || 
                            t.getStatus() == Ticket.TicketStatus.USED)
                .toList();

        int totalSold = tickets.size();
        
        BigDecimal totalRevenue = tickets.stream()
                .map(Ticket::getPurchasePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SalesReport report = new SalesReport();
        report.setEvent(null); // Period report covers all events
        report.setTotalTicketsSold(totalSold);
        report.setTotalRevenue(totalRevenue);
        report.setReportType(reportType);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportDate(LocalDateTime.now());

        return reportRepository.save(report);
    }

    @Transactional
    public SalesReport generateDailyReport() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return generatePeriodReport(startOfDay, endOfDay, ReportType.DAILY);
    }

    @Transactional
    public SalesReport generateWeeklyReport() {
        LocalDateTime startOfWeek = LocalDateTime.now().minusDays(7);
        LocalDateTime endOfWeek = LocalDateTime.now();
        return generatePeriodReport(startOfWeek, endOfWeek, ReportType.WEEKLY);
    }

    @Transactional
    public SalesReport generateMonthlyReport() {
        LocalDateTime startOfMonth = LocalDateTime.now().minusDays(30);
        LocalDateTime endOfMonth = LocalDateTime.now();
        return generatePeriodReport(startOfMonth, endOfMonth, ReportType.MONTHLY);
    }

    @Transactional(readOnly = true)
    public SalesReport getReportById(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report", "id", id));
    }

    @Transactional(readOnly = true)
    public List<SalesReport> getAllReports() {
        return reportRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<SalesReport> getReportsByEvent(Long eventId) {
        return reportRepository.findByEventId(eventId);
    }

    @Transactional(readOnly = true)
    public List<SalesReport> getReportsByType(ReportType reportType) {
        return reportRepository.findByReportType(reportType);
    }

    @Transactional(readOnly = true)
    public List<SalesReport> getReportsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return reportRepository.findByReportDateBetween(startDate, endDate);
    }

    @Transactional
    public void deleteReport(Long id) {
        SalesReport report = getReportById(id);
        reportRepository.delete(report);
    }
}
