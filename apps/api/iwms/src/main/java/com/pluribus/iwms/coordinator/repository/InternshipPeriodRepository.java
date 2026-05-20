package com.pluribus.iwms.coordinator.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;

public interface InternshipPeriodRepository extends JpaRepository<InternshipPeriod, Long> {

    @Query("SELECT p FROM InternshipPeriod p JOIN FETCH p.createdBy ORDER BY p.createdAt DESC")
    List<InternshipPeriod> findAllOrderByCreatedAtDesc();

    @Query("SELECT p FROM InternshipPeriod p JOIN FETCH p.createdBy WHERE p.isActive = true ORDER BY p.submissionDeadline DESC")
    List<InternshipPeriod> findActivePeriods();

    /**
     * Returns the active periods whose submission window covers {@code today}
     * (i.e. {@code submissionStartDate <= today <= submissionDeadline}), ordered
     * by the closest deadline first. Callers typically need only the first
     * element — use {@link Pageable#ofSize(int)} with size {@code 1} for that.
     */
    @Query("""
            SELECT p FROM InternshipPeriod p
            WHERE p.isActive = true
              AND p.submissionStartDate <= :today
              AND p.submissionDeadline >= :today
            ORDER BY p.submissionDeadline ASC
            """)
    List<InternshipPeriod> findActivePeriodsCoveringDate(
            @Param("today") LocalDate today,
            Pageable pageable
    );

    default Optional<InternshipPeriod> findActivePeriodCoveringDate(LocalDate today) {
        return findActivePeriodsCoveringDate(today, Pageable.ofSize(1)).stream().findFirst();
    }

    boolean existsByAcademicYearAndSemester(String academicYear, InternshipSemester semester);
}
