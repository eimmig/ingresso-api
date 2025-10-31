package com.ingressoapi.service;

import com.ingressoapi.exception.ResourceNotFoundException;
import com.ingressoapi.model.Event;
import com.ingressoapi.model.SalesReport;
import com.ingressoapi.model.SalesReport.ReportType;
import com.ingressoapi.model.Ticket;
import com.ingressoapi.model.Ticket.TicketStatus;
import com.ingressoapi.repository.SalesReportRepository;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private SalesReportRepository reportRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private EventService eventService;

    @InjectMocks
    private ReportService reportService;

    private Event testEvent;
    private Ticket ticket1;
    private Ticket ticket2;
    private SalesReport testReport;

    @BeforeEach
    void setUp() {
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Rock Festival");
        testEvent.setPrice(BigDecimal.valueOf(150.00));

        ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setEvent(testEvent);
        ticket1.setPurchasePrice(BigDecimal.valueOf(150.00));
        ticket1.setStatus(TicketStatus.ACTIVE);
        ticket1.setPurchaseDate(LocalDateTime.now());

        ticket2 = new Ticket();
        ticket2.setId(2L);
        ticket2.setEvent(testEvent);
        ticket2.setPurchasePrice(BigDecimal.valueOf(150.00));
        ticket2.setStatus(TicketStatus.USED);
        ticket2.setPurchaseDate(LocalDateTime.now());

        testReport = new SalesReport();
        testReport.setId(1L);
        testReport.setEvent(testEvent);
        testReport.setTotalTicketsSold(2);
        testReport.setTotalRevenue(BigDecimal.valueOf(300.00));
        testReport.setReportType(ReportType.EVENT_SPECIFIC);
    }
    @Test
    void shouldGenerateEventReportSuccessfully() {
        when(eventService.getEventById(1L)).thenReturn(testEvent);
        when(ticketRepository.findByEventId(1L)).thenReturn(Arrays.asList(ticket1, ticket2));
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateEventReport(1L);
        assertNotNull(report);
        assertEquals(2, report.getTotalTicketsSold());
        assertEquals(BigDecimal.valueOf(300.00), report.getTotalRevenue());
        assertEquals(ReportType.EVENT_SPECIFIC, report.getReportType());
        verify(eventService, times(1)).getEventById(1L);
        verify(ticketRepository, times(1)).findByEventId(1L);
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }

    @Test
    void shouldGenerateEventReportWithOnlySoldTickets() {
        Ticket cancelledTicket = new Ticket();
        cancelledTicket.setId(3L);
        cancelledTicket.setPurchasePrice(BigDecimal.valueOf(150.00));
        cancelledTicket.setStatus(TicketStatus.CANCELLED);

        when(eventService.getEventById(1L)).thenReturn(testEvent);
        when(ticketRepository.findByEventId(1L))
                .thenReturn(Arrays.asList(ticket1, ticket2, cancelledTicket));
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateEventReport(1L);
        assertEquals(2, report.getTotalTicketsSold()); // Cancelled not counted
        assertEquals(BigDecimal.valueOf(300.00), report.getTotalRevenue());
    }

    @Test
    void shouldGenerateReportWithZeroTickets() {
        when(eventService.getEventById(1L)).thenReturn(testEvent);
        when(ticketRepository.findByEventId(1L)).thenReturn(Collections.emptyList());
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateEventReport(1L);
        assertNotNull(report);
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }

    @Test
    void shouldGeneratePeriodReportSuccessfully() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(ticketRepository.findAll()).thenReturn(Arrays.asList(ticket1, ticket2));
        // Return the argument passed to save() so the test can verify the actual report created
        when(reportRepository.save(any(SalesReport.class))).thenAnswer(invocation -> invocation.getArgument(0));
        SalesReport report = reportService.generatePeriodReport(startDate, endDate, ReportType.WEEKLY);
        assertNotNull(report);
        assertEquals(ReportType.WEEKLY, report.getReportType());
        assertNotNull(report.getStartDate());
        assertNotNull(report.getEndDate());
        verify(ticketRepository, times(1)).findAll();
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }

    @Test
    void shouldGenerateDailyReportSuccessfully() {
        when(ticketRepository.findAll()).thenReturn(Arrays.asList(ticket1, ticket2));
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateDailyReport();
        assertNotNull(report);
        verify(ticketRepository, times(1)).findAll();
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }

    @Test
    void shouldGenerateWeeklyReportSuccessfully() {
        when(ticketRepository.findAll()).thenReturn(Arrays.asList(ticket1, ticket2));
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateWeeklyReport();
        assertNotNull(report);
        verify(ticketRepository, times(1)).findAll();
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }

    @Test
    void shouldGenerateMonthlyReportSuccessfully() {
        when(ticketRepository.findAll()).thenReturn(Arrays.asList(ticket1, ticket2));
        when(reportRepository.save(any(SalesReport.class))).thenReturn(testReport);
        SalesReport report = reportService.generateMonthlyReport();
        assertNotNull(report);
        verify(ticketRepository, times(1)).findAll();
        verify(reportRepository, times(1)).save(any(SalesReport.class));
    }
    @Test
    void shouldGetReportByIdSuccessfully() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        SalesReport report = reportService.getReportById(1L);
        assertNotNull(report);
        assertEquals(testReport.getId(), report.getId());
        verify(reportRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenReportNotFound() {
        when(reportRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reportService.getReportById(999L));
        verify(reportRepository, times(1)).findById(999L);
    }

    @Test
    void shouldGetAllReports() {
        SalesReport report2 = new SalesReport();
        report2.setId(2L);
        
        when(reportRepository.findAll()).thenReturn(Arrays.asList(testReport, report2));
        List<SalesReport> reports = reportService.getAllReports();
        assertNotNull(reports);
        assertEquals(2, reports.size());
        verify(reportRepository, times(1)).findAll();
    }

    @Test
    void shouldGetReportsByEvent() {
        when(reportRepository.findByEventId(1L)).thenReturn(Arrays.asList(testReport));
        List<SalesReport> reports = reportService.getReportsByEvent(1L);
        assertNotNull(reports);
        assertEquals(1, reports.size());
        verify(reportRepository, times(1)).findByEventId(1L);
    }

    @Test
    void shouldGetReportsByType() {
        when(reportRepository.findByReportType(ReportType.DAILY))
                .thenReturn(Arrays.asList(testReport));
        List<SalesReport> reports = reportService.getReportsByType(ReportType.DAILY);
        assertNotNull(reports);
        assertEquals(1, reports.size());
        verify(reportRepository, times(1)).findByReportType(ReportType.DAILY);
    }

    @Test
    void shouldGetReportsByDateRange() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(reportRepository.findByReportDateBetween(startDate, endDate))
                .thenReturn(Arrays.asList(testReport));
        List<SalesReport> reports = reportService.getReportsByDateRange(startDate, endDate);
        assertNotNull(reports);
        assertEquals(1, reports.size());
        verify(reportRepository, times(1)).findByReportDateBetween(startDate, endDate);
    }
    @Test
    void shouldDeleteReportSuccessfully() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        doNothing().when(reportRepository).delete(any(SalesReport.class));
        reportService.deleteReport(1L);
        verify(reportRepository, times(1)).findById(1L);
        verify(reportRepository, times(1)).delete(testReport);
    }
}
