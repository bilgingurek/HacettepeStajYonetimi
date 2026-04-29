package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {
    Optional<Internship> findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(Long studentId, CourseCode courseCode);

    List<Internship> findByStudentIdAndCurrentStatus(Long studentId, InternshipStatus currentStatus);

    List<Internship> findByStudentId(Long studentId);

    List<Internship> findByCurrentStatusIn(List<InternshipStatus> statuses);
}

