package com.pluribus.iwms.statistics.controller;

import com.pluribus.iwms.statistics.dto.InternshipStatisticsResponse;
import com.pluribus.iwms.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/coordinator/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public ResponseEntity<InternshipStatisticsResponse> getStatistics(
            @RequestParam(required = false) Long internshipPeriod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(statisticsService.getStatistics(internshipPeriod, startDate, endDate));
    }
}
