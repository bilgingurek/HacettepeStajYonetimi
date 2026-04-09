package com.pluribus.iwms.internshipannouncement.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.pluribus.iwms.internshipannouncement.domain.InternshipAnnouncement;

public record AnnouncementResponse(
        Long id,
        String title,
        String content,
        String companyName,
        LocalDate applicationDeadline,
        Long createdById,
        String createdByFullName,
        Boolean isActive,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AnnouncementResponse from(InternshipAnnouncement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getContent(),
                announcement.getCompanyName(),
                announcement.getApplicationDeadline(),
                announcement.getCreatedBy().getId(),
                announcement.getCreatedBy().getFirstName() + " " + announcement.getCreatedBy().getLastName(),
                announcement.getIsActive(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }
}
