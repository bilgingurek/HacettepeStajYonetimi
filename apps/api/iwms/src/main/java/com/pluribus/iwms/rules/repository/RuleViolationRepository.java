package com.pluribus.iwms.rules.repository;

import com.pluribus.iwms.rules.domain.RuleViolation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface RuleViolationRepository extends JpaRepository<RuleViolation, Long> {

    List<RuleViolation> findByInternshipIdOrderByDetectedAtDesc(Long internshipId);

    void deleteByInternshipIdAndPhase(Long internshipId, String phase);

    @Query("SELECT COUNT(rv) FROM RuleViolation rv WHERE rv.status = 'FAILED' AND rv.internshipId IN :ids")
    long countFailedByInternshipIds(@Param("ids") Collection<Long> ids);

    @Query("SELECT COUNT(DISTINCT rv.internshipId) FROM RuleViolation rv WHERE rv.status = 'FAILED' AND rv.internshipId IN :ids")
    long countInternshipsWithFailedViolations(@Param("ids") Collection<Long> ids);

    @Query("SELECT rv.ruleCode, COUNT(rv) FROM RuleViolation rv WHERE rv.status = 'FAILED' AND rv.internshipId IN :ids GROUP BY rv.ruleCode ORDER BY COUNT(rv) DESC")
    List<Object[]> countByRuleCodeForInternshipIds(@Param("ids") Collection<Long> ids);

    @Query("SELECT COUNT(DISTINCT rv.internshipId) FROM RuleViolation rv WHERE rv.ruleCode = 'DEADLINE_SUBMISSION_WINDOW' AND rv.status = 'FAILED' AND rv.internshipId IN :ids")
    long countLateSubmissions(@Param("ids") Collection<Long> ids);
}
