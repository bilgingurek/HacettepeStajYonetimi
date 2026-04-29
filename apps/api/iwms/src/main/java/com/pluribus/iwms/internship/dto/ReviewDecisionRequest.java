package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ReviewDecisionRequest {

    @NotNull(message = "Decision is required")
    private ReviewDecision decision;

    @Size(max = 2000, message = "Message must be at most 2000 characters")
    private String message;
}
