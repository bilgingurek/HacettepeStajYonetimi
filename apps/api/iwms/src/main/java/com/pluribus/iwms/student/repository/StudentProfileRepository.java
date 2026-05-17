package com.pluribus.iwms.student.repository;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByStudentNumber(String studentNumber);

    Optional<StudentProfile> findByUser(User user);

    Optional<StudentProfile> findByUserId(Long userId);

    List<StudentProfile> findAllByUserIdIn(Collection<Long> userIds);
}
