package com.pluribus.iwms.auth.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN FETCH u.userRoles ur JOIN FETCH ur.role WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);

    @Query("SELECT DISTINCT u FROM User u JOIN FETCH u.userRoles ur JOIN FETCH ur.role WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") Long id);

    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN u.userRoles ur
            JOIN ur.role r
            WHERE r.name = :roleName
            ORDER BY u.firstName ASC, u.lastName ASC, u.email ASC
            """)
    List<User> findAllByRoleName(@Param("roleName") RoleName roleName);

    // :searchPattern is expected to be a pre-lowercased %term% wildcard or NULL.
    // Wildcards and lowercasing are applied in the service layer to avoid
    // LOWER(CONCAT(...)) which PostgreSQL rejects when it infers bytea types.
    @Query(value = """
            SELECT u FROM User u
            WHERE (:roleName IS NULL OR EXISTS (
                SELECT 1 FROM UserRole ur2 JOIN ur2.role r2
                WHERE ur2.user = u AND r2.name = :roleName
            ))
            AND (:accountStatus IS NULL OR u.accountStatus = :accountStatus)
            AND (:searchPattern IS NULL
                OR LOWER(u.firstName) LIKE :searchPattern
                OR LOWER(u.lastName) LIKE :searchPattern
                OR LOWER(u.email) LIKE :searchPattern)
            """,
            countQuery = """
            SELECT COUNT(u) FROM User u
            WHERE (:roleName IS NULL OR EXISTS (
                SELECT 1 FROM UserRole ur2 JOIN ur2.role r2
                WHERE ur2.user = u AND r2.name = :roleName
            ))
            AND (:accountStatus IS NULL OR u.accountStatus = :accountStatus)
            AND (:searchPattern IS NULL
                OR LOWER(u.firstName) LIKE :searchPattern
                OR LOWER(u.lastName) LIKE :searchPattern
                OR LOWER(u.email) LIKE :searchPattern)
            """)
    Page<User> findAllFiltered(
            @Param("roleName") RoleName roleName,
            @Param("accountStatus") AccountStatus accountStatus,
            @Param("searchPattern") String searchPattern,
            Pageable pageable);

    @Query("""
            SELECT COUNT(DISTINCT u) FROM User u
            JOIN u.userRoles ur
            JOIN ur.role r
            WHERE r.name = :roleName
            AND u.accountStatus = :status
            AND u.enabled = true
            """)
    long countByRoleNameAndAccountStatus(
            @Param("roleName") RoleName roleName,
            @Param("status") AccountStatus status);

    long countByAccountStatus(AccountStatus accountStatus);
}
