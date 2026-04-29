package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.SupervisorEvaluation;
import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupervisorEvaluationRepository extends JpaRepository<SupervisorEvaluation, Long> {

    @Query("""
        SELECT se FROM SupervisorEvaluation se 
        JOIN FETCH se.internship i 
        JOIN FETCH i.student s 
        JOIN FETCH s.user u 
        WHERE se.supervisor.id = :supervisorId
    """)
    Page<SupervisorEvaluation> findBySupervisorId(@Param("supervisorId") Long supervisorId, Pageable pageable);

    @Query("""
        SELECT se FROM SupervisorEvaluation se 
        JOIN FETCH se.internship i 
        JOIN FETCH i.student s 
        JOIN FETCH s.user u 
        WHERE se.supervisor.id = :supervisorId AND se.status = :status
    """)
    Page<SupervisorEvaluation> findBySupervisorIdAndStatus(@Param("supervisorId") Long supervisorId, 
                                                          @Param("status") EvaluationStatus status, 
                                                          Pageable pageable);

    @Query("""
        SELECT se FROM SupervisorEvaluation se 
        JOIN FETCH se.internship i 
        JOIN FETCH i.student s 
        JOIN FETCH s.user u 
        WHERE se.internship.id = :internshipId AND se.supervisor.id = :supervisorId
    """)
    Optional<SupervisorEvaluation> findByInternshipIdAndSupervisorId(@Param("internshipId") Long internshipId,
                                                                    @Param("supervisorId") Long supervisorId);

    @Query("""
        SELECT se FROM SupervisorEvaluation se 
        WHERE se.internship.id = :internshipId
    """)
    Optional<SupervisorEvaluation> findByInternshipId(@Param("internshipId") Long internshipId);

    @Query("""
        SELECT COUNT(se) FROM SupervisorEvaluation se 
        WHERE se.supervisor.id = :supervisorId AND se.status = :status
    """)
    long countBySupervisorIdAndStatus(@Param("supervisorId") Long supervisorId, @Param("status") EvaluationStatus status);

    @Query("""
        SELECT se FROM SupervisorEvaluation se 
        WHERE se.supervisor.id = :supervisorId 
        AND se.submittedAt IS NULL 
        AND se.status IN ('PENDING', 'IN_REVIEW')
    """)
    List<SupervisorEvaluation> findPendingEvaluationsBySupervisorId(@Param("supervisorId") Long supervisorId);

    boolean existsByInternshipIdAndSupervisorId(Long internshipId, Long supervisorId);
}