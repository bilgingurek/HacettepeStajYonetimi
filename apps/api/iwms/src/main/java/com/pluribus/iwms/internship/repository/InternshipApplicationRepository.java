package com.pluribus.iwms.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pluribus.iwms.internship.domain.Internship;

public interface InternshipApplicationRepository extends JpaRepository<Internship, Long> {

    @Query("""
            SELECT i FROM Internship i
            WHERE i.student.id = :studentProfileId
            ORDER BY i.createdAt DESC
            """)
    List<Internship> findByStudentIdOrderByCreatedAtDesc(@Param("studentProfileId") Long studentProfileId);
}
