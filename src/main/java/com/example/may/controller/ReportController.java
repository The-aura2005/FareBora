package com.example.may.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.may.model.Report;
import com.example.may.repository.ReportRepository;

@RestController
public class ReportController {

    private final ReportRepository reportRepository;

    public ReportController(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @PostMapping("/api/report")
    @ResponseStatus(HttpStatus.CREATED)
    public Report submit(@RequestBody Report report) {
        return reportRepository.save(report);
    }

    @GetMapping("/api/reports")
    public List<Report> reports() {
        return reportRepository.findTop10ByOrderByCreatedAtDesc();
    }
}