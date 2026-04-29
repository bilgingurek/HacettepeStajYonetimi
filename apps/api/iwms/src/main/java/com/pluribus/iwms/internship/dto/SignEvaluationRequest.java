package com.pluribus.iwms.internship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignEvaluationRequest {
    
    @NotNull(message = "Signature confirmation is required")
    private Boolean signatureConfirmed;
    
    @NotBlank(message = "Signed by name is required")
    private String signedBy;
}