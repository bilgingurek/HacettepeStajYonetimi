package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {
    Optional<Internship> findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(Long studentId, CourseCode courseCode);

    List<Internship> findByStudentIdAndCurrentStatus(Long studentId, InternshipStatus currentStatus);

    List<Internship> findByStudentId(Long studentId);

    List<Internship> findByCurrentStatusIn(List<InternshipStatus> statuses);

    List<Internship> findByStudentUserEmailAndCurrentStatusIn(String email, List<InternshipStatus> statuses);

    @Query("""
        SELECT i FROM Internship i
        WHERE i.currentStatus IN :statuses
          AND (
            :search = '' OR
            LOWER(i.student.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(i.student.user.lastName)  LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(i.student.studentNumber)  LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(i.student.user.email)     LIKE LOWER(CONCAT('%', :search, '%'))
          )
        """)
    Page<Internship> findReviewableByStatusesAndSearch(
            @Param("statuses") List<InternshipStatus> statuses,
            @Param("search") String search,
            Pageable pageable);

    // --- Statistics queries (no date filter) ---

    @Query("SELECT i.currentStatus, COUNT(i) FROM Internship i WHERE (:periodId IS NULL OR i.internshipPeriod = :periodId) GROUP BY i.currentStatus")
    List<Object[]> countByStatus(@Param("periodId") Long periodId);

    @Query("SELECT i.courseCode, COUNT(i) FROM Internship i WHERE i.courseCode IS NOT NULL AND (:periodId IS NULL OR i.internshipPeriod = :periodId) GROUP BY i.courseCode")
    List<Object[]> countByCourseCode(@Param("periodId") Long periodId);

    @Query("SELECT i.id FROM Internship i WHERE (:periodId IS NULL OR i.internshipPeriod = :periodId)")
    List<Long> findIds(@Param("periodId") Long periodId);

    // --- Statistics queries (with date filter) ---

    @Query("SELECT i.currentStatus, COUNT(i) FROM Internship i WHERE (:periodId IS NULL OR i.internshipPeriod = :periodId) AND i.startDate >= :start AND i.endDate <= :end GROUP BY i.currentStatus")
    List<Object[]> countByStatusWithDates(@Param("periodId") Long periodId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT i.courseCode, COUNT(i) FROM Internship i WHERE i.courseCode IS NOT NULL AND (:periodId IS NULL OR i.internshipPeriod = :periodId) AND i.startDate >= :start AND i.endDate <= :end GROUP BY i.courseCode")
    List<Object[]> countByCourseCodeWithDates(@Param("periodId") Long periodId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT i.id FROM Internship i WHERE (:periodId IS NULL OR i.internshipPeriod = :periodId) AND i.startDate >= :start AND i.endDate <= :end")
    List<Long> findIdsWithDates(@Param("periodId") Long periodId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT i.companyId, COUNT(i) FROM Internship i WHERE i.companyId IS NOT NULL GROUP BY i.companyId")
    List<Object[]> countByCompanyId();

    List<Internship> findByCompanyId(Long companyId);

    boolean existsByCompanyId(Long companyId);

    @Query("SELECT i.student.department, COUNT(i) FROM Internship i WHERE i.student.department IS NOT NULL AND (:periodId IS NULL OR i.internshipPeriod = :periodId) GROUP BY i.student.department ORDER BY COUNT(i) DESC")
    List<Object[]> countByDepartment(@Param("periodId") Long periodId);

    @Query("SELECT i.student.department, COUNT(i) FROM Internship i WHERE i.student.department IS NOT NULL AND (:periodId IS NULL OR i.internshipPeriod = :periodId) AND i.startDate >= :start AND i.endDate <= :end GROUP BY i.student.department ORDER BY COUNT(i) DESC")
    List<Object[]> countByDepartmentWithDates(@Param("periodId") Long periodId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}

