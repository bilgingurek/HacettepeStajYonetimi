package com.pluribus.iwms.survey.controller;

import com.pluribus.iwms.survey.dto.SurveyStatisticsResponse;
import com.pluribus.iwms.survey.service.SurveyStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/surveys/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
public class SurveyStatisticsController {

    private final SurveyStatisticsService statisticsService;

    @GetMapping("/{surveyId}")
    public ResponseEntity<SurveyStatisticsResponse> getStatistics(
            @PathVariable Long surveyId,
            @RequestParam(required = false) Long academicPeriodId) {
        return ResponseEntity.ok(statisticsService.getStatistics(surveyId, academicPeriodId));
    }
}
