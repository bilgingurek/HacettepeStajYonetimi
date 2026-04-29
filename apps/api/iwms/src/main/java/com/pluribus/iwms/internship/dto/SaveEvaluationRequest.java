package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.FinalDecision;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaveEvaluationRequest {
    
    private Map<String, Object> surveyAnswers;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer attendanceRating;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer technicalCompetenceRating;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer professionalBehaviorRating;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer communicationRating;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer reportQualityRating;
    
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer overallPerformanceRating;
    
    @Size(max = 2000, message = "Comments cannot exceed 2000 characters")
    private String supervisorComments;
    
    private FinalDecision finalDecision;
}