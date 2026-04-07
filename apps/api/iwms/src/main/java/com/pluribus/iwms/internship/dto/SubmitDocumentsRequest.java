package com.pluribus.iwms.internship.dto;

import jakarta.validation.constraints.AssertTrue;

public record SubmitDocumentsRequest(
        @AssertTrue(message = "disclaimerMustBeAccepted") boolean disclaimerAccepted,
        @AssertTrue(message = "reportMustBeEnglish") boolean reportIsEnglish
) {}

