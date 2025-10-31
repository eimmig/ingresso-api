package com.ingressoapi.controller;

import com.ingressoapi.model.SalesReport;
import com.ingressoapi.model.SalesReport.ReportType;
import com.ingressoapi.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/event/{eventId}")
    public ResponseEntity<SalesReport> generateEventReport(@PathVariable Long eventId) {
        SalesReport report = reportService.generateEventReport(eventId);
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @PostMapping("/period")
    public ResponseEntity<SalesReport> generatePeriodReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam ReportType reportType) {
        SalesReport report = reportService.generatePeriodReport(startDate, endDate, reportType);
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @PostMapping("/daily")
    public ResponseEntity<SalesReport> generateDailyReport() {
        SalesReport report = reportService.generateDailyReport();
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @PostMapping("/weekly")
    public ResponseEntity<SalesReport> generateWeeklyReport() {
        SalesReport report = reportService.generateWeeklyReport();
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @PostMapping("/monthly")
    public ResponseEntity<SalesReport> generateMonthlyReport() {
        SalesReport report = reportService.generateMonthlyReport();
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesReport> getReportById(@PathVariable Long id) {
        SalesReport report = reportService.getReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping
    public ResponseEntity<List<SalesReport>> getAllReports() {
        List<SalesReport> reports = reportService.getAllReports();
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<SalesReport>> getReportsByEvent(@PathVariable Long eventId) {
        List<SalesReport> reports = reportService.getReportsByEvent(eventId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/type/{reportType}")
    public ResponseEntity<List<SalesReport>> getReportsByType(@PathVariable ReportType reportType) {
        List<SalesReport> reports = reportService.getReportsByType(reportType);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<SalesReport>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<SalesReport> reports = reportService.getReportsByDateRange(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }
}
