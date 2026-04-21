package com.pluribus.iwms.auth.integration.repository;

import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("RoleRepository Integration Tests")
class RoleRepositoryIntegrationTest {

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        roleRepository.deleteAll();
    }

    // ==================== findByName ====================

    @Test
    @DisplayName("findByName - kayıtlı rol adıyla Role bulunmalı")
    void findByName_shouldReturnRole_whenRoleExists() {
        roleRepository.save(Role.builder().name(RoleName.STUDENT).build());

        Optional<Role> result = roleRepository.findByName(RoleName.STUDENT);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo(RoleName.STUDENT);
        assertThat(result.get().getId()).isNotNull();
    }

    @Test
    @DisplayName("findByName - kayıtsız rol adıyla boş Optional dönmeli")
    void findByName_shouldReturnEmpty_whenRoleNotFound() {
        // Hiç kayıt yok
        Optional<Role> result = roleRepository.findByName(RoleName.ADMIN);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByName - tüm RoleName değerleri için ayrı ayrı çalışmalı")
    void findByName_shouldWorkForAllRoleNames() {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.save(Role.builder().name(roleName).build());
        }

        for (RoleName roleName : RoleName.values()) {
            Optional<Role> result = roleRepository.findByName(roleName);
            assertThat(result)
                    .as("Role %s should be found", roleName)
                    .isPresent();
            assertThat(result.get().getName()).isEqualTo(roleName);
        }
    }

    // ==================== save ====================

    @Test
    @DisplayName("save - yeni rol başarıyla kaydedilmeli ve ID atanmalı")
    void save_shouldPersistRole() {
        Role role = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());

        assertThat(role.getId()).isNotNull();
        assertThat(role.getName()).isEqualTo(RoleName.COORDINATOR);
    }

    @Test
    @DisplayName("save - aynı RoleName ile iki kayıt unique constraint ihlali fırlatmalı")
    void save_shouldThrowException_whenDuplicateRoleName() {
        roleRepository.save(Role.builder().name(RoleName.SUPERVISOR).build());
        roleRepository.flush();

        assertThrows(Exception.class, () -> {
            roleRepository.save(Role.builder().name(RoleName.SUPERVISOR).build());
            roleRepository.flush();
        });
    }

    // ==================== findAll ====================

    @Test
    @DisplayName("findAll - tüm kayıtlı roller dönmeli")
    void findAll_shouldReturnAllRoles() {
        roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
        roleRepository.save(Role.builder().name(RoleName.ADMIN).build());
        roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());

        List<Role> roles = roleRepository.findAll();
        assertThat(roles).hasSize(3);
    }

    @Test
    @DisplayName("findAll - hiç rol yoksa boş liste dönmeli")
    void findAll_shouldReturnEmptyList_whenNoRoles() {
        List<Role> roles = roleRepository.findAll();
        assertThat(roles).isEmpty();
    }

    // ==================== deleteById ====================

    @Test
    @DisplayName("deleteById - rol silinmeli")
    void deleteById_shouldRemoveRole() {
        Role role = roleRepository.save(Role.builder().name(RoleName.TEACHING_ASSISTANT).build());
        Long id = role.getId();

        roleRepository.deleteById(id);

        assertThat(roleRepository.findById(id)).isEmpty();
        assertThat(roleRepository.findByName(RoleName.TEACHING_ASSISTANT)).isEmpty();
    }
}
