package com.pluribus.iwms.auth.repository;

import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.domain.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    boolean existsByUserAndRole(User user, Role role);

    boolean existsByUserIdAndRoleId(Long id, Long id1);
}
