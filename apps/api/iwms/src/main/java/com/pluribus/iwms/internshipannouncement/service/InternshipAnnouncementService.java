package com.pluribus.iwms.internshipannouncement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internshipannouncement.domain.InternshipAnnouncement;
import com.pluribus.iwms.internshipannouncement.dto.request.CreateAnnouncementRequest;
import com.pluribus.iwms.internshipannouncement.dto.response.AnnouncementResponse;
import com.pluribus.iwms.internshipannouncement.exception.AnnouncementNotFoundException;
import com.pluribus.iwms.internshipannouncement.repository.InternshipAnnouncementRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InternshipAnnouncementService {

    private final InternshipAnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    @Transactional
    public AnnouncementResponse createAnnouncement(CreateAnnouncementRequest request, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        InternshipAnnouncement announcement = InternshipAnnouncement.builder()
                .title(request.title())
                .content(request.content())
                .companyName(request.companyName())
                .applicationDeadline(request.applicationDeadline())
                .createdBy(creator)
                .isActive(Boolean.TRUE)
                .build();

        InternshipAnnouncement saved = announcementRepository.save(announcement);
        log.info("Internship announcement created [id={}] by {}", saved.getId(), creatorEmail);
        return AnnouncementResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllActiveAnnouncements() {
        return announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(AnnouncementResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllAnnouncementsForAdmin() {
        return announcementRepository.findAllOrderByCreatedAtDesc()
                .stream()
                .map(AnnouncementResponse::from)
                .toList();
    }

    @Transactional
    public AnnouncementResponse deactivateAnnouncement(Long id) {
        InternshipAnnouncement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new AnnouncementNotFoundException(id));

        announcement.setIsActive(Boolean.FALSE);
        return AnnouncementResponse.from(announcementRepository.save(announcement));
    }
}
