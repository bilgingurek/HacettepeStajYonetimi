package com.pluribus.iwms.internshipannouncement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.pluribus.iwms.internshipannouncement.domain.InternshipAnnouncement;

public interface InternshipAnnouncementRepository extends JpaRepository<InternshipAnnouncement, Long> {

    List<InternshipAnnouncement> findByIsActiveTrueOrderByCreatedAtDesc();

    @Query("SELECT a FROM InternshipAnnouncement a JOIN FETCH a.createdBy ORDER BY a.createdAt DESC")
    List<InternshipAnnouncement> findAllOrderByCreatedAtDesc();
}
