package com.pluribus.iwms.internshipannouncement.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAnnouncementRequest(

        @NotBlank(message = "Title must not be blank")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "Content must not be blank")
        String content,

        @Size(max = 150, message = "Company name must be at most 150 characters")
        String companyName,

        LocalDate applicationDeadline
) {}
