package com.pluribus.iwms.coordinator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;

public interface InternshipPeriodRepository extends JpaRepository<InternshipPeriod, Long> {

    @Query("SELECT p FROM InternshipPeriod p JOIN FETCH p.createdBy ORDER BY p.createdAt DESC")
    List<InternshipPeriod> findAllOrderByCreatedAtDesc();

    @Query("SELECT p FROM InternshipPeriod p JOIN FETCH p.createdBy WHERE p.isActive = true ORDER BY p.submissionDeadline DESC")
    List<InternshipPeriod> findActivePeriods();

    boolean existsByAcademicYearAndSemester(String academicYear, InternshipSemester semester);
}
